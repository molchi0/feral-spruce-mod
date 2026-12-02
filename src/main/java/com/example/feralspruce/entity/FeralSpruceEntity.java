package com.example.feralspruce.entity;

import com.example.feralspruce.FeralSpruceMod;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FeralSpruceEntity extends Monster {
    private static final EntityDataAccessor<Boolean> SECOND_PHASE =
            SynchedEntityData.defineId(FeralSpruceEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.feralspruce.feral_spruce"),
            BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.NOTCHED_10
    );

    private int needleCooldown = 100;
    private int needleBarrageTicks = 0;
    private int summonCooldown = 140;

    public FeralSpruceEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 150;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0)
                .add(Attributes.MOVEMENT_SPEED, 0.17)
                .add(Attributes.ATTACK_DAMAGE, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ARMOR, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SECOND_PHASE, false);
    }

    public boolean isSecondPhase() {
        return this.entityData.get(SECOND_PHASE);
    }

    public void setSecondPhase(boolean secondPhase) {
        this.entityData.set(SECOND_PHASE, secondPhase);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 32.0f));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);

        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());

        if (!this.isSecondPhase() && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.setSecondPhase(true);
            this.bossEvent.setColor(BossEvent.BossBarColor.RED);
            this.playSound(SoundEvents.WITHER_SPAWN, 1.2f, 1.3f);
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1.5, this.getZ(),
                    60, 1.2, 1.5, 1.2, 0.1);
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.needleBarrageTicks = 0;
            return;
        }

        // Needle barrage for 3.5 seconds (70 ticks); less frequent in phase 2
        if (this.needleBarrageTicks > 0) {
            this.needleBarrageTicks--;
            if (this.needleBarrageTicks % 2 == 0) {
                shootPineNeedles(level, target);
            }
        } else {
            this.needleCooldown--;
            if (this.needleCooldown <= 0 && this.hasLineOfSight(target)) {
                this.needleBarrageTicks = 70;
                this.needleCooldown = this.isSecondPhase() ? 220 : 130;
            }
        }

        // Phase 2 attack: summon 3 to 6 Cursed Ornaments
        if (this.isSecondPhase()) {
            this.summonCooldown--;
            if (this.summonCooldown <= 0) {
                summonCursedOrnaments(level);
                this.summonCooldown = 260;
            }
        }
    }

    private void shootPineNeedles(ServerLevel level, LivingEntity target) {
        Vec3 startPos = this.position().add(0, this.getBbHeight() * 0.65, 0);
        Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
        Vec3 dir = targetPos.subtract(startPos).normalize();

        for (int i = 0; i < 2; i++) {
            PineNeedleEntity needle = new PineNeedleEntity(FeralSpruceMod.PINE_NEEDLE, level);
            needle.setOwner(this);
            needle.setPos(startPos.x, startPos.y, startPos.z);
            needle.shoot(dir.x, dir.y, dir.z, 1.45f, 9.0f);
            level.addFreshEntity(needle);
        }
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 0.5f, 1.6f + this.random.nextFloat() * 0.4f);
    }

    private void summonCursedOrnaments(ServerLevel level) {
        int count = 3 + this.random.nextInt(4); // 3 to 6
        this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 0.8f);

        for (int i = 0; i < count; i++) {
            CursedOrnamentEntity ornament = new CursedOrnamentEntity(FeralSpruceMod.CURSED_ORNAMENT, level);
            double angle = (2 * Math.PI / count) * i;
            double spawnX = this.getX() + Math.cos(angle) * 1.8;
            double spawnZ = this.getZ() + Math.sin(angle) * 1.8;

            ornament.snapTo(spawnX, this.getY() + 0.5, spawnZ, this.random.nextFloat() * 360f, 0f);
            ornament.randomizeColor();
            ornament.setTarget(this.getTarget());
            level.addFreshEntity(ornament);

            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, spawnX, this.getY() + 0.5, spawnZ,
                    8, 0.3, 0.3, 0.3, 0.05);
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && this.isSecondPhase() && target instanceof LivingEntity livingTarget) {
            livingTarget.setTicksFrozen(Math.min(livingTarget.getTicksFrozen() + 140, 300));
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1.0, target.getZ(),
                    20, 0.4, 0.5, 0.4, 0.05);
        }
        return hit;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.bossEvent.removeAllPlayers();
    }
}
