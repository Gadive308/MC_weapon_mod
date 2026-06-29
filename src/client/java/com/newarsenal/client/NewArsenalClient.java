package com.newarsenal.client;

import com.newarsenal.client.gui.FearmongerCooldownOverlay;
import com.newarsenal.client.gui.ManaBarOverlay;
import com.newarsenal.client.render.BackWeaponRenderLayer;
import com.newarsenal.client.render.PhantomKnifeRenderer;
import com.newarsenal.client.render.ThrownAshenSpearRenderer;
import com.newarsenal.client.sound.AshenSpearChannelingSoundHandler;
import com.newarsenal.client.sound.FirelightMarkSoundHandler;
import com.newarsenal.client.trail.TrailManager;
import com.newarsenal.entity.ModEntities;
import com.newarsenal.item.ModItems;
import com.newarsenal.networking.BackWeaponActionPayload;
import com.newarsenal.networking.FearmongerActionPayload;
import com.newarsenal.networking.SyncFearmongerCooldownPayload;
import com.newarsenal.networking.SyncManaPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.world.entity.EntityTypes;
import org.lwjgl.glfw.GLFW;

public class NewArsenalClient implements ClientModInitializer {
    private static KeyMapping selectWeaponKey;
    private static KeyMapping swapWeaponKey;
    private static boolean wasAttackDown;

    @Override
    public void onInitializeClient() {
        selectWeaponKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.new-arsenal.select_weapon",
            GLFW.GLFW_KEY_R,
            KeyMapping.Category.MISC
        ));

        swapWeaponKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.new-arsenal.swap_weapon",
            GLFW.GLFW_KEY_G,
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientFearmongerCooldownData.tick();
            if (client.player == null) return;
            AshenSpearChannelingSoundHandler.tick(client);
            FirelightMarkSoundHandler.tick(client);
            boolean attackDown = client.options.keyAttack.isDown();
            if (attackDown && !wasAttackDown && client.player.isCrouching() && client.player.getMainHandItem().is(ModItems.FEARMONGER)) {
                ClientPlayNetworking.send(new FearmongerActionPayload(FearmongerActionPayload.PHANTOM_KNIFE));
            }
            wasAttackDown = attackDown;
            if (selectWeaponKey.consumeClick()) {
                ClientPlayNetworking.send(new BackWeaponActionPayload(BackWeaponActionPayload.TOGGLE_HOLD));
            }
            if (swapWeaponKey.consumeClick()) {
                ClientPlayNetworking.send(new BackWeaponActionPayload(BackWeaponActionPayload.SWAP));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncManaPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ClientManaData.setMana(payload.mana()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncFearmongerCooldownPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ClientFearmongerCooldownData.set(
                payload.shadowstepRemaining(),
                payload.shadowstepMax(),
                payload.phantomKnifeRemaining(),
                payload.phantomKnifeMax()
            ));
        });

        ManaBarOverlay.register();
        FearmongerCooldownOverlay.register();

        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (entityType == EntityTypes.PLAYER) {
                helper.register(new BackWeaponRenderLayer((RenderLayerParent<AvatarRenderState, PlayerModel>) renderer));
            }
        });

        EntityRendererRegistry.register(ModEntities.THROWN_ASHEN_SPEAR, ThrownAshenSpearRenderer::new);
        EntityRendererRegistry.register(ModEntities.PHANTOM_KNIFE, PhantomKnifeRenderer::new);

        ClientTickEvents.START_LEVEL_TICK.register(level -> {
            if (level.isClientSide()) {
                TrailManager.onLevelTick(level);
            }
        });

        LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
            var poseStack = context.poseStack();
            var collector = context.submitNodeCollector();
            var cameraPos = context.levelState().cameraRenderState.pos;
            TrailManager.onWorldRender(poseStack, cameraPos, collector);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            TrailManager.onWorldUnload();
            ClientFearmongerCooldownData.reset();
        });
    }
}
