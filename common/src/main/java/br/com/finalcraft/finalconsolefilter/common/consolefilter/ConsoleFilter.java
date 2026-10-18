package br.com.finalcraft.finalconsolefilter.common.consolefilter;

import br.com.finalcraft.finalconsolefilter.common.consolefilter.filters.JavaFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Arms and disarms the logging hooks that work on any platform.
 *
 * <p>A hook is global state of a logging framework, so it survives a plugin disable on its own: the
 * only thing that takes it back is the undo the installer hands over. Every {@code applyFilter()}
 * therefore returns a {@link Runnable}, and this class keeps them so {@link #uninstall()} can run
 * them in reverse. A hook that needs a platform library is armed and disarmed by that platform's
 * entry point.</p>
 */
public class ConsoleFilter {

    private static final List<Runnable> UNINSTALLERS = Collections.synchronizedList(new ArrayList<>());

    /** Arms the hooks that work on any platform. */
    public static void install() {
        UNINSTALLERS.add(JavaFilter.applyFilter());
    }

    /** Disarms every hook {@link #install()} armed, newest first. */
    public static void uninstall() {
        synchronized (UNINSTALLERS) {
            for (int i = UNINSTALLERS.size() - 1; i >= 0; i--) {
                UNINSTALLERS.get(i).run();
            }
            UNINSTALLERS.clear();
        }
    }

}
