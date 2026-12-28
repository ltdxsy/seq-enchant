package dev.ltdxsy.seqenchant.ui;

import dev.ltdxsy.seqenchant.core.Context;
import dev.ltdxsy.seqenchant.core.EffectBlock;
import dev.ltdxsy.seqenchant.core.Target;
import dev.ltdxsy.seqenchant.core.TargetBlock;
import dev.ltdxsy.seqenchant.core.Template;
import dev.ltdxsy.seqenchant.core.ValueConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.LingeringPotionEntity;
import net.minecraft.entity.projectile.thrown.SplashPotionEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * 效果执行器。已实现的效果组块：
 * damage / ignite / knockback / heal / leech / lightning /
 * use_offhand / durability_armor / durability_mainhand / durability_offhand。
 */
public final class EffectExecutor {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private EffectExecutor() {
    }

    public static void apply(ServerWorld world, ServerPlayerEntity player, LivingEntity victim, Template template, Context ctx) {
        if (template.effect().isEmpty()) {
            return;
        }
        EffectBlock effect = template.effect().get();
        Target target = template.target().map(TargetBlock::target).orElse(Target.VICTIM);
        LivingEntity entity = switch (target) {
            case ATTACKER -> player;
            case VICTIM -> victim;
            case HIT_POINT, HIT_BLOCK, ITEM -> null;
        };
        double amount = template.effectAmount(ctx, ValueConfig.DEFAULT);
        switch (effect.id()) {
            case "damage" -> {
                if (entity != null) {
                    entity.damage(world, world.getDamageSources().playerAttack(player), (float) amount);
                }
            }
            case "ignite" -> {
                if (entity != null) {
                    entity.setOnFireForTicks((int) Math.round(amount * 20.0));
                }
            }
            case "knockback" -> {
                if (entity != null) {
                    Vec3d delta = entity.getEntityPos().subtract(player.getEntityPos());
                    if (delta.horizontalLengthSquared() > 1.0E-6) {
                        Vec3d dir = delta.normalize();
                        entity.takeKnockback(amount, dir.x, dir.z);
                    }
                }
            }
            case "heal" -> {
                if (entity != null) {
                    entity.heal((float) amount);
                }
            }
            case "leech" -> player.heal((float) (ctx.attackDamage() * amount));
            case "lightning" -> {
                if (entity != null) {
                    int count = (int) Math.round(amount);
                    for (int i = 0; i < count; i++) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.TRIGGERED);
                        if (bolt != null) {
                            bolt.refreshPositionAfterTeleport(entity.getEntityPos());
                            world.spawnEntity(bolt);
                        }
                    }
                }
            }
            case "use_offhand" -> {
                if (entity != null) {
                    useOffhandOn(world, player, entity);
                }
            }
            case "give_item_mainhand" -> {
                if (entity != null) {
                    giveHandItem(world, player, entity, EquipmentSlot.MAINHAND);
                }
            }
            case "give_item_offhand" -> {
                if (entity != null) {
                    giveHandItem(world, player, entity, EquipmentSlot.OFFHAND);
                }
            }
            case "durability_armor" -> {
                if (entity != null) {
                    for (EquipmentSlot slot : ARMOR_SLOTS) {
                        damageSlot(entity, slot, amount);
                    }
                }
            }
            case "durability_mainhand" -> {
                if (entity != null) {
                    damageSlot(entity, EquipmentSlot.MAINHAND, amount);
                }
            }
            case "durability_offhand" -> {
                if (entity != null) {
                    damageSlot(entity, EquipmentSlot.OFFHAND, amount);
                }
            }
            default -> {
            }
        }
    }

    /**
     * 对目标使用玩家副手物品：
     * 食物 → 目标瞬间食用并获得对应效果；普通药水 → 目标瞬间获得药水效果；
     * 溅射/滞留药水 → 在目标脚下炸开；方块/桶 → 在目标腿的位置使用；
     * 其他 → 走原版实体交互（喂食、挤奶、命名牌等），未接受则回退 useOnEntity。
     */
    private static void useOffhandOn(ServerWorld world, ServerPlayerEntity player, LivingEntity entity) {
        ItemStack off = player.getOffHandStack();
        if (off.isEmpty()) {
            return;
        }
        FoodComponent food = off.get(DataComponentTypes.FOOD);
        if (food != null) {
            ConsumableComponent consumable = off.get(DataComponentTypes.CONSUMABLE);
            food.onConsume(world, entity, off, consumable);
            if (consumable != null) {
                consumable.finishConsumption(world, entity, off.copy());
            }
            off.decrement(1);
            return;
        }
        if (off.isOf(Items.MILK_BUCKET)) {
            entity.clearStatusEffects();
            player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.BUCKET));
            return;
        }
        if (off.isOf(Items.ENDER_PEARL)) {
            EnderPearlEntity pearl = new EnderPearlEntity(world, player, off.copy());
            pearl.refreshPositionAfterTeleport(entity.getX(), entity.getY(), entity.getZ());
            world.spawnEntity(pearl);
            off.decrement(1);
            return;
        }
        if (off.getItem() instanceof SplashPotionItem || off.getItem() instanceof LingeringPotionItem) {
            if (off.getItem() instanceof SplashPotionItem) {
                world.spawnEntity(new SplashPotionEntity(world, entity.getX(), entity.getY(), entity.getZ(), off.copy()));
            } else {
                world.spawnEntity(new LingeringPotionEntity(world, entity.getX(), entity.getY(), entity.getZ(), off.copy()));
            }
            off.decrement(1);
            return;
        }
        if (off.getItem() instanceof PotionItem) {
            PotionContentsComponent contents = off.get(DataComponentTypes.POTION_CONTENTS);
            if (contents != null) {
                contents.apply(entity, 1.0F);
            }
            off.decrement(1);
            return;
        }
        EquippableComponent equippable = off.get(DataComponentTypes.EQUIPPABLE);
        if (equippable != null && isArmorSlot(equippable.slot())) {
            EquipmentSlot slot = equippable.slot();
            ItemStack existing = entity.getEquippedStack(slot);
            if (entity instanceof ServerPlayerEntity targetPlayer) {
                if (!existing.isEmpty() && hasBindingCurse(existing)) {
                    return;
                }
                entity.equipStack(slot, off.copy());
                if (!existing.isEmpty() && !targetPlayer.getInventory().insertStack(existing)) {
                    targetPlayer.dropStack(world, existing);
                }
                off.decrement(1);
            } else {
                if (!existing.isEmpty()) {
                    entity.dropStack(world, existing);
                }
                entity.equipStack(slot, off.copy());
                off.decrement(1);
            }
            return;
        }
        if (off.isOf(Items.BUCKET)) {
            ActionResult milk = player.interact(entity, Hand.OFF_HAND);
            if (milk.isAccepted()) {
                return;
            }
            BlockPos legs = entity.getBlockPos();
            FluidState fluidState = world.getFluidState(legs);
            if (fluidState.isStill()) {
                if (fluidState.getFluid() == Fluids.WATER) {
                    world.setBlockState(legs, Blocks.AIR.getDefaultState());
                    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.WATER_BUCKET));
                } else if (fluidState.getFluid() == Fluids.LAVA) {
                    world.setBlockState(legs, Blocks.AIR.getDefaultState());
                    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.LAVA_BUCKET));
                }
            }
            return;
        }
        if (off.getItem() instanceof BlockItem blockItem) {
            BlockPos legs = entity.getBlockPos();
            BlockPos place = world.getBlockState(legs).isReplaceable() ? legs : legs.up();
            if (world.getBlockState(place).isReplaceable()) {
                world.setBlockState(place, blockItem.getBlock().getDefaultState());
                off.decrement(1);
            }
            return;
        }
        if (off.isOf(Items.WATER_BUCKET) || off.isOf(Items.LAVA_BUCKET)) {
            BlockPos legs = entity.getBlockPos();
            if (world.getBlockState(legs).isReplaceable() && world.getFluidState(legs).isEmpty()) {
                BlockState fluid = off.isOf(Items.WATER_BUCKET) ? Blocks.WATER.getDefaultState() : Blocks.LAVA.getDefaultState();
                world.setBlockState(legs, fluid);
                player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.BUCKET));
            }
            return;
        }
        ActionResult result = player.interact(entity, Hand.OFF_HAND);
        if (!result.isAccepted()) {
            off.useOnEntity(player, entity, Hand.OFF_HAND);
        }
    }

    /** 把施术者副手物品塞进目标的主手或副手：能放才放（见 canHoldItem）；原有物品塞背包（玩家）或掉落。 */
    private static void giveHandItem(ServerWorld world, ServerPlayerEntity player, LivingEntity entity, EquipmentSlot hand) {
        if (!canHoldItem(entity)) {
            return;
        }
        ItemStack off = player.getOffHandStack();
        if (off.isEmpty()) {
            return;
        }
        ItemStack existing = entity.getEquippedStack(hand);
        entity.equipStack(hand, off.copy());
        if (!existing.isEmpty()) {
            boolean stored = false;
            if (entity instanceof ServerPlayerEntity targetPlayer) {
                stored = targetPlayer.getInventory().insertStack(existing);
            }
            if (!stored) {
                entity.dropStack(world, existing);
            }
        }
        off.decrement(1);
    }

    /** 能把手持物品塞进去的目标：玩家，或 canPickUpLoot 的生物（僵尸/骷髅等）；其余不放。 */
    private static boolean canHoldItem(LivingEntity entity) {
        if (entity instanceof ServerPlayerEntity) {
            return true;
        }
        return entity instanceof MobEntity mob && mob.canPickUpLoot();
    }

    private static boolean isArmorSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST
                || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    private static boolean hasBindingCurse(ItemStack stack) {
        for (RegistryEntry<Enchantment> entry : EnchantmentHelper.getEnchantments(stack).getEnchantments()) {
            if (entry.matchesKey(Enchantments.BINDING_CURSE)) {
                return true;
            }
        }
        return false;
    }

    private static void damageSlot(LivingEntity entity, EquipmentSlot slot, double amount) {
        int n = (int) Math.round(amount);
        if (n <= 0) {
            return;
        }
        ItemStack stack = entity.getEquippedStack(slot);
        if (stack.isEmpty() || !stack.isDamageable()) {
            return;
        }
        stack.damage(n, entity, slot);
    }
}
