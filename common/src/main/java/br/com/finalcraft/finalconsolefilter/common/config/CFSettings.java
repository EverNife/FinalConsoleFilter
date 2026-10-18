package br.com.finalcraft.finalconsolefilter.common.config;

import br.com.finalcraft.evernifecore.logger.ECLogger;
import br.com.finalcraft.everyconfig.config.Config;
import br.com.finalcraft.finalconsolefilter.common.FinalConsoleFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The rule set: what the admin wrote in {@code config.yml}, and the predicate every console line is
 * measured against.
 *
 * <p>{@link #shouldBlockMessage(String)} runs once per logged line, on whichever thread logged it,
 * while a command or a reload may be rewriting the rules. So the rules live in ONE immutable
 * snapshot published by a single volatile write - a lock on this path would serialise every logging
 * thread in the server on one monitor.</p>
 */
public class CFSettings {

    private static final String CONTAINS_PATH = "HidePatterns.ContainsList";
    private static final String REGEX_PATH    = "HidePatterns.RegexList";

    static final String CONTAINS_COMMENT = "Any console line CONTAINING one of these texts is hidden. Case insensitive.";
    static final String REGEX_COMMENT    = "Any console line MATCHING one of these regexes IN FULL is hidden. Case sensitive.";

    private static volatile Rules rules = Rules.EMPTY;

    public static List<String> getContainsList() {
        return rules.contains;
    }

    public static List<Pattern> getRegexList() {
        return rules.regexes;
    }

    public static void load(Config config) {
        List<String> containsDefaults = new ArrayList<>(Arrays.asList(
                "abra cadabra",
                "issued server command: /cmapi",
                "issued server command: /ecdcmd"
        ));

        List<String> rawContains = config.getOrSetValueIfAbsent(CONTAINS_PATH, containsDefaults);
        List<String> rawRegexes = config.getOrSetValueIfAbsent(REGEX_PATH, new ArrayList<String>());
        setCodeComment(config, CONTAINS_PATH, CONTAINS_COMMENT);
        setCodeComment(config, REGEX_PATH, REGEX_COMMENT);

        List<String> contains = new ArrayList<>();
        for (String text : rawContains) {
            if (text.isEmpty()) {
                getLog().warning("Skipping an empty TextContains rule");
                continue;
            }
            getLog().info("Adding Console Filter TextContains [{}]", text);
            contains.add(text);
        }

        List<Pattern> regexes = new ArrayList<>();
        for (String regex : rawRegexes) {
            try {
                if (regex.isEmpty()) {
                    throw new IllegalArgumentException("Regex cannot be empty");
                }
                Pattern pattern = Pattern.compile(regex);
                getLog().info("Adding Console Filter Regex [{}]", pattern.pattern());
                regexes.add(pattern);
            } catch (Throwable e) {
                getLog().warning("Failed to load regex [{}]", regex, e);
            }
        }

        setRules(contains, regexes);
        config.saveIfNewSeededDefaults();
        config.saveIfDirty();
    }

    /**
     * The code owns these comments: one edited by hand goes back to this text on the next load. Only
     * rewritten when it differs, so an untouched file is not saved on every load.
     */
    static void setCodeComment(Config config, String path, String comment) {
        if (!comment.equals(config.getComment(path))) {
            config.setComment(path, comment);
        }
    }

    /**
     * Publishes a rule set already compiled and already reported on - the tail of {@link #load} and
     * the way a test reaches {@link #shouldBlockMessage} without a config file behind it.
     */
    static void setRules(List<String> contains, List<Pattern> regexes) {
        rules = new Rules(contains, regexes);
    }

    /** @return false when an equal text is already listed. */
    public static boolean addContains(String text) {
        Rules current = rules;
        for (String existing : current.contains) {
            if (existing.equalsIgnoreCase(text)) {
                return false;
            }
        }
        List<String> contains = new ArrayList<>(current.contains);
        contains.add(text);
        rules = new Rules(contains, current.regexes);
        save();
        return true;
    }

    /** @return false when an equal pattern is already listed. */
    public static boolean addRegex(Pattern pattern) {
        Rules current = rules;
        for (Pattern existing : current.regexes) {
            if (existing.pattern().equals(pattern.pattern())) {
                return false;
            }
        }
        List<Pattern> regexes = new ArrayList<>(current.regexes);
        regexes.add(pattern);
        rules = new Rules(current.contains, regexes);
        save();
        return true;
    }

    /**
     * Drops the first rule spelled like this, regexes before texts - the order the command has always
     * searched in.
     *
     * @return false when nothing matched.
     */
    public static boolean removeRule(String textOrRegex) {
        Rules current = rules;

        List<Pattern> regexes = new ArrayList<>(current.regexes);
        for (int i = 0; i < regexes.size(); i++) {
            if (regexes.get(i).pattern().equalsIgnoreCase(textOrRegex)) {
                regexes.remove(i);
                rules = new Rules(current.contains, regexes);
                save();
                return true;
            }
        }

        List<String> contains = new ArrayList<>(current.contains);
        for (int i = 0; i < contains.size(); i++) {
            if (contains.get(i).equalsIgnoreCase(textOrRegex)) {
                contains.remove(i);
                rules = new Rules(contains, current.regexes);
                save();
                return true;
            }
        }

        return false;
    }

    public static boolean shouldBlockMessage(String message) {
        if (message == null) {
            return false;
        }

        Rules snapshot = rules;

        if (!snapshot.containsLowerCase.isEmpty()) {
            String lowerCase = message.toLowerCase(Locale.ROOT);
            for (String contains : snapshot.containsLowerCase) {
                if (lowerCase.contains(contains)) {
                    return true;
                }
            }
        }

        for (Pattern pattern : snapshot.regexes) {
            if (pattern.matcher(message).matches()) {
                return true;
            }
        }

        return false;
    }

    private static void save() {
        Rules snapshot = rules;
        ConfigManager.mainConfig.setValue(CONTAINS_PATH, snapshot.contains);
        ConfigManager.mainConfig.setValue(REGEX_PATH,
                snapshot.regexes.stream().map(Pattern::pattern).collect(Collectors.toList()));
        ConfigManager.mainConfig.saveAsync();
    }

    private static ECLogger getLog() {
        return FinalConsoleFilter.get().getLog();
    }

    /**
     * One immutable snapshot of the rule set, so the hot path reads a consistent pair out of a single
     * volatile read. {@code contains} keeps the casing the admin typed, because that is what gets
     * written back to their file; {@code containsLowerCase} is the folded form the match uses.
     */
    private static class Rules {

        private static final Rules EMPTY = new Rules(Collections.emptyList(), Collections.emptyList());

        private final List<String> contains;
        private final List<String> containsLowerCase;
        private final List<Pattern> regexes;

        private Rules(List<String> contains, List<Pattern> regexes) {
            List<String> lowerCase = new ArrayList<>(contains.size());
            for (String text : contains) {
                lowerCase.add(text.toLowerCase(Locale.ROOT));
            }
            this.contains = Collections.unmodifiableList(new ArrayList<>(contains));
            this.containsLowerCase = Collections.unmodifiableList(lowerCase);
            this.regexes = Collections.unmodifiableList(new ArrayList<>(regexes));
        }
    }

}
