package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Vindicator.class)
public class VindicatorEquipmentMixin {

    private static final float SCYTHE_CHANCE = 0.02f;

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void onPopulateEquipment(
        RandomSource random,
        DifficultyInstance difficulty,
        CallbackInfo ci
    ) {
        Vindicator self = (Vindicator) (Object) this;
        if (random.nextFloat() < SCYTHE_CHANCE) {
            self.setItemSlot(
                EquipmentSlot.MAINHAND,
                new ItemStack(ModItems.SCYTHE)
            );
            self.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        }
    }

    @Inject(method = "applyRaidBuffs", at = @At("TAIL"))
    private void onApplyRaidBuffs(
        ServerLevel level,
        int wave,
        boolean unused,
        CallbackInfo ci
    ) {
        Vindicator self = (Vindicator) (Object) this;
        if (self.getRandom().nextFloat() < SCYTHE_CHANCE) {
            self.setItemSlot(
                EquipmentSlot.MAINHAND,
                new ItemStack(ModItems.SCYTHE)
            );
            self.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        }
    }
}
