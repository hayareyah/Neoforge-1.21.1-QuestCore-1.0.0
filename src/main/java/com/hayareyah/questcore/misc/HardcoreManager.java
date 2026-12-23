
package com.hayareyah.questcore.misc;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.storage.PrimaryLevelData;

import java.lang.reflect.Field;

public class HardcoreManager {
    public static void enableHardcore(MinecraftServer server) {
        try {
            if (!(server.getWorldData() instanceof PrimaryLevelData data)) {
                throw new IllegalStateException(
                        "Unexpected world data implementation."
                );
            }

            LevelSettings oldSettings = data.getLevelSettings();

            if (!oldSettings.hardcore()) {

                LevelSettings hardcoreSettings =
                        new LevelSettings(
                                oldSettings.levelName(),
                                oldSettings.gameType(),
                                true,
                                Difficulty.HARD,
                                oldSettings.allowCommands(),
                                oldSettings.gameRules(),
                                oldSettings.getDataConfiguration(),
                                oldSettings.getLifecycle()
                        );

                Field settingsField =
                        PrimaryLevelData.class.getDeclaredField("settings");

                settingsField.setAccessible(true);
                settingsField.set(data, hardcoreSettings);
            }

            data.setDifficulty(Difficulty.HARD);
            data.setDifficultyLocked(true);

            if (!server.getWorldData().isHardcore()) {
                throw new IllegalStateException(
                        "Hardcore mode could not be enabled."
                );
            }

            System.out.println(
                    "[QuestCore] Hardcore mode successfully enabled!"
            );

        } catch (ReflectiveOperationException exception) {

            throw new RuntimeException(
                    "[QuestCore] Failed to enable Hardcore mode!",
                    exception
            );
        }
    }
}