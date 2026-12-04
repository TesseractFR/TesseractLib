package onl.tesseract.lib.logger;

import org.slf4j.Logger;
import org.slf4j.event.Level;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class LoggerFactory {

    private static final Map<String, LoggerWrapper> loggers = new ConcurrentHashMap<>();
    private static volatile Level defaultLevel = Level.INFO;

    private LoggerFactory() {
    }

    public static Level getDefaultLevel() {
        return defaultLevel;
    }

    public static void setDefaultLevel(Level level) {
        defaultLevel = level;
    }

    public static Logger getLogger(Class<?> forClass) {
        return getLogger(forClass.getName());
    }

    public static Logger getLogger(String name) {
        return loggers.computeIfAbsent(name,
                n -> new LoggerWrapper(org.slf4j.LoggerFactory.getLogger(n), defaultLevel));
    }

    public static void setLogLevel(Class<?> forClass, Level level) {
        ((LoggerWrapper) getLogger(forClass)).setLevel(level);
    }

    public static void setLogLevel(String name, Level level) {
        ((LoggerWrapper) getLogger(name)).setLevel(level);
    }

    public static Collection<String> getKnownLoggers() {
        return loggers.keySet();
    }
}
