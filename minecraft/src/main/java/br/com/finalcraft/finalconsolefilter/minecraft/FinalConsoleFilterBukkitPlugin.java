package br.com.finalcraft.finalconsolefilter.minecraft;

import br.com.finalcraft.evernifecore.ecplugin.annotations.ECPlugin;
import br.com.finalcraft.evernifecore.minecraft.ecplugin.ECBukkitPlugin;
import br.com.finalcraft.finalconsolefilter.common.FinalConsoleFilter;
import br.com.finalcraft.finalconsolefilter.common.consolefilter.ConsoleFilter;
import br.com.finalcraft.finalconsolefilter.minecraft.consolefilter.filters.Log4jFilter;

/**
 * Bukkit entry point. The shared wiring lives in {@link FinalConsoleFilter} (common);
 * {@link ECBukkitPlugin} bridges the Bukkit lifecycle into it. Only the Log4j hook lives here,
 * because only this platform has a Log4j stack to hook.
 */
@ECPlugin(
        bstatsID = "14682",
        spigotID = "100839"
)
public class FinalConsoleFilterBukkitPlugin extends ECBukkitPlugin implements FinalConsoleFilter {

    @Override
    public void onECPluginEnablePost() {
        //Handed to the shared facade so the shutdown takes it back with the rest.
        ConsoleFilter.register(Log4jFilter.applyFilter());
    }

}
