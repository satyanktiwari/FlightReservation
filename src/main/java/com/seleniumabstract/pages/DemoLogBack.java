package com.seleniumabstract.pages;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DemoLogBack {
    private static final Logger log = LoggerFactory.getLogger(DemoLogBack.class);

    public static void main(String[] args) {
        // write a simple logback example to log messages at different levels
        System.out.println("Logging messages at different levels using Logback:");
        log.trace("This is a TRACE level message");
        log.debug("This is a DEBUG level message");
        log.info("This is an INFO level message");
        log.warn("This is a WARN level message");
        log.error("This is an ERROR level message");

    }

}
