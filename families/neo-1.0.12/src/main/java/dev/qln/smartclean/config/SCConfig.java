package dev.qln.smartclean.config;

import dev.qln.smartclean.SmartClean;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import net.neoforged.fml.loading.FMLPaths;

public final class SCConfig {

    public static final ModConfigSpec SERVER_SPEC;

    public static final ModConfigSpec.BooleanValue ENABLE_AUTO_COLLECT;
    public static final ModConfigSpec.IntValue TICKS_PER_COLLECT;
    public static final ModConfigSpec.IntValue TICKS_KEEP_AFTER_COLLECT;
    public static final ModConfigSpec.BooleanValue ANNOUNCE_MESSAGES;
    public static final ModConfigSpec.BooleanValue USE_ACTION_BAR;
    public static final ModConfigSpec.BooleanValue ENABLE_TRASH_BAG;
    public static final ModConfigSpec.IntValue MAX_PAGES;
    public static final ModConfigSpec.BooleanValue PLAYER_INSERT;
    public static final ModConfigSpec.BooleanValue SHOW_SLOT_TIMERS;
    public static final ModConfigSpec.BooleanValue RESET_TIMER_ON_STACK;
    public static final ModConfigSpec.ConfigValue<String> TIMER_FORMAT;
    public static final ModConfigSpec.DoubleValue TIMER_SCALE;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SWEEP_LIFETIMES;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> KEEP_DURATIONS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> COMPRESS_RULES;

    public static final ModConfigSpec.BooleanValue ENABLE_VOID_PROTECT;
    public static final ModConfigSpec.IntValue VOID_RAISE_MAX_STEPS;
    public static final ModConfigSpec.BooleanValue VOID_RESET_VELOCITY;

    public static final ModConfigSpec.ConfigValue<String> PREFIX;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> WARN_SECONDS;

    public static final ModConfigSpec.ConfigValue<String> MSG_PRE_COLLECT;
    public static final ModConfigSpec.ConfigValue<String> MSG_COLLECTED;
    public static final ModConfigSpec.ConfigValue<String> MSG_ITEM_SWEPT;
    public static final ModConfigSpec.ConfigValue<String> MSG_PURGED;
    public static final ModConfigSpec.ConfigValue<String> MSG_STATUS;
    public static final ModConfigSpec.ConfigValue<String> MSG_HELP;
    public static final ModConfigSpec.ConfigValue<String> MSG_CMD_COLLECT;
    public static final ModConfigSpec.ConfigValue<String> MSG_CMD_COLLECT_NONE;
    public static final ModConfigSpec.ConfigValue<String> MSG_CMD_PURGE;

    private static final java.util.function.Predicate<Object> ID_PREDICATE =
            o -> o instanceof String s && s.contains(":");

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("general");
        ENABLE_AUTO_COLLECT = b.comment("是否启用周期性自动回收世界掉落物。")
                .define("enableAutoCollect", true);
        TICKS_PER_COLLECT = b.comment("两次自动回收之间的间隔（tick）。20 tick = 1 秒。")
                .defineInRange("ticksPerCollect", 20 * 60 * 5, 20, 20 * 60 * 60);
        TICKS_KEEP_AFTER_COLLECT = b.comment("回收站内物品的默认保留时间（tick），到时自动清空。20 tick = 1 秒。0 表示永不自动清空。")
                .defineInRange("ticksKeepAfterCollect", 20 * 60 * 2, 0, 20 * 60 * 60);
        ANNOUNCE_MESSAGES = b.comment("是否向在线玩家广播提示消息（预警、已回收、已清空等）。")
                .define("announceMessages", true);
        USE_ACTION_BAR = b.comment("""
                提示信息是否显示在物品栏上方的动作栏（action bar），而不是聊天框。
                只影响预警、回收、清空这类提示；/smartclean status 之类的命令输出仍走聊天框。""")
                .define("useActionBar", false);
        ENABLE_TRASH_BAG = b.comment("""
                是否注册「收纳袋」物品（smartclean:trash_bag）。
                开启时可以用 8 个兔子皮加 1 根线合成；关闭时物品完全不注册，注册表里查不到。
                右键打开回收站，手持左键点方块触发回收，潜行左键清空回收站。""")
                .define("enableTrashBag", true);
        b.pop();

