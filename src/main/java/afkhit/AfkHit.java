
package afkhit;

import java.util.concurrent.ThreadLocalRandom;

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
    private int wait = -1;
    private int targetId = -1;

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
                reset();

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
            reset();
            return;
        }

        if (!(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive()
                || !target.isAttackable()
                || target == client.player) {
            reset();
            return;
        }

        // Reset delay when target changes
        if (target.getId() != targetId) {
            targetId = target.getId();
            wait = randomDelay();
        }

        // Respect Minecraft's normal attack cooldown
        if (client.player.getAttackStrengthScale(0) < 1.0F) {
            return;
        }

        // Short randomized delay
        if (wait > 0) {
            wait--;
            return;
        }

        // Perform normal attack
        client.gameMode.attack(client.player, target);

        client.player.swing(
            InteractionHand.MAIN_HAND,
            client.player.getMainHandItem().getAttackAnimation(),
            false
        );

        wait = randomDelay();
    }

    private void reset() {
        wait = -1;
        targetId = -1;
    }

    private int randomDelay() {
        return ThreadLocalRandom.current().nextInt(0, 3);
    }
}
