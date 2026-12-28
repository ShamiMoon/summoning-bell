package com.example.summoningbell.registry;

import com.example.summoningbell.SummoningBellMod;
import com.example.summoningbell.block.entity.SummoningBellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SummoningBellMod.MODID);

    public static final RegistryObject<BlockEntityType<SummoningBellBlockEntity>> SUMMONING_BELL =
            BLOCK_ENTITIES.register("summoning_bell",
                    () -> BlockEntityType.Builder.of(
                            SummoningBellBlockEntity::new,
                            ModBlocks.SUMMONING_BELL.get(),
                            ModBlocks.ADVANCED_SUMMONING_BELL.get()
                    ).build(null));
}
