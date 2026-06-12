package com.seleniumabstract.util;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple utility to read file
 * First we check classpath,
 * if not found then we check file system
 */
public class ResourceLoader {
    // create logger
    private static final Logger log = LoggerFactory.getLogger(ResourceLoader.class);

    public static InputStream getResource(String path) throws Exception {
        log.info("Reading resource from path: {}", path);
        // Tyring to read from classpath
        InputStream stream = ResourceLoader.class.getClassLoader().getResourceAsStream(path);
        if (Objects.nonNull(stream)) {
            return stream;
        }
        return Files.newInputStream(Path.of(path));

    }

}
