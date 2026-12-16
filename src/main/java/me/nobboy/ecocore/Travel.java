package me.nobboy.ecocore;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

final class Travel {
    private final EcoCore plugin;
    private final Map<UUID, Trip> flights = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>(), randomCooldowns = new HashMap<>();

    private record Trip(
            Player player,
            Location origin,
            Location fixed,
            Player host,
            Settings.Dimension region,
            String destination,
            int started) {}

    private static final Set<Material> DANGEROUS =
            EnumSet.of(
                    Material.CACTUS,
                    Material.MAGMA_BLOCK,
                    Material.CAMPFIRE,
                    Material.SOUL_CAMPFIRE,
                    Material.POWDER_SNOW,
                    Material.POINTED_DRIPSTONE,
                    Material.SWEET_BERRY_BUSH,
                    Material.WITHER_ROSE,
                    Material.FIRE,
                    Material.SOUL_FIRE,
                    Material.LAVA,
                    Material.WATER,
                    Material.NETHER_PORTAL,
                    Material.END_PORTAL,
                    Material.END_GATEWAY);

    Travel(EcoCore plugin) {
        this.plugin = plugin;
    }

    boolean pending(Player p) {
        return flights.containsKey(p.getUniqueId());
    }

    long remaining(Player p) {
        if (p.hasPermission("ecocore.bypass")) return 0;
        UUID id = p.getUniqueId();
        long ready = Math.max(cooldowns.getOrDefault(id, 0L), randomCooldowns.getOrDefault(id, 0L));
        return Math.max(0, (ready - System.currentTimeMillis() + 999) / 1000);
    }

    List<String> dimensions(Player p) {
        return plugin.options.worlds.values().stream()
                .filter(d -> d.allowed(p))
                .map(Settings.Dimension::alias)
                .toList();
    }

    void random(Player p, String name) {
        Settings.Dimension d =
                plugin.options.worlds.values().stream()
                        .filter(v ->
                                v.allowed(p)
                                        && (name.equalsIgnoreCase(v.alias())
                                                || name.equalsIgnoreCase(v.world())
                                                || (name.equalsIgnoreCase("current")
                                                        && p.getWorld()
                                                                .getName()
                                                                .equals(v.world()))))
                        .findFirst()
                        .orElse(null);
        if (d == null || Bukkit.getWorld(d.world()) == null) {
            plugin.tell(p, "dimension", "dimensions", String.join(", ", dimensions(p)));
            return;
        }
        begin(p, null, null, d, d.alias());
    }

    void home(Player p, Location place, String name) {
        if (place == null) plugin.tell(p, "unsafe");
        else begin(p, place, null, null, name);
    }

    boolean visit(Player p, Player host) {
        return begin(p, null, host, null, host.getName());
    }

    private boolean begin(
            Player p, Location fixed, Player host, Settings.Dimension region, String title) {
        UUID id = p.getUniqueId();
        if (flights.containsKey(id)) {
            plugin.tell(p, "busy");
            return false;
        }
        boolean bypass = p.hasPermission("ecocore.bypass");
        long ready = cooldowns.getOrDefault(id, 0L);
        if (region != null) ready = Math.max(ready, randomCooldowns.getOrDefault(id, 0L));
        long wait = ready - System.currentTimeMillis();
        if (!bypass && wait > 0) {
            plugin.tell(p, "wait", "time", (wait + 999) / 1000);
            return false;
        }
        Trip t = new Trip(p, p.getLocation(), fixed, host, region, title, Bukkit.getCurrentTick());
        flights.put(id, t);
        int warmup = bypass ? 0 : plugin.options.warmup;
        if (warmup > 0) plugin.tell(p, "warmup", "time", warmup);
        Bukkit.getScheduler()
                .runTaskLater(
                        plugin,
                        () -> {
                            if (!valid(t)) return;
                            if (region != null) {
                                plugin.tell(p, "searching", "dimension", region.alias());
                                search(t, plugin.options.tries);
                            } else {
                                Location dest = host == null ? fixed : host.getLocation();
                                chunk(t, dest, false, 0);
                            }
                        },
                        warmup * 20L);
        Bukkit.getScheduler()
                .runTaskLater(
                        plugin, () -> end(t, "unsafe"), (warmup + plugin.options.timeout) * 20L);
        return true;
    }

    private boolean valid(Trip t) {
        Player p = t.player();
        if (flights.get(p.getUniqueId()) != t) return false;
        Player h = t.host();
        if (!p.isOnline()
                || p.isDead()
                || (h != null && (!h.isOnline() || h.isDead() || !p.canSee(h) || !h.canSee(p)))) {
            end(t, "interrupted");
            return false;
        }
        return true;
    }

