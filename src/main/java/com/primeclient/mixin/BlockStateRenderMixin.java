package com.primeclient.mixin;

import com.primeclient.module.modules.XRayModule;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes every block outside the XRay whitelist report an invisible render shape.
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateRenderMixin {
	@Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
	private void primeclient$hideBlock(CallbackInfoReturnable<RenderShape> info) {
		BlockState state = (BlockState) (Object) this;

		if (state.isAir()) {
			return;
		}

		if (XRayModule.shouldHide(state.getBlock())) {
			info.setReturnValue(RenderShape.INVISIBLE);
		}
	}
}
