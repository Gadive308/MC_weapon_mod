package com.newarsenal.legendary;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.newarsenal.NewArsenal;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class FearmongerWorldData extends SavedData {
    public static final Codec<FearmongerWorldData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.BOOL.optionalFieldOf("fearmonger_obtained", false).forGetter(FearmongerWorldData::isFearmongerObtained),
        Codec.STRING.optionalFieldOf("fearmonger_owner", "").forGetter(FearmongerWorldData::ownerAsString)
    ).apply(instance, FearmongerWorldData::new));

    public static final SavedDataType<FearmongerWorldData> TYPE = new SavedDataType<>(
        NewArsenal.id("legendary_weapons"),
        FearmongerWorldData::new,
        CODEC,
        null
    );

    private boolean fearmongerObtained;
    private Optional<UUID> fearmongerOwner;

    public FearmongerWorldData() {
        this(false, "");
    }

    private FearmongerWorldData(boolean fearmongerObtained, String fearmongerOwner) {
        this.fearmongerObtained = fearmongerObtained;
        this.fearmongerOwner = parseOwner(fearmongerOwner);
    }

    public static FearmongerWorldData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean isFearmongerObtained() {
        return fearmongerObtained;
    }

    public Optional<UUID> fearmongerOwner() {
        return fearmongerOwner;
    }

    public void markFearmongerObtained(UUID owner) {
        this.fearmongerObtained = true;
        this.fearmongerOwner = Optional.of(owner);
        this.setDirty();
    }

    private String ownerAsString() {
        return fearmongerOwner.map(UUID::toString).orElse("");
    }

    private static Optional<UUID> parseOwner(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }
}
