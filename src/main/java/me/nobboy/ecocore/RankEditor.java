package me.nobboy.ecocore;

import com.google.gson.JsonParser;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;

import org.bukkit.*;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

final class RankEditor implements Listener {
    static final List<String> FILES =
            List.of("ecocore", "config", "kits", "tpr", "worth", "custom_items");

    private record Change(String file, String before, String after, String path, long until) {}

    private final Map<String, Change> pending = new HashMap<>();
    private final EcoCore plugin;
    private String loaded;

    RankEditor(EcoCore plugin) throws IOException {
        this.plugin = plugin;
        loaded = Files.readString(plugin.file());
    }

    private Path file(String name) {
        if (!FILES.contains(name)) throw new IllegalArgumentException("Unknown settings file");
        Path path = plugin.file().resolveSibling(name + ".yml");
        if (Files.isSymbolicLink(path))
            throw new IllegalArgumentException("Edit linked files on disk");
        return path;
    }

    private String read(String name) throws IOException {
        Path path = file(name);
        if (!Files.isRegularFile(path))
            throw new IllegalArgumentException("No " + name + ".yml on this server");
        String text = Files.readString(path);
        if (name.equals("ecocore") && !text.equals(loaded))
            throw new IllegalArgumentException("Run /ecocore reload after manual edits");
        return text;
    }

    private static YamlConfiguration parse(String text) throws Exception {
        YamlConfiguration doc = new YamlConfiguration();
        doc.options().parseComments(true);
        doc.loadFromString(text);
        return doc;
    }

    private YamlConfiguration editableDocument(String name, String text) throws Exception {
        YamlConfiguration doc = parse(text);
        if (!name.equals("ecocore")) return doc;
        if (!doc.contains("placeholders.refresh-ticks"))
            doc.set("placeholders.refresh-ticks", plugin.options.refreshTicks);
        if (!doc.contains("placeholders.fixed-decimals"))
            doc.set("placeholders.fixed-decimals", plugin.options.fixedDecimals);
        if (!doc.contains("placeholders.compact-decimals"))
            doc.set("placeholders.compact-decimals", plugin.options.compactDecimals);
        return doc;
    }

    void checkCore() throws Exception {
        for (String id : FILES) if (Files.exists(file(id))) parse(Files.readString(file(id)));
    }

    void refreshed() throws IOException {
        loaded = Files.readString(plugin.file());
    }

    void explain(CommandSender sender, String file, String key) throws Exception {
        var doc = editableDocument(file, read(file));
        Object value = doc.get(key);
        if (!editable(key, value))
            throw new IllegalArgumentException("Choose a setting from /ecocore editor " + file);
        sender.sendMessage(file + ".yml | " + key + " | " + shorten(value));
        var notes =
                doc.getComments(key).stream()
                        .filter(Objects::nonNull)
                        .map(String::strip)
                        .filter(s -> !s.isEmpty())
                        .toList();
        notes.stream().limit(10).forEach(sender::sendMessage);
        sender.sendMessage(
                "/ecocore set "
                        + file
                        + " "
                        + key
                        + " <value> | /ecocore confirm or /ecocore cancel");
    }

    private static String owner(CommandSender s) {
        return s instanceof Player p ? p.getUniqueId().toString() : "console:" + s.getName();
    }

    void expire(long now) {
        pending.values().removeIf(c -> c.until < now);
    }

    void forget(Player p) {
        pending.remove(owner(p));
    }

    void clear() {
        pending.clear();
        for (Player p : Bukkit.getOnlinePlayers())
            if (p.getOpenInventory().getTopInventory().getHolder(false) instanceof Page)
                p.closeInventory();
    }

    private static boolean editable(String key, Object value) {
        String id = key.toLowerCase(Locale.ROOT);
        if (id.startsWith("backup.")
                || id.matches(".*(password|secret|private-key|token|jdbc|webhook|api-key).*"))
            return false;
        return value instanceof Boolean
                || value instanceof String
                || value instanceof Number
                || value instanceof List<?> list
                        && list.stream().allMatch(v -> v instanceof String);
    }

    private static Object convert(Object old, String input) {
        if (input.length() > 4096 || input.contains("\n") || input.contains("\r"))
            throw new IllegalArgumentException("Invalid input");
        if (old instanceof Integer) return Integer.valueOf(input);
        if (old instanceof Long) return Long.valueOf(input);
        if (old instanceof Double) {
            double n = Double.parseDouble(input);
            if (!Double.isFinite(n)) throw new IllegalArgumentException("Expected a finite number");
            return n;
        }
        if (old instanceof Boolean) {
            if (!input.equalsIgnoreCase("true") && !input.equalsIgnoreCase("false"))
                throw new IllegalArgumentException("Use true or false");
            return Boolean.valueOf(input);
        }
        if (old instanceof String) return input.equals("\"\"") ? "" : input;
        if (old instanceof List<?>) {
            List<String> list = new ArrayList<>();
            try {
                for (var v : JsonParser.parseString(input).getAsJsonArray()) {
                    if (!v.isJsonPrimitive() || !v.getAsJsonPrimitive().isString())
                        throw new IllegalArgumentException();
                    list.add(v.getAsString());
                }
            } catch (RuntimeException ex) {
                throw new IllegalArgumentException("Use a JSON list of strings");
            }
            return list;
        }
        throw new IllegalArgumentException("Unsupported setting");
    }

