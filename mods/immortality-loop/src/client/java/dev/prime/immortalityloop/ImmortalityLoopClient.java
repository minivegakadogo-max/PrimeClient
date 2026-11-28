package dev.prime.immortalityloop;

import com.mojang.blaze3d.platform.InputConstants;
import dev.prime.immortalityloop.mixin.LivingEntityCooldownAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ImmortalityLoopClient implements ClientModInitializer {
    private static final int COOLDOWN_TICKS = 20;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("immortalityloop", "main")
    );
    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.immortalityloop.toggle",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_K,
                    CATEGORY
            )
    );

    private static boolean enabled;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal(enabled
                                    ? "Immortality Loop: ON (local 0.5s window only)"
                                    : "Immortality Loop: OFF"),
                            true
                    );
                }
            }

            if (!enabled || client.player == null) {
                return;
            }

            ((LivingEntityCooldownAccessor) client.player)
                    .immortalityLoop$setDamageCooldownTime(COOLDOWN_TICKS);
        });
    }
}
