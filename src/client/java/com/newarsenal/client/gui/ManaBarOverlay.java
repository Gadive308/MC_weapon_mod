package com.newarsenal.client.gui;

import com.newarsenal.NewArsenal;
import com.newarsenal.attachment.ManaData;
import com.newarsenal.client.ClientManaData;
import com.newarsenal.item.ExcaliburMorganItem;
import com.newarsenal.item.CactusHammerItem;
import com.newarsenal.item.FirelightItem;
import com.newarsenal.item.TwinisterItem;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class ManaBarOverlay implements HudElement {

    private static final Identifier TEXTURE = NewArsenal.id(
        "textures/gui/icons.png"
    );
    private static final int IMAGE_WIDTH = 98;
    private static final int IMAGE_HEIGHT = 21;
    private static final int TEXT_COLOR = 0xFFAAFFFF;

    public static void register() {
        HudElementRegistry.addLast(
            NewArsenal.id("mana_bar"),
            new ManaBarOverlay()
        );
    }

    @Override
    public void extractRenderState(
        GuiGraphicsExtractor gui,
        DeltaTracker delta
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) return;

        var mainHand = mc.player.getMainHandItem().getItem();
        boolean holdingWeapon =
            mainHand instanceof FirelightItem ||
            mainHand instanceof ExcaliburMorganItem ||
            mainHand instanceof TwinisterItem ||
            mainHand instanceof CactusHammerItem;
        float mana = ClientManaData.getMana();
        if (!holdingWeapon && mana >= ManaData.MAX_MANA) return;

        int screenWidth = gui.guiWidth();
        int screenHeight = gui.guiHeight();

        int barX = screenWidth / 2 - IMAGE_WIDTH / 2;
        int barY = screenHeight - 67;

        gui.blit(
            RenderPipelines.GUI_TEXTURED,
            TEXTURE,
            barX,
            barY,
            0.0F,
            0.0F,
            IMAGE_WIDTH,
            IMAGE_HEIGHT,
            256,
            256
        );

        int fillW = (int) (IMAGE_WIDTH * (mana / ManaData.MAX_MANA));
        if (fillW > 0) {
            gui.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                barX,
                barY,
                0.0F,
                21.0F,
                fillW,
                IMAGE_HEIGHT,
                256,
                256
            );
        }

        String text = (int) mana + "/" + (int) ManaData.MAX_MANA;
        int textX = barX + IMAGE_WIDTH / 2 - mc.font.width(text) / 2;
        int textY = barY + 11;
        gui.text(mc.font, text, textX, textY, TEXT_COLOR);
    }
}
