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
                wait = -1;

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
            wait = -1;
            return;
        }

        if (!(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive()
                || target == client.player
                || client.player.getAttackStrengthScale(0) < 1.0F) {

            wait = -1;
            return;
        }

        if (wait < 0) {
            wait = randomDelay();
        }

        if (wait-- > 0) {
            return;
        }

        client.gameMode.attack(client.player, target);

        client.player.swing(
            InteractionHand.MAIN_HAND,
            client.player.getMainHandItem().getAttackAnimation(),
            false
        );

        wait = -1;
    }

    private int randomDelay() {

        ThreadLocalRandom r = ThreadLocalRandom.current();

        if (r.nextInt(20) == 0) {
            return r.nextInt(10, 21);
        }

        return r.nextInt(2, 8);
    }
}
