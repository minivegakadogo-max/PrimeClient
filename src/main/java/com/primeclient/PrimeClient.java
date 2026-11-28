package com.primeclient;

import com.primeclient.gui.ClickGuiScreen;
import com.primeclient.hud.PrimeHud;
import com.primeclient.module.ModuleManager;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PrimeClient entrypoint: registers the HUD layer, the click GUI key and the module tick loop.
 */
public class PrimeClient implements ClientModInitializer {
	public static final String NAME = "PrimeClient";
	public static final String VERSION = "1.2.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
	public static final Identifier HUD_LAYER = Identifier.fromNamespaceAndPath("primeclient", "overlay");

	// GLFW key code for Right Shift, the default click GUI key.
	private static final int DEFAULT_GUI_KEY = 344;

	private KeyMapping guiKey;
	private boolean guiKeyDown;
	private boolean announced;

	@Override
	public void onInitializeClient() {
		ModuleManager.init();
		HudElementRegistry.addLast(HUD_LAYER, new PrimeHud());

		this.guiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.primeclient.clickgui", InputConstants.Type.KEYBOARD, DEFAULT_GUI_KEY, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
		LOGGER.info("{} {} loaded, click GUI key is RightShift", NAME, VERSION);
	}

	private void onTick(Minecraft client) {
		try {
			ModuleManager.tickAll();
		} catch (RuntimeException exception) {
			LOGGER.error("A PrimeClient module threw during the tick", exception);
		}

		if (client.player == null) {
			this.guiKeyDown = false;
			return;
		}

		if (!this.announced) {
			this.announced = true;
			client.player.sendSystemMessage(Component.literal(
				NAME + " " + VERSION + " loaded - RightShift opens the ClickGUI"));
		}

		boolean pressed = this.consumeGuiKey(client);

		if (pressed) {
			if (client.gui.screen() == null) {
				client.setScreenAndShow(new ClickGuiScreen());
			} else if (client.gui.screen() instanceof ClickGuiScreen) {
				client.setScreenAndShow(null);
			}
		}
	}

	private boolean consumeGuiKey(Minecraft client) {
		boolean clicked = false;

		if (this.guiKey != null) {
			while (this.guiKey.consumeClick()) {
				clicked = true;
			}
		}

		boolean down = InputConstants.isKeyDown(DEFAULT_GUI_KEY);
		boolean edge = down && !this.guiKeyDown;
		this.guiKeyDown = down;

		return clicked || edge;
	}
}
