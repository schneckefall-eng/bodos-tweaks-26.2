package de.bodo.bodostweaks;

import de.bodo.bodostweaks.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BodosTweaksClient implements ClientModInitializer {
	public static final String MOD_ID = "bodostweaks";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		ModConfig.load();
		LOGGER.info("BoDo's Tweaks geladen (Minecraft 26.2, Mixins: LocalPlayer, MultiPlayerGameMode)");
	}
}
