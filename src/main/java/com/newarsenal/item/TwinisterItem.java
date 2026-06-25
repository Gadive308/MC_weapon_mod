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

public class TwinisterItem extends Item {
    public TwinisterItem(Properties properties) {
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
                TwinisterSkin current = TwinisterSkin.fromStack(stack);
                TwinisterSkin next = current.next();
                next.applyToStack(stack);
                context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return super.useOn(context);
    }

    public enum TwinisterSkin {
        GRACE(0),
        BRUTE(1);

        public final int id;

        TwinisterSkin(int id) {
            this.id = id;
        }

        public static TwinisterSkin fromStack(ItemStack stack) {
            CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
            if (data != null) {
                Float value = data.getFloat(0);
                if (value != null) {
                    for (TwinisterSkin skin : values()) {
                        if (skin.id == (int) Math.round(value)) return skin;
                    }
                }
            }
            return GRACE;
        }

        public void applyToStack(ItemStack stack) {
            if (this == GRACE) {
                stack.remove(DataComponents.CUSTOM_MODEL_DATA);
            } else {
                stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of((float) id), List.of(), List.of(), List.of()));
            }
        }

        public TwinisterSkin next() {
            TwinisterSkin[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }
}
