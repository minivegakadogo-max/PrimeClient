package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Cuts the horizontal knockback the moment you get hit.
 */
public class VelocityModule extends Module {
	private final Setting percent = this.setting("Keep %", 20.0D, 0.0D, 100.0D, 5.0D);

	private int lastHurtTime;

	public VelocityModule() {
		super("Velocity", "Reduces knockback taken from hits", Category.COMBAT);
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		if (player.hurtTime > 0 && this.lastHurtTime <= 0) {
			Vec3 motion = player.getDeltaMovement();
			double keep = this.percent.value() / 100.0D;
			player.setDeltaMovement(motion.x * keep, motion.y, motion.z * keep);
		}

		this.lastHurtTime = player.hurtTime;
	}
}
