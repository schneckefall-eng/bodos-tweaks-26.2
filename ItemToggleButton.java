package de.bodo.bodostweaks.screen;

import de.bodo.bodostweaks.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/** Ein Feld im Item-Raster. Zeigt ein Item, rot markiert = gesperrt. Wird wiederverwendet. */
public class ItemToggleButton extends Button {
	private ItemStack stack = ItemStack.EMPTY;
	private Identifier id;

	public ItemToggleButton(int x, int y, int size, Consumer<ItemToggleButton> onToggle) {
		super(x, y, size, size, Component.empty(),
			button -> onToggle.accept((ItemToggleButton) button), DEFAULT_NARRATION);
	}

	public void setEntry(ItemStack stack, Identifier id) {
		this.stack = stack;
		this.id = id;
		this.visible = true;
		refreshTooltip();
	}

	public void clearEntry() {
		this.stack = ItemStack.EMPTY;
		this.id = null;
		this.visible = false;
		this.setTooltip(null);
	}

	public Identifier getId() {
		return id;
	}

	public void refreshTooltip() {
		if (id == null) return;
		boolean blocked = ModConfig.INSTANCE.isBlocked(id);
		int statusColor = blocked ? 0xFF5555 : 0x55FF55;
		Component status = Component
			.translatable(blocked ? "bodostweaks.tooltip.blocked" : "bodostweaks.tooltip.free")
			.withStyle(style -> style.withColor(statusColor));
		Component tooltip = Component.empty()
			.append(stack.getHoverName())
			.append(Component.literal("\n" + id).withStyle(style -> style.withColor(0xAAAAAA)))
			.append(Component.literal("\n"))
			.append(status);
		this.setTooltip(Tooltip.create(tooltip));
	}

	@Override
	public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		if (id == null) return;

		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		boolean blocked = ModConfig.INSTANCE.isBlocked(id);

		graphics.fill(x, y, x + w, y + h, blocked ? 0x80FF2020 : 0x30FFFFFF);
		graphics.item(stack, x + (w - 16) / 2, y + (h - 16) / 2);

		int c = blocked ? 0xFFFF3030 : (this.isHovered() ? 0xFFFFFFFF : 0);
		if (c != 0) {
			graphics.fill(x, y, x + w, y + 1, c);
			graphics.fill(x, y + h - 1, x + w, y + h, c);
			graphics.fill(x, y, x + 1, y + h, c);
			graphics.fill(x + w - 1, y, x + w, y + h, c);
		}
	}
}
