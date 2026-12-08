package com.liangforstudy.deaththekid;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.liangforstudy.deaththekid.data.MeisterMode;
import com.liangforstudy.deaththekid.input.KeybindDefaults;
import com.liangforstudy.deaththekid.skill.CastResult;
import com.liangforstudy.deaththekid.skill.Skill;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Text rules from docs/spec.md: every string exists in English, Japanese, Spanish and
 * Simplified Chinese, and every key the code uses is translated.
 */
class LangFilesTest {
    private static final List<String> LANGUAGES = List.of("en_us", "ja_jp", "es_es", "zh_cn");

    private static JsonObject load(String language) throws Exception {
        String path = "/assets/deaththekid/lang/" + language + ".json";
        try (InputStream in = LangFilesTest.class.getResourceAsStream(path)) {
            assertNotNull(in, "missing " + path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void allFourLanguagesHaveExactlyTheSameKeys() throws Exception {
        Set<String> english = load("en_us").keySet();
        for (String language : LANGUAGES) {
            Set<String> keys = load(language).keySet();
            Set<String> missing = new TreeSet<>(english);
            missing.removeAll(keys);
            Set<String> extra = new TreeSet<>(keys);
            extra.removeAll(english);
            assertTrue(missing.isEmpty(), language + " is missing " + missing);
            assertTrue(extra.isEmpty(), language + " has keys English doesn't: " + extra);
        }
    }

    @Test
    void noEmptyTextNoLineBreaksAndSamePlaceholderCount() throws Exception {
        JsonObject english = load("en_us");
        for (String language : LANGUAGES) {
            JsonObject lang = load(language);
            for (String key : lang.keySet()) {
                String text = lang.get(key).getAsString();
                assertFalse(text.isBlank(), language + " " + key + " is empty");
                assertFalse(text.contains("%n") || text.contains("\n") || text.contains("\r"),
                        language + " " + key + " has a line break");
                assertFalse(text.contains("§"), language + " " + key + " has a colour code");
                assertEquals(count(english.get(key).getAsString()), count(text),
                        language + " " + key + ": number of %s placeholders differs from English");
            }
        }
    }

    @Test
    void keysUsedByCodeAreTranslated() throws Exception {
        JsonObject english = load("en_us");
        assertTrue(english.has(KeybindDefaults.CATEGORY));
        for (var key : KeybindDefaults.ALL) assertTrue(english.has(key.translationKey()), key.translationKey());
        for (var result : MeisterMode.Result.values()) assertTrue(english.has(result.messageKey()), result.messageKey());
        for (var skill : Skill.values()) assertTrue(english.has(skill.nameKey()), skill.nameKey());
        for (var result : CastResult.values()) {
            if (result != CastResult.SUCCESS) assertTrue(english.has(result.messageKey()), result.messageKey());
        }
        assertTrue(english.has("message.deaththekid.skill.placeholder"));
        assertTrue(english.has("message.deaththekid.not_available"));
    }

    private static int count(String text) {
        int n = 0;
        for (int i = text.indexOf("%s"); i >= 0; i = text.indexOf("%s", i + 2)) n++;
        return n;
    }
}
