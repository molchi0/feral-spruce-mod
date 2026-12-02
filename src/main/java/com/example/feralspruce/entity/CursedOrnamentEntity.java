package com.example.feralspruce.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class CursedOrnamentEntity extends Monster {
    private static final EntityDataAccessor<Integer> COLOR_ID =
            SynchedEntityData.defineId(CursedOrnamentEntity.class, EntityDataSerializers.INT);

    public CursedOrnamentEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)      // One hit HP
                .add(Attributes.MOVEMENT_SPEED, 0.42) // Fast movement
                .add(Attributes.ATTACK_DAMAGE, 6.0)   // Medium damage (3 hearts)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(COLOR_ID, DyeColor.RED.getId());
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(COLOR_ID));
    }

    public void setColor(DyeColor color) {
        this.entityData.set(COLOR_ID, color.getId());
    }

    public void randomizeColor() {
        DyeColor[] colors = DyeColor.values();
        this.setColor(colors[this.random.nextInt(colors.length)]);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit) {
            this.playSound(SoundEvents.GLASS_BREAK, 1.2f, 1.4f);
            level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + 0.3, this.getZ(),
                    15, 0.2, 0.2, 0.2, 0.1);
            this.discard();
        }
        return hit;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                  EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        randomizeColor();
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("Color", (byte) this.getColor().getId());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getByte("Color").ifPresent(colorByte -> this.setColor(DyeColor.byId(colorByte)));
    }
}
