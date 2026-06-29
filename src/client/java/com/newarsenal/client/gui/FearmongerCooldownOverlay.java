package com.newarsenal.client.gui;

import com.newarsenal.NewArsenal;
import com.newarsenal.client.ClientFearmongerCooldownData;
import com.newarsenal.item.ModItems;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class FearmongerCooldownOverlay implements HudElement {
    private static final int BAR_WIDTH = 116;
    private static final int BAR_HEIGHT = 6;
    private static final int ROW_HEIGHT = 18;
    private static final int BORDER_COLOR = 0xCC9D4DFF;
    private static final int BACKGROUND_COLOR = 0xAA10051F;
    private static final int EMPTY_COLOR = 0xBB2D183D;
    private static final int SHADOWSTEP_COLOR = 0xDD7C35FF;
    private static final int PHANTOM_KNIFE_COLOR = 0xDDE85BFF;
    private static final int TEXT_COLOR = 0xFFE9DDFF;
    private static final int READY_COLOR = 0xFFB7FFCE;

    public static void register() {
        HudElementRegistry.addLast(
            NewArsenal.id("fearmonger_cooldowns"),
            new FearmongerCooldownOverlay()
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gui, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) {
            return;
        }
        if (!mc.player.getMainHandItem().is(ModItems.FEARMONGER) && !ClientFearmongerCooldownData.hasCooldown()) {
            return;
        }
        if (!ClientFearmongerCooldownData.hasCooldown()) {
            return;
        }

        int x = gui.guiWidth() / 2 - BAR_WIDTH / 2;
        int y = gui.guiHeight() - 104;

        drawCooldownBar(
            gui,
            mc,
            "Shadowstep",
            x,
            y,
            ClientFearmongerCooldownData.shadowstepRemaining(),
            ClientFearmongerCooldownData.shadowstepMax(),
            SHADOWSTEP_COLOR
        );
        drawCooldownBar(
            gui,
            mc,
            "Phantom Knife",
            x,
            y + ROW_HEIGHT,
            ClientFearmongerCooldownData.phantomKnifeRemaining(),
            ClientFearmongerCooldownData.phantomKnifeMax(),
            PHANTOM_KNIFE_COLOR
        );
    }

    private static void drawCooldownBar(
        GuiGraphicsExtractor gui,
        Minecraft mc,
        String label,
        int x,
        int y,
        int remaining,
        int max,
        int fillColor
    ) {
        String time = formatCooldown(remaining);
        gui.fill(x - 3, y - 2, x + BAR_WIDTH + 3, y + ROW_HEIGHT - 3, BACKGROUND_COLOR);
        gui.text(mc.font, label, x, y, TEXT_COLOR);
        gui.text(mc.font, time, x + BAR_WIDTH - mc.font.width(time), y, remaining > 0 ? TEXT_COLOR : READY_COLOR);

        int barY = y + 10;
        gui.fill(x, barY, x + BAR_WIDTH, barY + BAR_HEIGHT, EMPTY_COLOR);
        if (remaining > 0 && max > 0) {
            int fillWidth = Math.max(1, (int) ((long) BAR_WIDTH * remaining / max));
            gui.fill(x, barY, x + fillWidth, barY + BAR_HEIGHT, fillColor);
        }
        gui.outline(x, barY, BAR_WIDTH, BAR_HEIGHT, BORDER_COLOR);
    }

    private static String formatCooldown(int ticks) {
        if (ticks <= 0) {
            return "Ready";
        }

        int tenths = Math.max(1, (ticks + 1) / 2);
        return tenths / 10 + "." + tenths % 10 + "s";
    }
}
