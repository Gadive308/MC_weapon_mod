package com.newarsenal.attachment;

import com.newarsenal.NewArsenal;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class ModAttachments {
    public static final AttachmentType<BackWeaponData> BACK_WEAPON = AttachmentRegistry.<BackWeaponData>builder()
        .persistent(BackWeaponData.CODEC)
        .syncWith(BackWeaponData.STREAM_CODEC, AttachmentSyncPredicate.all())
        .copyOnDeath()
        .buildAndRegister(NewArsenal.id("back_weapon"));

    public static final AttachmentType<FirelightData> FIRELIGHT_MARK = AttachmentRegistry.<FirelightData>builder()
        .persistent(FirelightData.CODEC)
        .syncWith(FirelightData.STREAM_CODEC, AttachmentSyncPredicate.all())
        .copyOnDeath()
        .buildAndRegister(NewArsenal.id("firelight_mark"));

    public static final AttachmentType<ManaData> MANA_DATA = AttachmentRegistry.<ManaData>builder()
        .persistent(ManaData.CODEC)
        .syncWith(ManaData.STREAM_CODEC, AttachmentSyncPredicate.all())
        .copyOnDeath()
        .buildAndRegister(NewArsenal.id("mana_data"));

    public static void initialize() {}
}
