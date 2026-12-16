package me.nobboy.ecocore;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

final class Settings {
    record Dimension(String alias, String world, boolean restricted, int min, int max) {
        boolean allowed(Player player) {
            return !restricted || player.hasPermission("ecocore.rtp." + alias);
        }
    }

    record Rule(int homes, int seconds) {
        Rule {
            if (homes < 1 || homes > 1000 || seconds < 0 || seconds > 86400)
                throw new IllegalArgumentException("Expected 1-1000 homes and 0-86400 seconds");
        }
    }

    final YamlConfiguration config = new YamlConfiguration();
    final Map<String, Rule> ranks = new LinkedHashMap<>();
    final Map<String, Dimension> worlds = new LinkedHashMap<>();
    final String dimension, title;
    final int warmup, cooldown, rtpCooldown, tries, timeout, step, pageSize, maxRows;
    final int refreshTicks, fixedDecimals, compactDecimals;
    final boolean cancelMove, cancelDamage, safe = true, generate, payments, adjustments, homes;

    Settings(String text) throws Exception {
        config.loadFromString(text);
        for (String id : keys("ranks")) {
            validateKey(id);
            String base = "ranks." + id + ".";
            if (!keys("ranks." + id).equals(Set.of("homes", "cooldown-seconds")))
                throw new IllegalArgumentException("Unknown option in ranks." + id);
            ranks.put(
                    id,
                    new Rule(
                            number(base + "homes", 1, 1000),
                            number(base + "cooldown-seconds", 0, 86400)));
        }
        if (config.contains("placeholders") && !config.isConfigurationSection("placeholders"))
            throw new IllegalArgumentException("Expected a placeholders section");
        refreshTicks = displayOption("refresh-ticks", 20, 5, 200);
        fixedDecimals = displayOption("fixed-decimals", 2, 0, 8);
        compactDecimals = displayOption("compact-decimals", 2, 0, 4);
        pageSize = number("history.page-size", 1, 15);
        maxRows = number("history.max-rows", 100, 1000000);
        payments = flag("history.payments");
        adjustments = flag("history.adjustments");
        homes = flag("history.homes");
        warmup = number("teleport.warmup", 0, 120);
        cooldown = number("teleport.cooldown", 0, 86400);
        cancelMove = flag("teleport.cancel-on-move");
        cancelDamage = flag("teleport.cancel-on-damage");
        timeout = number("teleport.timeout", 2, 120);
        rtpCooldown = number("rtp.cooldown", 0, 86400);
        generate = flag("rtp.generate-chunks");
        tries = number("rtp.attempts", 1, 100);
        for (String key : keys("rtp.dimensions")) {
            validateKey(key);
            String base = "rtp.dimensions." + key + ".";
            int lo = number(base + "min-radius", 0, 1000000);
            int hi = number(base + "max-radius", Math.max(1, lo), 1000000);
            Dimension d =
                    new Dimension(key, text(base + "world"), flag(base + "restricted"), lo, hi);
            if (flag(base + "enabled")) worlds.put(key, d);
        }
        dimension = text("rtp.default-dimension");
        if (worlds.isEmpty() || (!dimension.equals("current") && !worlds.containsKey(dimension)))
            throw new IllegalArgumentException("Select an enabled default dimension");
        step = number("editor.shift-step", 1, 100);
        title = text("editor.title");
        for (String key :
                List.of(
                        "busy",
                        "wait",
                        "warmup",
                        "interrupted",
                        "unsafe",
                        "dimension",
                        "searching",
                        "arrived")) text("messages." + key);
        if (!config.isString("messages.prefix"))
            throw new IllegalArgumentException("messages.prefix");
    }

    Rule resolve(Player p, String group) {
        Rule match = null;
        for (var entry : ranks.entrySet()) {
            String key = entry.getKey();
            if (key.equals("default")) continue;
            if (!(key.equalsIgnoreCase(group)
                    || p.hasPermission("group." + key)
                    || p.hasPermission("ecocore.rank." + key)
                    || p.hasPermission("ecocore.homes." + key)
                    || p.hasPermission("essentials.sethome.multiple." + key))) continue;
            Rule r = entry.getValue();
            if (match == null
                    || r.homes > match.homes
                    || (r.homes == match.homes && r.seconds < match.seconds)) match = r;
        }
        return match == null ? ranks.get("default") : match;
    }

    private Set<String> keys(String path) {
        var section = config.getConfigurationSection(path);
        if (section == null) throw new IllegalArgumentException(path);
        return section.getKeys(false);
    }

    static void validateKey(String name) {
        if (!name.matches("[a-z0-9_-]{1,32}"))
            throw new IllegalArgumentException("Use lowercase rank names");
    }

    private String text(String key) {
        if (!config.isString(key) || config.getString(key, "").isBlank())
            throw new IllegalArgumentException(key);
        return config.getString(key);
    }

    private int displayOption(String name, int fallback, int lo, int hi) {
        String path = "placeholders." + name;
        return config.contains(path) ? number(path, lo, hi) : fallback;
    }

    private int number(String key, int lo, int hi) {
        int i = config.getInt(key);
        if (!config.isInt(key) || i < lo || i > hi) throw new IllegalArgumentException(key);
        return i;
    }

    private boolean flag(String key) {
        if (!config.isBoolean(key)) throw new IllegalArgumentException(key);
        return config.getBoolean(key);
    }
}