    private static Map<String, Object> leaves(YamlConfiguration config) {
        Map<String, Object> values = new HashMap<>(config.getValues(true));
        values.values().removeIf(v -> v instanceof ConfigurationSection);
        return values;
    }

    private Change prepare(String name, String before, YamlConfiguration doc, String key)
            throws Exception {
        String after = doc.saveToString();
        if (!leaves(parse(after)).equals(leaves(doc)))
            throw new IllegalArgumentException("Cannot safely round-trip this file");
        if (name.equals("ecocore")) new Settings(after);
        return new Change(name, before, after, key, System.currentTimeMillis() + 60000);
    }

    private void save(Change change) throws Exception {
        if (change == null || change.until < System.currentTimeMillis())
            throw new IllegalArgumentException("No active edit");
        boolean core = !change.file.equals("ecocore");
        if (core) checkCore();
        Settings next = core ? plugin.options : new Settings(change.after);
        if (!read(change.file).equals(change.before))
            throw new IllegalArgumentException("The file changed. Reopen the editor.");
        Path target = file(change.file);
        replace(target, change.after);
        try {
            plugin.apply(next, core);
            if (!core) loaded = change.after;
        } catch (RuntimeException failure) {
            replace(target, change.before);
            if (core) plugin.reload();
            throw failure;
        }
    }

    private static void replace(Path path, String text) throws IOException {
        Path temp = Files.createTempFile(path.getParent(), "ecocore-", ".tmp");
        try {
            Files.writeString(temp, text);
            Files.move(
                    temp,
                    path,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    void rank(String id, Settings.Rule rule) throws Exception {
        String before = read("ecocore");
        YamlConfiguration doc = parse(before);
        String path = "ranks." + id;
        if (rule == null) doc.set(path, null);
        else {
            doc.set(path + ".homes", rule.homes());
            doc.setComments(
                    path + ".homes", List.of("Maximum number of named homes for this group."));
            doc.set(path + ".cooldown-seconds", rule.seconds());
            doc.setComments(
                    path + ".cooldown-seconds",
                    List.of("Seconds between successful home visits. Zero disables this delay."));
        }
        save(prepare("ecocore", before, doc, path));
    }

    private void stage(CommandSender sender, String file, String key, String input, String expected)
            throws Exception {
        pending.remove(owner(sender));
        String before = read(file);
        if (expected != null && !expected.equals(before))
            throw new IllegalArgumentException("Stale settings. Reopen the editor.");
        var doc = editableDocument(file, before);
        if (file.equals("ecocore") && key.startsWith("ranks.")) EcoCore.require(sender, "ranks");
        Object old = doc.get(key);
        if (!editable(key, old))
            throw new IllegalArgumentException("Select an existing, editable setting.");
        Object value = convert(old, input);
        if (old.equals(value)) throw new IllegalArgumentException("Value already set");
        doc.set(key, value);
        pending.put(owner(sender), prepare(file, before, doc, key));
        sender.sendMessage(file + ".yml | " + key + " | " + shorten(old) + " -> " + shorten(value));
        sender.sendMessage(
                Component.text("/ecocore confirm")
                        .clickEvent(ClickEvent.runCommand("/ecocore confirm"))
                        .append(
                                Component.text("   /ecocore cancel")
                                        .clickEvent(ClickEvent.runCommand("/ecocore cancel"))));
    }

    void command(CommandSender sender, String op, String[] args) throws Exception {
        switch (op) {
            case "confirm" -> {
                Change change = pending.remove(owner(sender));
                if (change != null && change.path.startsWith("ranks."))
                    EcoCore.require(sender, "ranks");
                save(change);
                sender.sendMessage("Saved " + change.file + ".yml | " + change.path);
            }
            case "cancel" -> {
                pending.remove(owner(sender));
                sender.sendMessage("Edit cancelled.");
            }
            case "set" -> {
                if (args.length < 4)
                    throw new IllegalArgumentException("/ecocore set <file> <key> <value>");
                stage(
                        sender,
                        args[1],
                        args[2],
                        String.join(" ", Arrays.copyOfRange(args, 3, args.length)),
                        null);
            }
            case "editor" -> {
                if (!(sender instanceof Player p))
                    throw new IllegalArgumentException("Use the menu in game");
                open(
                        p,
                        args.length >= 2 ? args[1] : "ecocore",
                        args.length > 2 ? Integer.parseInt(args[2]) : 1);
            }
        }
    }

    private static String shorten(Object value) {
        String s = String.valueOf(value);
        return s.length() > 75 ? s.substring(0, 72) + "..." : s;
    }

    private final class Page implements InventoryHolder {
        final String file, before;
        final int index;
        final UUID owner;
        final YamlConfiguration doc;
        final List<String> keys;
        final Inventory inventory;

        Page(Player player, String name, int page) throws Exception {
            file = name;
            before = read(file);
            index = page;
            owner = player.getUniqueId();
            doc = editableDocument(file, before);
            keys = doc.getKeys(true).stream().filter(k -> editable(k, doc.get(k))).toList();
            int pages = Math.max(1, (keys.size() + 44) / 45);
            if (page < 1 || page > pages)
                throw new IllegalArgumentException("Choose a page from 1 to " + pages);
            inventory =
                    Bukkit.createInventory(
                            this,
                            54,
                            ChatColor.translateAlternateColorCodes('&', plugin.options.title)
                                    + " | "
                                    + file
                                    + " "
                                    + page
                                    + "/"
                                    + pages);
            for (int i = 0; i < 45 && (page - 1) * 45 + i < keys.size(); i++) {
                String key = keys.get((page - 1) * 45 + i);
                Object v = doc.get(key);
                List<String> lore = new ArrayList<>();
                lore.add("Value: " + shorten(v));
                lore.add(
                        v instanceof Boolean
                                ? "Click to toggle"
                                : v instanceof Number
                                        ? "Left +1, right -1, shift for larger steps"
                                        : "Click to type a replacement");
                lore.add("Middle click for a typed value");
                for (String l : doc.getComments(key))
                    if (l != null && !l.isBlank() && lore.size() < 7) lore.add(shorten(l));
                item(
                        i,
                        v instanceof Boolean
                                ? ((boolean) v ? Material.LIME_DYE : Material.GRAY_DYE)
                                : v instanceof Number ? Material.CLOCK : Material.PAPER,
                        key,
                        lore);
            }
            if (page > 1) item(45, Material.ARROW, "Previous page", List.of());
            for (int i = 0; i < FILES.size(); i++)
                item(46 + i, Material.BOOK, FILES.get(i) + ".yml", List.of("Browse settings"));
            item(
                    52,
                    Material.WRITABLE_BOOK,
                    "Create a rank",
                    List.of("Click for the rank command"));
            if (page < pages) item(53, Material.ARROW, "Next page", List.of());
        }

        public Inventory getInventory() {
            return inventory;
        }

        private void item(int slot, Material type, String title, List<String> lore) {
            ItemStack item = new ItemStack(type);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(title));
            meta.lore(lore.stream().map(Component::text).toList());
            item.setItemMeta(meta);
            inventory.setItem(slot, item);
        }
    }

    private void open(Player p, String file, int page) throws Exception {
        EcoCore.require(p, "editor");
        p.openInventory(new Page(p, file, page).inventory);
    }

    @EventHandler
    public void drag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Page)
            event.setCancelled(true);
    }

