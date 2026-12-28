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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public class AfkHit implements ClientModInitializer {
    private boolean on;
    private int wait = -1; // ticks left before the next swing (20 ticks = 1 second)

    @Override
    public void onInitializeClient(){ 
        KeyMapping key = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.afkhit.toggle", InputConstants.KEY_H, KeyMapping.Category.MISC));
    
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                on = !on;
                wait = -1;
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.literal("AFK Hit: " + (on ? "ON" : "OFF")));
                }
            }
            if (on) tick(client);
        });
    }

   private void tick(Minecraft client) {
    // Check that required objects exist
    if (client.player == null || client.gameMode == null) {
        return;
    }

    // Put other safe tick logic here

} // Close tick() only after all its code

                if(client.getCurrentServer() != null
                || !(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof Mob mob) || !mob.isAlive()
                || client.player.getAttackStrengthScale(0) < 1.0F) { // no early hits
            wait = -1;
            return;
        }
        if (wait < 0) wait = randomDelay();
        if (wait-- > 0) return;

        client.gameMode.attack(client.player, mob);
        client.player.swing(InteractionHand.MAIN_HAND, client.player.getMainHandItem().getAttackAnimation(), false);
        client.player.connection.send(net.minecraft.network.protocol.game.ServerboundPunchPacket.INSTANCE);
        wait = -1;
    }

    private int randomDelay() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        if (r.nextInt(20) == 0) return r.nextInt(10, 21); // 1 in 20: distracted, 0.5-1 s
        return r.nextInt(2, 8);                           // usual: 0.1-0.35 s late
    }
}
