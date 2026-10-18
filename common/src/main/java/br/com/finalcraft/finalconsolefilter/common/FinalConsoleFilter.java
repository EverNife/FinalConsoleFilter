package br.com.finalcraft.finalconsolefilter.common;

import br.com.finalcraft.evernifecore.ecplugin.ECBootstrap;
import br.com.finalcraft.evernifecore.ecplugin.ECPluginData;
import br.com.finalcraft.evernifecore.ecplugin.IECPluginBootstrap;
import br.com.finalcraft.finalconsolefilter.common.commands.CommandRegisterer;
import br.com.finalcraft.finalconsolefilter.common.config.ConfigManager;
import br.com.finalcraft.finalconsolefilter.common.consolefilter.ConsoleFilter;

/**
 * The platform-agnostic bootstrap: every enable phase both entry points would share lives HERE,
 * once. Each platform main class implements this interface on top of its platform base class, which
 * bridges the platform lifecycle into these hooks, and adds its platform-specific hooks through
 * {@code onECPluginEnablePost()}.
 *
 * <p>{@link #get()} reads an {@link ECBootstrap} the core fills and empties along the lifecycle, so
 * anything static can reach the running plugin's logger and data folder.</p>
 */
public interface FinalConsoleFilter extends IECPluginBootstrap {

    ECBootstrap<FinalConsoleFilter> INSTANCE = ECBootstrap.of(FinalConsoleFilter.class);

    /**
     * The plugin running on this server, whatever the platform, or {@code null} while there is none:
     * before it is built and again once it has shut down.
     */
    static FinalConsoleFilter get() {
        return INSTANCE.get();
    }

    @Override
    default void onECPluginEnable() {
        ECPluginData pd = getPluginData();

        //The rules have to be in memory before any hook is armed: loading them logs a line per rule,
        //and those lines travel through whatever is already installed.
        getLog().info("§aLoading Configuration...");
        ConfigManager.initialize(pd);

        getLog().info("§aRegistering Commands...");
        CommandRegisterer.registerCommands(pd);

        getLog().info("§aApplying Filters...");
        ConsoleFilter.install();
    }

    /**
     * Takes back the hooks {@link #onECPluginEnable()} armed. They are global state of the logging
     * framework, not listeners or commands, so the default {@code onECPluginShutdownPre()} does not
     * reach them: without this a disabled plugin keeps filtering, and every re-enable arms one more
     * hook.
     */
    @Override
    default void onECPluginShutdown() {
        ConsoleFilter.uninstall();
    }

    @Override
    default void onECPluginReload() {
        ConfigManager.reload();
    }
}
