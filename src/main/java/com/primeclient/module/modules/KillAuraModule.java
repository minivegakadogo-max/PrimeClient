package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;

/**
 * Swings at the closest player inside range, with a rotation snap and a configurable click speed.
 */
public class KillAuraModule extends Module {
	private final Setting range = this.setting("Range", 4.2D, 2.0D, 6.0D, 0.1D);
	private final Setting cps = this.setting("CPS", 9.0D, 1.0D, 20.0D, 1.0D);

	private long nextAttack;

	public KillAuraModule() {
		super("KillAura", "Attacks the closest player in range", Category.COMBAT);
	}

	public boolean hasTarget() {
		return this.target() != null;
	}

	public AbstractClientPlayer target() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;
		ClientLevel level = client.level;

		if (player == null || level == null) {
			return null;
		}

		AbstractClientPlayer best = null;
		double bestDistance = Double.MAX_VALUE;

		for (AbstractClientPlayer candidate : level.players()) {
			if (candidate == player || candidate == null || !candidate.isAlive() || candidate.isSpectator()) {
				continue;
			}

			double distance = player.distanceTo(candidate);

			if (distance <= this.range.value() && distance < bestDistance) {
				best = candidate;
				bestDistance = distance;
			}
		}

		return best;
	}

	@Override
	public void onTick() {
		if (!this.isEnabled()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || client.level == null || client.gameMode == null) {
			return;
		}

		AbstractClientPlayer target = this.target();

		if (target == null) {
			this.nextAttack = 0L;
			return;
		}

		this.face(player, target);

		long now = System.currentTimeMillis();
		long interval = (long) (1000.0D / Math.max(1.0D, this.cps.value()));

		if (now < this.nextAttack) {
			return;
		}

		client.gameMode.attack(player, target);
		this.nextAttack = now + interval;
	}

	private void face(LocalPlayer player, AbstractClientPlayer target) {
		double dx = target.getX() - player.getX();
		double dz = target.getZ() - player.getZ();
		double dy = target.getY() + 1.0D - player.getEyeY();
		double horizontal = Math.sqrt(dx * dx + dz * dz);

		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));

		player.setYRot(yaw);
		player.setXRot(Math.max(-90.0F, Math.min(90.0F, pitch)));
	}
}
