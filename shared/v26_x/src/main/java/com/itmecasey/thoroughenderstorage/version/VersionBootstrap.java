package com.itmecasey.thoroughenderstorage.version;

import com.itmecasey.thoroughenderstorage.platform.VersionBridge;
import com.itmecasey.thoroughenderstorage.v26_x.VersionBridge26x;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge26x());
    }
}
