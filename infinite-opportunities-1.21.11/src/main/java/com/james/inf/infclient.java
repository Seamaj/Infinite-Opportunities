package com.james.inf;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Random;

import com.james.inf.entity.ModEntities;
import com.james.inf.entity.custom.AmongModel;
import com.james.inf.entity.custom.AmongRenderer;
import com.mojang.authlib.minecraft.client.MinecraftClient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class infclient implements ClientModInitializer {
    private static boolean isOn = false;
    private static boolean wasOn = false;
    private static boolean horizontal = true;
    private static boolean flowForwards = true;
    private static double bounceX = 1;
    private static double bounceY = 1;

    private static float volume;
    private static float pitch;
    private static int chosenSound;
    private static int chosenParticle;
    private static Item chosenItem;
    private static int length;
    private static Object value;
    private static Field[] Sounds; 
    private static Field[] Particles;

    private static int full = 0;
    private static int x = 0;
    private static int y = 0;
    private static int tick = 0;
    private static int width = 0;
    private static int height = 0;
    private static int color = 0;
    private static int progress = 0;
    private static int on = 0;
    private static int EnableChance = 40; // 1 in EnableChance chance every tick to appear. Higher is less likely.
    private static double progress_increment = 0.35;
    private static double progress_increment_increment = 0;
    private static double base_progress_increment = 0.35;
    private static int targetColor = 0xFFFFFFFF;
    private static Random random = new Random();

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.HEALTH_BAR, Identifier.fromNamespaceAndPath(InfiniteOpportunities.MOD_ID, "rave_bar"), infclient::render);   
        EntityModelLayerRegistry.registerModelLayer(AmongModel.LAYER_LOCATION, AmongModel::createBodyLayer);
		EntityRenderers.register(ModEntities.AMONG_US, AmongRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(SetPlayerMotionS2CPayload.ID, (payload,context) -> {
            ClientLevel level = context.client().level;
            if (level == null) {
                return;
            }
            if (context.client().player != null) {
                context.client().execute(() -> {
                    Vec3 addedMotion = new Vec3(payload.motion().x, 0, payload.motion().z);
                    Vec3 setMotion = new Vec3(payload.currentMotion().x, payload.motion().y, payload.currentMotion().z);
                    context.client().player.setDeltaMovement(setMotion);
                    context.client().player.addDeltaMovement(addedMotion);
                });
            }
        });
        Sounds = SoundEvents.class.getDeclaredFields();
        Particles = ParticleTypes.class.getDeclaredFields();
    }
    private static void render(GuiGraphics graphics, DeltaTracker tickCounter) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (!isOn) {
            tick += 1;
            if (tick == 120){
                tick = 0;
                on = random.nextInt(EnableChance);
            }
            if (on == 1) {
                isOn = true;
                wasOn = false;
            }
            return;
        };
        if (!wasOn) {
            horizontal = random.nextBoolean();
            flowForwards = random.nextBoolean();
            if (horizontal) {
                width = (int) random.nextGaussian(65, 55);
                height = (int) random.nextGaussian(15, 10);
                full = width;
            } else {
                width = (int) random.nextGaussian(15, 10);
                height = (int) random.nextGaussian(65, 55);
                full = height;
            }
            x = random.nextInt(Math.abs(graphics.guiWidth() - width));
            y = random.nextInt(Math.abs(graphics.guiHeight() - height));
            // Completely random color with full opacity?
            color = random.nextInt(0xFFFFFF) | 0xFF000000;
            targetColor = random.nextInt(0xFFFFFF) | 0xFF000000;
            wasOn = true;
            progress = 0;
            progress_increment = base_progress_increment;
            progress_increment_increment = random.nextGaussian(0.001, 0.003);
        }
        tick += 1;
        if (tick == 120){
            tick = 0;
            progress_increment_increment = random.nextGaussian(0.001, 0.003);
            int old_progress = progress;
            progress += progress_increment;
            pitch = (((progress + 0.1f / width + 0.1f) * 100) / 50) + 0.5f;
            if (progress > old_progress) {
                client.player.playSound(SoundEvents.PARROT_STEP, 2, pitch);
            }
            
        }
        progress_increment += progress_increment_increment;


        if (bounceX > 0) {
            bounceX = (progress/ 5) + 1;
            
        } else {
            bounceX = -(progress / 5) - 1;
            
        }
        if (bounceY > 0) {
            bounceY = (progress / 5) + 1;
            
        } else {
            bounceY = -(progress / 5) - 1;
            
        }
        
		// You can use the Util.getMillis() function to get the current time in milliseconds.
		// Divide by 1000 to get seconds.
		double currentTime = Util.getMillis() / 1000.0;

		// "lerp" simply means "linear interpolation", which is a fancy way of saying "blend".
		float lerpedAmount = Mth.abs(Mth.sin((float) currentTime));
		int lerpedColor = ARGB.linearLerp(lerpedAmount, color, targetColor);
		// Draw a square with the lerped color.
		// x1, x2, y1, y2, color
        if (x < 0) {
            x = 0;
            bounceX = -bounceX;
            client.player.playSound(SoundEvents.CHAIN_HIT, 0.1f, pitch);
        }
        if (y < 0) {
            y = 0;
            bounceY = -bounceY;
            client.player.playSound(SoundEvents.THORNS_HIT, 0.1f, pitch);
        }  if (x + width > graphics.guiWidth()) {
            x = graphics.guiWidth() - width;
            bounceX = -bounceX;
            client.player.playSound(SoundEvents.CHAIN_HIT, 0.1f, pitch);
        }
        if (y + height > graphics.guiHeight()) {
            y = graphics.guiHeight() - height;
            bounceY = -bounceY;
            client.player.playSound(SoundEvents.THORNS_HIT, 0.1f, pitch);
        }

        x += bounceX;
        y += bounceY;

        if (progress <= 0) {
            progress = 0;
        }
        if (progress > full) {
            progress = full;
            isOn = false;
            wasOn = true;
            randomEvent();
        }
        if (horizontal && flowForwards) {
            graphics.fill(x, y, (x + progress), (y + height), lerpedColor);
        } if (horizontal && !flowForwards) {
            graphics.fill((x + width - progress), y, (x + width), (y + height), lerpedColor);
        } if (!horizontal && flowForwards) {
            graphics.fill(x, y, (x + width), (y + progress), lerpedColor);
        } if (!horizontal && !flowForwards) {
            graphics.fill(x, (y + height - progress), (x + width), (y + height), lerpedColor);
        }
        graphics.renderOutline(x, y, width, height, 0xFF000000); // fills black outline
        
    }
    public static void randomEvent() {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        base_progress_increment += 0.05;
        if (EnableChance > 2) {
            EnableChance -= 1;
        }
        // Play a random sound effect & create a random particle effect at the player's location.
        length = 0;
        pitch = random.nextFloat(3);
        chosenSound = random.nextInt(1788);
        chosenParticle = random.nextInt(137);
        for (Field sound : Sounds) {
            if (Modifier.isStatic(sound.getModifiers())) {
                    try {
                        value = sound.get(null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (length == chosenSound) {
                        //System.out.println("sound: " + value + " length: " + length);
                        if (value instanceof SoundEvent) {
                            client.player.playSound((SoundEvent) value, 2, pitch);
                            break;
                        } else {
                            chosenSound += 1;
                        }
                    }
                    length += 1;
            }
        }
        // Do the same thing for particles as I did for sounds.
        length = 0;
        for (Field particle : Particles) {
            if (Modifier.isStatic(particle.getModifiers())) {
                    try {
                        value = particle.get(null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (length == chosenParticle) {
                        //System.out.println("particle: " + value + " length: " + length);
                        if (value instanceof  SimpleParticleType) {
                            client.particleEngine.createParticle((ParticleOptions) value, client.player.getX(), client.player.getY(), client.player.getZ(), random.nextGaussian(3, 3), random.nextGaussian(3, 3), random.nextGaussian(3, 3));
                            break;
                        } else {
                            chosenParticle += 1;
                        }
                    }
                    length += 1;
            }
        }
        GiveRaveEffectPayload payload = new GiveRaveEffectPayload(client.player.getId());
		ClientPlayNetworking.send(payload);
        
    }
    
}
