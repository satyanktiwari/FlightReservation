package com.seleniumabstract.tests.vendorportal;

import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import com.seleniumabstract.pages.vendorportal.DashboardPage;
import com.seleniumabstract.pages.vendorportal.LoginPage;
import com.seleniumabstract.tests.AbstractTest;
import com.seleniumabstract.tests.vendorportal.model.VendorPortalTestData;
import com.seleniumabstract.util.JsonUtil;

public class DashboardTest extends AbstractTest {
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private VendorPortalTestData testData;

    @SuppressWarnings("null")
    @BeforeTest
    @Parameters("testDataPath")
    public void setupPageObjects(String testDataPath) {

        this.loginPage = new LoginPage(driver);
        this.dashboardPage = new DashboardPage(driver);
        this.testData = JsonUtil.getTestData(testDataPath, VendorPortalTestData.class);
    }

    @Test
    public void loginTest() {

        loginPage.goTo("https://d1uh9e7cu07ukd.cloudfront.net/selenium-docker/vendor-app/index.html");
        Assert.assertTrue(loginPage.isAt());
        loginPage.login(testData.getUsername(), testData.getPassword());

    }

    @Test(dependsOnMethods = "loginTest")
    public void dashboardTest() {

        Assert.assertTrue(dashboardPage.isAt());

        // Finance metrics
        Assert.assertEquals(dashboardPage.getMonthlyEarning(), testData.getMonthlyEarning());
        Assert.assertEquals(dashboardPage.getAnnualEarning(), testData.getAnnualEarning());
        Assert.assertEquals(dashboardPage.getProfitMargin(), testData.getProfitMargin());
        Assert.assertEquals(dashboardPage.getAvailableInventory(), testData.getAvailableInventory());

        // order history search
        dashboardPage.searchOrderHistoryBy(testData.getOrderHistorySearchKeyword());
        Assert.assertEquals(dashboardPage.getSearchResultsCount(), testData.getExpectedSearchResultsCount());

    }

    @Test(dependsOnMethods = "dashboardTest")
    public void logoutTest() {
        dashboardPage.logout();
        Assert.assertTrue(loginPage.isAt());
    }
}
