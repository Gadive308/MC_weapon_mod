package com.newarsenal.networking;

import com.newarsenal.NewArsenal;
import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.item.AmariteSwordItem;
import com.newarsenal.item.AnchorbladeItem;
import com.newarsenal.item.AshenSpearItem;
import com.newarsenal.item.ExcaliburMorganItem;
import com.newarsenal.item.FirelightItem;
import com.newarsenal.item.FearmongerItem;
import com.newarsenal.item.TwinisterItem;
import com.newarsenal.item.ScytheItem;
import com.newarsenal.item.WickedScytheItem;
import com.newarsenal.legendary.ability.PhantomKnifeAbility;
import com.newarsenal.util.ModTags;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(BackWeaponActionPayload.TYPE, BackWeaponActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(FearmongerActionPayload.TYPE, FearmongerActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncManaPayload.TYPE, SyncManaPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncFearmongerCooldownPayload.TYPE, SyncFearmongerCooldownPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(BackWeaponActionPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (player == null) return;

                BackWeaponData data = player.getAttached(ModAttachments.BACK_WEAPON);
                ItemStack backWeapon = data != null ? data.backWeapon() : ItemStack.EMPTY;

                switch (payload.action()) {
                    case BackWeaponActionPayload.TOGGLE_HOLD -> {
                        if (backWeapon.isEmpty()) return;
                        player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData(backWeapon, !data.holdingBackWeapon()));
                    }
                    case BackWeaponActionPayload.SWAP -> {
                        int slot = player.getInventory().getSelectedSlot();
                        ItemStack mainHand = player.getInventory().getItem(slot);
                        if (backWeapon.isEmpty()) {
                            if (canPlaceOnBack(mainHand)) {
                                ItemStack toStore = mainHand.copyWithCount(1);
                                mainHand.shrink(1);
                                player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData(toStore, false));
                            }
                        } else {
                            if (mainHand.isEmpty() || canPlaceOnBack(mainHand)) {
                                ItemStack toStore = mainHand.isEmpty() ? ItemStack.EMPTY : mainHand.copyWithCount(1);
                                if (!mainHand.isEmpty()) mainHand.shrink(1);
                                player.getInventory().setItem(slot, backWeapon.copy());
                                player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData(toStore, true));
                            }
                        }
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FearmongerActionPayload.TYPE, (payload, context) -> {
            context.server().execute(() -> {
                ServerPlayer player = context.player();
                if (player == null) return;

                if (payload.action() == FearmongerActionPayload.PHANTOM_KNIFE) {
                    PhantomKnifeAbility.INSTANCE.tryUse(player, player.getMainHandItem());
                }
            });
        });
    }

    private static boolean canPlaceOnBack(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item instanceof ScytheItem
            || item instanceof AnchorbladeItem
            || item instanceof AmariteSwordItem
            || item instanceof AshenSpearItem
            || item instanceof FirelightItem
            || item instanceof FearmongerItem
            || item instanceof WickedScytheItem
            || item instanceof ExcaliburMorganItem
            || item instanceof TwinisterItem
            || item instanceof TridentItem
            || item instanceof MaceItem
            || item instanceof BowItem
            || item instanceof CrossbowItem
            || stack.is(ModTags.SPEARS)
            || stack.is(ModTags.VANILLA_SWORDS)
            || stack.is(ModTags.VANILLA_AXES)
            || stack.is(ModTags.VANILLA_PICKAXES)
            || stack.is(ModTags.VANILLA_SHOVELS)
            || stack.is(ModTags.VANILLA_HOES);
    }
}
