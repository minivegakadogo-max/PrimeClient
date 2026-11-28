package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Keeps you sprinting while you hold the forward key.
 */
public class AutoSprintModule extends Module {
	public AutoSprintModule() {
		super("AutoSprint", "Sprints automatically while walking forward", Category.PLAYER);
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		if (client.options.keyUp.isDown() && !player.isSprinting()) {
			player.setSprinting(true);
		}
	}
}
