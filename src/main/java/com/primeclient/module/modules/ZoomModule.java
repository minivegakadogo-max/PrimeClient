package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;

/**
 * Pinches the field of view for a quick zoom, restoring the previous FOV when disabled.
 */
public class ZoomModule extends Module {
	private static final int ZOOM_FOV = 30;

	private Integer previousFov;

	public ZoomModule() {
		super("Zoom", "Narrows the field of view", Category.VISUAL);
	}

	@Override
	protected void onEnable() {
		Minecraft client = Minecraft.getInstance();
		this.previousFov = client.options.fov().get();
		client.options.fov().set(ZOOM_FOV);
	}

	@Override
	protected void onDisable() {
		if (this.previousFov != null) {
			Minecraft.getInstance().options.fov().set(this.previousFov);
			this.previousFov = null;
		}
	}
}
