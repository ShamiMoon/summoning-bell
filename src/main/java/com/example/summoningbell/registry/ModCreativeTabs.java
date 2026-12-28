package com.example.summoningbell.registry;

import com.example.summoningbell.SummoningBellMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SummoningBellMod.MODID);

    public static final RegistryObject<CreativeModeTab> SUMMONING_BELL_TAB =
            CREATIVE_MODE_TABS.register("summoningbell_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.summoningbell_tab"))
                    .icon(() -> new ItemStack(ModItems.ADVANCED_SUMMONING_BELL.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SUMMONING_BELL.get());
                        output.accept(ModItems.ADVANCED_SUMMONING_BELL.get());
                    })
                    .build());

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS
                || event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModItems.SUMMONING_BELL);
            event.accept(ModItems.ADVANCED_SUMMONING_BELL);
        }
    }
}