        b.push("trash");
        MAX_PAGES = b.comment("回收站最多保留多少页（每页 54 格）。界面通过左右按钮翻页。")
                .defineInRange("maxPages", 8, 1, 64);
        PLAYER_INSERT = b.comment("是否允许玩家把物品主动放进回收站槽位。默认 false：回收站只能取出，槽位不接受放入。")
                .define("playerInsert", false);

        SHOW_SLOT_TIMERS = b.comment("是否在回收站槽位左上角显示该物品的剩余保留时间。默认 false：只看物品，不被文字压住。")
                .define("showSlotTimers", false);
        RESET_TIMER_ON_STACK = b.comment("""
                同类物品堆叠进回收站已有槽位时，是否把该槽位的保留倒计时重置为「当前时间 + 该物品的保留时长」。
                true：又回收进来一批同类物品时，整格物品一起重新计时（老物品续命）。
                false：槽位保留最初的到期时间，堆叠不延长保留期。""")
                .define("resetTimerOnStack", true);
        TIMER_FORMAT = b.comment("""
                槽位倒计时的显示格式。
                compact：按量级缩写（119s / 2m / 1h），为默认值。
                mm:ss：分:秒（02:34）；一小时以上仍显示为 1h，避免超出槽位宽度。""")
                .define("timerFormat", "compact",
                        o -> o instanceof String s && (s.equalsIgnoreCase("compact")
                                || s.equalsIgnoreCase("mm:ss") || s.equalsIgnoreCase("mmss")));
        TIMER_SCALE = b.comment("""
                倒计时字号倍率（1.0 = 原版字号）。
                mm:ss 格式会在该值上再乘 0.6，好让五个字符塞进 18 像素的槽位；想调整可以改到 0.8 或 1.0。""")
                .defineInRange("timerScale", 1.0, 0.5, 1.5);
        b.pop();

        b.push("blacklist");
        ITEM_BLACKLIST = b.comment("物品黑名单（物品 ID，形如 minecraft:nether_star）。黑名单物品不会被收集，也不会被清空。")
                .defineList("items", Arrays.asList("minecraft:nether_star", "minecraft:totem_of_undying"), ID_PREDICATE);
        b.pop();

        b.push("sweep_per_item");
        SWEEP_LIFETIMES = b.comment("""
                世界侧独立回收倒计时（优先级高于全局 ticksPerCollect）。
                格式：物品ID,秒数 —— 掉落物在世界上存在超过该秒数后会被单独回收进回收站。
                示例："minecraft:cobblestone,180" 表示圆石掉落 180 秒后被优先回收。
                未列出的物品继续跟随全局自动回收节奏。"""
        ).defineList("itemLifetimes", List.of(), ID_PREDICATE);
        b.pop();

        b.push("retention_per_item");
        KEEP_DURATIONS = b.comment("""
                回收站侧独立保留倒计时（优先级高于全局 ticksKeepAfterCollect）。
                格式：物品ID,秒数 —— 该物品进入回收站后按自己的秒数倒计时清空，0 表示永不清空。
                示例："minecraft:diamond,600" 表示钻石在回收站保留 600 秒。
                未列出的物品使用全局 ticksKeepAfterCollect。"""
        ).defineList("itemKeepDurations", List.of(), ID_PREDICATE);
        b.pop();

        b.push("compress");
        COMPRESS_RULES = b.comment("""
                回收站物品压缩规则。格式：源物品ID,源数量,目标物品ID,目标数量。
                当回收站内源物品数量达到源数量时，每满一份就替换为目标物品与目标数量（可反复触发）。
                示例："minecraft:oak_log,8,minecraft:oak_planks,6"：每 8 个原木换成 6 个木板。"""
        ).defineList("rules", List.of(), ID_PREDICATE);
        b.pop();

