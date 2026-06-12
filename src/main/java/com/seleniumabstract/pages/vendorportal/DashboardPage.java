package com.seleniumabstract.pages.vendorportal;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seleniumabstract.pages.AbstractPage;

public class DashboardPage extends AbstractPage {
    public static final Logger log = LoggerFactory.getLogger(DashboardPage.class);

    JavascriptExecutor js = (JavascriptExecutor) this.driver;

    @FindBy(id = "monthly-earning")
    private WebElement monthlyEarningElement;

    @FindBy(id = "annual-earning")
    private WebElement annualEarningElement;

    @FindBy(id = "profit-margin")
    private WebElement profitMarginElement;

    @FindBy(id = "available-inventory")
    private WebElement availableInventoryElement;

    @FindBy(css = "#dataTable_filter input")
    private WebElement inputSearchElement;

    @FindBy(id = "dataTable_info")
    private WebElement dataTableInfoElement;

    @FindBy(css = "img.img-profile")
    private WebElement profilePictureElement;

    @FindBy(linkText = "Logout")
    private WebElement logoutLinkElement;

    @FindBy(css = "#logoutModal a")
    private WebElement confirmLogoutButtonElement;

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(dataTableInfoElement));
        return dataTableInfoElement.isDisplayed();
    }

    // write get text method for all text elements
    public String getMonthlyEarning() {
        return this.monthlyEarningElement.getText();
    }

    public String getAnnualEarning() {
        return this.annualEarningElement.getText();
    }

    public String getProfitMargin() {
        return this.profitMarginElement.getText();
    }

    public String getAvailableInventory() {
        return this.availableInventoryElement.getText();
    }

    public void searchOrderHistoryBy(String keyword) {
        this.inputSearchElement.sendKeys(keyword);
    }

    /**
     * Showing 1 to 10 of 32 entries (filtered from 99 total entries)
     * arr[0] = "Showing"
     * arr[1] ="1"
     * arr[2] = "to"
     * arr[3] = "10"
     * arr[4] = "of"
     * arr[5] ="32"
     * 
     */
    public int getSearchResultsCount() {
        // JavascriptExecutor js = (JavascriptExecutor) this.driver;
        js.executeScript("arguments[0].scrollIntoView(true);", this.dataTableInfoElement);

        String resultsText = this.dataTableInfoElement.getText();
        String[] arr = resultsText.split(" ");
        int count = Integer.parseInt(arr[5]);
        log.info("Results count: {}", count);
        return count;
    }

    public void logout() {
        js.executeScript("arguments[0].scrollIntoView(true);", this.profilePictureElement);
        this.profilePictureElement.click();

        this.wait.until(ExpectedConditions.visibilityOf(logoutLinkElement));
        this.logoutLinkElement.click();

        this.wait.until(ExpectedConditions.visibilityOf(confirmLogoutButtonElement));
        this.confirmLogoutButtonElement.click();

        log.info("User logged out successfully.");
    }

}
