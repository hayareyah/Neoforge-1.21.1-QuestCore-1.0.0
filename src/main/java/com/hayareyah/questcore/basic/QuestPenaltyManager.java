
package com.hayareyah.questcore.basic;

import com.hayareyah.questcore.misc.ModDamageType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class QuestPenaltyManager {

    public static final ResourceLocation PENALTY_ID =
            ResourceLocation.fromNamespaceAndPath(
                    QuestCoreMod.MOD_ID,
                    "daily_quest_health_penalty"
            );


    public static void applyDailyPenalty(ServerPlayer player) {

        UUID uuid = player.getUUID();

        QuestDataHandler data =
                QuestDataHandler.get(
                        player.serverLevel().getServer()
                );

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (player.isCreative()
                || player.isSpectator()
                || !player.isAlive()
                || maxHealth == null) {
            return;
        }

        // Record another failed daily cycle.
        data.addPenalty(uuid);

        // Play Wololo.
        player.playNotifySound(
                SoundEvents.EVOKER_PREPARE_WOLOLO,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        // Apply the accumulated penalty.
        restorePenalty(player);

        if (data.isDoomed(uuid)) {
            return;
        }

        player.sendSystemMessage(
                Component.translatable(
                        "questcore.message.daily_quest_failed",
                        QuestCoreConfig.HEALTH_LOSS.get()
                )
        );
    }

    public static void restorePenalty(ServerPlayer player) {

        UUID uuid = player.getUUID();

        QuestDataHandler data =
                QuestDataHandler.get(
                        player.serverLevel().getServer()
                );

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (player.isCreative()
                || player.isSpectator()
                || maxHealth == null) {
            return;
        }

        int penaltyCount = data.getPenaltyCount(uuid);

        double healthLoss =
                QuestCoreConfig.HEALTH_LOSS.get();

        double minimumMaxHealth =
                QuestCoreConfig.MINIMUM_MAX_HEALTH.get();

        maxHealth.removeModifier(PENALTY_ID);

        if (penaltyCount > 0) {

            double totalHealthLoss =
                    healthLoss * penaltyCount;

            // Calculate the maximum allowed penalty.
            double maximumPenalty =
                    maxHealth.getBaseValue() - minimumMaxHealth;

            double actualPenalty =
                    Math.min(totalHealthLoss, maximumPenalty);

            AttributeModifier penaltyModifier =
                    new AttributeModifier(
                            PENALTY_ID,
                            -actualPenalty,
                            AttributeModifier.Operation.ADD_VALUE
                    );

            maxHealth.addOrReplacePermanentModifier(penaltyModifier);
        }

        float newMaxHealth =
                (float) maxHealth.getValue();

        // Prevent current health from exceeding maximum health.
        if (player.getHealth() > newMaxHealth) {
            player.setHealth(newMaxHealth);
        }

        // Check fatal threshold.
        if (maxHealth.getValue() <= minimumMaxHealth) {
            player.hurt(
                    ModDamageType.quest_failing(player.level()),
                    Float.MAX_VALUE
            );
        }
    }
}