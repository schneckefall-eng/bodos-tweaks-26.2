package de.bodo.bodostweaks.mixin;

import de.bodo.bodostweaks.DropGuard;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Zentrale Stelle fuer alle Klicks in Inventaren und Containern (in 26.2 heisst sie
 * handleContainerInput). Blockiert "Q ueber einem Slot" (THROW) fuer geschuetzte Items.
 * slotId < 0 (Ablegen ausserhalb des Fensters per Linksklick) bleibt erlaubt.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
	@Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
	private void bodostweaks$blockThrow(int containerId, int slotId, int button, ContainerInput input,
										Player player, CallbackInfo ci) {
		if (input != ContainerInput.THROW || slotId < 0) return;

		AbstractContainerMenu menu = player.containerMenu;
		if (menu == null || menu.containerId != containerId || slotId >= menu.slots.size()) return;

		if (DropGuard.shouldBlock(menu.slots.get(slotId).getItem())) {
			ci.cancel();
		}
	}
}
