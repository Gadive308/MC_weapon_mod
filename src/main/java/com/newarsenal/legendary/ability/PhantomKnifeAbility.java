package com.newarsenal.legendary.ability;

import com.newarsenal.entity.PhantomKnifeEntity;
import com.newarsenal.index.ModSounds;
import com.newarsenal.legendary.FearmongerConfig;
import com.newarsenal.legendary.LegendaryAbility;
import com.newarsenal.legendary.LegendaryWeaponManager;
import com.newarsenal.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public final class PhantomKnifeAbility implements LegendaryAbility {
    public static final PhantomKnifeAbility INSTANCE = new PhantomKnifeAbility();

    private PhantomKnifeAbility() {}

    @Override
    public String id() {
        return FearmongerConfig.PHANTOM_KNIFE_ABILITY_ID;
    }

    @Override
    public int cooldownTicks() {
        return FearmongerConfig.PHANTOM_KNIFE_COOLDOWN_TICKS;
    }

    @Override
    public boolean tryUse(ServerPlayer player, ItemStack stack) {
        if (!stack.is(ModItems.FEARMONGER) || LegendaryWeaponManager.isOnCooldown(player, this)) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }

        PhantomKnifeEntity knife = new PhantomKnifeEntity(level, player, stack.copyWithCount(1));
        knife.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, FearmongerConfig.PHANTOM_KNIFE_SPEED, FearmongerConfig.PHANTOM_KNIFE_INACCURACY);
        level.addFreshEntity(knife);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ITEM_FEARMONGER_KNIFE_THROW, SoundSource.PLAYERS, 0.9F, 1.15F);
        LegendaryWeaponManager.startCooldown(player, this);
        return true;
    }
}
