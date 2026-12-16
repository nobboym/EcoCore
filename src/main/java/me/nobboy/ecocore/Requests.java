package me.nobboy.ecocore;

import org.bukkit.command.CommandSender;

import java.util.Locale;

final class Requests {
    private Requests() {}

    static void changeRank(
            CommandSender sender, String[] args, String op, Settings options, RankEditor editor)
            throws Exception {
        String group = args[1].toLowerCase(Locale.ROOT);
        Settings.validateKey(group);
        var old = options.ranks.get(group);
        if (old == null && !op.equals("rank"))
            throw new IllegalArgumentException("Create a rule with /ecocore rank first");
        Settings.Rule next =
                switch (op) {
                    case "rank" ->
                            new Settings.Rule(Integer.parseInt(args[2]), Integer.parseInt(args[3]));
                    case "limit" -> new Settings.Rule(Integer.parseInt(args[2]), old.seconds());
                    case "cooldown" -> new Settings.Rule(old.homes(), Integer.parseInt(args[2]));
                    default -> null;
                };
        editor.rank(group, next);
        sender.sendMessage(
                "Rank "
                        + group
                        + (next == null
                                ? " removed"
                                : " | homes "
                                        + next.homes()
                                        + " | cooldown "
                                        + next.seconds()
                                        + "s"));
    }
}
