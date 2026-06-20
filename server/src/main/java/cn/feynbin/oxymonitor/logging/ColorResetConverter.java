package cn.feynbin.oxymonitor.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

public class ColorResetConverter extends ClassicConverter {

    private static final String RESET = "\u001b[0m";

    @Override
    public String convert(ILoggingEvent event) {
        int levelInt = event.getLevel().toInt();
        if (levelInt == Level.ERROR_INT
                || levelInt == Level.WARN_INT
                || levelInt == Level.INFO_INT
                || levelInt == Level.DEBUG_INT) {
            return RESET;
        }
        return "";
    }
}
