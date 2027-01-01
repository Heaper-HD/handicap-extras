package com.heaper.client;

import com.heaper.client.behaviour.ClientBehaviourManager;import com.heaper.client.combo.ExtraClientCombos;
import com.heaper.client.effects.HudEffects;
import com.heaper.client.handicap.ExtraClientHandicaps;import com.heaper.client.platform.ClientServices;
import com.heaper.client.platform.ExtraClientEvents;
import com.heaper.client.rope.TetherClient;
import com.heaper.client.text.TextRefresher;
import com.heaper.handicaps.Bipolarity;
import com.heaper.network.BipolarityPayload;
import com.heaper.network.CameraJoltPayload;
import com.heaper.network.MultiplayerSettingPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class HandicapExtrasClient {
	public static void init() {
		ExtraClientHandicaps.init();
		ExtraClientCombos.init();
		ClientBehaviourManager.register();
		TetherClient.register();
		TextRefresher.register();
		HudEffects.init();

		ClientServices.platform().registerReceiver(CameraJoltPayload.TYPE, payload -> {
			LocalPlayer p = Minecraft.getInstance().player;
			if (p == null) return;
			p.setXRot(Math.clamp(p.getXRot() + payload.pitch(), -90f, 90f));
			p.setYRot(p.getYRot() + payload.yaw());
		});
		ClientServices.platform().registerReceiver(MultiplayerSettingPayload.TYPE,
				payload -> ClientMultiplayerSetting.enabled = payload.enabled());
		ClientServices.platform().registerReceiver(BipolarityPayload.TYPE, payload -> Bipolarity.clientPhase =
				new Bipolarity.Phase(Bipolarity.Combat.values()[payload.combat()], Bipolarity.Diet.values()[payload.diet()]));
		ExtraClientEvents.CLIENT_DISCONNECT.register(mc -> {
			ClientMultiplayerSetting.enabled = false;
			Bipolarity.clientPhase = Bipolarity.Phase.NORMAL;
		});
	}
}