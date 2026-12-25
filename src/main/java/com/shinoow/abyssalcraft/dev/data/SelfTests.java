package com.shinoow.abyssalcraft.dev.data;

import com.shinoow.abyssalcraft.dev.data.client.ClientColorsSelfTest;
import com.shinoow.abyssalcraft.dev.validation.ContentTests;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Tests the content once it is registered, and the data files once they are written. */
public final class SelfTests {

    private SelfTests() {}

    /** Adds the tests to the data run, after every generator. */
    public static void register() {
        if (Datagen.HAS_ITEM_STACKS) Datagen.add("Content tests", sink -> ContentTests.run(sink.registries()));
        if (Platform.isPhysicalClient()) Datagen.add("Color tests", sink -> ClientColorsSelfTest.run());
        Datagen.add("Resource checks", sink -> resources(new ResourceFiles(sink.output())));
    }

    private static void resources(ResourceFiles files) {
        AssetCheck.run(files);
        DataCheck.run(files);
        TemplateCheck.run(files);
        LanguageCheck.run(files);
    }
}
