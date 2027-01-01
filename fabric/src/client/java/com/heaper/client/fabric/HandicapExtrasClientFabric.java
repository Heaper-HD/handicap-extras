package com.heaper.client.fabric;

import com.heaper.client.HandicapExtrasClient;
import com.heaper.client.platform.ClientServices;
import net.fabricmc.api.ClientModInitializer;

public class HandicapExtrasClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientServices.set(new FabricClientPlatform());
        FabricClientEvents.register();
        HandicapExtrasClient.init();
    }
}
