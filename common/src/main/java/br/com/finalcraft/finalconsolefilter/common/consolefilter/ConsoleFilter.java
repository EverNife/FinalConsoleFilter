package br.com.finalcraft.finalconsolefilter.common.consolefilter;

import br.com.finalcraft.finalconsolefilter.common.consolefilter.filters.JavaFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The single place that arms and disarms every logging hook this plugin installs.
 *
 * <p>A hook is global state of a logging framework, so it survives a plugin disable on its own: the
 * only thing that takes it back is the undo the installer hands over. Every {@code applyFilter()}
 * therefore returns a {@link Runnable}, and this class keeps them so {@link #uninstall()} can run
 * them in reverse.</p>
 *
 * <p>Hooks that need a platform library live in the platform module and are handed here by the entry
 * point through {@link #register(Runnable)} - the JVM only links a method's references when it runs,
 * so keeping them out of this class is what lets a platform without that library still load it.</p>
 */
public class ConsoleFilter {

    private static final List<Runnable> UNINSTALLERS = Collections.synchronizedList(new ArrayList<>());

    /** Arms the hooks that work on any platform. */
    public static void install() {
        register(JavaFilter.applyFilter());
    }

    /** Takes over one platform hook's undo, so {@link #uninstall()} covers it too. */
    public static void register(Runnable uninstaller) {
        UNINSTALLERS.add(uninstaller);
    }

    /** Disarms every hook armed so far, newest first. */
    public static void uninstall() {
        synchronized (UNINSTALLERS) {
            for (int i = UNINSTALLERS.size() - 1; i >= 0; i--) {
                UNINSTALLERS.get(i).run();
            }
            UNINSTALLERS.clear();
        }
    }

}