        b.push("void_protection");
        ENABLE_VOID_PROTECT = b.comment("是否启用虚空物品保护（掉落物掉入虚空时自动拉回到安全高度）。")
                .define("enableVoidProtect", true);
        VOID_RAISE_MAX_STEPS = b.comment("向上寻找空气可站立位置的最大步数。")
                .defineInRange("raiseMaxSteps", 6, 1, 32);
        VOID_RESET_VELOCITY = b.comment("拉回时是否将物品速度清零。")
                .define("resetVelocity", true);
        b.pop();

        b.push("messages");
        PREFIX = b.comment("消息前缀（支持渐变标签）。示例：<gradient:#00E5FF:#00FF7F>[清道夫]</gradient>")
                .define("prefix", "<gradient:#00E5FF:#00FF7F>[SmartClean]</gradient>");
        WARN_SECONDS = b.comment("自动回收前的预警秒数列表。")
                .defineList("warnSeconds", Arrays.asList(60, 30, 10, 5, 4, 3, 2, 1),
                        o -> o instanceof Integer i && i >= 0);

        MSG_PRE_COLLECT = b.comment("预警消息模板。占位符：{time}（剩余秒数）。")
                .define("msgPreCollect", "即将在 {time}s 后回收世界掉落物，请及时拾取重要物品！");
        MSG_COLLECTED = b.comment("自动回收完成消息模板。占位符：{entities}、{keep}。")
                .define("msgCollected", "已回收掉落物，共 {entities} 个实体。使用 /smartclean gui 领取，按物品独立倒计时清空。");
        MSG_ITEM_SWEPT = b.comment("按物品独立倒计时回收后的消息模板。占位符：{entities}。留空则不广播。")
                .define("msgItemSwept", "已按独立倒计时回收 {entities} 个掉落物。");
        MSG_PURGED = b.comment("回收站槽位到期清空的消息模板。占位符：{slots}。")
                .define("msgPurged", "回收站有 {slots} 个槽位到期清空。");
        MSG_STATUS = b.comment("状态消息模板。占位符：{slotsUsed}、{slotsTotal}、{items}、{keep}、{auto}、{interval}、{keepCfg}、{announce}、{pages}。")
                .define("msgStatus", "回收站：{slotsUsed}/{slotsTotal} 槽（{pages} 页），物品 {items} 个；最近到期：{keep}；自动回收：{auto}，间隔：{interval}s，默认保留：{keepCfg}s，广播：{announce}。");
        MSG_HELP = b.comment("help 文本（支持渐变与换行）。")
                .define("msgHelp", "<gradient:#7AD7F0:#4FC3F7>SmartClean 帮助</gradient>\\n<gradient:#A8FF78:#78FFD6>/smartclean gui</gradient> - 打开分页回收站\\n<gradient:#A8FF78:#78FFD6>/smartclean status</gradient> - 查看状态\\n<gradient:#FFD54F:#FF8A00>/smartclean collect</gradient> - 立即回收（权限2）\\n<gradient:#FFD54F:#FF8A00>/smartclean purge</gradient> - 立即清空（权限2）\\n<gradient:#B388FF:#7C4DFF>/smartclean reload</gradient> - 重载配置（权限2）");
        MSG_CMD_COLLECT = b.comment("手动 collect 的反馈。占位符：{entities}、{keep}。")
                .define("msgCmdCollect", "已回收掉落物，共 {entities} 个实体。可在回收站按物品独立倒计时领取。");
        MSG_CMD_COLLECT_NONE = b.comment("没有可回收掉落物时的反馈。")
                .define("msgCmdCollectNone", "没有可清理的掉落物！");
        MSG_CMD_PURGE = b.comment("手动 purge 的反馈。占位符：{slots}。")
                .define("msgCmdPurge", "已清空回收站，清除了 {slots} 个槽位中的物品（黑名单物品已跳过）。");
        b.pop();

