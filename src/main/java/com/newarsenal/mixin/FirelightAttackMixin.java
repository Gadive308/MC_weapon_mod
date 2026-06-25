package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class FirelightAttackMixin {
    @ModifyVariable(
        method = "attack",
        at = @At(value = "STORE", ordinal = 0),
        index = 9
    )
    private boolean newArsenal$preventFirelightCrit(boolean wouldCrit) {
        Player player = (Player)(Object)this;
        if (player.getMainHandItem().is(ModItems.FIRELIGHT)) {
            return false;
        }
        return wouldCrit;
    }
}
