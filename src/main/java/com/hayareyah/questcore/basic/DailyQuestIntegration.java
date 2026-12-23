
package com.hayareyah.questcore.basic;

import com.natamus.collective_common_neoforge.functions.WorldFunctions;
import com.serilum.dailyquests_common_neoforge.config.ConfigHandler;
import com.serilum.dailyquests_common_neoforge.data.Variables;
import com.serilum.dailyquests_common_neoforge.quests.object.QuestObject;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

public class DailyQuestIntegration {

    private static int lastWorldTime = -1;

    public static void resetTimer() {
        lastWorldTime = -1;
    }

    public static int getWorldTime(ServerLevel level) {
        return WorldFunctions.getWorldTime(level);
    }

    public static int getLastWorldTime() {
        return lastWorldTime;
    }

    public static void setLastWorldTime(int time) {
        lastWorldTime = time;
    }

    public static boolean passedDailyReset(int previousTime, int worldTime) {
        int resetTime = ConfigHandler.newQuestGenerateTimeInTicks + 1;

        if (previousTime < 0) {
            return false;
        }

        if (worldTime > previousTime) {
            return previousTime < resetTime && resetTime <= worldTime;
        }

        return resetTime > previousTime || resetTime <= worldTime;
    }

    public static boolean hasUnfinishedQuests(ServerPlayer player) {
        UUID uuid = player.getUUID();

        if (!Variables.playerQuestDataMap.containsKey(uuid)) {
            return false;
        }

        for (QuestObject quest :
                Variables.playerQuestDataMap.get(uuid).values()) {

            if (quest != null && !quest.isCompleted()) {
                return true;
            }
        }

        return false;
    }

    public static boolean shouldKillPlayer(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return false;
        }
        return player.isAlive()
                && player.getHealth() <= 4.0F
                && hasUnfinishedQuests(player);
    }
    }