        SERVER_SPEC = b.build();
    }

    private SCConfig() {}

    /** 配置文件名（与 SCConfig.register 注册的类型对应）。 */
//? if >=26.3 {
/*    private static final String CONFIG_FILE = "smartclean-local.toml";
*///?} else {
    private static final String CONFIG_FILE = "smartclean-common.toml";
//?}

    /**
     * 从磁盘重新读取配置文件并写回 spec，再应用到服务。
     * FileWatcher 关闭时也能靠 /smartclean reload 热更新；spec 里没有的键保持原值。
     */
    public static void reloadFromDisk() {
        Path file = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get().resolve(CONFIG_FILE);
        if (!Files.exists(file)) {
            SmartClean.LOGGER.warn("[SmartClean] 配置文件不存在：{}", file);
            return;
        }
        Map<String, String> values;
        try {
            values = parseToml(file);
        } catch (IOException e) {
            SmartClean.LOGGER.warn("[SmartClean] 读取配置失败：{}", e.toString());
            return;
        }
        applyAll(values);
        SmartClean.SERVICE.applyConfig();
    }

    /** 按已知键名把文件里的值写回 spec——不依赖 spec 内部的键遍历结构。 */
    private static void applyAll(Map<String, String> m) {
        ENABLE_AUTO_COLLECT.set(bool(m, "general.enableAutoCollect", ENABLE_AUTO_COLLECT.get()));
        ANNOUNCE_MESSAGES.set(bool(m, "general.announceMessages", ANNOUNCE_MESSAGES.get()));
        USE_ACTION_BAR.set(bool(m, "general.useActionBar", USE_ACTION_BAR.get()));
        ENABLE_TRASH_BAG.set(bool(m, "general.enableTrashBag", ENABLE_TRASH_BAG.get()));
        PLAYER_INSERT.set(bool(m, "trash.playerInsert", PLAYER_INSERT.get()));
        SHOW_SLOT_TIMERS.set(bool(m, "trash.showSlotTimers", SHOW_SLOT_TIMERS.get()));
        RESET_TIMER_ON_STACK.set(bool(m, "trash.resetTimerOnStack", RESET_TIMER_ON_STACK.get()));
        ENABLE_VOID_PROTECT.set(bool(m, "void_protection.enableVoidProtect", ENABLE_VOID_PROTECT.get()));
        VOID_RESET_VELOCITY.set(bool(m, "void_protection.resetVelocity", VOID_RESET_VELOCITY.get()));

        TICKS_PER_COLLECT.set(intVal(m, "general.ticksPerCollect", TICKS_PER_COLLECT.get()));
        TICKS_KEEP_AFTER_COLLECT.set(intVal(m, "general.ticksKeepAfterCollect", TICKS_KEEP_AFTER_COLLECT.get()));
        MAX_PAGES.set(intVal(m, "trash.maxPages", MAX_PAGES.get()));
        VOID_RAISE_MAX_STEPS.set(intVal(m, "void_protection.raiseMaxSteps", VOID_RAISE_MAX_STEPS.get()));

        TIMER_FORMAT.set(string(m, "trash.timerFormat", TIMER_FORMAT.get()));
        PREFIX.set(string(m, "messages.prefix", PREFIX.get()));
        MSG_PRE_COLLECT.set(string(m, "messages.msgPreCollect", MSG_PRE_COLLECT.get()));
        MSG_COLLECTED.set(string(m, "messages.msgCollected", MSG_COLLECTED.get()));
        MSG_ITEM_SWEPT.set(string(m, "messages.msgItemSwept", MSG_ITEM_SWEPT.get()));
        MSG_PURGED.set(string(m, "messages.msgPurged", MSG_PURGED.get()));
        MSG_STATUS.set(string(m, "messages.msgStatus", MSG_STATUS.get()));
        MSG_HELP.set(string(m, "messages.msgHelp", MSG_HELP.get()));
        MSG_CMD_COLLECT.set(string(m, "messages.msgCmdCollect", MSG_CMD_COLLECT.get()));
        MSG_CMD_COLLECT_NONE.set(string(m, "messages.msgCmdCollectNone", MSG_CMD_COLLECT_NONE.get()));
        MSG_CMD_PURGE.set(string(m, "messages.msgCmdPurge", MSG_CMD_PURGE.get()));

        TIMER_SCALE.set(doubleVal(m, "trash.timerScale", TIMER_SCALE.get()));

        setList(ITEM_BLACKLIST, stringList(m, "blacklist.items"));
        setList(SWEEP_LIFETIMES, stringList(m, "sweep_per_item.itemLifetimes"));
        setList(KEEP_DURATIONS, stringList(m, "retention_per_item.itemKeepDurations"));
        setList(COMPRESS_RULES, stringList(m, "compress.rules"));
        setList(WARN_SECONDS, intList(m, "messages.warnSeconds"));
    }

    private static boolean bool(Map<String, String> m, String key, boolean def) {
        String v = m.get(key);
        return v == null ? def : "true".equalsIgnoreCase(v.strip());
    }

    private static int intVal(Map<String, String> m, String key, int def) {
        String v = m.get(key);
        if (v == null) return def;
        try {
            return Integer.parseInt(v.strip());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static double doubleVal(Map<String, String> m, String key, double def) {
        String v = m.get(key);
        if (v == null) return def;
        try {
            return Double.parseDouble(v.strip());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static String string(Map<String, String> m, String key, String def) {
        String v = m.get(key);
        return v == null ? def : unquoteToml(v);
    }

    private static List<String> stringList(Map<String, String> m, String key) {
        String v = m.get(key);
        return v == null ? List.of() : splitTomlArray(v);
    }

    private static List<Integer> intList(Map<String, String> m, String key) {
        List<Integer> out = new ArrayList<>();
        for (String part : stringList(m, key)) {
            try {
                out.add(Integer.parseInt(part));
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }



    private static Map<String, String> parseToml(Path file) throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        String section = "";
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).strip();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String key = line.substring(0, eq).strip();
            String value = line.substring(eq + 1).strip();
            int hash = value.indexOf(" #");
            if (hash > 0) value = value.substring(0, hash).strip();
            map.put(section.isEmpty() ? key : section + "." + key, value);
        }
        return map;
    }

    private static String unquoteToml(String value) {
        String v = value.strip();
        if (v.length() >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }

    private static List<String> splitTomlArray(String raw) {
        String body = raw.strip();
        if (body.startsWith("[")) body = body.substring(1);
        if (body.endsWith("]")) body = body.substring(0, body.length() - 1);
        List<String> parts = new ArrayList<>();
        for (String part : body.split(",")) {
            String v = unquoteToml(part);
            if (!v.isEmpty()) parts.add(v);
        }
        return parts;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setList(ModConfigSpec.ConfigValue value, List<?> list) {
        value.set(list);
    }

    public static void register(ModContainer container) {
//? if >=26.3 {
/*        // 26.3 的 FML 12 把 COMMON/SERVER 换成了 LOCAL/SYNCED：
        // 这里仍要"各端各自一份配置文件"的语义（客户端能自己决定 showSlotTimers），所以用 LOCAL。
        container.registerConfig(ModConfig.Type.LOCAL, SERVER_SPEC);
*///?} else {
        // 用 COMMON 而不是 SERVER：配置文件落在 config/ 目录（smartclean-common.toml），玩家可直接编辑，
        // 不再需要进存档的 serverconfig 目录才能改。
        container.registerConfig(ModConfig.Type.COMMON, SERVER_SPEC);
//?}
    }

    public static void onLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SERVER_SPEC) {
            SmartClean.SERVICE.applyConfig();
        }
    }

    public static void onReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == SERVER_SPEC) {
            SmartClean.SERVICE.applyConfig();
        }
    }
}
