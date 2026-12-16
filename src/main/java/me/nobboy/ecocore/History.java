package me.nobboy.ecocore;

import net.ess3.api.events.UserBalanceUpdateEvent;
import net.essentialsx.api.v2.events.HomeModifyEvent;
import net.essentialsx.api.v2.events.TransactionEvent;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.*;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

final class History implements Listener, AutoCloseable {
    private final EcoCore plugin;
    private final Connection db;
    private final ExecutorService queue =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "EcoCore-history");
                t.setDaemon(true);
                return t;
            });
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withZone(ZoneOffset.UTC);
    private volatile boolean healthy = true;
    private final Set<String> pendingTotals = ConcurrentHashMap.newKeySet();

    History(EcoCore plugin, Path file) throws SQLException {
        this.plugin = plugin;
        db = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath());
        try (Statement s = db.createStatement()) {
            s.execute("PRAGMA busy_timeout=3000");
            s.execute(
                    "CREATE TABLE IF NOT EXISTS events(id INTEGER PRIMARY KEY AUTOINCREMENT, at INTEGER NOT NULL, kind TEXT NOT NULL, actor TEXT NOT NULL, target TEXT NOT NULL, detail TEXT NOT NULL, amount TEXT)");
            boolean hasAmount = false;
            try (ResultSet columns = s.executeQuery("PRAGMA table_info(events)")) {
                while (columns.next())
                    if ("amount".equals(columns.getString("name"))) hasAmount = true;
            }
            if (!hasAmount) s.execute("ALTER TABLE events ADD COLUMN amount TEXT");
            s.execute("CREATE INDEX IF NOT EXISTS events_actor ON events(actor,kind,id)");
            s.execute("CREATE INDEX IF NOT EXISTS events_target ON events(target,kind,id)");
        } catch (SQLException ex) {
            db.close();
            throw ex;
        }
    }

    boolean healthy() {
        return healthy;
    }

    private void error(SQLException e) {
        healthy = false;
        plugin.getLogger()
                .severe(
                        "History storage error "
                                + e.getErrorCode()
                                + ". Check storage. No balance was changed by the logger.");
    }

    private void add(String kind, UUID from, UUID to, String detail) {
        add(kind, from, to, detail, null);
    }

    private void add(String kind, UUID from, UUID to, String detail, BigDecimal amount) {
        int max = plugin.options.maxRows;
        long at = System.currentTimeMillis();
        queue.execute(() -> {
            try (var s =
                            db.prepareStatement(
                                    "INSERT INTO events(at,kind,actor,target,detail,amount) VALUES(?,?,?,?,?,?)");
                    var prune =
                            db.prepareStatement(
                                    "DELETE FROM events WHERE id <= (SELECT max(id) FROM events) - ?")) {
                s.setLong(1, at);
                s.setString(2, kind);
                s.setString(3, from.toString());
                s.setString(4, to.toString());
                s.setString(5, detail);
                s.setString(6, amount == null ? null : amount.toPlainString());
                s.executeUpdate();
                prune.setInt(1, max);
                prune.executeUpdate();
            } catch (SQLException ex) {
                error(ex);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void paid(TransactionEvent event) {
        Player p = event.getRequester().getPlayer();
        if (p == null || !plugin.options.payments) return;
        var q = event.getTarget().getBase();
        add(
                "pay",
                p.getUniqueId(),
                q.getUniqueId(),
                p.getName() + " -> " + q.getName() + "  " + event.getAmount().toPlainString(),
                event.getAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void adjusted(UserBalanceUpdateEvent event) {
        if (!plugin.options.adjustments
                || event.getCause() != UserBalanceUpdateEvent.Cause.COMMAND_ECO
                || event.getNewBalance().compareTo(event.getOldBalance()) == 0) return;
        var p = event.getPlayer();
        add(
                "eco",
                p.getUniqueId(),
                p.getUniqueId(),
                p.getName()
                        + "  "
                        + event.getOldBalance().toPlainString()
                        + " -> "
                        + event.getNewBalance().toPlainString());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void modified(HomeModifyEvent event) {
        if (!plugin.options.homes) return;
        var owner = event.getHomeOwner().getBase();
        var actor = event.getUser().getBase();
        String old = Objects.toString(event.getOldName(), "");
        String next = Objects.toString(event.getNewName(), "");
        String name =
                old.equals(next)
                        ? old
                        : old.isEmpty() ? next : next.isEmpty() ? old : old + " -> " + next;
        add(
                "home",
                actor.getUniqueId(),
                owner.getUniqueId(),
                actor.getName() + " " + event.getCause() + " " + owner.getName() + "/" + name);
    }

    void arrived(UUID id, String home) {
        if (plugin.options.homes) add("home", id, id, "VISIT " + Objects.toString(home, "spawn"));
    }

    void totals(CommandSender sender, UUID target, String name, String range) {
        String period = range.toLowerCase(Locale.ROOT);
        long now = System.currentTimeMillis();
        long from =
                switch (period) {
                    case "today" ->
                            Instant.ofEpochMilli(now)
                                    .truncatedTo(java.time.temporal.ChronoUnit.DAYS)
                                    .toEpochMilli();
                    case "7d" -> now - TimeUnit.DAYS.toMillis(7);
                    case "30d" -> now - TimeUnit.DAYS.toMillis(30);
                    case "all" -> 0;
                    default -> throw new IllegalArgumentException("Use today, 7d, 30d or all");
                };
        String owner = sender instanceof Player p ? p.getUniqueId().toString() : "console";
        String id = target.toString();
        if (!pendingTotals.add(owner))
            throw new IllegalArgumentException("A payment report is already running");
        queue.execute(() -> {
            try {
                String result = summarize(id, from, now);
                plugin.sync(() -> {
                    if (sender instanceof Player p && !p.isOnline()) return;
                    if (owner.equals(id) && !EcoCore.allowed(sender, "paystats")) return;
                    if (!plugin.canRead(sender, "pay", target)) return;
                    sender.sendMessage(name + " | Retained player payments | " + period + " | UTC");
                    sender.sendMessage(result);
                });
            } catch (SQLException ex) {
                error(ex);
                plugin.sync(() -> sender.sendMessage("Payment report unavailable."));
            } finally {
                pendingTotals.remove(owner);
            }
        });
    }

    private String summarize(String id, long from, long now) throws SQLException {
        BigDecimal sent = BigDecimal.ZERO, received = BigDecimal.ZERO;
        int outgoing = 0, incoming = 0, skipped = 0;
        String sql =
                "SELECT actor,target,amount,detail FROM events WHERE kind='pay' AND (actor=? OR target=?) AND at BETWEEN ? AND ?";
        try (var s = db.prepareStatement(sql)) {
            s.setString(1, id);
            s.setString(2, id);
            s.setLong(3, from);
            s.setLong(4, now);
            try (var r = s.executeQuery()) {
                while (r.next()) {
                    String value = r.getString(3);
                    if (value == null) {
                        String legacy = r.getString(4);
                        value = legacy.substring(legacy.lastIndexOf(' ') + 1);
                    }
                    BigDecimal amount;
                    try {
                        amount = new BigDecimal(value);
                    } catch (NumberFormatException invalid) {
                        skipped++;
                        continue;
                    }
                    if (id.equals(r.getString(1))) {
                        sent = sent.add(amount);
                        outgoing++;
                    }
                    if (id.equals(r.getString(2))) {
                        received = received.add(amount);
                        incoming++;
                    }
                }
            }
        }
        return "Sent "
                + sent.toPlainString()
                + " ("
                + outgoing
                + ") | Received "
                + received.toPlainString()
                + " ("
                + incoming
                + ") | Net "
                + received.subtract(sent).toPlainString()
                + (skipped == 0 ? "" : " | Unreadable records " + skipped);
    }

    void show(CommandSender sender, String type, UUID target, String name, int page) {
        int size = plugin.options.pageSize;
        if (page < 1 || page > 1000000) throw new IllegalArgumentException("Invalid page");
        String filter =
                switch (type) {
                    case "pay" -> "kind IN ('pay','eco')";
                    case "home" -> "kind='home'";
                    default -> throw new IllegalArgumentException("Use pay or home");
                };
        queue.execute(() -> {
            List<String> rows = new ArrayList<>();
            try (var s =
                    db.prepareStatement(
                            "SELECT at,kind,detail FROM events WHERE "
                                    + filter
                                    + " AND (actor=? OR target=?) ORDER BY id DESC LIMIT ? OFFSET ?")) {
                s.setString(1, target.toString());
                s.setString(2, target.toString());
                s.setInt(3, size + 1);
                s.setInt(4, (page - 1) * size);
                try (var r = s.executeQuery()) {
                    while (r.next())
                        rows.add(
                                DATE.format(Instant.ofEpochMilli(r.getLong(1)))
                                        + " "
                                        + r.getString(2)
                                        + " | "
                                        + r.getString(3));
                }
            } catch (SQLException ex) {
                error(ex);
                rows.clear();
                rows.add("History temporarily unavailable.");
            }
            plugin.sync(() -> {
                if (sender instanceof Player p && !p.isOnline()) return;
                if (!plugin.canRead(sender, type, target)) return;
                sender.sendMessage(name + " | " + type + " history | page " + page + " | UTC");
                if (rows.isEmpty()) sender.sendMessage("No records on this page.");
                rows.stream().limit(size).forEach(sender::sendMessage);
                if (rows.size() > size) sender.sendMessage("Next page: " + (page + 1));
            });
        });
    }

    @Override
    public void close() {
        queue.execute(() -> {
            try {
                db.close();
            } catch (SQLException ex) {
                error(ex);
            }
        });
        queue.shutdown();
        try {
            if (!queue.awaitTermination(8, TimeUnit.SECONDS))
                plugin.getLogger().warning("History is still flushing");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
