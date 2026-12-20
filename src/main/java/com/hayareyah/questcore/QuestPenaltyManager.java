
package com.hayareyah.questcore;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class QuestPenaltyManager {

    private static final double HEALTH_LOSS = 4.0D;

    private static final ResourceLocation PENALTY_ID =
            ResourceLocation.fromNamespaceAndPath(
                    QuestCoreMod.MOD_ID,
                    "daily_quest_health_penalty"
            );

    public static void applyDailyPenalty(ServerPlayer player) {

        UUID uuid = player.getUUID();

        QuestDataHandler data =
                QuestDataHandler.get(player.serverLevel().getServer());

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth == null) {
            return;
        }

        double currentMaxHealth = maxHealth.getValue();

        // Record this failed daily cycle.
        data.addPenalty(uuid);

        // If the player has 4 HP or less, the next penalty is fatal.
        if (currentMaxHealth <= HEALTH_LOSS) {

            data.markDoomed(uuid);

            player.sendSystemMessage(
                    Component.literal(
                            "You failed your daily quests. Your hearts have run out."
                    )
            );

            player.kill();
            return;
        }

        restorePenalty(player);

        player.sendSystemMessage(
                Component.literal(
                        "Daily quests failed! You lost 2 maximum hearts."
                )
        );
    }

    public static void restorePenalty(ServerPlayer player) {

        UUID uuid = player.getUUID();

        QuestDataHandler data =
                QuestDataHandler.get(player.serverLevel().getServer());

        AttributeInstance maxHealth =
                player.getAttribute(Attributes.MAX_HEALTH);

        if (maxHealth == null) {
            return;
        }

        // A player who reached the fatal threshold cannot escape it.
        if (data.isDoomed(uuid)) {
            player.kill();
            return;
        }

        int penaltyCount = data.getPenaltyCount(uuid);

        // Remove our previous modifier to prevent stacking duplicates.
        maxHealth.removeModifier(PENALTY_ID);

        if (penaltyCount > 0) {

            double totalHealthLoss = HEALTH_LOSS * penaltyCount;

            AttributeModifier modifier =
                    new AttributeModifier(
                            PENALTY_ID,
                            -totalHealthLoss,
                            AttributeModifier.Operation.ADD_VALUE
                    );

            maxHealth.addOrReplacePermanentModifier(modifier);
        }

        // Make sure current health doesn't exceed the new maximum.
        float newMaxHealth = (float) maxHealth.getValue();

        if (player.getHealth() > newMaxHealth) {
            player.setHealth(newMaxHealth);
        }
    }
}