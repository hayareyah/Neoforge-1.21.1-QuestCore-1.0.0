
package com.hayareyah.questcore;

import com.natamus.collective.functions.WorldFunctions;
import com.serilum.dailyquests.config.ConfigHandler;
import com.serilum.dailyquests.data.Variables;
import com.serilum.dailyquests.quests.object.PlayerDataObject;
import com.serilum.dailyquests.quests.object.QuestObject;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.UUID;

public class DailyQuestIntegration {

    private static int lastWorldTime = -1;

    public static int getWorldTime(ServerLevel level) {
        return WorldFunctions.getWorldTime(level);
    }

    public static int getLastWorldTime() {
        return lastWorldTime;
    }

    public static void setLastWorldTime(int time) {
        lastWorldTime = time;
    }

    public static void resetTimer() {
        lastWorldTime = -1;
    }

    public static boolean passedDailyReset(
            int previousWorldTime,
            int worldTime
    ) {
        // Same calculation used by Daily Quests 5.1.
        int questGenerateTime =
                ConfigHandler.newQuestGenerateTimeInTicks + 1;

        if (worldTime > previousWorldTime) {
            return previousWorldTime < questGenerateTime
                    && questGenerateTime <= worldTime;
        }

        return questGenerateTime > previousWorldTime
                || questGenerateTime <= worldTime;
    }

    public static boolean hasUnfinishedQuests(ServerPlayer player) {
        UUID uuid = player.getUUID();

        if (!Variables.playerQuestDataMap.containsKey(uuid)) {
            return false;
        }

        // Do not punish players who are still viewing the introduction.
        PlayerDataObject playerData =
                Variables.playerDataMap.get(uuid);

        if (playerData != null && playerData.isShowingIntroduction()) {
            return false;
        }

        LinkedHashMap<?, QuestObject> quests =
                Variables.playerQuestDataMap.get(uuid);

        if (quests == null || quests.isEmpty()) {
            return false;
        }

        for (QuestObject quest : quests.values()) {

            if (quest == null) {
                continue;
            }

            if (!quest.isCompleted()) {
                return true;
            }
        }

        return false;
    }
}