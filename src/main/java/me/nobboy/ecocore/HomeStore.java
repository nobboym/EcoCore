package me.nobboy.ecocore;

import com.earth2me.essentials.User;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

final class HomeStore {
    private final EcoCore plugin;
    private final Map<UUID, Long> arrivals = new ConcurrentHashMap<>();
    private final Map<UUID, CompletableFuture<Boolean>> pending = new ConcurrentHashMap<>();

    HomeStore(EcoCore plugin) {
        this.plugin = plugin;
    }

    void expire(long now) {
        arrivals.values().removeIf(t -> t + 86400000L < now);
    }

    void clear() {
        pending.clear();
        arrivals.clear();
    }

    void quit(Player player) {
        pending.remove(player.getUniqueId());
    }

    void reset(Player player) {
        arrivals.remove(player.getUniqueId());
    }

    boolean pending(Player player) {
        return pending.containsKey(player.getUniqueId());
    }

    private Settings.Rule rule(Player p) {
        return p == null || !p.isOnline() ? null : plugin.options.resolve(p, plugin.hooks.group(p));
    }

    boolean customLimit(User user) {
        return rule(user.getBase()) != null;
    }

    int limit(User user) {
        Settings.Rule r = rule(user.getBase());
        return r == null ? plugin.getSettings().getHomeLimit(user) : r.homes();
    }

    public int cooldown(Player p) {
        Settings.Rule rule = rule(p);
        return rule == null || p.hasPermission("ecocore.home.bypasscooldown") ? 0 : rule.seconds();
    }

    public long remaining(Player p) {
        long left =
                arrivals.getOrDefault(p.getUniqueId(), 0L)
                        + cooldown(p) * 1000L
                        - System.currentTimeMillis();
        return Math.max(0, (left + 999) / 1000);
    }

    boolean beginHome(User user, String home, CompletableFuture<Boolean> result) {
        Player p = user.getBase();
        UUID id = p.getUniqueId();
        long left = remaining(p);
        if (left > 0) {
            plugin.tell(p, "wait", "time", left);
            return false;
        }
        if (pending.putIfAbsent(id, result) != null) {
            plugin.tell(p, "busy");
            return false;
        }
        result.whenComplete((success, error) -> {
            boolean ok = error == null && Boolean.TRUE.equals(success);
            if (ok) arrivals.put(id, System.currentTimeMillis());
            pending.remove(id, result);
            if (ok) plugin.sync(() -> plugin.history.arrived(id, home));
        });
        if (!result.isDone())
            Bukkit.getScheduler().runTaskLater(plugin, () -> pending.remove(id, result), 20L * 300);
        return true;
    }
}
