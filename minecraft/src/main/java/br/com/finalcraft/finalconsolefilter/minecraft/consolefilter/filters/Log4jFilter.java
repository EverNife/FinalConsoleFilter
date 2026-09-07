package br.com.finalcraft.finalconsolefilter.minecraft.consolefilter.filters;

import br.com.finalcraft.evernifecore.minecraft.consolefilter.base.BaseLog4jFilter;
import br.com.finalcraft.evernifecore.minecraft.version.MCVersion;
import br.com.finalcraft.everylibs.reflection.FCReflectionUtil;
import br.com.finalcraft.finalconsolefilter.common.FinalConsoleFilter;
import br.com.finalcraft.finalconsolefilter.common.config.CFSettings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Hides matching lines from Log4j2, which is the logging stack a Bukkit or Forge server actually
 * prints through.
 *
 * <p>This runs inside the logging pipeline, on the thread that logged, so nothing in here may log:
 * it would re-enter the pipeline it is filtering.</p>
 */
public class Log4jFilter extends BaseLog4jFilter {

	@Override
	public Result filter(LogEvent event) {
		if (CFSettings.shouldBlockMessage(event.getMessage().getFormattedMessage())){
			return Result.DENY;
		}

		return Result.NEUTRAL;
	}

	/**
	 * Adds this filter to the Log4j root logger.
	 *
	 * <p>Log4j ACCUMULATES filters, so this must run once per enable and the returned undo must run
	 * on disable - otherwise every reload leaves one more copy answering.</p>
	 *
	 * @return the undo, to be run at shutdown.
	 */
	public static Runnable applyFilter() {
		Logger rootLogger = (Logger) LogManager.getRootLogger();
		Log4jFilter filter = new Log4jFilter();
		rootLogger.addFilter(filter);

		replaceServerLoggerOn1_7_10();

		//Logger#addFilter delegates to its LoggerConfig, and the LoggerConfig is where the matching
		//removeFilter lives - the Logger itself only offers the adding half.
		return () -> rootLogger.get().removeFilter(filter);
	}

	/**
	 * On a 1.7.10 hybrid server the vanilla server class holds its own logger in a static final
	 * field and prints straight through it, bypassing the root logger this filter sits on. Swapping
	 * that field for a logger of ours is the only way those lines reach the filter.
	 *
	 * <p>Not undone at shutdown: the replacement logger is a plain Log4j logger, so leaving it in
	 * place changes nothing once the filter above is gone.</p>
	 */
	private static void replaceServerLoggerOn1_7_10() {
		if (!MCVersion.isEqual(MCVersion.v1_7_10) || !FCReflectionUtil.getClasses().isClassLoaded("net.minecraft.server.MinecraftServer")){
			return;
		}

		Logger newLogger = (Logger) LogManager.getLogger("FinalConsoleFilter");
		try {
			Class<?> clazz_MinecraftServer = FCReflectionUtil.getClasses().getClass("net.minecraft.server.MinecraftServer");
			Field theField = clazz_MinecraftServer.getDeclaredField("field_147145_h");
			theField.setAccessible(true);

			//Set Field to NonFinal
			Field modifiersField = Field.class.getDeclaredField("modifiers");
			modifiersField.setAccessible(true);
			modifiersField.setInt(theField, theField.getModifiers() & ~Modifier.FINAL);

			//Drop the cached accessors, which still enforce the final we just cleared
			Field overrideFieldAccessorField = Field.class.getDeclaredField("overrideFieldAccessor");
			Field fieldAccessorField = Field.class.getDeclaredField("fieldAccessor");
			Field rootField = Field.class.getDeclaredField("root");
			overrideFieldAccessorField.setAccessible(true);
			fieldAccessorField.setAccessible(true);
			rootField.setAccessible(true);
			overrideFieldAccessorField.set(theField, null);
			fieldAccessorField.set(theField, null);
			rootField.set(theField, null);

			//In fact change the field
			theField.set(null, newLogger);
			FinalConsoleFilter.get().getLog().info("Replacing DEFAULT LOGGER 'net.minecraft.server.MinecraftServer' field_147145_h");
		}catch (Exception e){
			//Reaching into Field.modifiers stopped working on Java 12+; on the Java 8 JVM a 1.7.10
			//server runs it still does. Report it instead of printing to the console we filter.
			FinalConsoleFilter.get().getLog().warning("Failed to replace the 1.7.10 default server logger", e);
		}
	}

}
