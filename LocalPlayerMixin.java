package de.bodo.bodostweaks.mixin;

import de.bodo.bodostweaks.DropGuard;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Blockiert die Drop-Taste (Q / Strg+Q) im normalen Spiel fuer geschuetzte Items. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "drop(Z)Z", at = @At("HEAD"), cancellable = true, require = 0)
	private void bodostweaks$blockDrop(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (DropGuard.shouldBlock(self.getMainHandItem())) {
			cir.setReturnValue(false);
		}
	}
}
