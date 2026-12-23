
package com.hayareyah.questcore.misc;

import com.hayareyah.questcore.basic.QuestCoreConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class SpectralTokenItem extends Item {

    public SpectralTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 8;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        player.startUsingItem(hand);

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(
            ItemStack stack,
            Level level,
            LivingEntity entity
    ) {
        if (!level.isClientSide && entity instanceof Player player) {
            AttributeInstance maxHealth =
                    player.getAttribute(Attributes.MAX_HEALTH);

            double baseMaxHealth = maxHealth.getBaseValue() + QuestCoreConfig.RESTORE_HEALTH.get();

            maxHealth.setBaseValue(baseMaxHealth);
            stack.shrink(1);
        }

        return stack;
    }
}
