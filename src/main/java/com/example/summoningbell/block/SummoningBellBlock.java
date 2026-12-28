package com.example.summoningbell.block;

import com.example.summoningbell.block.entity.SummoningBellBlockEntity;
import com.example.summoningbell.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SummoningBellBlock extends BellBlock {
    private static final long SUMMON_COOLDOWN_TICKS = 20L;
    private static final double NEARBY_HORIZONTAL_RADIUS = 96.0D;
    private static final double NEARBY_VERTICAL_RADIUS = 64.0D;

    private final boolean advanced;

    public SummoningBellBlock(Properties properties, boolean advanced) {
        super(properties);
        this.advanced = advanced;
    }

    public boolean isAdvanced() {
        return this.advanced;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SummoningBellBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlockEntities.SUMMONING_BELL.get(),
                level.isClientSide ? BellBlockEntity::clientTick : BellBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        Direction hitDir = hit.getDirection();
        if (hitDir.getAxis() == Direction.Axis.Y) {
            hitDir = state.getValue(FACING);
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean rang = this.attemptToRing(player, level, pos, hitDir);
        if (rang && player != null) {
            player.awardStat(Stats.BELL_RING);
        }
        return rang ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        Entity owner = projectile.getOwner();
        Player player = owner instanceof Player ? (Player) owner : null;
        Direction hitDir = hit.getDirection();
        if (hitDir.getAxis() == Direction.Axis.Y) {
            Vec3 motion = projectile.getDeltaMovement();
            Direction nearest = Direction.getNearest(motion.x, 0.0D, motion.z);
            hitDir = nearest.getAxis() == Direction.Axis.Y ? state.getValue(FACING) : nearest.getOpposite();
        }
        boolean rang = this.attemptToRing(player, level, hit.getBlockPos(), hitDir);
        if (rang && player != null) {
            player.awardStat(Stats.BELL_RING);
        }
    }

    @Override
    public boolean attemptToRing(@Nullable Entity entity, Level level, BlockPos pos, @Nullable Direction direction) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!level.isClientSide && blockEntity instanceof SummoningBellBlockEntity bellEntity) {
            if (direction == null) {
                direction = level.getBlockState(pos).getValue(FACING);
            }
            bellEntity.onHit(direction);
            float pitch = this.advanced ? 0.85F : 1.0F;
            level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, pitch);
            level.gameEvent(entity, GameEvent.BLOCK_CHANGE, pos);
            this.summonEntities((ServerLevel) level, pos, bellEntity, entity instanceof Player player ? player : null);
            return true;
        }
        return false;
    }

    private void summonEntities(ServerLevel serverLevel, BlockPos bellPos, SummoningBellBlockEntity bellEntity, @Nullable Player player) {
        long gameTime = serverLevel.getGameTime();
        if (gameTime - bellEntity.getLastSummonGameTime() < SUMMON_COOLDOWN_TICKS) {
            return;
        }

        Set<Entity> candidates = new LinkedHashSet<>();

        Raid raid = serverLevel.getRaidAt(bellPos);
        if (raid != null && raid.isActive()) {
            for (Raider raider : raid.getAllRaiders()) {
                if (isSummonableRaider(raider)) {
                    candidates.add(raider);
                }
            }
        }

        if (this.advanced) {
            AABB searchBox = new AABB(bellPos).inflate(NEARBY_HORIZONTAL_RADIUS, NEARBY_VERTICAL_RADIUS, NEARBY_HORIZONTAL_RADIUS);
            List<LivingEntity> nearbyRaiders = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, searchBox, SummoningBellBlock::isSummonableRaider);
            candidates.addAll(nearbyRaiders);
        }

        if (candidates.isEmpty()) {
            if (player != null) {
                String msgKey = this.advanced ? "message.summoningbell.no_raiders" : "message.summoningbell.no_raid";
                player.displayClientMessage(Component.translatable(msgKey), true);
            }
            return;
        }

        bellEntity.setLastSummonGameTime(gameTime);

        Set<Entity> teleportedRoots = new HashSet<>();
        int summonedCount = 0;

        for (Entity target : candidates) {
            if (!target.isAlive() || target.isRemoved()) {
                continue;
            }

            Entity root = target.getRootVehicle();
            if (!teleportedRoots.add(root)) {
                continue;
            }

            Vec3 targetPos = findSafeLandingPos(serverLevel, bellPos, root);

            if (this.advanced) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        root.getX(), root.getY() + root.getBbHeight() * 0.5D, root.getZ(),
                        14, 0.35D, 0.5D, 0.35D, 0.03D);
            } else {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        root.getX(), root.getY() + root.getBbHeight() * 0.5D, root.getZ(),
                        12, 0.35D, 0.5D, 0.35D, 0.04D);
            }
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    root.getX(), root.getY() + root.getBbHeight() * 0.5D, root.getZ(),
                    20, 0.4D, 0.5D, 0.4D, 0.1D);

            root.fallDistance = 0.0F;
            root.teleportTo(targetPos.x, targetPos.y, targetPos.z);

            if (this.advanced) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        targetPos.x, targetPos.y + 0.5D, targetPos.z,
                        16, 0.35D, 0.4D, 0.35D, 0.04D);
            } else {
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        targetPos.x, targetPos.y + 0.5D, targetPos.z,
                        14, 0.35D, 0.4D, 0.35D, 0.05D);
            }

            summonedCount += highlightRaiders(root);
        }

        if (summonedCount > 0) {
            serverLevel.playSound(null, bellPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.2F, this.advanced ? 0.85F : 1.0F);
            serverLevel.playSound(null, bellPos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.5F, this.advanced ? 0.8F : 1.0F);
            if (player != null) {
                String msgKey = this.advanced ? "message.summoningbell.summoned_advanced" : "message.summoningbell.summoned";
                player.displayClientMessage(Component.translatable(msgKey, summonedCount), true);
            }
        }
    }

    private static boolean isSummonableRaider(@Nullable Entity entity) {
        if (entity == null || !entity.isAlive() || entity.isRemoved()) {
            return false;
        }
        if (entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) {
            return false;
        }
        return entity instanceof Raider || entity.getType().is(EntityTypeTags.RAIDERS);
    }

    private static int highlightRaiders(Entity root) {
        int count = 0;
        if (isSummonableRaider(root) && root instanceof LivingEntity livingRoot) {
            livingRoot.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
            count++;
        }
        for (Entity passenger : root.getIndirectPassengers()) {
            if (isSummonableRaider(passenger) && passenger instanceof LivingEntity livingPassenger) {
                livingPassenger.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                count++;
            } else if (passenger instanceof LivingEntity living && living.isAlive()) {
                living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
            }
        }
        return count;
    }

    private static Vec3 findSafeLandingPos(ServerLevel level, BlockPos bellPos, Entity entity) {
        int[] radii = {2, 3, 1, 4, 5};
        int[] yOffsets = {0, -1, 1, -2, 2, 3};

        for (int r : radii) {
            for (int dy : yOffsets) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.abs(dx) != r && Math.abs(dz) != r) {
                            continue;
                        }
                        BlockPos candidate = bellPos.offset(dx, dy, dz);
                        BlockPos below = candidate.below();
                        if (!level.getBlockState(below).isSolidRender(level, below)
                                && !level.getBlockState(below).isRedstoneConductor(level, below)) {
                            continue;
                        }
                        Vec3 center = Vec3.atBottomCenterOf(candidate);
                        AABB box = entity.getDimensions(entity.getPose()).makeBoundingBox(center);
                        if (level.noCollision(entity, box)) {
                            return center;
                        }
                    }
                }
            }
        }

        // Fallback for tight trap rooms around the bell
        for (int dy = -2; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos candidate = bellPos.offset(dx, dy, dz);
                    Vec3 center = Vec3.atBottomCenterOf(candidate);
                    AABB box = entity.getDimensions(entity.getPose()).makeBoundingBox(center);
                    if (level.noCollision(entity, box)) {
                        return center;
                    }
                }
            }
        }

        return Vec3.atBottomCenterOf(bellPos.below());
    }
}
