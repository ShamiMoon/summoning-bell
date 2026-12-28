package com.example.summoningbell.block.entity;

import com.example.summoningbell.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SummoningBellBlockEntity extends BellBlockEntity {
    private long lastSummonGameTime = -100L;

    public SummoningBellBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.SUMMONING_BELL.get();
    }

    public long getLastSummonGameTime() {
        return this.lastSummonGameTime;
    }

    public void setLastSummonGameTime(long gameTime) {
        this.lastSummonGameTime = gameTime;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("LastSummonGameTime", this.lastSummonGameTime);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("LastSummonGameTime")) {
            this.lastSummonGameTime = tag.getLong("LastSummonGameTime");
        }
    }
}
