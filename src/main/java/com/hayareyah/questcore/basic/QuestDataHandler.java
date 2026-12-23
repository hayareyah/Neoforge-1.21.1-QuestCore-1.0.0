
package com.hayareyah.questcore.basic;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class QuestDataHandler extends SavedData {

    private static final String DATA_NAME = "questcore_player_data";

    private static final Factory<QuestDataHandler> FACTORY =
            new Factory<>(
                    QuestDataHandler::new,
                    QuestDataHandler::load,
                    DataFixTypes.LEVEL
            );

    private final Map<UUID, Integer> penalties = new HashMap<>();
    private final Set<UUID> doomedPlayers = new HashSet<>();

    private QuestDataHandler() {
    }

    public static QuestDataHandler get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(FACTORY, DATA_NAME);
    }

    public int getPenaltyCount(UUID uuid) {
        return penalties.getOrDefault(uuid, 0);
    }

    public int addPenalty(UUID uuid) {
        int count = penalties.getOrDefault(uuid, 0) + 1;

        penalties.put(uuid, count);
        setDirty();

        return count;
    }

    public void markDoomed(UUID uuid) {
        doomedPlayers.add(uuid);
        setDirty();
    }

    public boolean isDoomed(UUID uuid) {
        return doomedPlayers.contains(uuid);
    }

    public static QuestDataHandler load(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        QuestDataHandler data = new QuestDataHandler();

        CompoundTag penaltyTag = tag.getCompound("Penalties");

        for (String key : penaltyTag.getAllKeys()) {
            try {
                UUID uuid = UUID.fromString(key);
                data.penalties.put(uuid, penaltyTag.getInt(key));
            } catch (IllegalArgumentException ignored) {
            }
        }

        CompoundTag doomedTag = tag.getCompound("DoomedPlayers");

        for (String key : doomedTag.getAllKeys()) {
            try {
                if (doomedTag.getBoolean(key)) {
                    data.doomedPlayers.add(UUID.fromString(key));
                }
            } catch (IllegalArgumentException ignored) {
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(
            CompoundTag tag,
            HolderLookup.Provider registries
    ) {
        CompoundTag penaltyTag = new CompoundTag();

        for (Map.Entry<UUID, Integer> entry : penalties.entrySet()) {
            penaltyTag.putInt(
                    entry.getKey().toString(),
                    entry.getValue()
            );
        }

        tag.put("Penalties", penaltyTag);

        CompoundTag doomedTag = new CompoundTag();

        for (UUID uuid : doomedPlayers) {
            doomedTag.putBoolean(uuid.toString(), true);
        }

        tag.put("DoomedPlayers", doomedTag);

        return tag;
    }
}