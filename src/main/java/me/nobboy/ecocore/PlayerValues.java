package me.nobboy.ecocore;

import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.NumberUtil;

import org.bukkit.Statistic;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import java.util.function.Function;

final class PlayerValues {
    private static final String[] SUFFIX = {"", "K", "M", "B", "T", "Q"};

    record Field(String description, Function<PlayerValues, ?> read) {
        String value(PlayerValues values) {
            return Objects.toString(read.apply(values), "");
        }
    }

    private static final Map<String, Field> FIELDS;

    static {
        Map<String, Field> fields = new LinkedHashMap<>();
        fields.put(
                "balance",
                new Field(
                        "Exact numeric balance without separators or a currency symbol",
                        v -> v.money().toPlainString()));
        fields.put(
                "balance_formatted",
                new Field(
                        "Exact balance grouped with commas, without a currency symbol",
                        v -> grouped(v.money())));
        fields.put(
                "balance_currency",
                new Field(
                        "Balance using the core currency symbol and display format",
                        v -> NumberUtil.displayCurrency(v.money(), v.plugin)));
        fields.put(
                "balance_short",
                new Field(
                        "Compact balance with K, M, B, T or Q suffix",
                        v -> compact(v.money(), v.plugin.options.compactDecimals)));
        fields.put(
                "balance_fixed",
                new Field(
                        "Balance rounded to the configured number of decimal places",
                        v ->
                                v.money()
                                        .setScale(
                                                v.plugin.options.fixedDecimals,
                                                RoundingMode.HALF_UP)
                                        .toPlainString()));
        fields.put(
                "balance_floor",
                new Field(
                        "Balance rounded down to a whole number",
                        v -> v.money().setScale(0, RoundingMode.FLOOR).toPlainString()));
        fields.put(
                "currency_symbol",
                new Field(
                        "Currency symbol configured in the core",
                        v -> v.plugin.getSettings().getCurrencySymbol()));
        fields.put(
                "pay_minimum",
                new Field(
                        "Minimum amount allowed by the core payment setting",
                        v -> v.plugin.getSettings().getMinimumPayAmount().toPlainString()));
        fields.put(
                "pay_enabled",
                new Field("Whether the player accepts payments", v -> v.user.isAcceptingPay()));
        fields.put(
                "pay_confirm",
                new Field(
                        "Whether the player must confirm outgoing payments",
                        v -> v.user.isPromptingPayConfirm()));
        fields.put("homes", new Field("Number of saved homes", v -> v.homes()));
        fields.put(
                "home_limit",
                new Field(
                        "Effective home limit or unlimited",
                        v -> v.unlimited() ? "unlimited" : String.valueOf(v.limit())));
        fields.put(
                "home_slots",
                new Field(
                        "Free home slots or unlimited",
                        v ->
                                v.unlimited()
                                        ? "unlimited"
                                        : String.valueOf(Math.max(0, v.limit() - v.homes()))));
        fields.put(
                "home_unlimited",
                new Field("Whether the player can set unlimited homes", v -> v.unlimited()));
        fields.put(
                "home_cooldown",
                new Field(
                        "Additional rank delay for home visits, in seconds",
                        v -> v.plugin.cooldown(v.p)));
        fields.put(
                "home_remaining",
                new Field("Seconds left on the EcoCore home timer", v -> v.plugin.remaining(v.p)));
        fields.put(
                "home_pending",
                new Field(
                        "Whether an EcoCore home trip is in progress",
                        v -> v.plugin.homePending(v.p)));
        fields.put(
                "home_ready",
                new Field(
                        "True when the EcoCore home timer is clear and no home trip is pending",
                        v -> v.plugin.remaining(v.p) == 0 && !v.plugin.homePending(v.p)));
        fields.put(
                "rtp_cooldown",
                new Field(
                        "Effective delay between random trips, in seconds",
                        v -> v.plugin.randomCooldown(v.p)));
        fields.put(
                "rtp_remaining",
                new Field(
                        "Seconds left on the random teleport timer",
                        v -> v.plugin.randomRemaining(v.p)));
        fields.put(
                "rtp_pending",
                new Field(
                        "Whether a random trip is in progress", v -> v.plugin.randomPending(v.p)));
        fields.put(
                "rtp_ready",
                new Field(
                        "True when the random trip timer is clear and no random trip is pending",
                        v -> v.plugin.randomRemaining(v.p) == 0 && !v.plugin.randomPending(v.p)));
        fields.put(
                "tpa_enabled",
                new Field(
                        "Whether the player accepts teleport requests",
                        v -> v.user.isTeleportEnabled()));
        fields.put(
                "tpa_auto",
                new Field(
                        "Whether the player automatically accepts teleport requests",
                        v -> v.user.isAutoTeleportEnabled()));
        fields.put(
                "group",
                new Field(
                        "Primary LuckPerms group, empty when unavailable",
                        v -> v.plugin.hooks.group(v.p)));
        fields.put("player", new Field("Minecraft username", v -> v.p.getName()));
        fields.put(
                "afk",
                new Field("Whether Essentials considers the player away", v -> v.user.isAfk()));
        fields.put(
                "fly_enabled",
                new Field("Whether flight is allowed for this player", v -> v.p.getAllowFlight()));
        fields.put(
                "flying", new Field("Whether the player is currently flying", v -> v.p.isFlying()));
        fields.put(
                "gamemode",
                new Field(
                        "Current game mode in lowercase",
                        v -> v.p.getGameMode().name().toLowerCase(Locale.ROOT)));
        fields.put("world", new Field("Current world name", v -> v.p.getWorld().getName()));
        fields.put("ping", new Field("Connection latency in milliseconds", v -> v.p.getPing()));
        fields.put(
                "health",
                new Field(
                        "Current health points, without absorption",
                        v -> decimal(v.p.getHealth())));
        fields.put(
                "max_health",
                new Field(
                        "Maximum health points including modifiers",
                        v -> decimal(v.p.getAttribute(Attribute.MAX_HEALTH).getValue())));
        fields.put("food", new Field("Food level in hunger points", v -> v.p.getFoodLevel()));
        fields.put(
                "saturation",
                new Field(
                        "Food saturation in points",
                        v ->
                                new BigDecimal(Float.toString(v.p.getSaturation()))
                                        .stripTrailingZeros()
                                        .toPlainString()));
        fields.put("level", new Field("Current experience level", v -> v.p.getLevel()));
        fields.put(
                "xp_percent",
                new Field(
                        "Whole percent toward the next experience level",
                        v -> (int) (v.p.getExp() * 100)));
        fields.put(
                "playtime_seconds",
                new Field("Playtime in whole seconds from Minecraft statistics", v -> v.seconds()));
        fields.put("playtime_hours", new Field("Playtime in whole hours", v -> v.seconds() / 3600));
        fields.put(
                "playtime",
                new Field("Playtime as days, hours and minutes", v -> duration(v.seconds())));
        fields.put("deaths", new Field("Total recorded deaths", v -> v.deaths()));
        fields.put("kills", new Field("Recorded player kills", v -> v.kills()));
        fields.put(
                "mob_kills",
                new Field("Recorded mob kills", v -> v.p.getStatistic(Statistic.MOB_KILLS)));
        fields.put(
                "kdr",
                new Field(
                        "Player kills divided by deaths, counting zero deaths as one",
                        v ->
                                BigDecimal.valueOf(v.kills())
                                        .divide(
                                                BigDecimal.valueOf(Math.max(1, v.deaths())),
                                                2,
                                                RoundingMode.HALF_UP)
                                        .toPlainString()));
        fields.put("jumps", new Field("Recorded jumps", v -> v.p.getStatistic(Statistic.JUMP)));
        fields.put(
                "walk_km",
                new Field(
                        "Distance walked in kilometers, rounded to two decimals",
                        v ->
                                BigDecimal.valueOf(v.p.getStatistic(Statistic.WALK_ONE_CM), 5)
                                        .setScale(2, RoundingMode.HALF_UP)
                                        .toPlainString()));
        fields.put(
                "sprint_km",
                new Field(
                        "Distance sprinted in kilometers, rounded to two decimals",
                        v ->
                                BigDecimal.valueOf(v.p.getStatistic(Statistic.SPRINT_ONE_CM), 5)
                                        .setScale(2, RoundingMode.HALF_UP)
                                        .toPlainString()));
        FIELDS = Collections.unmodifiableMap(fields);
    }

