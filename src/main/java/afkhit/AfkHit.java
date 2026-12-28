package afkhit;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public class AfkHit implements ClientModInitializer {

    private boolean on;

    @Override
    public void onInitializeClient() {

        KeyMapping key = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.afkhit.toggle",
                InputConstants.KEY_G,
                KeyMapping.Category.MISC
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (key.consumeClick()) {
                on = !on;

                if (client.player != null) {
                    client.player.sendOverlayMessage(
                        Component.literal("AFK Hit: " + (on ? "ON" : "OFF"))
                    );
                }
            }

            if (on) {
                tick(client);
            }
        });
    }

    private void tick(Minecraft client) {

        if (client.player == null || client.gameMode == null) {
            return;
        }

        if (!(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive()
                || !target.isAttackable()
                || target == client.player) {
            return;
        }

        // Require 100% Minecraft attack cooldown
        if (client.player.getAttackStrengthScale(0.0F) < 1.0F) {
            return;
        }

        // Perform normal Minecraft attack
        client.gameMode.attack(client.player, target);

        client.player.swing(
            InteractionHand.MAIN_HAND,
            client.player.getMainHandItem().getAttackAnimation(),
            false
        );
    }
}
