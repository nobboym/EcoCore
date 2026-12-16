package me.nobboy.ecocore;

import com.earth2me.essentials.User;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.*;

final class PlayerCommands {
    static final List<String> PERIODS = List.of("today", "7d", "30d", "all");
    static final Set<String> NAMES =
            Set.of(
                    "wallet",
                    "homelist",
                    "homeinfo",
                    "mystats",
                    "paystats",
                    "cooldowns",
                    "ecoplaceholders");
    private static final int PAGE_SIZE = 8;

    private static void needs(User user, String permission) {
        if (!user.isAuthorized(permission))
            throw new IllegalArgumentException("Missing " + permission);
    }

    private static int page(String arg, int total) {
        int n = arg.isEmpty() ? 1 : Integer.parseInt(arg);
        int pages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        if (n < 1 || n > pages)
            throw new IllegalArgumentException("Choose a page from 1 to " + pages);
        return n;
    }

    static void placeholders(CommandSender sender, String arg) {
        if (!arg.isEmpty() && !arg.matches("[0-9]+")) {
            String key = arg.toLowerCase(Locale.ROOT);
            if (key.startsWith("%ecocore_") && key.endsWith("%") && key.length() > 10)
                key = key.substring(9, key.length() - 1);
            var field = PlayerValues.field(key);
            if (field == null)
                throw new IllegalArgumentException("Unknown placeholder. Use /ecoplaceholders");
            sender.sendMessage("%ecocore_" + key + "% | " + field.description());
            sender.sendMessage("/papi parse me %ecocore_" + key + "%");
            return;
        }
        var keys = PlayerValues.keys();
        int n = page(arg, keys.size());
        sender.sendMessage(
                "EcoCore | "
                        + keys.size()
                        + " placeholders | "
                        + n
                        + "/"
                        + ((keys.size() + PAGE_SIZE - 1) / PAGE_SIZE));
        keys.stream()
                .skip((n - 1L) * PAGE_SIZE)
                .limit(PAGE_SIZE)
                .forEach(key ->
                        sender.sendMessage(
                                Component.text(
                                                "%ecocore_"
                                                        + key
                                                        + "% | "
                                                        + PlayerValues.field(key).description())
                                        .clickEvent(
                                                ClickEvent.copyToClipboard(
                                                        "%ecocore_" + key + "%"))));
        sender.sendMessage(
                "Click to copy | /ecoplaceholders [page|key] | /papi parse me %ecocore_balance%");
    }

    static boolean run(EcoCore plugin, CommandSender sender, String name, String[] args) {
        EcoCore.require(sender, name);
        if (args.length > 1) return false;
        String arg = args.length == 0 ? "" : args[0];
        if (name.equals("ecoplaceholders")) {
            placeholders(sender, arg);
            return true;
        }
        if (!(sender instanceof Player p)) throw new IllegalArgumentException("Players only");
        User user = plugin.getUser(p);
        PlayerValues v = new PlayerValues(plugin, p);
        switch (name) {
            case "wallet" -> {
                if (!arg.isEmpty()) return false;
                needs(user, "essentials.balance");
                p.sendMessage(
                        "Wallet | "
                                + v.get("balance_currency")
                                + " | Exact balance "
                                + v.get("balance"));
                p.sendMessage(
                        "Accepting payments "
                                + v.get("pay_enabled")
                                + " | Confirmation "
                                + v.get("pay_confirm")
                                + " | Minimum "
                                + v.get("pay_minimum"));
            }
            case "paystats" -> {
                EcoCore.require(p, "history.pay");
                plugin.history.totals(p, p.getUniqueId(), p.getName(), arg.isEmpty() ? "all" : arg);
            }
            case "homelist" -> {
                needs(user, "essentials.home");
                List<String> names =
                        user.getHomes().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
                int n = page(arg, names.size());
                p.sendMessage(
                        "Homes | "
                                + names.size()
                                + "/"
                                + v.get("home_limit")
                                + " | Page "
                                + n
                                + "/"
                                + Math.max(1, (names.size() + PAGE_SIZE - 1) / PAGE_SIZE));
                if (names.isEmpty()) p.sendMessage("No homes saved. Use /sethome [name].");
                names.stream()
                        .skip((n - 1L) * PAGE_SIZE)
                        .limit(PAGE_SIZE)
                        .forEach(home -> {
                            Component line = Component.text(home);
                            if (home.matches("[a-zA-Z0-9_-]+"))
                                line =
                                        line.append(
                                                        Component.text("  [Visit]")
                                                                .clickEvent(
                                                                        ClickEvent.runCommand(
                                                                                "/home " + home)))
                                                .append(
                                                        Component.text("  [Details]")
                                                                .clickEvent(
                                                                        ClickEvent.runCommand(
                                                                                "/homeinfo "
                                                                                        + home)));
                            p.sendMessage(line);
                        });
            }
            case "homeinfo" -> {
                needs(user, "essentials.home");
                List<String> homes = user.getHomes();
                String key =
                        arg.isEmpty()
                                ? (homes.size() == 1 ? homes.get(0) : "home")
                                : arg.toLowerCase(Locale.ROOT);
                if (!homes.contains(key))
                    throw new IllegalArgumentException("Choose a saved home from /homelist");
                Location home = user.getHome(key);
                if (home == null || home.getWorld() == null)
                    throw new IllegalArgumentException("Home world unavailable");
                String distance =
                        home.getWorld().equals(p.getWorld())
                                ? Math.round(home.distance(p.getLocation())) + " blocks away"
                                : "different world";
                p.sendMessage(
                        key
                                + " | "
                                + home.getWorld().getName()
                                + " | "
                                + home.getBlockX()
                                + " "
                                + home.getBlockY()
                                + " "
                                + home.getBlockZ()
                                + " | "
                                + distance);
            }
            case "cooldowns" -> {
                if (!arg.isEmpty()) return false;
                p.sendMessage("EcoCore | /home " + timer(v, "home") + " | /rtp " + timer(v, "rtp"));
            }
            case "mystats" -> {
                if (!arg.isEmpty()) return false;
                p.sendMessage(
                        "Playtime "
                                + v.get("playtime")
                                + " | Level "
                                + v.get("level")
                                + " | Ping "
                                + v.get("ping")
                                + " ms");
                p.sendMessage(
                        "Player kills "
                                + v.get("kills")
                                + " | Deaths "
                                + v.get("deaths")
                                + " | K/D "
                                + v.get("kdr")
                                + " | Mob kills "
                                + v.get("mob_kills"));
                p.sendMessage(
                        "Walked "
                                + v.get("walk_km")
                                + " km | Sprinted "
                                + v.get("sprint_km")
                                + " km | Jumps "
                                + v.get("jumps"));
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static String timer(PlayerValues view, String type) {
        if (view.get(type + "_pending").equals("true")) return "in progress";
        String remaining = view.get(type + "_remaining");
        return remaining.equals("0") ? "ready" : remaining + "s remaining";
    }
}