    static Set<String> keys() {
        return FIELDS.keySet();
    }

    static Field field(String key) {
        return FIELDS.get(key.toLowerCase(Locale.ROOT));
    }

    private final EcoCore plugin;
    private final Player p;
    private final User user;
    private BigDecimal balance;
    private Integer count, cap;
    private Boolean uncapped;

    PlayerValues(EcoCore plugin, Player p) {
        this.plugin = plugin;
        this.p = p;
        this.user = plugin.getUser(p);
    }

    private BigDecimal money() {
        if (balance == null) balance = user.getMoney();
        return balance;
    }

    private int homes() {
        if (count == null) count = user.getHomes().size();
        return count;
    }

    private int limit() {
        if (cap == null) cap = EcoCore.limit(user);
        return cap;
    }

    private boolean unlimited() {
        if (uncapped == null) uncapped = user.isAuthorized("essentials.sethome.multiple.unlimited");
        return uncapped;
    }

    private int seconds() {
        return p.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20;
    }

    private int deaths() {
        return p.getStatistic(Statistic.DEATHS);
    }

    private int kills() {
        return p.getStatistic(Statistic.PLAYER_KILLS);
    }

    String get(String key) {
        return field(key).value(this);
    }

    Map<String, String> snapshot() {
        Map<String, String> values = new HashMap<>(64);
        FIELDS.forEach((name, field) -> values.put(name, field.value(this)));
        return Collections.unmodifiableMap(values);
    }

    private static String decimal(double number) {
        return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
    }

    static String grouped(BigDecimal value) {
        DecimalFormat format =
                new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
        format.setMaximumFractionDigits(Math.max(0, value.scale()));
        return format.format(value);
    }

    static String compact(BigDecimal amount, int decimals) {
        int n = 0;
        BigDecimal value = amount;
        while (n < SUFFIX.length - 1
                && value.abs()
                                .setScale(decimals, RoundingMode.HALF_UP)
                                .compareTo(BigDecimal.valueOf(1000))
                        >= 0) {
            value = value.movePointLeft(3);
            n++;
        }
        return value.setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
                + SUFFIX[n];
    }

    private static String duration(int seconds) {
        return seconds / 86400 + "d " + seconds / 3600 % 24 + "h " + seconds / 60 % 60 + "m";
    }
}
