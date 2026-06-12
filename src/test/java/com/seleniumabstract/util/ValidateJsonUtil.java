package com.seleniumabstract.util;

import com.seleniumabstract.tests.vendorportal.model.VendorPortalTestData;

/**
 * This file is intended to be used for validating
 * JsonUtil class and its methods. It can be used to write unit tests
 */
public class ValidateJsonUtil {
    public static void main(String[] args) {
        VendorPortalTestData testData = JsonUtil.getTestData("test-data/vendorportal/john.json",
                VendorPortalTestData.class);

        System.out.println(testData.getUsername());

    }

}
