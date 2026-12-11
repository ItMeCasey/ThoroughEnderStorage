package com.itmecasey.thoroughenderstorage.version;

import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.v1_21_1.VersionBridge1211;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge1211());
    }
}
