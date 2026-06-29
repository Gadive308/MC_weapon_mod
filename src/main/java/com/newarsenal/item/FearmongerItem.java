package com.newarsenal.item;

import com.newarsenal.index.ModSounds;
import com.newarsenal.legendary.BackstabUtil;
import com.newarsenal.legendary.LegendaryWeaponManager;
import com.newarsenal.legendary.OwnerData;
import com.newarsenal.legendary.ability.ShadowstepAbility;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public class FearmongerItem extends Item {
    public FearmongerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
            boolean used = ShadowstepAbility.INSTANCE.tryUse(serverPlayer, stack);
            return used ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        LegendaryWeaponManager.onInventoryTick(level, entity, stack);
        super.inventoryTick(stack, level, entity, slot);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Player player) {
        if (player instanceof ServerPlayer serverPlayer && player.level() instanceof ServerLevel level) {
            LegendaryWeaponManager.onInventoryTick(level, serverPlayer, stack);
        }
        super.onCraftedBy(stack, player);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()
            && attacker instanceof Player
            && BackstabUtil.isBehindTarget(attacker, target)) {
            attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(), ModSounds.ITEM_FEARMONGER_BACKSTAB, target.getSoundSource(), 1.0F, 1.05F);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        return OwnerData.isOwnedBy(stack, player.getUUID());
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        TooltipContext context,
        TooltipDisplay display,
        Consumer<Component> tooltip,
        TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.type").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.quote").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.passive").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.backstab").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.shadowstep").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.shadowstep.desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.phantom_knife").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.phantom_knife.desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.empty());
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.bound").withStyle(ChatFormatting.DARK_RED));
        tooltip.accept(Component.translatable("tooltip.new-arsenal.fearmonger.bound.desc").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
