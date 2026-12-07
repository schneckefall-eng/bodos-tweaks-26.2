package de.bodo.bodostweaks;

import de.bodo.bodostweaks.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class DropGuard {
	private DropGuard() {}

	/** true = Drop dieses Stacks soll blockiert werden (zeigt ggf. den Hinweis). */
	public static boolean shouldBlock(ItemStack stack) {
		ModConfig cfg = ModConfig.INSTANCE;
		if (!cfg.isProtected(stack)) return false;

		if (cfg.showHint) {
			Minecraft client = Minecraft.getInstance();
			if (client.gui != null) {
				client.gui.hud.setOverlayMessage(Component.translatable("bodostweaks.blocked", stack.getHoverName()), false);
			}
		}
		return true;
	}
}
