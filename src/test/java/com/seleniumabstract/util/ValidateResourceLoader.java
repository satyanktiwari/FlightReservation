package com.seleniumabstract.util;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.apache.commons.io.IOUtils;

/**
 * This is a simple class to validate the ResourceLoader utility
 * It tries to read a file from classpath and then from file system using 3
 * different paths
 * it helps test that relative paths are working correctly in both cases
 * Make sure to have the following files in your project for testing:
 * 1. dummyAtRoot.txt at the root of the project
 * 2. dummyInsideAFolder.txt inside a folder named 'a' at the root of the
 * project
 * 3. dummyInsideTestSuites.txt inside a folder named 'a' under 'test-suites'
 * directory at the root of the project
 * Run this class and it should print the content of the file to the console
 */
public class ValidateResourceLoader {
    public static void main(String[] args) throws Exception {
        // Try to read a file from classpath
        // InputStream stream = ResourceLoader.getResource("dummyAtRoot.txt");

        // Try to read a file from directory a under Demo project
        // InputStream stream = ResourceLoader.getResource("a/dummyInsideAFolder.txt");

        // Try to read a file from test-suites directory under Demo project
        InputStream stream = ResourceLoader.getResource("test-suites\\a\\dummyInsideTestSuites.txt");
        // Convert to String
        String content = IOUtils.toString(stream, StandardCharsets.UTF_8);

        System.out.println(content);

    }
}
