package com.seleniumabstract.util;

import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtil {
    private static final Logger log = LoggerFactory.getLogger(JsonUtil.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @SuppressWarnings("null")
    public static <T> T getTestData(String path, Class<T> type) {
        try (InputStream stream = ResourceLoader.getResource(path)) {
            T testdata = objectMapper.readValue(stream, type);
            log.info("testData is read " + testdata.toString());
            return testdata;

        } catch (Exception e) {
            log.error("Error reading test data from path: " + path, e);
            e.printStackTrace();

        }
        return null;

    }

}