    @EventHandler
    public void click(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof Page page)) return;
        event.setCancelled(true);
        int slot = event.getRawSlot();
        if (!(event.getWhoClicked() instanceof Player p)
                || !p.getUniqueId().equals(page.owner)
                || slot < 0
                || slot > 53
                || page.inventory.getItem(slot) == null) return;
        ClickType click = event.getClick();
        if (!Set.of(
                        ClickType.LEFT,
                        ClickType.RIGHT,
                        ClickType.SHIFT_LEFT,
                        ClickType.SHIFT_RIGHT,
                        ClickType.MIDDLE)
                .contains(click)) return;
        plugin.sync(() -> {
            if (!p.isOnline()
                    || p.getOpenInventory().getTopInventory().getHolder(false) != page
                    || !EcoCore.allowed(p, "editor")) return;
            try {
                if (slot == 45 || slot == 53) {
                    open(p, page.file, page.index + (slot == 45 ? -1 : 1));
                    return;
                }
                if (slot >= 46 && slot < 52) {
                    open(p, FILES.get(slot - 46), 1);
                    return;
                }
                p.closeInventory();
                if (slot == 52) {
                    EcoCore.require(p, "ranks");
                    p.sendMessage(
                            Component.text("Click to set a rank: <group> <homes> <seconds>")
                                    .clickEvent(ClickEvent.suggestCommand("/ecocore rank ")));
                    return;
                }
                String key = page.keys.get((page.index - 1) * 45 + slot);
                Object old = page.doc.get(key);
                if (click != ClickType.MIDDLE && old instanceof Boolean b)
                    stage(p, page.file, key, String.valueOf(!b), page.before);
                else if (click != ClickType.MIDDLE && old instanceof Number n) {
                    int delta =
                            (click.isRightClick() ? -1 : 1)
                                    * (click.isShiftClick() ? plugin.options.step : 1);
                    String value =
                            new java.math.BigDecimal(n.toString())
                                    .add(java.math.BigDecimal.valueOf(delta))
                                    .toPlainString();
                    stage(p, page.file, key, value, page.before);
                } else
                    p.sendMessage(
                            Component.text("Click to type a value for " + key)
                                    .clickEvent(
                                            ClickEvent.suggestCommand(
                                                    "/ecocore set "
                                                            + page.file
                                                            + " "
                                                            + key
                                                            + " ")));
            } catch (Exception ex) {
                p.sendMessage("Edit rejected: " + ex.getMessage());
            }
        });
    }
}
