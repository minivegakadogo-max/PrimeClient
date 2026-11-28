package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import com.primeclient.module.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;

/**
 * Gives creative-style flight on any server that trusts client abilities, plus a speed dial.
 */
public class FlyModule extends Module {
	private static final float BASE_FLYING_SPEED = 0.05F;

	private final Setting speed = this.setting("Speed", 1.0D, 0.2D, 4.0D, 0.1D);

	private Boolean previousMayfly;
	private Boolean previousFlying;

	public FlyModule() {
		super("Fly", "Lets you fly wherever abilities are allowed", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		Abilities abilities = player.getAbilities();
		this.previousMayfly = abilities.mayfly;
		this.previousFlying = abilities.flying;
		abilities.mayfly = true;
		abilities.flying = true;
		player.onUpdateAbilities();
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		Abilities abilities = player.getAbilities();
		abilities.mayfly = true;
		abilities.setFlyingSpeed(BASE_FLYING_SPEED * this.speed.valuef());

		if (!abilities.flying) {
			abilities.flying = true;
			player.onUpdateAbilities();
		}
	}

	@Override
	protected void onDisable() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null) {
			return;
		}

		Abilities abilities = player.getAbilities();
		abilities.mayfly = this.previousMayfly != null && this.previousMayfly;
		abilities.flying = this.previousFlying != null && this.previousFlying;
		abilities.setFlyingSpeed(BASE_FLYING_SPEED);
		player.onUpdateAbilities();
	}
}
