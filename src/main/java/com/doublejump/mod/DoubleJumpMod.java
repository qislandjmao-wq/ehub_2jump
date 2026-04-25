package com.doublejump.mod;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@Mod(DoubleJumpMod.MODID)
public class DoubleJumpMod {
    public static final String MODID = "doublejump";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DoubleJumpMod(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Double Jump Mod initialized!");
    }

    @EventBusSubscriber(modid = DoubleJumpMod.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class DoubleJumpClientEvents {
        private static final String DOUBLE_JUMP_USED_KEY = "doublejump:used";
        private static final double DOUBLE_JUMP_POWER = 0.42f;

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            Minecraft mc = Minecraft.getInstance();
            Player player = mc.player;
            
            // Skip if player is null
            if (player == null) {
                return;
            }
            
            // Check if jump key was pressed (key code 32 is space, but we check the action key)
            // We need to check if the jump key binding is being pressed
            if (mc.options.keyJump.isDown()) {
                handleJumpInput(player);
            }
        }

        private static void handleJumpInput(Player player) {
            var persistentData = player.getPersistentData();
            
            // Check if player is on ground
            boolean isOnGround = player.onGround();
            
            // Check if player has already used double jump
            boolean hasUsedDoubleJump = persistentData.getBoolean(DOUBLE_JUMP_USED_KEY);
            
            // If in air and hasn't used double jump yet
            if (!isOnGround && !hasUsedDoubleJump) {
                // Get current motion
                Vec3 motion = player.getDeltaMovement();
                
                // Apply double jump
                player.setDeltaMovement(motion.x, DOUBLE_JUMP_POWER, motion.z);
                
                // Mark that double jump has been used
                persistentData.putBoolean(DOUBLE_JUMP_USED_KEY, true);
            }
            
            // Reset double jump when on ground
            if (isOnGround) {
                persistentData.putBoolean(DOUBLE_JUMP_USED_KEY, false);
            }
        }
    }

    @EventBusSubscriber(modid = DoubleJumpMod.MODID, bus = EventBusSubscriber.Bus.GAME)
    public static class DoubleJumpServerEvents {
        private static final String DOUBLE_JUMP_USED_KEY = "doublejump:used";

        @SubscribeEvent
        public static void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
            Player player = event.getEntity();
            
            // Skip if player is null or on client side
            if (player == null || player.level().isClientSide) {
                return;
            }

            var persistentData = player.getPersistentData();
            
            // Reset double jump when on ground (server-side sync)
            if (player.onGround()) {
                persistentData.putBoolean(DOUBLE_JUMP_USED_KEY, false);
            }
        }
    }
}
