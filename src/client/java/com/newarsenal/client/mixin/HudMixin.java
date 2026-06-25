package com.newarsenal.client.mixin;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HudMixin {

    @Shadow
    private Minecraft minecraft;

    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void newArsenal$renderBackWeaponSlot(
        GuiGraphicsExtractor context,
        DeltaTracker deltaTracker,
        CallbackInfo ci
    ) {
        Player player = this.minecraft.player;
        if (player == null) return;

        BackWeaponData data = player.getAttached(ModAttachments.BACK_WEAPON);
        if (data == null || data.backWeapon().isEmpty()) return;

        ItemStack stack = data.backWeapon();
        boolean holding = data.holdingBackWeapon();
        int center = context.guiWidth() / 2;
        int height = context.guiHeight();

        int slotX = center + 91;
        int slotY = height - 23;
        context.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            Identifier.withDefaultNamespace("hud/hotbar_offhand_right"),
            slotX,
            slotY,
            29,
            24
        );
        if (holding) {
            context.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                Identifier.withDefaultNamespace("hud/hotbar_selection"),
                slotX + 6,
                slotY + 1,
                24,
                23
            );
        }
        int itemX = slotX + 10;
        int itemY = slotY + 4;
        context.item(player, stack, itemX, itemY, 0);
        context.itemDecorations(
            this.minecraft.font,
            stack,
            itemX,
            itemY
        );
    }
}
