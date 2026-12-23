
package com.hayareyah.questcore.misc;

import com.hayareyah.questcore.basic.QuestCoreMod;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(QuestCoreMod.MOD_ID);

    public static final DeferredItem<Item> SPECTRAL_TOKEN =
            ITEMS.register("spectral_token",
                    () -> new SpectralTokenItem(
                            new Item.Properties().stacksTo(16)
                    ));
}