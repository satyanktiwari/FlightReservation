package com.seleniumabstract.tests.vendorportal.model;

public class VendorPortalTestData {
    /**
     * Make sure all the fields in this class have corresponding
     * entries in the JSON file.
     * Otherwise, you may end up with null values (NPE)
     * when reading the JSON data into this class using JsonUtil.
     */
    private String username;
    private String password;
    private String monthlyEarning;
    private String annualEarning;
    private String profitMargin;
    private String availableInventory;
    private String orderHistorySearchKeyword;
    private int expectedSearchResultsCount;

    public VendorPortalTestData() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMonthlyEarning() {
        return monthlyEarning;
    }

    public void setMonthlyEarning(String monthlyEarning) {
        this.monthlyEarning = monthlyEarning;
    }

    public String getAnnualEarning() {
        return annualEarning;
    }

    public void setAnnualEarning(String annualEarning) {
        this.annualEarning = annualEarning;
    }

    public String getProfitMargin() {
        return profitMargin;
    }

    public void setProfitMargin(String profitMargin) {
        this.profitMargin = profitMargin;
    }

    public String getAvailableInventory() {
        return availableInventory;
    }

    public void setAvailableInventory(String availableInventory) {
        this.availableInventory = availableInventory;
    }

    public String getOrderHistorySearchKeyword() {
        return orderHistorySearchKeyword;
    }

    public void setOrderHistorySearchKeyword(String orderHistorySearchKeyword) {
        this.orderHistorySearchKeyword = orderHistorySearchKeyword;
    }

    public int getExpectedSearchResultsCount() {
        return expectedSearchResultsCount;
    }

    public void setExpectedSearchResultsCount(int expectedSearchResultsCount) {
        this.expectedSearchResultsCount = expectedSearchResultsCount;
    }

}
