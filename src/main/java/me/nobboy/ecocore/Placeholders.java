package me.nobboy.ecocore;

import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;

import net.luckperms.api.LuckPermsProvider;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

final class Placeholders {
    private final boolean lp;
    private final Bridge bridge;

    Placeholders(EcoCore plugin) {
        lp = Bukkit.getPluginManager().isPluginEnabled("LuckPerms");
        Bridge active = null;
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            Expansion exp = new Expansion(plugin);
            if (exp.register()) active = exp;
            else plugin.getLogger().warning("Placeholder prefix ecocore is unavailable");
        }
        bridge = active;
    }

    void close() {
        if (bridge != null) bridge.close();
    }

    void restart() {
        if (bridge != null) bridge.restart();
    }

    void joined(Player p) {
        if (bridge != null) bridge.capture(p);
    }

    void quit(Player p) {
        if (bridge != null) bridge.drop(p.getUniqueId());
    }

    String group(Player p) {
        return lp ? Groups.primary(p) : "";
    }

    String status() {
        return "LuckPerms "
                + (lp ? "active" : "permission nodes")
                + " | PAPI "
                + (bridge != null && bridge.live()
                        ? "active (" + PlayerValues.keys().size() + " placeholders)"
                        : "off");
    }

    String parse(Player p, String s) {
        return bridge == null ? s : bridge.parse(p, s);
    }

    private static class Groups {
        static String primary(Player p) {
            try {
                var user = LuckPermsProvider.get().getUserManager().getUser(p.getUniqueId());
                return user == null ? "" : user.getPrimaryGroup();
            } catch (IllegalStateException unavailable) {
                return "";
            }
        }
    }

    private interface Bridge {
        String parse(Player p, String s);

        void capture(Player p);

        void drop(UUID id);

        void restart();

        boolean live();

        void close();
    }

    private static final class Expansion extends PlaceholderExpansion implements Bridge {
        private final EcoCore plugin;
        private final Map<UUID, Map<String, String>> cache = new ConcurrentHashMap<>();
        private BukkitTask refresh;

        Expansion(EcoCore p) {
            plugin = p;
        }

        public String getIdentifier() {
            return "ecocore";
        }

        public String getAuthor() {
            return "nob_boy";
        }

        public String getVersion() {
            return EcoCore.VERSION;
        }

        public boolean persist() {
            return true;
        }

        public boolean live() {
            return isRegistered();
        }

        public String parse(Player p, String text) {
            return PlaceholderAPI.setPlaceholders(p, text);
        }

        public void close() {
            if (refresh != null) refresh.cancel();
            if (isRegistered()) unregister();
            cache.clear();
        }

        public void restart() {
            if (refresh != null) refresh.cancel();
            refresh =
                    Bukkit.getScheduler()
                            .runTaskTimer(
                                    plugin,
                                    () -> Bukkit.getOnlinePlayers().forEach(this::capture),
                                    1,
                                    plugin.options.refreshTicks);
        }

        public void drop(UUID id) {
            cache.remove(id);
        }

        public void capture(Player p) {
            if (p.isOnline()) cache.put(p.getUniqueId(), new PlayerValues(plugin, p).snapshot());
        }

        @Override
        public String onRequest(OfflinePlayer who, String parameter) {
            String key = parameter.toLowerCase(Locale.ROOT);
            if (!PlayerValues.keys().contains(key)) return null;
            if (who == null) return "";
            if (Bukkit.isPrimaryThread()) {
                Player online = who.getPlayer();
                return online == null || !online.isOnline()
                        ? ""
                        : new PlayerValues(plugin, online).get(key);
            }
            return cache.getOrDefault(who.getUniqueId(), Map.of()).getOrDefault(key, "");
        }
    }
}
