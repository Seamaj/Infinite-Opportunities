package com.james.inf;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.rmi.registry.Registry;
import java.util.Random;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys.Client;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Rotations;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.PoisonMobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;

public class RaveEffect extends MobEffect {
    private static final Random random = new Random();
    
    private static Vec3 randomVec;
    private static int chosenAction;
    private static int length;
    private static Object value;

    private static int x;
    private static int y;
    private static int z;
    private static int chosenItem;
    private static int chosenMob;
    private static int chosenEffect;
    private static double duration;
    private static int amplifier;
    private static int chosenBlock;
    private static boolean searching;
    private static Field[] Mobs;
    private static Field[] AllBlocks;
    private static Field[] Effects;
    private static Field[] damageTypes;
    private static Field[] InfEffects;
    private static Field[] Items;
    private static int tick;
    private static int randomSlot;
    

    protected RaveEffect() {
        super(MobEffectCategory.NEUTRAL, random.nextInt(0xFFFFFF) + 0xFF000000); // Color code for the effect. Is Randomly determined.
    }
    @Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		// In our case, we just make it return true so that it applies the effect every tick
		return true;
	}
    // Called when the effect is applied.
	@Override
	public boolean applyEffectTick(ServerLevel world, LivingEntity entity, int amplifier) {
        if (world.isClientSide()) {
            //System.out.println("In Clientside ;-;");
            return true;
        }
        
        chosenAction = random.nextInt(0, 86); 
        // Set the x y z of the entity to random coordinates within 10 blocks of its current position.
        x = (int) (entity.getX() + random.nextGaussian(0, 4));
        y = (int) (entity.getY() + random.nextGaussian(2, 4));
        z = (int) (entity.getZ() + random.nextGaussian(0, 4));
        BlockPos blockPos = new BlockPos(x, y, z);
        if (chosenAction <= 10) {
            //System.out.println("Applying motion action");
            randomVec = new Vec3(random.nextGaussian(0, 1.5), random.nextGaussian(0, 1.5), random.nextGaussian(0, 1.5));
            SetPlayerMotionS2CPayload payload = new SetPlayerMotionS2CPayload(randomVec, entity.getDeltaMovement());
            ServerPlayNetworking.send((ServerPlayer) entity, payload);
        } else if (10 < chosenAction && chosenAction <= 20) {
            //System.out.println("Giving item action");
            Field[] Items = Items.class.getDeclaredFields();
            chosenItem = random.nextInt(Items.length);
            length = 0;
            for (Field item : Items) {
                if (Modifier.isStatic(item.getModifiers())) {
                    try {
                        value = item.get(null); 
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (length == chosenItem) {
                        //System.out.println("item: " + value + " length: " + length);
                        if (value instanceof  Item) {
                            ((Player) entity).getInventory().add(new ItemStack((Item) value, random.nextInt(1, 65)));
                            break;
                        } else {
                            chosenItem += 1;
                        }
                    }
                    length += 1;
                }
            }
        } else if (20 < chosenAction && chosenAction <= 30) {
            //System.out.println("Summoning mob action");
            // Summons a random mob.
            Mobs = EntityType.class.getDeclaredFields();
            chosenMob = random.nextInt(158);
            length = 0;
            for (Field mob : Mobs) {
                if (Modifier.isPublic(mob.getModifiers())) {
                    if (Modifier.isStatic(mob.getModifiers())) {
                        try {
                            value = mob.get(null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (length == chosenMob) {
                            //System.out.println("mob: " + value + " length: " + length);

                            if (value instanceof  EntityType) {
                                searching = true;
                                while (searching) {
                                    tick += 1;
                                    x = (int) (entity.getX() + random.nextGaussian(0, 4));
                                    y = (int) (entity.getY() + random.nextGaussian(2, 4));
                                    z = (int) (entity.getZ() + random.nextGaussian(0, 4));
                                    blockPos = new BlockPos(x, y, z);
                                    if (world.getBlockState(blockPos).is(Blocks.AIR) || tick > 150) {
                                        searching = false;
                                        //System.out.println("Found air at " + blockPos);
                                        tick = 0;
                                    }
                                }
                                if (world.getBlockState(blockPos).is(Blocks.AIR)) {
                                    ((EntityType) value).spawn(world, blockPos, EntitySpawnReason.MOB_SUMMONED);
                                }
                                break;
                            } else {
                                chosenMob += 1;
                            }
                        }
                        length += 1;
                    }
                }
            }
        } else if (30 < chosenAction && chosenAction <= 40) {   
            //System.out.println("Applying status effect action");
            Effects = MobEffects.class.getDeclaredFields();
            chosenEffect = random.nextInt(40);
            duration = random.nextGaussian(1500, 1450);
            amplifier = random.nextInt(0, 3);
            length = 0;
            for (Field effect : Effects) {
                if (Modifier.isPublic(effect.getModifiers())) {
                    if (Modifier.isStatic(effect.getModifiers())) {
                        try {
                            value = effect.get(null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (length == chosenEffect) {
                            //System.out.println("mob: " + value + " length: " + length);
                            MobEffectInstance mobEffectInstance = new MobEffectInstance((Holder<MobEffect>) value, (int) duration, amplifier);
                            entity.addEffect(mobEffectInstance);
                            break;
                        }
                        length += 1;
                    }
                }
            }
        } else if (40 < chosenAction && chosenAction <= 50) {
            //System.out.println("Changing block action");
            AllBlocks = Blocks.class.getDeclaredFields();
            chosenBlock = random.nextInt(AllBlocks.length);
            length = 0;
            for (Field block : AllBlocks) {
                if (Modifier.isPublic(block.getModifiers())) {
                    if (Modifier.isStatic(block.getModifiers())) {
                        try {
                            value = block.get(null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (length == chosenBlock) {
                            if (value instanceof Block) {
                                searching = true;
                                while (searching) {
                                    tick += 1;
                                    x = (int) (entity.getX() + random.nextGaussian(0, 10));
                                    y = (int) (entity.getY() + random.nextGaussian(3, 10));
                                    z = (int) (entity.getZ() + random.nextGaussian(0, 10));
                                    blockPos = new BlockPos(x, y, z);
                                    if (world.getBlockState(blockPos).is(Blocks.AIR) || tick > 150) {
                                        //System.out.println("Found air at " + blockPos);
                                        tick = 0;
                                        searching = false;
                                    }
                                }
                                //System.out.println("block: " + value + " length: " + length);
                                world.setBlockAndUpdate(blockPos, ((Block) value).defaultBlockState());
                                break;
                            } else {
                                chosenBlock += 1;
                            }
                        }
                        length += 1;
                    }
                }
            }
        } else if (50 < chosenAction && chosenAction <= 55) {
            //System.out.println("Teleporting action");
            // Teleport the player to the random coordinates determined earlier.
            searching = true;
            while (searching) {
                tick += 1;
                x = (int) (entity.getX() + random.nextGaussian(0, 10));
                y = (int) (entity.getY() + random.nextGaussian(3, 10));
                z = (int) (entity.getZ() + random.nextGaussian(0, 10));
                blockPos = new BlockPos(x, y, z);
                if (world.getBlockState(blockPos).is(Blocks.AIR) || tick > 150) {
                    //System.out.println("Found air at " + blockPos);
                    tick = 0;
                    searching = false;
                }
            }
            entity.teleportTo(x, y, z);
        } else if (56 < chosenAction && chosenAction <= 60) {
            //System.out.println("Damaging action");
            // Damage the player with a random damage type for a random amount of damage between 1 and 20.
            DamageSources damageSources = world.damageSources();
            damageTypes = DamageType.class.getDeclaredFields();
            int chosenDamageType = random.nextInt(damageTypes.length);
            length = 0;
            for (Field damage : damageTypes) {
                if (Modifier.isPublic(damage.getModifiers())) {
                    if (Modifier.isStatic(damage.getModifiers())) {
                        try {
                            value = damage.get(null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (length == chosenDamageType) {
                            if (value instanceof DamageType) {
                                //System.out.println("damagesource: " + value + " length: " + length);
                                entity.hurtServer(world, (DamageSource) value, random.nextInt(1, 21));
                                break;
                            } else {
                                chosenMob += 1;
                            }
                        }
                        length += 1;
                    }
                }
            }
            
        } else if (60 < chosenAction && chosenAction <= 70) {
                //System.out.println("Removing item action");
                // Removes one random item form the player's inventory.
                if (entity instanceof Player) {
                    Player player = (Player) entity;
                    
                    searching = true;
                    while (searching) {
                        tick += 1;
                        randomSlot = random.nextInt(player.getInventory().getContainerSize());
                        if (!player.getInventory().getItem(randomSlot).isEmpty() || tick > 100) {
                            //System.out.println("Found item in slot " + randomSlot);
                            tick = 0;
                            searching = false;
                        }
                    }   
                    player.getInventory().removeItem(randomSlot, random.nextInt(1, 65));
                    //System.out.println("Removed item from slot " + randomSlot);
                }
        } else if (70 < chosenAction && chosenAction <= 80) {
            //System.out.println("Removing block action");
            // Removes one random block from the world at the specified coordinates.
            searching = true;
            while (searching) {
                tick += 1;
                x = (int) (entity.getX() + random.nextGaussian(0, 4));
                y = (int) (entity.getY() + random.nextGaussian(2, 4));
                z = (int) (entity.getZ() + random.nextGaussian(0, 4));
                blockPos = new BlockPos(x, y, z);
                if (!world.getBlockState(blockPos).is(Blocks.AIR) || tick > 150) {
                    //System.out.println("Found block at " + blockPos);
                    searching = false;
                }
            }
            world.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());
            //System.out.println("Removed block at " + blockPos);
        } else if (80 < chosenAction && chosenAction <= 85) {
            // Give them a custom Mob Effect
            InfEffects = InfEffects.class.getDeclaredFields();
            chosenEffect = random.nextInt(InfEffects.length);
            duration = random.nextGaussian(1500, 1450);
            amplifier = random.nextInt(0, 10);
            length = 0;
            for (Field effect : InfEffects) {
                if (Modifier.isPublic(effect.getModifiers())) {
                    if (Modifier.isStatic(effect.getModifiers())) {
                        try {
                            value = effect.get(null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (length == chosenEffect) {
                            //System.out.println("mob effect: " + value + " length: " + length);
                            MobEffectInstance mobEffectInstance = new MobEffectInstance((Holder<MobEffect>) value, (int) duration, amplifier);
                            entity.addEffect(mobEffectInstance);
                            break;
                        }
                        length += 1;
                    }
                }
            }
        } else {
            //System.out.println("Empty action " + chosenAction);
            
        }
		return super.applyEffectTick(world, entity, amplifier);
	}

}
