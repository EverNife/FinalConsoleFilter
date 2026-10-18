package br.com.finalcraft.finalconsolefilter.common.config;

import br.com.finalcraft.everyconfig.config.Config;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The predicate every console line is measured against - the whole product of this plugin, and the
 * only piece of it a build can prove.
 */
class CFSettingsTest {

    private static void given(List<String> contains, List<String> regexes) {
        CFSettings.setRules(contains, regexes.stream().map(Pattern::compile).collect(Collectors.toList()));
    }

    @Test
    void containsMatchesIgnoringCase() {
        given(Collections.singletonList("Abra Cadabra"), Collections.emptyList());

        assertTrue(CFSettings.shouldBlockMessage("[12:00:00 INFO]: abra cadabra happened"));
        assertTrue(CFSettings.shouldBlockMessage("ABRA CADABRA"));
        assertFalse(CFSettings.shouldBlockMessage("nothing to see here"));
    }

    @Test
    void containsMatchesAMultiWordPhrase() {
        given(Collections.singletonList("issued server command: /tpa"), Collections.emptyList());

        assertTrue(CFSettings.shouldBlockMessage("Bob issued server command: /tpa Alice"));
        assertFalse(CFSettings.shouldBlockMessage("Bob issued server command: /home"));
    }

    @Test
    void regexHasToMatchTheWholeLine() {
        given(Collections.emptyList(), Collections.singletonList("\\[.*] Player \\w+ moved wrongly!"));

        assertTrue(CFSettings.shouldBlockMessage("[12:00:00 WARN] Player Bob moved wrongly!"));
        //the same text with anything appended no longer matches IN FULL, which is what tells this
        //apart from a find()-style search
        assertFalse(CFSettings.shouldBlockMessage("[12:00:00 WARN] Player Bob moved wrongly! (x2)"));
    }

    @Test
    void regexIsCaseSensitive() {
        given(Collections.emptyList(), Collections.singletonList("Player \\w+ moved wrongly!"));

        assertTrue(CFSettings.shouldBlockMessage("Player Bob moved wrongly!"));
        assertFalse(CFSettings.shouldBlockMessage("player Bob moved wrongly!"));
    }

    @Test
    void anEmptyRuleSetBlocksNothing() {
        given(Collections.emptyList(), Collections.emptyList());

        assertFalse(CFSettings.shouldBlockMessage("anything at all"));
    }

    @Test
    void aNullMessageIsNotBlocked() {
        given(Arrays.asList("abra cadabra"), Collections.singletonList(".*"));

        //a LogRecord may carry a null message, and asking a regex to match null would throw inside
        //the logging pipeline
        assertFalse(CFSettings.shouldBlockMessage(null));
    }

    @Test
    void bothListsAreConsulted() {
        given(Collections.singletonList("abra cadabra"), Collections.singletonList("Done \\(\\d+\\.\\d+s\\)!"));

        assertTrue(CFSettings.shouldBlockMessage("... abra cadabra ..."));
        assertTrue(CFSettings.shouldBlockMessage("Done (12.34s)!"));
        assertFalse(CFSettings.shouldBlockMessage("Done loading"));
    }

    @Test
    void aHandEditedRuleCommentGoesBackToTheCodesText(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("config.yml");
        Files.write(file, ("HidePatterns:\n"
                + "  # my own note\n"
                + "  ContainsList:\n"
                + "  - abra cadabra\n").getBytes(StandardCharsets.UTF_8));

        Config config = Config.open(file);
        CFSettings.setCodeComment(config, "HidePatterns.ContainsList", CFSettings.CONTAINS_COMMENT);
        config.saveIfDirty();

        Config reopened = Config.open(file);
        assertEquals(CFSettings.CONTAINS_COMMENT, reopened.getComment("HidePatterns.ContainsList"));
        assertEquals(Collections.singletonList("abra cadabra"), reopened.getStringList("HidePatterns.ContainsList"));
    }

}
