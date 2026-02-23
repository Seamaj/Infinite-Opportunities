package com.james.inf.entity.custom;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;

public class AmongUs extends Monster {
    @Nullable
    private AmongUs.AmongUsWakeUpFriendsGoal friendsGoal;
	public AnimationState idleState = new AnimationState();
	public AnimationState walkState = new AnimationState();
	private int idleTimeout = 0;

    public AmongUs(EntityType<? extends AmongUs> entityType, Level level) {
		super(entityType, level);
	}
    @Override
	protected void registerGoals() {
		this.friendsGoal = new AmongUs.AmongUsWakeUpFriendsGoal(this);
		this.goalSelector.addGoal(10, new FloatGoal(this));
		this.goalSelector.addGoal(10, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
		this.goalSelector.addGoal(1, this.friendsGoal);
		this.goalSelector.addGoal(40, new MeleeAttackGoal(this, 1.0, false));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(20, new NearestAttackableTargetGoal(this, Player.class, true));
	}

    public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.55).add(Attributes.ATTACK_DAMAGE, 1.0);
	}

    @Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.EVENTS;
	}

    @Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SILVERFISH_AMBIENT;
	}
    @Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.SILVERFISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SILVERFISH_DEATH;
	}
    @Override
	protected void playStepSound(BlockPos blockPos, BlockState blockState) {
		this.playSound(SoundEvents.SILVERFISH_STEP, 0.15F, 1.0F);
	}
    @Override
	public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float f) {
		if (this.isInvulnerableTo(serverLevel, damageSource)) {
			return false;
		} else {
			if ((damageSource.getEntity() != null || damageSource.is(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH)) && this.friendsGoal != null) {
				this.friendsGoal.notifyHurt();
			}

			return super.hurtServer(serverLevel, damageSource, f);
		}
	}

	private void setupAnimation() {
		if (this.idleTimeout <= 0) {
			this.idleTimeout = 22;
			this.idleState.start(this.tickCount);
			System.out.println("Idle animation started: " + this.tickCount);
			
		} else {
			this.idleTimeout--;
		}
	}

    @Override
	public void tick() {
		
		this.yBodyRot = this.getYRot();
		super.tick();
		if (this.level().isClientSide()){
			this.idleState.startIfStopped(this.tickCount);
			this.setupAnimation();
			this.updateWalkAnimation(this.tickCount);
		}
	}
    @Override
	public void setYBodyRot(float f) {
		this.setYRot(f);
		super.setYBodyRot(f);
	}
    @Override
	public float getWalkTargetValue(BlockPos blockPos, LevelReader levelReader) {
		return InfestedBlock.isCompatibleHostBlock(levelReader.getBlockState(blockPos.below())) ? 10.0F : super.getWalkTargetValue(blockPos, levelReader);
	}

    public static boolean checkAmongUsSpawnRules(
		EntityType<AmongUs> entityType, LevelAccessor levelAccessor, EntitySpawnReason entitySpawnReason, BlockPos blockPos, RandomSource randomSource
	) {
		if (!checkAnyLightMonsterSpawnRules(entityType, levelAccessor, entitySpawnReason, blockPos, randomSource)) {
			return false;
		} else if (EntitySpawnReason.isSpawner(entitySpawnReason)) {
			return true;
		} else {
			Player player = levelAccessor.getNearestPlayer(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 5.0, true);
			return player == null;
		}
	}
    static class AmongUsWakeUpFriendsGoal extends Goal {
		private final AmongUs amongUs;
		private int lookForFriends;

		public AmongUsWakeUpFriendsGoal(AmongUs amongUs) {
			this.amongUs = amongUs;
		}

		public void notifyHurt() {
			if (this.lookForFriends == 0) {
				this.lookForFriends = this.adjustedTickDelay(20);
			}
		}

		@Override
		public boolean canUse() {
			return this.lookForFriends > 0;
		}

		@Override
		public void tick() {
			this.lookForFriends--;
			if (this.lookForFriends <= 0) {
				Level level = this.amongUs.level();
				RandomSource randomSource = this.amongUs.getRandom();
				BlockPos blockPos = this.amongUs.blockPosition();

				for (int i = 0; i <= 5 && i >= -5; i = (i <= 0 ? 1 : 0) - i) {
					for (int j = 0; j <= 10 && j >= -10; j = (j <= 0 ? 1 : 0) - j) {
						for (int k = 0; k <= 10 && k >= -10; k = (k <= 0 ? 1 : 0) - k) {
							BlockPos blockPos2 = blockPos.offset(j, i, k);
							BlockState blockState = level.getBlockState(blockPos2);
							Block block = blockState.getBlock();
							if (block instanceof Block) {
								if (getServerLevel(level).getGameRules().get(GameRules.MOB_GRIEFING)) {
									level.destroyBlock(blockPos2, true, this.amongUs);
								} else {
									//level.setBlock(blockPos2, ((InfestedBlock)block).hostStateByInfested(level.getBlockState(blockPos2)), 3);
								}

								if (randomSource.nextBoolean()) {
									return;
								}
							}
						}
					}
				}
			}
		}
	}
}

