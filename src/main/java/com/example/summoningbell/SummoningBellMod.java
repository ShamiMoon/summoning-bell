package com.example.summoningbell;

import com.example.summoningbell.registry.ModBlockEntities;
import com.example.summoningbell.registry.ModBlocks;
import com.example.summoningbell.registry.ModCreativeTabs;
import com.example.summoningbell.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SummoningBellMod.MODID)
public class SummoningBellMod {
    public static final String MODID = "summoningbell";

    public SummoningBellMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(ModCreativeTabs::addCreative);
    }
}
