package br.com.finalcraft.finalconsolefilter.common.commands;

import br.com.finalcraft.evernifecore.commands.finalcmd.implementation.FinalCMDPluginCommand;
import br.com.finalcraft.evernifecore.config.ConfigFactory;
import br.com.finalcraft.evernifecore.dynamiccommand.DynamicCommandManager;
import br.com.finalcraft.evernifecore.ecplugin.Bootstraps;
import br.com.finalcraft.evernifecore.ecplugin.ECPluginData;
import br.com.finalcraft.evernifecore.locale.FCLocaleManager;
import br.com.finalcraft.evernifecore.testing.FinalCmdTestHarness;
import br.com.finalcraft.evernifecore.testing.TempDirNobodyCleans;
import br.com.finalcraft.evernifecore.testing.TestCommandSender;
import br.com.finalcraft.finalconsolefilter.common.FinalConsoleFilter;
import br.com.finalcraft.finalconsolefilter.common.PermissionNodes;
import br.com.finalcraft.finalconsolefilter.common.config.CFSettings;
import br.com.finalcraft.finalconsolefilter.common.config.ConfigManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CMDCoreCommandTest {

    @TempDirNobodyCleans
    Path dataFolder;

    private FinalCmdTestHarness harness;
    private FinalCMDPluginCommand command;

    @BeforeEach
    void setUp() {
        harness = new FinalCmdTestHarness("FinalConsoleFilter", dataFolder);
        //the list links are owned by the running plugin, which this test stands in for
        new FinalConsoleFilter() {
            @Override
            public ECPluginData getPluginData() {
                return harness.ecPluginData;
            }
        }.runECPluginInstantiate();
        command = harness.register(CMDCoreCommand.class);
        FCLocaleManager.loadLocale(harness.ecPluginData, CMDCoreCommand.class);
        ConfigManager.mainConfig = ConfigFactory.open(harness.ecPluginData, "config.yml");
        //the rule set is static and other tests share the JVM
        new ArrayList<>(CFSettings.getRegexList()).forEach(pattern -> CFSettings.removeRule(pattern.pattern()));
        new ArrayList<>(CFSettings.getContainsList()).forEach(CFSettings::removeRule);
    }

    @AfterEach
    void tearDown() {
        harness.close();
        Bootstraps.forgetAll();
    }

    @Test
    void addRegexAnswersToAnyCasing() {
        TestCommandSender admin = new TestCommandSender("admin").grant(PermissionNodes.COMMAND_ADDREGEX);

        harness.dispatch(command, admin, "addregex lower.*");
        harness.dispatch(command, admin, "addRegex camel.*");
        harness.dispatch(command, admin, "ADDREGEX upper.*");

        assertEquals(Arrays.asList("lower.*", "camel.*", "upper.*"),
                CFSettings.getRegexList().stream().map(Pattern::pattern).collect(Collectors.toList()));
    }

    @Test
    void aRuleIsStoredVerbatimEvenWhenItLooksLikeAFlag() {
        TestCommandSender admin = new TestCommandSender("admin").grant(PermissionNodes.COMMAND_ADD);

        harness.dispatch(command, admin, "add -foo bar");
        harness.dispatch(command, admin, "add -- -baz");

        assertEquals(Arrays.asList("-foo bar", "-- -baz"), CFSettings.getContainsList());
    }

    @Test
    void theListClickRemovesOnlyForWhoeverHoldsTheRemovePermission() {
        CFSettings.addContains("abra cadabra");
        TestCommandSender lister = new TestCommandSender("lister").grant(PermissionNodes.COMMAND_LIST);
        harness.dispatch(command, lister, "list");

        String click = lister.clickValueOfMessageContaining("ContainsRule-1");
        assertNotNull(click);
        UUID link = UUID.fromString(click.substring(click.lastIndexOf(' ') + 1));

        //the lister can see the rules but was never allowed to remove one
        DynamicCommandManager.find(link).runAction(lister);
        assertTrue(CFSettings.getContainsList().contains("abra cadabra"));
        lister.assertAnyMessageContains(PermissionNodes.COMMAND_REMOVE);

        TestCommandSender remover = new TestCommandSender("remover").grant(PermissionNodes.COMMAND_REMOVE);
        DynamicCommandManager.find(link).runAction(remover);
        assertFalse(CFSettings.getContainsList().contains("abra cadabra"));
        remover.assertAnyMessageContains("abra cadabra");
    }

}
