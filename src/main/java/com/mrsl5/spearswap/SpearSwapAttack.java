package com.mrsl5.spearswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import org.lwjgl.glfw.GLFW;

public class SpearSwapAttack implements ClientModInitializer {
    private boolean enabled = true;
    private boolean wasSpear = false;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.spearswap.toggle", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_G, KeyMapping.Category.MISC));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("SpearSwapAttack: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            tick(client);
        });
    }

    private void tick(Minecraft client) {
        if (client.player == null) {
            wasSpear = false;
            return;
        }
        boolean isSpear = client.player.getMainHandItem().is(ItemTags.SPEARS);
        // Singleplayer only: not on servers, not on a world opened to LAN
        boolean singleplayer = client.getSingleplayerServer() != null
                && !client.getSingleplayerServer().isPublished();

        if (enabled && singleplayer && isSpear && !wasSpear && client.screen == null) {
            KeyMapping.click(KeyBindingHelper.getBoundKeyOf(client.options.keyAttack));
        }
        wasSpear = isSpear;
    }
}
