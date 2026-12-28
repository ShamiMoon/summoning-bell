package com.example.summoningbell.registry;

import com.example.summoningbell.SummoningBellMod;
import com.example.summoningbell.block.SummoningBellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, SummoningBellMod.MODID);

    public static final RegistryObject<Block> SUMMONING_BELL = BLOCKS.register("summoning_bell",
            () -> new SummoningBellBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.ANVIL)
                    .noOcclusion(), false));

    public static final RegistryObject<Block> ADVANCED_SUMMONING_BELL = BLOCKS.register("advanced_summoning_bell",
            () -> new SummoningBellBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.ANVIL)
                    .noOcclusion(), true));
}
