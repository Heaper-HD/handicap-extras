package com.heaper;

import com.handicap.Handicap;
import com.heaper.chat.ChatPipeline;
import com.heaper.combo.ComboRegistry;
import com.heaper.network.*;

import com.heaper.platform.Services;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HandicapExtras {
	public static final String MOD_ID = "handicap_extras";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static void init() {
		Services.platform().registerClientbound(CameraJoltPayload.TYPE, CameraJoltPayload.CODEC);
		Services.platform().registerClientbound(ImpulsePayload.TYPE, ImpulsePayload.CODEC);
		Services.platform().registerClientbound(TetherPayload.TYPE, TetherPayload.CODEC);
		Services.platform().registerClientbound(MultiplayerSettingPayload.TYPE, MultiplayerSettingPayload.CODEC);
		Services.platform().registerClientbound(BipolarityPayload.TYPE, BipolarityPayload.CODEC);

		ExtraHandicapsRegistry.init();
		ComboRegistry.init();
		LOGGER.info(Handicap.values().length + " handicaps registered.");
		if (Handicap.values().length > 192) {
			throw new IllegalStateException("Too many handicaps (" + Handicap.values().length + "): the sync mask only holds 128");
		}

		ExtraHandicapManager.register();
		ChatPipeline.register();

		LOGGER.info("Handicap Extras loaded.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