    private void search(Trip t, int tries) {
        if (!valid(t)) return;
        Settings.Dimension d = t.region();
        World w = Bukkit.getWorld(d.world());
        if (w == null || tries <= 0 || !d.allowed(t.player())) {
            end(t, "unsafe");
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double angle = rng.nextDouble(Math.PI * 2);
        double radius =
                Math.sqrt(
                        (double) d.min() * d.min()
                                + rng.nextDouble()
                                        * ((double) d.max() * d.max()
                                                - (double) d.min() * d.min()));
        Location goal =
                w.getSpawnLocation().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
        goal.setX(goal.getBlockX() + .5);
        goal.setZ(goal.getBlockZ() + .5);
        if (!w.getWorldBorder().isInside(goal)) {
            retry(t, tries);
            return;
        }
        chunk(t, goal, plugin.options.generate, tries);
    }

    private void retry(Trip t, int remaining) {
        if (t.region() == null || remaining <= 1) {
            end(t, "unsafe");
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> search(t, remaining - 1), 2L);
    }

    private void chunk(Trip t, Location dest, boolean generate, int attempts) {
        World world = dest.getWorld();
        int x = dest.getBlockX() >> 4, z = dest.getBlockZ() >> 4;
        if (!world.getWorldBorder().isInside(dest)) {
            retry(t, attempts);
            return;
        }
        world.getChunkAtAsync(x, z, generate)
                .whenComplete((loaded, error) ->
                        plugin.sync(() -> {
                            if (!valid(t)) return;
                            if (error != null || loaded == null || !world.isChunkLoaded(x, z)) {
                                retry(t, attempts);
                                return;
                            }
                            if (t.region() != null) {
                                if (!findGround(dest)) {
                                    retry(t, attempts);
                                    return;
                                }
                            } else if (plugin.options.safe && !safe(dest)) {
                                end(t, "unsafe");
                                return;
                            }
                            if (t.host() != null && t.host().getWorld() != world) {
                                end(t, "interrupted");
                                return;
                            }
                            Player p = t.player();
                            UUID id = p.getUniqueId();
                            flights.remove(id);
                            if (!world.getWorldBorder().isInside(dest)
                                    || !p.teleport(dest, TeleportCause.PLUGIN)) {
                                plugin.tell(p, "interrupted");
                                return;
                            }
                            long now = System.currentTimeMillis();
                            cooldowns.put(id, now + plugin.options.cooldown * 1000L);
                            if (t.region() != null)
                                randomCooldowns.put(id, now + plugin.options.rtpCooldown * 1000L);
                            plugin.tell(p, "arrived", "destination", t.destination());
                        }));
    }

    private boolean findGround(Location loc) {
        World w = loc.getWorld();
        if (w.getEnvironment() == World.Environment.NETHER) {
            for (int y = Math.min(125, w.getMaxHeight() - 2); y > w.getMinHeight(); y--) {
                loc.setY(y);
                if (safe(loc)) return true;
            }
            return false;
        }
        int y =
                w.getHighestBlockYAt(
                        loc.getBlockX(), loc.getBlockZ(), HeightMap.MOTION_BLOCKING_NO_LEAVES);
        loc.setY(y + 1);
        return safe(loc);
    }

    private boolean safe(Location target) {
        World w = target.getWorld();
        int y = target.getBlockY();
        if (y <= w.getMinHeight()
                || y + 1 >= w.getMaxHeight()
                || !w.getWorldBorder().isInside(target)) return false;
        if (w.getEnvironment() == World.Environment.NETHER && y >= 127) return false;
        Block feet = target.getBlock(), floor = feet.getRelative(0, -1, 0);
        if (!floor.getType().isSolid()
                || floor.isLiquid()
                || DANGEROUS.contains(floor.getType())
                || floor.getBoundingBox().getMaxY() > target.getY() + 0.001) return false;
        return feet.getType().isAir() && feet.getRelative(0, 1, 0).getType().isAir();
    }

    private void end(Trip t, String reason) {
        UUID id = t.player().getUniqueId();
        if (flights.get(id) != t) return;
        flights.remove(id);
        if (t.player().isOnline()) plugin.tell(t.player(), reason);
    }

    void move(Player p, Location to) {
        Trip t = flights.get(p.getUniqueId());
        if (t == null || to == null) return;
        if (t.origin().getWorld() != to.getWorld()
                || (plugin.options.cancelMove && t.origin().distanceSquared(to) > 0.01))
            end(t, "interrupted");
    }

    void cancel(Player p) {
        Trip t = flights.get(p.getUniqueId());
        if (t != null) end(t, "interrupted");
    }

    void quit(Player p) {
        flights.remove(p.getUniqueId());
        for (Trip t : List.copyOf(flights.values())) if (t.host() == p) end(t, "interrupted");
    }

    void expire(long now) {
        cooldowns.values().removeIf(until -> until <= now);
        randomCooldowns.values().removeIf(until -> until <= now);
    }

    void cancelAll() {
        for (Trip t : List.copyOf(flights.values())) end(t, "interrupted");
    }
}
