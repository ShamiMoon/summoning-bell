package com.example.summoningbell.client;

import com.example.summoningbell.SummoningBellMod;
import com.example.summoningbell.block.entity.SummoningBellBlockEntity;
import com.example.summoningbell.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SummoningBellRenderer implements BlockEntityRenderer<SummoningBellBlockEntity> {
    public static final Material BASIC_BELL_MATERIAL = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation(SummoningBellMod.MODID, "entity/bell/summoning_bell_body")
    );

    public static final Material ADVANCED_BELL_MATERIAL = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation(SummoningBellMod.MODID, "entity/bell/advanced_summoning_bell_body")
    );

    private final ModelPart bellBody;

    public SummoningBellRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(ModelLayers.BELL);
        this.bellBody = root.getChild("bell_body");
    }

    @Override
    public void render(SummoningBellBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        float swingTime = (float) blockEntity.ticks + partialTick;
        float xRot = 0.0F;
        float zRot = 0.0F;

        if (blockEntity.shaking) {
            float angle = Mth.sin(swingTime / (float) Math.PI) / (4.0F + swingTime / 3.0F);
            if (blockEntity.clickDirection == Direction.NORTH) {
                xRot = -angle;
            } else if (blockEntity.clickDirection == Direction.SOUTH) {
                xRot = angle;
            } else if (blockEntity.clickDirection == Direction.EAST) {
                zRot = -angle;
            } else if (blockEntity.clickDirection == Direction.WEST) {
                zRot = angle;
            }
        }

        this.bellBody.xRot = xRot;
        this.bellBody.zRot = zRot;

        Material material = blockEntity.getBlockState().is(ModBlocks.ADVANCED_SUMMONING_BELL.get())
                ? ADVANCED_BELL_MATERIAL
                : BASIC_BELL_MATERIAL;
        VertexConsumer vertexConsumer = material.buffer(bufferSource, RenderType::entitySolid);
        this.bellBody.render(poseStack, vertexConsumer, packedLight, packedOverlay);
    }
}
