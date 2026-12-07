package de.bodo.bodostweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Einstellungen von BoDo's Tweaks, gespeichert in config/bodostweaks.json */
public class ModConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("bodostweaks");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bodostweaks.json");

	public static ModConfig INSTANCE = new ModConfig();

	public boolean enabled = true;
	public boolean showHint = true;
	/** Gesperrte Items als IDs, z. B. "minecraft:elytra" */
	public List<String> protectedItems = new ArrayList<>();

	private transient Set<Identifier> cache = new HashSet<>();

	public static void load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
				if (loaded != null) {
					INSTANCE = loaded;
				}
			} catch (Exception e) {
				LOGGER.error("Konnte {} nicht lesen, nutze Standardwerte", FILE, e);
			}
		}
		if (INSTANCE.protectedItems == null) {
			INSTANCE.protectedItems = new ArrayList<>();
		}
		save(); // legt die Datei beim ersten Start an und baut den Cache
	}

	public static void save() {
		INSTANCE.rebuildCache();
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			GSON.toJson(INSTANCE, writer);
		} catch (IOException e) {
			LOGGER.error("Konnte {} nicht speichern", FILE, e);
		}
	}

	private static Identifier parse(String s) {
		return s == null ? null : Identifier.tryParse(s.trim().toLowerCase(Locale.ROOT));
	}

	private void rebuildCache() {
		Set<Identifier> ids = new HashSet<>();
		for (String entry : protectedItems) {
			Identifier id = parse(entry);
			if (id != null) ids.add(id);
		}
		this.cache = ids;
	}

	public boolean isBlocked(Identifier id) {
		return cache.contains(id);
	}

	public boolean isProtected(ItemStack stack) {
		if (!enabled || stack == null || stack.isEmpty()) return false;
		return cache.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()));
	}

	/** Schaltet ein Item um und liefert den neuen Zustand (true = jetzt gesperrt). */
	public boolean toggle(Identifier id) {
		if (cache.remove(id)) {
			protectedItems.removeIf(e -> id.equals(parse(e)));
			return false;
		}
		cache.add(id);
		protectedItems.add(id.toString());
		return true;
	}

	public int blockedCount() {
		return cache.size();
	}
}
