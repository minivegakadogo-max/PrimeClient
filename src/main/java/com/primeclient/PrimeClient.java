package com.primeclient;

import com.primeclient.gui.ClickGuiScreen;
import com.primeclient.hud.PrimeHud;
import com.primeclient.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PrimeClient entrypoint: registers the HUD layer, the click GUI key and the module tick loop.
 */
public class PrimeClient implements ClientModInitializer {
	public static final String NAME = "PrimeClient";
	public static final String VERSION = "1.1.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
	public static final Identifier HUD_LAYER = Identifier.fromNamespaceAndPath("primeclient", "overlay");

	// GLFW key code for Right Shift, the click GUI key.
	private static final int GUI_KEY = 344;

	private boolean guiKeyDown;

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		HudElementRegistry.addLast(HUD_LAYER, new PrimeHud());

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(Minecraft client) {
		ModuleManager.tickAll();

		boolean down = InputConstants.isKeyDown(GUI_KEY);
		if (down && !this.guiKeyDown && client.gui.screen() == null && client.player != null) {
			client.setScreenAndShow(new ClickGuiScreen());
		}
		this.guiKeyDown = down;
	}
}
