package br.com.finalcraft.finalconsolefilter.common.consolefilter.filters;

import br.com.finalcraft.finalconsolefilter.common.config.CFSettings;

import java.util.logging.Filter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Hides matching lines from {@code java.util.logging}, the one logging stack that exists on every
 * platform.
 *
 * <p>This runs inside the logging pipeline, on the thread that logged, so nothing in here may log:
 * it would re-enter the pipeline it is filtering.</p>
 */
public class JavaFilter implements Filter {

    @Override
    public boolean isLoggable(LogRecord record) {
        return !CFSettings.shouldBlockMessage(record.getMessage());
    }

    /**
     * Installs on the JUL root logger.
     *
     * <p>A JUL logger holds ONE filter, so this replaces whatever was there - including another
     * plugin's. The returned undo puts the previous one back rather than clearing the slot.</p>
     *
     * @return the undo, to be run at shutdown.
     */
    public static Runnable applyFilter() {
        Logger rootLogger = Logger.getLogger("");
        Filter previous = rootLogger.getFilter();
        rootLogger.setFilter(new JavaFilter());
        return () -> rootLogger.setFilter(previous);
    }

}
