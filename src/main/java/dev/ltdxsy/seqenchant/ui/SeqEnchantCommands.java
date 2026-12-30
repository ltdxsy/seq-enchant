package dev.ltdxsy.seqenchant.ui;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.ltdxsy.seqenchant.core.Block;
import dev.ltdxsy.seqenchant.core.BlockType;
import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.SequenceSlot;
import dev.ltdxsy.seqenchant.core.Side;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.TemplateState;
import dev.ltdxsy.seqenchant.core.TriggerBlock;
import dev.ltdxsy.seqenchant.core.ValueBlock;
import dev.ltdxsy.seqenchant.core.ValueConfig;
import dev.ltdxsy.seqenchant.logic.Maintenance;
import dev.ltdxsy.seqenchant.logic.MaintenanceConfig;
import dev.ltdxsy.seqenchant.logic.MaterialTier;
import dev.ltdxsy.seqenchant.logic.MaterialTiers;
import dev.ltdxsy.seqenchant.logic.QueryRunner;
import dev.ltdxsy.seqenchant.logic.Removal;
import dev.ltdxsy.seqenchant.logic.RemovalConfig;
import dev.ltdxsy.seqenchant.logic.TemplateOutcome;
import dev.ltdxsy.seqenchant.logic.TriggerEvaluator;
import dev.ltdxsy.seqenchant.registry.BlockItemNbt;
import dev.ltdxsy.seqenchant.registry.ModItems;
import dev.ltdxsy.seqenchant.registry.TemplateNbt;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * 最小入口：/seqenchant 命令（装框、排模板、看状态、模拟命中、修复/升级）。
 * 主手 = 模板或武器；副手 = 待加入槽的模板。
 */
