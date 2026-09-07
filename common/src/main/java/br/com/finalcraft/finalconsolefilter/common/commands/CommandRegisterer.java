package br.com.finalcraft.finalconsolefilter.common.commands;

import br.com.finalcraft.evernifecore.commands.finalcmd.FinalCMDManager;
import br.com.finalcraft.evernifecore.ecplugin.ECPluginData;

public class CommandRegisterer {

    public static void registerCommands(ECPluginData pluginData) {

        FinalCMDManager.registerCommand(pluginData, CMDCoreCommand.class);

    }

}
