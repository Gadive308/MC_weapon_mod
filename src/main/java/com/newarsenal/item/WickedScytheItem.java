package com.newarsenal.item;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

public class WickedScytheItem extends Item {
    public WickedScytheItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && context.isSecondaryUseActive()
            && context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.SMITHING_TABLE)) {
            if (!context.getLevel().isClientSide()) {
                ItemStack stack = context.getItemInHand();
                BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
                if (backData != null && ItemStack.isSameItemSameComponents(stack, backData.backWeapon())) {
                    return InteractionResult.SUCCESS_SERVER;
                }
                WickedScytheSkin current = WickedScytheSkin.fromStack(stack);
                WickedScytheSkin next = current.next();
                next.applyToStack(stack);
                context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.useOn(context);
    }

    public enum WickedScytheSkin {
        DEFAULT(0),
        ASSASSIN(1),
        SLAYER(2);

        public final int id;

        WickedScytheSkin(int id) {
            this.id = id;
        }

        public static WickedScytheSkin fromStack(ItemStack stack) {
            CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
            if (data != null) {
                Float value = data.getFloat(0);
                if (value != null) {
                    for (WickedScytheSkin skin : values()) {
                        if (skin.id == (int) Math.round(value)) return skin;
                    }
                }
            }
            return DEFAULT;
        }

        public void applyToStack(ItemStack stack) {
            if (this == DEFAULT) {
                stack.remove(DataComponents.CUSTOM_MODEL_DATA);
            } else {
                stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of((float) id), List.of(), List.of(), List.of()));
            }
        }

        public WickedScytheSkin next() {
            WickedScytheSkin[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }
}
