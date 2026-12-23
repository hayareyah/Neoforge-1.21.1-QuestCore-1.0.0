
package com.hayareyah.questcore.basic;

import net.neoforged.neoforge.common.ModConfigSpec;

public class QuestCoreConfig {
    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue HEALTH_LOSS;
    public static final ModConfigSpec.DoubleValue MINIMUM_MAX_HEALTH;

    public static final ModConfigSpec.DoubleValue RESTORE_HEALTH;
    public static final ModConfigSpec.BooleanValue AUTO_HARDCORE;

    static {

        BUILDER.push("daily_quest_penalties");

        HEALTH_LOSS = BUILDER
                .comment("Maximum health lost per failed daily quest cycle.")
                .translation("questcore.configuration.health_loss")
                .defineInRange("healthLoss", 4.0D, 0.0D, 40.0D);

        MINIMUM_MAX_HEALTH = BUILDER
                .comment("Maximum health threshold at which the player is doomed.")
                .translation("questcore.configuration.minimum_max_health")
                .defineInRange("minimumMaxHealth", 4.0D, 0.0D, 40.0D);

        BUILDER.pop();

        BUILDER.push("daily_quest_misc");

        RESTORE_HEALTH = BUILDER
                .comment("Maximum health restored using Spectral Token.")
                .translation("questcore.configuration.restore_health")
                .defineInRange("restoreHealth", 4.0D, 0.0D, 40.0D);

        AUTO_HARDCORE = BUILDER
                .comment("Automatically set game mode to hardcore.")
                .translation("questcore.configuration.auto_hardcore")
                .define("autoHardcore", true);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();
}