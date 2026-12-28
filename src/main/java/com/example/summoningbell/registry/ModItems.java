package com.example.summoningbell.registry;

import com.example.summoningbell.SummoningBellMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SummoningBellMod.MODID);

    public static final RegistryObject<Item> SUMMONING_BELL = ITEMS.register("summoning_bell",
            () -> new BlockItem(ModBlocks.SUMMONING_BELL.get(), new Item.Properties().rarity(Rarity.UNCOMMON)) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.summoningbell.summoning_bell")
                            .withStyle(ChatFormatting.GOLD));
                    super.appendHoverText(stack, level, tooltip, flag);
                }
            });

    public static final RegistryObject<Item> ADVANCED_SUMMONING_BELL = ITEMS.register("advanced_summoning_bell",
            () -> new BlockItem(ModBlocks.ADVANCED_SUMMONING_BELL.get(), new Item.Properties().rarity(Rarity.RARE)) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.summoningbell.advanced_summoning_bell")
                            .withStyle(ChatFormatting.DARK_AQUA));
                    super.appendHoverText(stack, level, tooltip, flag);
                }
            });
}
