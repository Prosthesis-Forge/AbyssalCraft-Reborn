package com.shinoow.abyssalcraft;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Every text that the code names by its whole key is in the English language file. */
class LanguageTest {
    private static final Pattern USED = Pattern.compile("translatable\\(\\s*\"([^\"]*[^\".])\"");
    private static final Pattern WRITTEN = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:", Pattern.MULTILINE);
    /** The texts of the game itself that the mod uses. */
    private static final Set<String> VANILLA = Set.of("chat.type.text", "gui.cancel", "gui.done");

    @Test
    void everyTextIsWritten() throws IOException {
        Path root = ArchitectureCheck.findRoot(Path.of(""));
        Set<String> missing = new TreeSet<>();
        try (Stream<Path> files = Files.walk(root.resolve("src/main/java"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) missing.addAll(find(USED, file));
        }
        missing.removeAll(find(WRITTEN, root.resolve("src/main/resources/assets/abyssalcraft/lang/en_us.json")));
        missing.removeAll(VANILLA);
        assertEquals(Set.of(), missing, "Texts without a translation");
    }

    private static Set<String> find(Pattern pattern, Path file) throws IOException {
        Set<String> found = new TreeSet<>();
        Matcher matcher = pattern.matcher(Files.readString(file));
        while (matcher.find()) found.add(matcher.group(1));
        return found;
    }
}
