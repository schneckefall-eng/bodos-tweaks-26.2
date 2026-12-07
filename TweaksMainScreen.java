package de.bodo.bodostweaks.screen;

import de.bodo.bodostweaks.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Hauptseite im Mod Menu: Schalter plus Button zu "Drop Tweaks". */
public class TweaksMainScreen extends Screen {
	private final Screen parent;

	public TweaksMainScreen(Screen parent) {
		super(Component.translatable("bodostweaks.title"));
		this.parent = parent;
	}

	private static Component onOff(boolean value) {
		return Component.translatable(value ? "bodostweaks.on" : "bodostweaks.off");
	}

	private static Component enabledLabel() {
		return Component.translatable("bodostweaks.option.enabled", onOff(ModConfig.INSTANCE.enabled));
	}

	private static Component hintLabel() {
		return Component.translatable("bodostweaks.option.show_hint", onOff(ModConfig.INSTANCE.showHint));
	}

	@Override
	protected void init() {
		int w = 220;
		int x = this.width / 2 - w / 2;
		int y = this.height / 4 + 8;

		this.addRenderableWidget(Button.builder(enabledLabel(), button -> {
			ModConfig.INSTANCE.enabled = !ModConfig.INSTANCE.enabled;
			button.setMessage(enabledLabel());
		}).bounds(x, y, w, 20).build());

		this.addRenderableWidget(Button.builder(hintLabel(), button -> {
			ModConfig.INSTANCE.showHint = !ModConfig.INSTANCE.showHint;
			button.setMessage(hintLabel());
		}).bounds(x, y + 24, w, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("bodostweaks.drop_tweaks"), button -> {
			this.minecraft.gui.setScreen(new DropTweaksScreen(this));
		}).bounds(x, y + 52, w, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
			.bounds(x, y + 88, w, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, this.height / 4 - 20, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void removed() {
		ModConfig.save();
	}
}
