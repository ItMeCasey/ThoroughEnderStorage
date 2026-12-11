package com.itmecasey.thoroughenderstorage.fabric;

import net.fabricmc.api.ClientModInitializer;

public class ThoroughEnderStorageFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricVersionHelper.registerClient();
    }
}
