package com.hayareyah.questcore;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(QuestCoreMod.MOD_ID)
public class QuestCoreMod {

    public static final String MOD_ID = "questcore";

    public QuestCoreMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onWorldLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (level.dimension() != Level.OVERWORLD) {
            return;
        }

        HardcoreManager.enableHardcore(level.getServer());

        DailyQuestIntegration.resetTimer();
    }

    /*
     * HIGHEST priority is intentional:
     * Daily Quests checks ServerTickEvent.Post at normal priority.
     * We inspect the quests before Daily Quests replaces completed ones.
     */
    @net.neoforged.bus.api.SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onServerTick(ServerTickEvent.Post event) {
        ServerLevel overworld = event.getServer().getLevel(Level.OVERWORLD);

        if (overworld == null) {
            return;
        }

        int worldTime = DailyQuestIntegration.getWorldTime(overworld);
        int previousTime = DailyQuestIntegration.getLastWorldTime();

        DailyQuestIntegration.setLastWorldTime(worldTime);

        if (previousTime < 0 || previousTime == worldTime) {
            return;
        }

        if (!DailyQuestIntegration.passedDailyReset(previousTime, worldTime)) {
            return;
        }

        for (ServerPlayer player :
                event.getServer().getPlayerList().getPlayers()) {

            if (DailyQuestIntegration.hasUnfinishedQuests(player)) {
                QuestPenaltyManager.applyDailyPenalty(player);
            }
        }
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestPenaltyManager.restorePenalty(player);
        }
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            QuestPenaltyManager.restorePenalty(player);
        }
    }
}