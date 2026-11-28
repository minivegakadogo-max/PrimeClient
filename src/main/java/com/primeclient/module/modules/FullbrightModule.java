package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;

/**
 * Raises the brightness option to its maximum while enabled and restores it afterwards.
 */
public class FullbrightModule extends Module {
	private Double previousGamma;

	public FullbrightModule() {
		super("Fullbright", "Brightens the world to the maximum gamma value", Category.VISUAL);
	}

	@Override
	protected void onEnable() {
		this.previousGamma = Minecraft.getInstance().options.gamma().get();
		Minecraft.getInstance().options.gamma().set(1.0D);
	}

	@Override
	protected void onDisable() {
		if (this.previousGamma != null) {
			Minecraft.getInstance().options.gamma().set(this.previousGamma);
			this.previousGamma = null;
		}
	}
}
