package com.seleniumabstract.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Demo class to exercise the logback.xml configuration.
 *
 * Pattern under test:
 * %d{HH:mm:ss.SSS} %-5level [%15.15t] %cyan(%-30.30logger{30}) : %m%n
 *
 * What this class validates:
 * 1. Root level=INFO → TRACE and DEBUG are suppressed.
 * 2. %-5level → level name is left-padded to 5 chars (INFO , WARN , ERROR).
 * 3. [%15.15t] → thread name is clipped / padded to exactly 15 chars.
 * 4. %-30.30logger{30}→ logger (class) name abbreviated to 30 chars max.
 * 5. %d{HH:mm:ss.SSS} → timestamp in HH:mm:ss.SSS format.
 * 6. Multiple loggers → each shows its own abbreviated class name.
 * 7. Parameterised messages → SLF4J {} placeholders are resolved without
 * building the string when the level is disabled.
 */
public class LogbackConfigDemo {

    // Long class name → will be abbreviated to ≤30 chars in the output
    private static final Logger log = LoggerFactory.getLogger(LogbackConfigDemo.class);

    // Short name → shows left-padding behaviour
    private static final Logger shortLog = LoggerFactory.getLogger("Demo");

    // Exactly 30-char logger → boundary check
    private static final Logger exactLog = LoggerFactory.getLogger("com.example.ExactlyThirtyChars0");

    public static void main(String[] args) throws InterruptedException {

        section("1. LEVEL FILTERING  (root level = INFO)");
        log.trace("TRACE — this line should NOT appear in the output");
        log.debug("DEBUG — this line should NOT appear in the output");
        log.info("INFO  — this line SHOULD appear");
        log.warn("WARN  — this line SHOULD appear");
        log.error("ERROR — this line SHOULD appear");

        section("2. LEVEL COLUMN WIDTH  (%-5level)");
        log.info("'INFO ' is 5 chars — trailing space keeps columns aligned");
        log.warn("'WARN ' is 5 chars — trailing space keeps columns aligned");
        log.error("'ERROR' is 5 chars — no padding needed");

        section("3. THREAD NAME COLUMN  ([%15.15t])");
        log.info("Current thread: '{}' (clipped/padded to 15 chars in output)",
                Thread.currentThread().getName());

        Thread named = new Thread(() -> {
            Logger threadLog = LoggerFactory.getLogger(LogbackConfigDemo.class);
            threadLog.info("Message from a thread whose name is > 15 chars → truncated in output");
        }, "VeryLongThreadNameForDemo");
        named.start();
        named.join();

        section("4. LOGGER NAME ABBREVIATION  (%-30.30logger{30})");
        log.info("This logger: com.seleniumabstract.util.LogbackConfigDemo → abbreviated");
        shortLog.info("Short logger 'Demo' padded to 30 chars on the right");
        exactLog.info("30-char logger 'com.example.ExactlyThirtyChars0' — no truncation");

        section("5. PARAMETERISED MESSAGES  (SLF4J {} placeholders)");
        String user = "john@selenium.com";
        int count = 42;
        log.info("User '{}' has {} pending reservations", user, count);
        log.warn("Retry attempt {}/{} for booking id '{}'", 2, 3, "BK-9901");
        log.error("Failed to connect to '{}' after {} ms", "https://example.com", 5000);

        section("6. EXCEPTION LOGGING");
        try {
            triggerException();
        } catch (Exception e) {
            log.error("Caught expected exception — stack trace should appear below:", e);
        }

        section("7. MDC  (Mapped Diagnostic Context — not in current pattern, shown for reference)");
        MDC.put("requestId", "REQ-0042");
        log.info("MDC key 'requestId' is set but NOT rendered — add %X{{requestId}} to pattern to see it");
        MDC.clear();

        section("DONE — review console output and compare with logback.xml pattern");
    }

    // -------------------------------------------------------------------------

    private static void section(String title) {
        System.out.println();
        System.out.println("== " + title);
    }

    private static void triggerException() {
        throw new IllegalStateException("Simulated failure for logback stack-trace demo");
    }
}
