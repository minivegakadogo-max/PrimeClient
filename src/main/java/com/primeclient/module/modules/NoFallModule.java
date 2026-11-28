package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Resets fall distance while you are falling, so the server never sees the fall.
 */
public class NoFallModule extends Module {
	private final Setting threshold = this.setting("Min fall", 2.0D, 0.5D, 8.0D, 0.5D);

	public NoFallModule() {
		super("NoFall", "Cancels fall damage", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		if (player.fallDistance >= this.threshold.value()) {
			player.fallDistance = 0.0D;
		}
	}
}
