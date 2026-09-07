package br.com.finalcraft.finalconsolefilter.common.config;

import br.com.finalcraft.evernifecore.config.ConfigFactory;
import br.com.finalcraft.evernifecore.ecplugin.ECPluginData;
import br.com.finalcraft.evernifecore.locale.scanner.FCLocaleScanner;
import br.com.finalcraft.everyconfig.config.Config;
import br.com.finalcraft.finalconsolefilter.common.commands.CMDCoreCommand;

/**
 * Owns the plugin's only config file and the order it loads in. Reading a block is not its job -
 * {@link CFSettings} owns the {@code HidePatterns} keys end to end.
 */
public class ConfigManager {

    public static Config mainConfig;

    public static void initialize(ECPluginData plugin) {
        mainConfig = ConfigFactory.open(plugin, "config.yml");
        CFSettings.load(mainConfig);

        //The command tree builds the @SubCMD descriptions by itself, but never the standalone
        //@FCLocale fields; without this scan they stay null.
        FCLocaleScanner.scanForLocale(plugin, false, CMDCoreCommand.class);
    }

    /** Re-reads config.yml from disk. Safe from the reload hook or from a command. */
    public static void reload() {
        mainConfig.reload();
        CFSettings.load(mainConfig);
    }

}
