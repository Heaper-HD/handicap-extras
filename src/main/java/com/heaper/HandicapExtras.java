package com.heaper;

import com.handicap.Handicap;
import com.heaper.chat.ChatPipeline;
import com.heaper.network.*;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HandicapExtras implements ModInitializer {
	public static final String MOD_ID = "handicap_extras";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(CameraJoltPayload.TYPE, CameraJoltPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ImpulsePayload.TYPE, ImpulsePayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(TetherPayload.TYPE, TetherPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(StrainPayload.TYPE, StrainPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ExtraMaskPayload.TYPE, ExtraMaskPayload.CODEC);

		ExtraMaskSync.register();

		ExtraHandicapsRegistry.init();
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
