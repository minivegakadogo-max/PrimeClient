package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Multiplies your horizontal velocity while you are moving on the ground.
 */
public class SpeedModule extends Module {
	private final Setting multiplier = this.setting("Multiplier", 1.35D, 1.0D, 3.0D, 0.05D);

	public SpeedModule() {
		super("Speed", "Boosts your ground movement speed", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || !player.onGround()) {
			return;
		}

		if (player.isPassenger() || player.isCreative()) {
			return;
		}

		Vec3 motion = player.getDeltaMovement();
		double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);

		if (horizontal < 0.02D) {
			return;
		}

		float factor = this.multiplier.valuef();
		player.setDeltaMovement(motion.x * factor, motion.y, motion.z * factor);
	}
}
