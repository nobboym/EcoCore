package me.nobboy.ecocore;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;

import net.kyori.adventure.text.Component;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public abstract class EcoCore extends Essentials implements Listener {
    static final String VERSION = "1.1.0";
    volatile Settings options;
    private final Travel travel = new Travel(this);
    private final HomeStore homes = new HomeStore(this);
    History history;
    private RankEditor editor;
    Placeholders hooks;
    private boolean running;

    private static EcoCore instance() {
        return JavaPlugin.getPlugin(EcoCore.class);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (!isEnabled()) return;
        try {
            if (!Files.isRegularFile(file())) saveResource("ecocore.yml", false);
            options = new Settings(Files.readString(file()));
            editor = new RankEditor(this);
            history = new History(this, file().resolveSibling("ecocore-history.sqlite"));
            hooks = new Placeholders(this);
            hooks.restart();
            running = true;
            registerExtras();
            Bukkit.getScheduler()
                    .runTaskTimer(
                            this,
                            () -> {
                                long now = System.currentTimeMillis();
                                travel.expire(now);
                                homes.expire(now);
                                editor.expire(now);
                            },
                            20,
                            20);
            getLogger().info("EcoCore " + VERSION + " ready | " + hooks.status());
        } catch (Exception ex) {
            getLogger().log(java.util.logging.Level.SEVERE, "Could not start EcoCore", ex);
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    Path file() {
        return getDataFolder().toPath().resolve("ecocore.yml");
    }

    private void registerExtras() {
        var manager = Bukkit.getPluginManager();
        manager.registerEvents(this, this);
        manager.registerEvents(editor, this);
        manager.registerEvents(history, this);
    }

    @Override
    public void reload() {
        super.reload();
        if (running) registerExtras();
    }

    void apply(Settings next, boolean core) {
        if (core) reload();
        editor.clear();
        travel.cancelAll();
        options = next;
        hooks.restart();
    }

    @Override
    public void onDisable() {
        running = false;
        if (editor != null) editor.clear();
        if (hooks != null) hooks.close();
        if (history != null) history.close();
        homes.clear();
        super.onDisable();
    }

    void sync(Runnable action) {
        if (!running || !isEnabled()) return;
        try {
            Bukkit.getScheduler().runTask(this, action);
        } catch (org.bukkit.plugin.IllegalPluginAccessException e) {
            if (running) throw e;
        }
    }

    public static boolean customLimit(User user) {
        return instance().homes.customLimit(user);
    }

    public static int limit(User user) {
        return instance().homes.limit(user);
    }

    public int cooldown(Player p) {
        return homes.cooldown(p);
    }

    public long remaining(Player p) {
        return homes.remaining(p);
    }

    public static boolean beginHome(User user, String home, CompletableFuture<Boolean> result) {
        return instance().homes.beginHome(user, home, result);
    }

    boolean homePending(Player p) {
        return homes.pending(p);
    }

    boolean randomPending(Player p) {
        return travel.pending(p);
    }

    long randomRemaining(Player p) {
        return travel.remaining(p);
    }

    int randomCooldown(Player p) {
        return p.hasPermission("ecocore.bypass")
                ? 0
                : Math.max(options.cooldown, options.rtpCooldown);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void joined(PlayerJoinEvent e) {
        hooks.joined(e.getPlayer());
    }

    @EventHandler
    public void quit(PlayerQuitEvent e) {
        hooks.quit(e.getPlayer());
        travel.quit(e.getPlayer());
        editor.forget(e.getPlayer());
        homes.quit(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void moved(PlayerMoveEvent e) {
        travel.move(e.getPlayer(), e.getTo());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void teleported(PlayerTeleportEvent e) {
        travel.cancel(e.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void damaged(EntityDamageEvent e) {
        if (options.cancelDamage && e.getFinalDamage() > 0 && e.getEntity() instanceof Player p)
            travel.cancel(p);
    }

    @EventHandler
    public void died(PlayerDeathEvent e) {
        travel.quit(e.getEntity());
    }

    void tell(Player p, String key, Object... values) {
        String text =
                options.config.getString("messages.prefix", "")
                        + options.config.getString("messages." + key, key);
        for (int i = 0; i < values.length; i += 2)
            text = text.replace("{" + values[i] + "}", String.valueOf(values[i + 1]));
        p.sendMessage(ChatColor.translateAlternateColorCodes('&', hooks.parse(p, text)));
    }

    static boolean allowed(CommandSender sender, String node) {
        return sender instanceof ConsoleCommandSender
                || sender.hasPermission("ecocore.admin")
                || sender.hasPermission("ecocore." + node);
    }

    static void require(CommandSender sender, String node) {
        if (!allowed(sender, node)) throw new IllegalArgumentException("Missing ecocore." + node);
    }

    boolean canRead(CommandSender s, String type, UUID target) {
        return s instanceof Player p && p.getUniqueId().equals(target)
                ? allowed(s, "history." + type)
                : allowed(s, "history.others");
    }

    private void history(CommandSender sender, String type, UUID id, String name, int page) {
        if (!canRead(sender, type, id))
            throw new IllegalArgumentException("No permission for this history");
        history.show(sender, type, id, name, page);
    }

    private static Player player(CommandSender sender) {
        if (!(sender instanceof Player p)) throw new IllegalArgumentException("Players only");
        return p;
    }

    private static void usage(boolean valid, String syntax) {
        if (!valid) throw new IllegalArgumentException("/ecocore " + syntax);
    }

    private void admin(CommandSender sender, String[] args) throws Exception {
        String op = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (op) {
            case "wiki" -> guide(sender, args);
            case "status" -> {
                require(sender, "admin");
                sender.sendMessage(
                        "EcoCore "
                                + VERSION
                                + " | "
                                + hooks.status()
                                + " | ranks "
                                + options.ranks.size()
                                + " | history "
                                + (history.healthy() ? "ready" : "check logs"));
            }
            case "reload" -> {
                require(sender, "reload");
                usage(args.length == 1, "reload");
                editor.checkCore();
                apply(new Settings(Files.readString(file())), true);
                editor.refreshed();
                sender.sendMessage("EcoCore and core settings reloaded.");
            }
            case "rank", "unrank", "limit", "cooldown" -> {
                require(sender, "ranks");
                usage(
                        args.length == (op.equals("rank") ? 4 : op.equals("unrank") ? 2 : 3),
                        "rank <group> <homes> <cooldown-seconds> | unrank <group> | limit/cooldown <group> <value>");
                Requests.changeRank(sender, args, op, options, editor);
            }
            case "ranks" -> {
                require(sender, "ranks");
                if (options.ranks.isEmpty())
                    sender.sendMessage("No overrides. Using the core home limits.");
                options.ranks.forEach((key, r) ->
                        sender.sendMessage(
                                key + " | " + r.homes() + " homes | " + r.seconds() + "s"));
            }
            case "history" -> {
                require(sender, "history.others");
                usage(args.length == 3 || args.length == 4, "history pay|home <player> [page]");
                User target = getUser(args[2]);
                if (target == null) throw new IllegalArgumentException("Unknown player");
                history(
                        sender,
                        args[1].toLowerCase(Locale.ROOT),
                        target.getBase().getUniqueId(),
                        target.getName(),
                        args.length == 4 ? Integer.parseInt(args[3]) : 1);
            }
            case "paystats" -> {
                require(sender, "history.others");
                usage(args.length == 2 || args.length == 3, "paystats <player> [today|7d|30d|all]");
                User target = getUser(args[1]);
                if (target == null) throw new IllegalArgumentException("Unknown player");
                history.totals(
                        sender,
                        target.getBase().getUniqueId(),
                        target.getName(),
                        args.length == 3 ? args[2] : "all");
            }
            case "resetcooldown" -> {
                require(sender, "ranks");
                usage(args.length == 2, "resetcooldown <online-player>");
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) throw new IllegalArgumentException("Player is offline");
                homes.reset(target);
                sender.sendMessage("Home cooldown cleared for " + target.getName());
            }
            case "editor", "set", "confirm", "cancel" -> {
                require(sender, "editor");
                editor.command(sender, op, args);
            }
            default -> {
                sender.sendMessage(
                        "EcoCore | /ecocore wiki | /home /sethome /delhome /homelimit /rtp /pay /payhistory /homehistory");
                sender.sendMessage(
                        "/wallet /paystats /homelist /homeinfo /cooldowns /mystats /ecoplaceholders");
                if (allowed(sender, "editor"))
                    sender.sendMessage(
                            "/ecocore editor [file] [page] | set <file> <key> <value> | confirm | cancel");
                if (allowed(sender, "ranks"))
                    sender.sendMessage(
                            "/ecocore rank <group> <homes> <seconds> | ranks | unrank | limit | cooldown | resetcooldown");
                if (allowed(sender, "history.others"))
                    sender.sendMessage(
                            "/ecocore history pay|home <player> [page] | /ecocore paystats <player> [period]");
                if (allowed(sender, "reload")) sender.sendMessage("/ecocore reload");
            }
        }
    }

    private static final List<String> TOPICS =
            List.of(
                    "pay",
                    "homes",
                    "ranks",
                    "history",
                    "editor",
                    "permissions",
                    "placeholders",
                    "commands",
                    "command",
                    "permission",
                    "setting");
    private static final Map<String, String> EXTRA_NODES =
            Map.of(
                    "payhistory",
                    "ecocore.history.pay",
                    "homehistory",
                    "ecocore.history.home",
                    "homelimit",
                    "ecocore.homelimit",
                    "rtp",
                    "ecocore.rtp",
                    "ecocore",
                    "ecocore");

    private void commandGuide(CommandSender sender, String query) {
        String key = query.toLowerCase(Locale.ROOT).replaceFirst("^/", "");
        var commands = getDescription().getCommands();
        String name =
                commands.containsKey(key)
                        ? key
                        : commands.entrySet().stream()
                                .filter(e ->
                                        e.getValue().get("aliases") instanceof Collection<?> names
                                                && names.contains(key))
                                .map(Map.Entry::getKey)
                                .findFirst()
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Unknown command. Use /ecocore wiki commands"));
        var data = commands.get(name);
        sender.sendMessage("/" + name + " | " + data.get("description"));
        sender.sendMessage(
                String.valueOf(data.getOrDefault("usage", "/" + name)).replace("<command>", name));
        if (data.get("aliases") instanceof Collection<?> aliases && !aliases.isEmpty())
            sender.sendMessage(
                    "Aliases | "
                            + String.join(", ", aliases.stream().map(Object::toString).toList()));
        String base =
                EXTRA_NODES.getOrDefault(
                        name,
                        (PlayerCommands.NAMES.contains(name) ? "ecocore." : "essentials.") + name);
        var nodes =
                getDescription().getPermissions().stream()
                        .map(org.bukkit.permissions.Permission::getName)
                        .filter(n -> n.equals(base) || n.startsWith(base + "."))
                        .sorted()
                        .toList();
        if (!nodes.isEmpty())
            sender.sendMessage(Component.text("Related permissions | " + String.join(", ", nodes)));
        switch (name) {
            case "wallet" -> sender.sendMessage(Component.text("Also requires essentials.balance"));
            case "paystats" ->
                    sender.sendMessage(Component.text("Also requires ecocore.history.pay"));
            case "homeinfo", "homelist" ->
                    sender.sendMessage(Component.text("Also requires essentials.home"));
        }
        if (name.equals("ecocore"))
            sender.sendMessage("/ecocore help lists your available subcommands.");
    }

    private void guide(CommandSender sender, String[] args) throws Exception {
        String topic = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "";
        switch (topic) {
            case "pay" -> {
                sender.sendMessage(
                        "/pay <player> <amount> | k, m, b and t multiply by thousands, millions, billions and trillions.");
                sender.sendMessage(
                        "/balance | /balancetop | /paytoggle accepts or refuses payments | /payconfirmtoggle changes confirmation.");
                sender.sendMessage(
                        "/wallet shows your payment settings. /paystats [today|7d|30d|all] summarizes recorded transfers.");
                sender.sendMessage(
                        "/payhistory [page] lists transfers and adjustments. Admins use /eco give|take|set <player> <amount> or /eco reset <player>.");
            }
            case "homes" -> {
                sender.sendMessage(
                        "/sethome [name] saves a location. /home [name] visits it. /delhome <name> removes it. /renamehome <old> <new> renames it.");
                sender.sendMessage(
                        "/homelist [page] opens a clickable list. /homeinfo [name] shows your coordinates. /cooldowns checks both EcoCore timers.");
                sender.sendMessage(
                        "/homelimit shows your allowance and remaining cooldown. /homehistory [page] shows changes and visits.");
                sender.sendMessage(
                        "/rtp [dimension] chooses a safe random location. /tpa and /tpahere request a teleport. /tpaccept or /tpdeny answers.");
            }
            case "ranks" -> {
                sender.sendMessage(
                        "/ecocore rank <group> <homes> <seconds> sets a limit of 1-1000 and a cooldown of 0-86400 seconds. The group default is the fallback.");
                sender.sendMessage(
                        "/ecocore ranks lists overrides. /ecocore limit <group> <count> and /ecocore cooldown <group> <seconds> edit one field.");
                sender.sendMessage(
                        "/ecocore unrank <group> removes an override. With no match, core limits apply. /ecocore resetcooldown <player> clears a delay.");
                sender.sendMessage(
                        "Highest matching allowance wins, then shortest delay. Lower limits preserve existing homes. The timer only starts after a successful trip.");
            }
            case "history" -> {
                sender.sendMessage(
                        "/payhistory [page] | /homehistory [page] | /ecocore history pay|home <player> [page]");
                sender.sendMessage(
                        "/ecocore paystats <player> [period] | Today starts at midnight UTC. 7d and 30d use rolling windows. All periods cover retained payments only.");
                sender.sendMessage(
                        "Newest first in UTC. History starts when tracking is enabled. history.max-rows is shared by all players in ecocore-history.sqlite.");
            }
            case "editor" -> {
                sender.sendMessage(
                        "/ecocore editor [file] [page] opens settings. Click to toggle, left or right to adjust numbers, shift for larger steps.");
                sender.sendMessage(
                        "/ecocore set <file> <key> <value> stages a change for 60 seconds. Use a JSON string array for lists. /ecocore confirm saves, /ecocore cancel discards.");
                sender.sendMessage(
                        "Files in plugins/Essentials: "
                                + String.join(", ", RankEditor.FILES)
                                + ". Use file names without .yml. Reload manual changes with /ecocore reload.");
                sender.sendMessage(
                        "Edit sensitive settings, new sections and complex YAML on disk. Rank commands save immediately.");
            }
            case "permissions" -> {
                sender.sendMessage(
                        Component.text(
                                "Use LuckPerms for essentials.pay, essentials.balance, essentials.home, essentials.sethome and essentials.delhome. Reserve essentials.eco for staff."));
                sender.sendMessage(
                        Component.text(
                                "ecocore.rank.<group> selects a rule. ecocore.home.bypasscooldown skips home delays. ecocore.bypass skips random travel delays."));
                sender.sendMessage(
                        Component.text(
                                "ecocore.history.pay and ecocore.history.home grant personal logs. Restrict ecocore.admin, ecocore.editor, ecocore.ranks, ecocore.reload and ecocore.history.others to trusted staff."));
            }
            case "placeholders" -> {
                usage(args.length <= 3, "wiki placeholders [page|key]");
                PlayerCommands.placeholders(sender, args.length == 3 ? args[2] : "");
            }
            case "command" -> {
                usage(args.length == 3, "wiki command <name>");
                commandGuide(sender, args[2]);
            }
            case "permission" -> {
                usage(args.length >= 3, "wiki permission <node>");
                String key = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
                var permission =
                        getDescription().getPermissions().stream()
                                .filter(p -> p.getName().equalsIgnoreCase(key))
                                .findFirst()
                                .orElseThrow(() ->
                                        new IllegalArgumentException(
                                                "Unknown permission. See /ecocore wiki permissions for rank rules."));
                sender.sendMessage(
                        Component.text(permission.getName() + " | " + permission.getDescription()));
                sender.sendMessage(
                        "Bukkit default | "
                                + permission.getDefault()
                                + " | LuckPerms can override this.");
            }
            case "setting" -> {
                require(sender, "editor");
                usage(args.length == 4, "wiki setting <file> <key>");
                editor.explain(sender, args[2], args[3]);
            }
            case "commands" -> {
                int page = args.length >= 3 ? Integer.parseInt(args[2]) : 1;
                var commands = getDescription().getCommands();
                int pages = (commands.size() + 7) / 8;
                if (page < 1 || page > pages)
                    throw new IllegalArgumentException("Select a page from 1 to " + pages);
                sender.sendMessage(
                        "/ecocore wiki commands [page] | "
                                + page
                                + "/"
                                + pages
                                + " | Click a command for details.");
                commands.keySet().stream()
                        .sorted()
                        .skip((page - 1) * 8L)
                        .limit(8)
                        .forEach(id ->
                                sender.sendMessage(
                                        Component.text(
                                                        "/"
                                                                + id
                                                                + " | "
                                                                + commands.get(id)
                                                                        .get("description"))
                                                .clickEvent(
                                                        net.kyori.adventure.text.event.ClickEvent
                                                                .runCommand(
                                                                        "/ecocore wiki command "
                                                                                + id))));
            }
            default -> {
                sender.sendMessage("/ecocore wiki <topic> | " + String.join(", ", TOPICS));
                sender.sendMessage(
                        "/ecocore wiki command <name> | /ecocore wiki permission <node>");
                if (allowed(sender, "editor"))
                    sender.sendMessage("/ecocore wiki setting <file> <key>");
            }
        }
    }

    private static final Set<String> EXTRA =
            Set.of("ecocore", "homelimit", "rtp", "payhistory", "homehistory");

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String name = cmd.getName();
        if ("enderchest".equalsIgnoreCase(name) && sender instanceof Player player) {
            if (!player.hasPermission("essentials.enderchest")) {
                player.sendMessage(ChatColor.RED + "You cannot open an Ender Chest remotely.");
                return true;
            }
            if (args.length > 0
                    && !args[0].equalsIgnoreCase(player.getName())
                    && !player.hasPermission("essentials.enderchest.others")) {
                player.sendMessage(
                        ChatColor.RED + "You cannot inspect other players' Ender Chests.");
                return true;
            }
        }
        if (!EXTRA.contains(name) && !PlayerCommands.NAMES.contains(name))
            return super.onCommand(sender, cmd, label, args);
        try {
            if (PlayerCommands.NAMES.contains(name))
                return PlayerCommands.run(this, sender, name, args);
            if (name.equals("ecocore")) admin(sender, args);
            else {
                Player p = player(sender);
                if (args.length > 1) return false;
                switch (name) {
                    case "payhistory", "homehistory" ->
                            history(
                                    sender,
                                    name.equals("payhistory") ? "pay" : "home",
                                    p.getUniqueId(),
                                    p.getName(),
                                    args.length == 0 ? 1 : Integer.parseInt(args[0]));
                    case "homelimit" -> {
                        require(p, "homelimit");
                        User u = getUser(p);
                        String limit =
                                u.isAuthorized("essentials.sethome.multiple.unlimited")
                                        ? "unlimited"
                                        : String.valueOf(limit(u));
                        p.sendMessage(
                                "Homes "
                                        + u.getHomes().size()
                                        + "/"
                                        + limit
                                        + " | cooldown "
                                        + cooldown(p)
                                        + "s | remaining "
                                        + remaining(p)
                                        + "s");
                    }
                    case "rtp" -> {
                        require(p, "rtp");
                        travel.random(p, args.length == 0 ? options.dimension : args[0]);
                    }
                }
            }
        } catch (NumberFormatException ex) {
            sender.sendMessage("Use whole numbers.");
        } catch (IllegalArgumentException ex) {
            sender.sendMessage(Component.text("EcoCore | " + ex.getMessage()));
        } catch (Exception ex) {
            sender.sendMessage("EcoCore could not apply that operation. Check the console.");
            getLogger().warning("Operation rejected: " + ex.getClass().getSimpleName());
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender, Command cmd, String label, String[] args) {
        if ("enderchest".equalsIgnoreCase(cmd.getName())
                && sender instanceof Player
                && (!sender.hasPermission("essentials.enderchest")
                        || !sender.hasPermission("essentials.enderchest.others"))) return List.of();
        if (!EXTRA.contains(cmd.getName()) && !PlayerCommands.NAMES.contains(cmd.getName()))
            return super.onTabComplete(sender, cmd, label, args);
        if (args.length == 0) return List.of();
        Collection<String> choices = List.of();
        if (args.length == 1
                && PlayerCommands.NAMES.contains(cmd.getName())
                && allowed(sender, cmd.getName())) {
            if (cmd.getName().equals("ecoplaceholders")) choices = PlayerValues.keys();
            if (cmd.getName().equals("paystats") && allowed(sender, "history.pay"))
                choices = PlayerCommands.PERIODS;
            if (cmd.getName().equals("homeinfo")
                    && sender instanceof Player p
                    && getUser(p).isAuthorized("essentials.home")) choices = getUser(p).getHomes();
        }
        if (cmd.getName().equals("rtp") && args.length == 1 && sender instanceof Player p)
            choices = travel.dimensions(p);
        if (cmd.getName().equals("ecocore")) {
            if (args.length == 1) {
                var ops = new ArrayList<>(List.of("help", "wiki"));
                if (allowed(sender, "admin")) ops.add("status");
                if (allowed(sender, "reload")) ops.add("reload");
                if (allowed(sender, "ranks"))
                    ops.addAll(
                            List.of(
                                    "rank",
                                    "ranks",
                                    "unrank",
                                    "limit",
                                    "cooldown",
                                    "resetcooldown"));
                if (allowed(sender, "editor"))
                    ops.addAll(List.of("editor", "set", "confirm", "cancel"));
                if (allowed(sender, "history.others")) ops.addAll(List.of("history", "paystats"));
                choices = ops;
            } else if (args.length == 2 && args[0].equalsIgnoreCase("wiki")) choices = TOPICS;
            else if (args.length == 3 && args[0].equalsIgnoreCase("wiki")) {
                if (args[1].equalsIgnoreCase("placeholders")) choices = PlayerValues.keys();
                if (args[1].equalsIgnoreCase("command"))
                    choices = getDescription().getCommands().keySet();
                if (args[1].equalsIgnoreCase("permission"))
                    choices =
                            getDescription().getPermissions().stream()
                                    .map(org.bukkit.permissions.Permission::getName)
                                    .sorted()
                                    .toList();
                if (args[1].equalsIgnoreCase("setting") && allowed(sender, "editor"))
                    choices = RankEditor.FILES;
            } else if (args.length == 2
                    && Set.of("rank", "limit", "unrank", "cooldown").contains(args[0])
                    && allowed(sender, "ranks")) choices = options.ranks.keySet();
            else if (args.length == 2
                    && Set.of("editor", "set").contains(args[0])
                    && allowed(sender, "editor")) choices = RankEditor.FILES;
            else if (args.length == 2
                    && "history".equals(args[0])
                    && allowed(sender, "history.others")) choices = List.of("pay", "home");
            else if (args.length == 3
                    && args[0].equalsIgnoreCase("paystats")
                    && allowed(sender, "history.others")) choices = PlayerCommands.PERIODS;
        }
        String part = args[args.length - 1].toLowerCase(Locale.ROOT);
        return choices.stream().filter(s -> s.startsWith(part)).toList();
    }
}
