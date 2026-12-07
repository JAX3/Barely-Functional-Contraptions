package com.jax3.barelyfunctionalcontraptions;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every translation key written out in full in the code or the data files has an English line, so nothing shows up
 * in game as a raw key. Keys the code puts together while it runs (a prefix plus a status name) can't be checked here.
 */
class LangKeysTest {
    /** The project folder: unit tests may run from a subfolder of it. */
    private static final Path ROOT = root();
    private static final Path LANG = ROOT.resolve("src/main/resources/assets/barelyfunctionalcontraptions/lang/en_us.json");
    private static final Pattern IN_CODE = Pattern.compile("translatable(?:WithFallback)?\\(\\s*\"([^\"]+)\"\\s*[,)]");
    private static final Pattern IN_DATA = Pattern.compile("\"translate\"\\s*:\\s*\"([^\"]+)\"");
    /** Vanilla keys the mod reuses. */
    private static final Set<String> VANILLA = Set.of("commands.reload.failure", "book.pageIndicator", "container.crafting");

    @Test
    void everyKeyInTheCodeHasAnEnglishLine() throws IOException {
        JsonObject lang = JsonParser.parseString(Files.readString(LANG)).getAsJsonObject();
        Set<String> missing = new TreeSet<>();
        scan(ROOT.resolve("src/main/java"), ".java", IN_CODE, lang, missing);
        scan(ROOT.resolve("src/mc"), ".java", IN_CODE, lang, missing);
        scan(ROOT.resolve("src/main/resources/data"), ".json", IN_DATA, lang, missing);
        scan(ROOT.resolve("src/main/resources/assets"), ".json", IN_DATA, lang, missing);
        assertTrue(missing.isEmpty(), "Keys with no line in en_us.json: " + missing);
    }

    private static Path root() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            if (Files.isDirectory(dir.resolve("src/main/resources"))) return dir;
        }
        throw new IllegalStateException("Can't find the project folder from " + Path.of("").toAbsolutePath());
    }

    private static void scan(Path root, String suffix, Pattern pattern, JsonObject lang, Set<String> missing) throws IOException {
        if (!Files.isDirectory(root)) return;
        try (Stream<Path> files = Files.walk(root)) {
            for (Path file : files.filter(p -> p.toString().endsWith(suffix) && !p.equals(LANG)).toList()) {
                Matcher m = pattern.matcher(Files.readString(file));
                while (m.find()) {
                    String key = m.group(1);
                    if (!lang.has(key) && !VANILLA.contains(key)) missing.add(key + " (" + file.getFileName() + ")");
                }
            }
        }
    }
}
