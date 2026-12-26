package com.shinoow.abyssalcraft.platform.client;

import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;

/** Asks Iris or Oculus whether a shader pack draws the world. A pack leaves out what mods draw with programs of their own. */
final class ShaderPacks {

    private static final String API = "net.irisshaders.iris.api.v0.IrisApi";
    private static final BooleanSupplier IN_USE = find();

    private ShaderPacks() {}

    static boolean areInUse() {
        return IN_USE.getAsBoolean();
    }

    private static BooleanSupplier find() {
        try {
            Class<?> type = Class.forName(API);
            Object api = type.getMethod("getInstance").invoke(null);
            Method inUse = type.getMethod("isShaderPackInUse");
            return () -> {
                try {
                    return (boolean) inUse.invoke(api);
                } catch (ReflectiveOperationException exception) {
                    return false;
                }
            };
        } catch (ReflectiveOperationException absent) {
            return () -> false;
        }
    }
}
