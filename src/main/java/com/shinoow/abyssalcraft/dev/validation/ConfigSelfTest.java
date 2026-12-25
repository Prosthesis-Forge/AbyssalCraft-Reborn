package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.config.ConfigEditorModel;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ConfigCompat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Checks the entries of the configuration, their parsing and the editor. */
public final class ConfigSelfTest {

    private ConfigSelfTest() {}

    public static void run() {
        Set<String> fields = new HashSet<>();
        Map<Supplier<?>, String> suppliers = new IdentityHashMap<>();
        for (Field field : ACConfig.class.getDeclaredFields()) {
            if (Modifier.isPublic(field.getModifiers()) && Modifier.isStatic(field.getModifiers())
                    && Supplier.class.isAssignableFrom(field.getType())) {
                fields.add(field.getName());
                try {
                    Supplier<?> supplier = (Supplier<?>) field.get(null);
                    require(supplier != null, "config field is not initialized: " + field.getName());
                    require(suppliers.put(supplier, field.getName()) == null,
                        "config fields share an Entry: " + field.getName());
                } catch (IllegalAccessException ex) {
                    throw new IllegalStateException("Cannot inspect config field " + field.getName(), ex);
                }
            }
        }
        ACConfig.FEATURES.forEach((option, supplier) -> suppliers.put(supplier, option));
        Set<String> paths = new HashSet<>();
        Map<Supplier<?>, ConfigCompat.Entry<?>> entriesByIdentity = new IdentityHashMap<>();
        for (ConfigCompat.Entry<?> entry : ConfigCompat.entries()) {
            require(paths.add(entry.path()), "duplicate config path " + entry.path());
            require(entriesByIdentity.put(entry, entry) == null, "duplicate config Entry identity " + entry.path());
        }
        require(entriesByIdentity.keySet().equals(suppliers.keySet()),
            "a config field has no entry, or an entry no field");

        require(ComplexConfig.parseDimensionMappings(List.of(
            "abyssalcraft:abyssal_wasteland;1;Wasteland")).get(
                ACRef.id("abyssal_wasteland")).bookType() == 1,
            "dimension book mapping parse failed");
        require(ComplexConfig.parseDimensionMappings(List.of(
            "abyssalcraft:abyssal_wasteland;1", "abyssalcraft:abyssal_wasteland;2")).isEmpty(),
            "duplicate dimension book mapping did not fail closed");
        require(ComplexConfig.parseDimensionMappings(List.of(
            "abyssalcraft:abyssal_wasteland;5")).isEmpty(),
            "invalid dimension book mapping did not fail closed");
        ConfigEditorModel model = ConfigEditorModel.headless();
        require(model.validate("general.hardcore_mode").isEmpty(), "boolean parse failed");
        model.setValue("general.knowledge_sync_delay", "19");
        require(!model.validate("general.knowledge_sync_delay").isEmpty(), "range validation failed");
        model.reload();
        String original = model.value("client.particle_block");
        model.setValue("client.particle_block", Boolean.toString(!Boolean.parseBoolean(original)));
        require(model.save().isEmpty(), "save failed");
        require(model.value("client.particle_block").equals(Boolean.toString(!Boolean.parseBoolean(original))),
            "save/reload did not expose the new value");
        model.setValue("client.particle_block", original);
        require(model.save().isEmpty(), "restore save failed");

        System.out.println("RR_CONFIG_SELF_TEST_OK defined=" + fields.size());
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
