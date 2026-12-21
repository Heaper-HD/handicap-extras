package com.heaper.client;

import com.heaper.client.effects.HudEffects;
import com.heaper.client.platform.ClientServices;
import com.heaper.client.rope.TetherClient;
import com.heaper.client.text.TextRefresher;
import com.heaper.network.CameraJoltPayload;
import com.heaper.network.ExtraMask;
import com.heaper.network.ExtraMaskPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public class HandicapExtrasClient {
	public static void init() {
		ExtraClientHandicapsRegistry.init();
		ExtraClientHandicapManager.register();
		TetherClient.register();
		TextRefresher.register();
		HudEffects.init();

		ClientServices.platform().registerReceiver(CameraJoltPayload.TYPE, payload -> {
			LocalPlayer p = Minecraft.getInstance().player;
			if (p == null) return;
			p.setXRot(Math.clamp(p.getXRot() + payload.pitch(), -90f, 90f));
			p.setYRot(p.getYRot() + payload.yaw());
		});
		ClientServices.platform().registerReceiver(ExtraMaskPayload.TYPE, ExtraMask::apply);
	}
}