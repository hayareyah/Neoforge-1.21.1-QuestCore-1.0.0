
package com.hayareyah.questcore.basic;

import com.hayareyah.questcore.misc.HardcoreManager;
import com.hayareyah.questcore.misc.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import com.hayareyah.questcore.basic.QuestCoreConfig;

@Mod(QuestCoreMod.MOD_ID)
public class QuestCoreMod {

    public static final String MOD_ID = "questcore";
    public static final boolean autoHardcore = QuestCoreConfig.AUTO_HARDCORE.get();

    public QuestCoreMod(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(
                ModConfig.Type.SERVER,
                QuestCoreConfig.SPEC
        );
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onWorldLoad(LevelEvent.Load event) {

        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        if (level.dimension() != Level.OVERWORLD) {
            return;
        }

        if (autoHardcore == true){
            HardcoreManager.enableHardcore(level.getServer());
        }

        DailyQuestIntegration.resetTimer();
    }

    /*
     * Check the daily reset and player health.
     */
    @net.neoforged.bus.api.SubscribeEvent(
            priority = EventPriority.HIGHEST
    )
    public void onServerTick(ServerTickEvent.Post event) {

        ServerLevel overworld =
                event.getServer().getLevel(Level.OVERWORLD);

        if (overworld == null) {
            return;
        }

        int worldTime =
                DailyQuestIntegration.getWorldTime(overworld);

        int previousTime =
                DailyQuestIntegration.getLastWorldTime();

        DailyQuestIntegration.setLastWorldTime(worldTime);

        // Process the daily reset before the health checks.
        if (previousTime >= 0
                && previousTime != worldTime
                && DailyQuestIntegration.passedDailyReset(
                previousTime,
                worldTime
        )) {

            for (ServerPlayer player :
                    event.getServer()
                            .getPlayerList()
                            .getPlayers()) {

                if (DailyQuestIntegration.hasUnfinishedQuests(player)) {

                    QuestPenaltyManager.applyDailyPenalty(player);
                }
            }
        }

        // Check every online player.
        for (ServerPlayer player :
                event.getServer()
                        .getPlayerList()
                        .getPlayers()) {

            if (DailyQuestIntegration.shouldKillPlayer(player)) {

                player.sendSystemMessage(
                        net.minecraft.network.chat.Component.literal(
                                "You died because you still had unfinished daily quests!"
                        )
                );

                player.kill();
            }
        }
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onPlayerLogin(
            PlayerEvent.PlayerLoggedInEvent event
    ) {

        if (event.getEntity() instanceof ServerPlayer player) {
            QuestPenaltyManager.restorePenalty(player);
        }
    }

    @net.neoforged.bus.api.SubscribeEvent
    public void onPlayerRespawn(
            PlayerEvent.PlayerRespawnEvent event
    ) {

        if (event.getEntity() instanceof ServerPlayer player) {
            QuestPenaltyManager.restorePenalty(player);
        }
    }
}