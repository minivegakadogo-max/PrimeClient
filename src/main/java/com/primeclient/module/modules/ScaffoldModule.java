package com.primeclient.module.modules;

import com.primeclient.module.Category;
import com.primeclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Places a block under your feet, swapping to a hotbar block when the held item is not one.
 */
public class ScaffoldModule extends Module {
	private int cooldown;

	public ScaffoldModule() {
		super("Scaffold", "Places blocks under you while you walk", Category.PLAYER);
	}

	@Override
	public void onTick() {
		Minecraft client = Minecraft.getInstance();
		LocalPlayer player = client.player;

		if (player == null || client.level == null || client.gameMode == null) {
			return;
		}

		if (this.cooldown > 0) {
			this.cooldown--;
			return;
		}

		BlockPos target = player.blockPosition().below();
		BlockState state = client.level.getBlockState(target);

		if (!state.canBeReplaced()) {
			return;
		}

		if (!this.ensureBlockSelected(player)) {
			return;
		}

		Vec3 hit = new Vec3(target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D);
		client.gameMode.useItemOn(player, InteractionHand.MAIN_HAND,
			new BlockHitResult(hit, Direction.UP, target, false));
		this.cooldown = 2;
	}

	private boolean ensureBlockSelected(LocalPlayer player) {
		ItemStack held = player.getInventory().getSelectedItem();

		if (!held.isEmpty() && held.getItem() instanceof BlockItem) {
			return true;
		}

		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = player.getInventory().getItem(slot);

			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				player.getInventory().setSelectedSlot(slot);
				return true;
			}
		}

		return false;
	}
}
