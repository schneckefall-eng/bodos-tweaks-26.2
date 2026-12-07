package de.bodo.bodostweaks.screen;

import de.bodo.bodostweaks.config.ModConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Zeigt alle Items als Raster. Anklicken sperrt bzw. gibt das Item fuer die Drop-Taste frei. */
public class DropTweaksScreen extends Screen {
	private static final int CELL = 22;
	private static final int BTN = 20;

	private record Entry(Item item, ItemStack stack, Identifier id, String searchKey) {}

	private static List<Entry> ALL;

	private final Screen parent;

	private final List<ItemToggleButton> pool = new ArrayList<>();
	private List<Entry> filtered = new ArrayList<>();
	private EditBox searchField;
	private Button onlyBlockedButton;

	private String search = "";
	private boolean onlyBlocked = false;
	private int page = 0;
	private int perPage = 1;
	private int pageCount = 1;
	private int pageLabelX;
	private int bottomY;

	public DropTweaksScreen(Screen parent) {
		super(Component.translatable("bodostweaks.drop_tweaks.title"));
		this.parent = parent;
	}

	private static List<Entry> allItems() {
		if (ALL == null) {
			List<Entry> list = new ArrayList<>();
			for (Item item : BuiltInRegistries.ITEM) {
				if (item == Items.AIR) continue;
				ItemStack stack = item.getDefaultInstance();
				Identifier id = BuiltInRegistries.ITEM.getKey(item);
				String key = stack.getHoverName().getString().toLowerCase(Locale.ROOT) + "|" + id;
				list.add(new Entry(item, stack, id, key));
			}
			list.sort(Comparator.comparing(Entry::searchKey));
			ALL = list;
		}
		return ALL;
	}

	private Component onlyBlockedLabel() {
		return Component.translatable("bodostweaks.only_blocked",
			Component.translatable(onlyBlocked ? "bodostweaks.on" : "bodostweaks.off"));
	}

	@Override
	protected void init() {
		int cols = Math.max(1, Math.min(24, (this.width - 30) / CELL));
		int gridTop = 48;
		this.bottomY = this.height - 26;
		int rows = Math.max(1, (this.bottomY - 6 - gridTop) / CELL);
		this.perPage = cols * rows;
		int gridX = (this.width - cols * CELL) / 2;

		// Suchfeld
		this.searchField = new EditBox(this.font, this.width / 2 - 100, 22, 200, 18,
			Component.translatable("bodostweaks.search"));
		this.searchField.setHint(Component.translatable("bodostweaks.search"));
		this.searchField.setMaxLength(64);
		this.searchField.setValue(this.search);
		this.searchField.setResponder(text -> {
			this.search = text;
			this.page = 0;
			applyFilter();
		});
		this.addRenderableWidget(this.searchField);
		this.setInitialFocus(this.searchField);

		// Raster (feste Anzahl wiederverwendbarer Felder)
		this.pool.clear();
		for (int i = 0; i < this.perPage; i++) {
			int col = i % cols;
			int row = i / cols;
			ItemToggleButton button = new ItemToggleButton(gridX + col * CELL + 1, gridTop + row * CELL, BTN, this::onToggle);
			button.visible = false;
			this.pool.add(button);
			this.addRenderableWidget(button);
		}

		// Untere Leiste
		int x0 = this.width / 2 - 165;
		this.onlyBlockedButton = Button.builder(onlyBlockedLabel(), button -> {
			this.onlyBlocked = !this.onlyBlocked;
			button.setMessage(onlyBlockedLabel());
			this.page = 0;
			applyFilter();
		}).bounds(x0, this.bottomY, 130, 20).build();
		this.addRenderableWidget(this.onlyBlockedButton);

		this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
			this.page = Math.max(0, this.page - 1);
			refreshGrid();
		}).bounds(x0 + 136, this.bottomY, 20, 20).build());

		this.pageLabelX = x0 + 191;

		this.addRenderableWidget(Button.builder(Component.literal(">"), button -> {
			this.page = Math.min(this.pageCount - 1, this.page + 1);
			refreshGrid();
		}).bounds(x0 + 226, this.bottomY, 20, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
			.bounds(x0 + 252, this.bottomY, 78, 20).build());

		applyFilter();
	}

	private void onToggle(ItemToggleButton button) {
		Identifier id = button.getId();
		if (id == null) return;
		ModConfig.INSTANCE.toggle(id);
		if (this.onlyBlocked) {
			// Liste aendert sich, wenn ein Item freigegeben wird
			applyFilter();
		} else {
			button.refreshTooltip();
		}
	}

	private void applyFilter() {
		String q = this.search.trim().toLowerCase(Locale.ROOT);
		List<Entry> result = new ArrayList<>();
		for (Entry entry : allItems()) {
			if (this.onlyBlocked && !ModConfig.INSTANCE.isBlocked(entry.id())) continue;
			if (!q.isEmpty() && !entry.searchKey().contains(q)) continue;
			result.add(entry);
		}
		this.filtered = result;
		refreshGrid();
	}

	private void refreshGrid() {
		this.pageCount = Math.max(1, (this.filtered.size() + this.perPage - 1) / this.perPage);
		this.page = Math.max(0, Math.min(this.page, this.pageCount - 1));
		int start = this.page * this.perPage;
		for (int i = 0; i < this.pool.size(); i++) {
			int index = start + i;
			ItemToggleButton button = this.pool.get(i);
			if (index < this.filtered.size()) {
				Entry entry = this.filtered.get(index);
				button.setEntry(entry.stack(), entry.id());
			} else {
				button.clearEntry();
			}
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
		graphics.centeredText(this.font, this.title, this.width / 2, 8, 0xFFFFFFFF);
		graphics.text(this.font,
			Component.translatable("bodostweaks.count", ModConfig.INSTANCE.blockedCount()), 8, 8, 0xFFFFAAAA);
		graphics.centeredText(this.font,
			Component.translatable("bodostweaks.page", this.page + 1, this.pageCount),
			this.pageLabelX, this.bottomY + 6, 0xFFFFFFFF);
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
