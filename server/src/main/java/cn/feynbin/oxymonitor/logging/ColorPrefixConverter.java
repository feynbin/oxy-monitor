package cn.feynbin.oxymonitor.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

public class ColorPrefixConverter extends ClassicConverter {

    private static final String RED     = "\u001b[31m";
    private static final String YELLOW  = "\u001b[33m";
    private static final String BLUE    = "\u001b[34m";
    private static final String MAGENTA = "\u001b[35m";

    @Override
    public String convert(ILoggingEvent event) {
        switch (event.getLevel().toInt()) {
            case Level.ERROR_INT:
                return RED;
            case Level.WARN_INT:
                return YELLOW;
            case Level.INFO_INT:
                return BLUE;
            case Level.DEBUG_INT:
                return MAGENTA;
            default:
                return "";
        }
    }
}