public final class SeqEnchantCommands {
    private SeqEnchantCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(build()));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> build() {
        return literal("seqenchant")
                .then(literal("template")
                        .then(literal("give")
                                .executes(ctx -> templateGive(ctx, 10.0))
                                .then(argument("quality", DoubleArgumentType.doubleArg(0.01))
                                        .executes(ctx -> templateGive(ctx, DoubleArgumentType.getDouble(ctx, "quality")))))
                        .then(literal("set")
                                .then(literal("trigger")
                                        .then(argument("id", StringArgumentType.word())
                                                .then(argument("coeff", DoubleArgumentType.doubleArg(0.0, 1.0))
                                                        .executes(SeqEnchantCommands::templateSetTrigger))))
                                .then(literal("effect")
                                        .then(argument("id", StringArgumentType.word())
                                                .then(argument("coeff", DoubleArgumentType.doubleArg(0.001))
                                                        .executes(SeqEnchantCommands::templateSetEffect))))
                                .then(literal("target")
                                        .then(argument("target", StringArgumentType.word())
                                                .executes(SeqEnchantCommands::templateSetTarget)))
                                .then(literal("value")
                                        .then(argument("value", StringArgumentType.word())
                                                .executes(ctx -> templateSetValue(ctx, null))
                                                .then(argument("quality", DoubleArgumentType.doubleArg(0.01))
                                                        .executes(ctx -> templateSetValue(ctx, DoubleArgumentType.getDouble(ctx, "quality")))))))
                        .then(literal("clear")
                                .then(argument("field", StringArgumentType.word())
                                        .executes(SeqEnchantCommands::templateClear)))
                        .then(literal("info").executes(SeqEnchantCommands::templateInfo))
                        .then(literal("repair").executes(SeqEnchantCommands::templateRepair))
                        .then(literal("upgrade")
                                .then(argument("totalValue", DoubleArgumentType.doubleArg(0.0))
                                        .then(argument("requiredValue", DoubleArgumentType.doubleArg(0.001))
                                                .executes(ctx -> templateUpgrade(ctx, ThreadLocalRandom.current().nextDouble()))
                                                .then(argument("roll", DoubleArgumentType.doubleArg(0.0, 0.999))
                                                        .executes(ctx -> templateUpgrade(ctx, DoubleArgumentType.getDouble(ctx, "roll"))))))))
                .then(literal("block")
                        .then(literal("give")
                                .then(literal("trigger")
                                        .then(argument("id", StringArgumentType.word())
                                                .then(argument("coeff", DoubleArgumentType.doubleArg(0.0, 1.0))
                                                        .executes(SeqEnchantCommands::blockGiveTrigger))))
                                .then(literal("effect")
                                        .then(argument("id", StringArgumentType.word())
                                                .then(argument("coeff", DoubleArgumentType.doubleArg(0.001))
                                                        .executes(SeqEnchantCommands::blockGiveEffect))))
                                .then(literal("target")
                                        .then(argument("target", StringArgumentType.word())
                                                .executes(SeqEnchantCommands::blockGiveTarget)))
                                .then(literal("value")
                                        .then(argument("value", StringArgumentType.word())
                                                .executes(ctx -> blockGiveValue(ctx, null))
                                                .then(argument("quality", DoubleArgumentType.doubleArg(0.01))
                                                        .executes(ctx -> blockGiveValue(ctx, DoubleArgumentType.getDouble(ctx, "quality")))))))
                        .then(literal("info").executes(SeqEnchantCommands::blockInfo)))
                .then(literal("slot")
                        .then(literal("add").executes(SeqEnchantCommands::slotAdd))
                        .then(literal("list").executes(SeqEnchantCommands::slotList))
                        .then(literal("remove")
                                .then(argument("index", IntegerArgumentType.integer(0))
                                        .executes(SeqEnchantCommands::slotRemove)))
                        .then(literal("move")
                                .then(argument("from", IntegerArgumentType.integer(0))
                                        .then(argument("to", IntegerArgumentType.integer(0))
                                                .executes(SeqEnchantCommands::slotMove)))))
                .then(literal("sim")
                        .then(literal("hit")
                                .then(argument("trigger", StringArgumentType.word())
                                        .executes(ctx -> simHit(ctx, null, 0.0))
                                        .then(argument("M", DoubleArgumentType.doubleArg(0.0))
                                                .executes(ctx -> simHit(ctx, DoubleArgumentType.getDouble(ctx, "M"), 0.0))
                                                .then(argument("attackDamage", DoubleArgumentType.doubleArg(0.0))
                                                        .executes(ctx -> simHit(ctx,
                                                                DoubleArgumentType.getDouble(ctx, "M"),
                                                                DoubleArgumentType.getDouble(ctx, "attackDamage"))))))));
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static Template readMainTemplate(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        ItemStack stack = player.getMainHandStack();
        if (!stack.isOf(ModItems.TEMPLATE)) {
            throw new IllegalArgumentException("主手不是模板物品");
        }
        Template t = TemplateNbt.getTemplate(stack);
        if (t == null) {
            throw new IllegalArgumentException("主手模板没有数据");
        }
        return t;
    }

    private static void writeMainTemplate(ServerPlayerEntity player, Template t) {
        TemplateNbt.setTemplate(player.getMainHandStack(), t);
    }

    private static String describe(Template t) {
        StringBuilder sb = new StringBuilder();
        sb.append("质量=").append(fmt(t.quality())).append(" 状态=").append(t.state());
        sb.append(" 触发=").append(t.trigger().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空"));
        sb.append(" 效果=").append(t.effect().map(b -> b.id() + "(" + fmt(b.coefficient()) + ")").orElse("空"));
        sb.append(" 目标=").append(t.target().map(b -> b.target().name()).orElse("空"));
        sb.append(" 数值=").append(t.value().map(SeqEnchantCommands::describeValue).orElse("0"));
        sb.append(" 效果量=").append(fmt(t.effectAmount()));
        sb.append(" 费用=").append(fmt(t.neededCost()));
        return sb.toString();
    }

    private static int templateGive(CommandContext<ServerCommandSource> ctx, double quality) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        try {
            Template t = new Template(quality);
            ItemStack stack = new ItemStack(ModItems.TEMPLATE);
            TemplateNbt.setTemplate(stack, t);
            player.giveItemStack(stack);
            ctx.getSource().sendFeedback(() -> Text.literal("已给予空模板（质量 " + fmt(quality) + "）"), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateSetTrigger(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            String id = StringArgumentType.getString(ctx, "id");
            double coeff = DoubleArgumentType.getDouble(ctx, "coeff");
            t.put(new TriggerBlock(id, coeff));
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("已装触发条件：" + id + " 系数 " + fmt(coeff)), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateSetEffect(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            String id = StringArgumentType.getString(ctx, "id");
            double coeff = DoubleArgumentType.getDouble(ctx, "coeff");
            t.put(new EffectBlock(id, coeff));
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("已装效果：" + id + " 系数 " + fmt(coeff)), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateSetTarget(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            Target target = parseTarget(StringArgumentType.getString(ctx, "target"));
            t.put(new TargetBlock(target));
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("已装目标：" + target.name()), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateSetValue(CommandContext<ServerCommandSource> ctx, Double quality) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            String raw = StringArgumentType.getString(ctx, "value");
            ValueBlock block = parseValueBlock(raw, quality);
            t.put(block);
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("已装数值：" + describeValue(block)), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static ValueBlock parseValueBlock(String raw, Double quality) {
        int dot = raw.indexOf('.');
        if (dot > 0) {
            Side side = Side.parse(raw.substring(0, dot));
            if (side == null) {
                throw new IllegalArgumentException("变量格式为 <A|V>.<状态>，如 V.max_hp、A.exp_level");
            }
            String state = raw.substring(dot + 1);
            if (!ValueConfig.DEFAULT.knows(state)) {
                throw new IllegalArgumentException("未知的状态变量：" + state + "（可用：" + String.join("、", ValueConfig.DEFAULT.baseScale().keySet()) + "）");
            }
            double q = quality == null ? 10.0 : quality;
            return ValueBlock.stateValue(side, state, q);
        }
        double amount;
        try {
            amount = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("数值必须是数字，或是 <A|V>.<状态> 形式的变量（如 V.max_hp、A.exp_level）");
        }
        if (quality != null) {
            throw new IllegalArgumentException("常量数值不需要质量参数");
        }
        return ValueBlock.constant(amount);
    }

    private static String describeValue(ValueBlock b) {
        if (b instanceof ValueBlock.Constant c) {
            return fmt(c.amount());
        }
        ValueBlock.StateValue s = (ValueBlock.StateValue) b;
        return s.side().shortName() + "." + s.state() + "(质量 " + fmt(s.quality()) + ")";
    }

    private static int templateClear(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            String field = StringArgumentType.getString(ctx, "field");
            BlockType type = switch (field) {
                case "trigger" -> BlockType.TRIGGER;
                case "effect" -> BlockType.EFFECT;
                case "target" -> BlockType.TARGET;
                case "value" -> BlockType.VALUE;
                default -> throw new IllegalArgumentException("field 必须是 trigger / effect / target / value");
            };
            t.clear(type);
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("已清空：" + field), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateInfo(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            Template t = readMainTemplate(ctx);
            ctx.getSource().sendFeedback(() -> Text.literal(describe(t)), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int templateRepair(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            if (t.state() != TemplateState.DAMAGED) {
                ctx.getSource().sendError(Text.literal("只有损坏（DAMAGED）的模板可以修复"));
                return 0;
            }
            double qBefore = t.quality();
            MaterialTier tier = MaterialTiers.requiredFor(qBefore, MaterialTiers.DEFAULT);
            Item material = Registries.ITEM.get(Identifier.of(tier.materialId()));
            if (material == null) {
                ctx.getSource().sendError(Text.literal("材料不在注册表中：" + tier.materialId()));
                return 0;
            }
            int have = player.getInventory().count(material);
            if (have < tier.count()) {
                ctx.getSource().sendError(Text.literal("材料不足：需要 " + tier.count() + " 个 " + material.getName().getString() + "，当前 " + have));
                return 0;
            }
            removeItems(player, material, tier.count());
            double newQuality = Maintenance.repair(t, MaintenanceConfig.DEFAULT);
            writeMainTemplate(player, t);
            ctx.getSource().sendFeedback(() -> Text.literal("修复完成：消耗 " + tier.count() + " 个 " + material.getName().getString()
                    + "，质量 " + fmt(qBefore) + " → " + fmt(newQuality)), false);
            return 1;
        } catch (IllegalArgumentException | IllegalStateException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage() == null ? "修复失败" : e.getMessage()));
            return 0;
        }
    }

    private static int templateUpgrade(CommandContext<ServerCommandSource> ctx, double roll) throws CommandSyntaxException {
        try {
            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
            Template t = readMainTemplate(ctx);
            double total = DoubleArgumentType.getDouble(ctx, "totalValue");
            double required = DoubleArgumentType.getDouble(ctx, "requiredValue");
            boolean ok = Maintenance.upgrade(t, total, required, roll, MaintenanceConfig.DEFAULT);
            writeMainTemplate(player, t);
            if (ok) {
                ctx.getSource().sendFeedback(() -> Text.literal("升级成功：质量=" + fmt(t.quality())), false);
            } else {
                ctx.getSource().sendFeedback(() -> Text.literal("升级失败：模板完全损坏（DESTROYED）"), false);
            }
            return 1;
        } catch (IllegalArgumentException | IllegalStateException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage() == null ? "升级失败" : e.getMessage()));
            return 0;
        }
    }

    private static int slotAdd(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        if (main.isEmpty()) {
            ctx.getSource().sendError(Text.literal("主手没有物品"));
            return 0;
        }
        if (!off.isOf(ModItems.TEMPLATE)) {
            ctx.getSource().sendError(Text.literal("副手需要拿着模板物品"));
            return 0;
        }
        Template t = TemplateNbt.getTemplate(off);
        if (t == null) {
            ctx.getSource().sendError(Text.literal("副手模板没有数据"));
            return 0;
        }
        SequenceSlot slot = TemplateNbt.getSlot(main);
        slot.add(t);
        TemplateNbt.setSlot(main, slot);
        int index = slot.size() - 1;
        ctx.getSource().sendFeedback(() -> Text.literal("已把副手模板加入主手物品槽第 " + index + " 位，共 " + slot.size() + " 个模板"), false);
        return 1;
    }

    private static int slotList(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        SequenceSlot slot = TemplateNbt.getSlot(player.getMainHandStack());
        if (slot.size() == 0) {
            ctx.getSource().sendFeedback(() -> Text.literal("序列附魔槽：空"), false);
            return 1;
        }
        for (int i = 0; i < slot.size(); i++) {
            Template t = slot.templates().get(i);
            int idx = i;
            ctx.getSource().sendFeedback(() -> Text.literal("#" + idx + " " + describe(t)), false);
        }
        return 1;
    }

    private static int slotRemove(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        SequenceSlot slot = TemplateNbt.getSlot(player.getMainHandStack());
        int idx = IntegerArgumentType.getInteger(ctx, "index");
        if (idx >= slot.size()) {
            ctx.getSource().sendError(Text.literal("索引越界：槽内共 " + slot.size() + " 个模板"));
            return 0;
        }
        Template t = slot.templates().get(idx);
        double cost = Removal.cost(t, RemovalConfig.DEFAULT);
        int levels = (int) Math.ceil(cost);
        if (player.experienceLevel < levels) {
            ctx.getSource().sendError(Text.literal("经验等级不足：需要 " + levels + "，当前 " + player.experienceLevel));
            return 0;
        }
        player.addExperienceLevels(-levels);
        slot.remove(idx);
        TemplateNbt.setSlot(player.getMainHandStack(), slot);
        ctx.getSource().sendFeedback(() -> Text.literal("已移除第 " + idx + " 个模板，消耗 " + levels + " 级经验（" + fmt(cost) + "）"), false);
        return 1;
    }

    private static int slotMove(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        SequenceSlot slot = TemplateNbt.getSlot(player.getMainHandStack());
        int from = IntegerArgumentType.getInteger(ctx, "from");
        int to = IntegerArgumentType.getInteger(ctx, "to");
        if (from >= slot.size() || to >= slot.size()) {
            ctx.getSource().sendError(Text.literal("索引越界：槽内共 " + slot.size() + " 个模板"));
            return 0;
        }
        slot.move(from, to);
        TemplateNbt.setSlot(player.getMainHandStack(), slot);
        ctx.getSource().sendFeedback(() -> Text.literal("已把第 " + from + " 个模板移到第 " + to + " 位"), false);
        return 1;
    }

    private static int simHit(CommandContext<ServerCommandSource> ctx, Double mOverride, double attackDamage) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        String triggerId = StringArgumentType.getString(ctx, "trigger");
        double m = mOverride != null ? mOverride : player.experienceLevel;
        SequenceSlot slot = TemplateNbt.getSlot(player.getMainHandStack());
        Context simCtx = simContext(player, attackDamage);
        Set<String> events = TriggerEvaluator.isStateTrigger(triggerId) ? Set.of() : Set.of(triggerId);
        List<TemplateOutcome> outcomes = QueryRunner.run(slot, m, TriggerEvaluator.predicate(events, simCtx), simCtx, ValueConfig.DEFAULT);
        TemplateNbt.setSlot(player.getMainHandStack(), slot);
        ctx.getSource().sendFeedback(() -> Text.literal("模拟命中（trigger=" + triggerId + "，M=" + fmt(m) + "，伤害=" + fmt(attackDamage) + "）"), false);
        for (TemplateOutcome o : outcomes) {
            String line = "#" + o.index() + " " + o.kind().name()
                    + (o.kind() == TemplateOutcome.Kind.SETTLED
                    ? " 消耗=" + fmt(o.consumed()) + " 档位=" + o.overload().name() + " 执行=" + o.executed()
                    : "");
            ctx.getSource().sendFeedback(() -> Text.literal(line), false);
        }
        return 1;
    }

    private static Context simContext(ServerPlayerEntity player, double attackDamage) {
        Set<String> states = new HashSet<>();
        if (player.isSneaking()) {
            states.add("sneaking");
        }
        if (player.isOnGround()) {
            states.add("on_ground");
        }
        if (player.isTouchingWaterOrRain()) {
            states.add("in_water");
        }
        if (player.isOnFire()) {
            states.add("burning");
        }
        if (player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON)) {
            states.add("poisoned");
        }
        if (player.getFrozenTicks() > 0) {
            states.add("frozen");
        }
        ItemStack offhand = player.getOffHandStack();
        return new Context(
                player.getHealth(), player.getMaxHealth(), player.experienceLevel,
                0, 0, attackDamage, player.fallDistance,
                player.getStatusEffects().size(), 0,
                states, Set.of(), offhand.isEmpty() ? 64 : offhand.getMaxCount());
    }

    private static Target parseTarget(String rawInput) {
        String raw = rawInput.toUpperCase(Locale.ROOT);
        return switch (raw) {
            case "A", "ATTACKER" -> Target.ATTACKER;
            case "V", "VICTIM" -> Target.VICTIM;
            case "P", "HIT_POINT" -> Target.HIT_POINT;
            case "B", "HIT_BLOCK" -> Target.HIT_BLOCK;
            case "I", "ITEM" -> Target.ITEM;
            default -> throw new IllegalArgumentException("目标必须是 A / V / P / B / I 或 ATTACKER / VICTIM / HIT_POINT / HIT_BLOCK / ITEM");
        };
    }

    private static void giveBlock(ServerPlayerEntity player, Item item, Block block) {
        ItemStack stack = new ItemStack(item);
        BlockItemNbt.set(stack, block);
        player.giveItemStack(stack);
    }

    private static int blockGiveTrigger(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        try {
            Block block = new TriggerBlock(StringArgumentType.getString(ctx, "id"), DoubleArgumentType.getDouble(ctx, "coeff"));
            giveBlock(player, ModItems.TRIGGER_BLOCK, block);
            ctx.getSource().sendFeedback(() -> Text.literal("已给予组块：" + BlockItemNbt.describe(block).getString()), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int blockGiveEffect(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        try {
            Block block = new EffectBlock(StringArgumentType.getString(ctx, "id"), DoubleArgumentType.getDouble(ctx, "coeff"));
            giveBlock(player, ModItems.EFFECT_BLOCK, block);
            ctx.getSource().sendFeedback(() -> Text.literal("已给予组块：" + BlockItemNbt.describe(block).getString()), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int blockGiveTarget(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        try {
            Block block = new TargetBlock(parseTarget(StringArgumentType.getString(ctx, "target")));
            giveBlock(player, ModItems.TARGET_BLOCK, block);
            ctx.getSource().sendFeedback(() -> Text.literal("已给予组块：" + BlockItemNbt.describe(block).getString()), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int blockGiveValue(CommandContext<ServerCommandSource> ctx, Double quality) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        try {
            Block block = parseValueBlock(StringArgumentType.getString(ctx, "value"), quality);
            giveBlock(player, ModItems.VALUE_BLOCK, block);
            ctx.getSource().sendFeedback(() -> Text.literal("已给予组块：" + BlockItemNbt.describe(block).getString()), false);
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.getSource().sendError(Text.literal(e.getMessage()));
            return 0;
        }
    }

    private static int blockInfo(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
        Block block = BlockItemNbt.get(player.getMainHandStack());
        if (block == null) {
            ctx.getSource().sendError(Text.literal("主手不是组块物品"));
            return 0;
        }
        ctx.getSource().sendFeedback(() -> BlockItemNbt.describe(block), false);
        return 1;
    }

    private static void removeItems(ServerPlayerEntity player, Item item, int count) {
        int remaining = count;
        for (ItemStack stack : player.getInventory().getMainStacks()) {
            if (remaining <= 0) {
                break;
            }
            if (stack.getItem() == item) {
                int take = Math.min(remaining, stack.getCount());
                stack.decrement(take);
                remaining -= take;
            }
        }
    }
}
