package com.seleniumabstract.pages.flightreservation;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seleniumabstract.pages.AbstractPage;

public class FlightConfirmationPage extends AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(FlightConfirmationPage.class);

    @FindBy(css = "#flights-confirmation-section .card-body .row:nth-child(3) .col:nth-child(2)")
    private WebElement totalPrice;

    @FindBy(css = "#flights-confirmation-section .card-body .row:nth-child(1) .col:nth-child(2)")
    private WebElement flightConfirmationNumber;

    @FindBy(css = "#flights-confirmation-section .card-body .row:nth-child(2) .col:nth-child(2)")
    private WebElement taxValue;

    public FlightConfirmationPage(WebDriver driver) {
        super(driver);

    }

    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(flightConfirmationNumber));
        return flightConfirmationNumber.isDisplayed();
    }

    public String getFlightConfimationNumber() {
        String confirmationNumber = this.flightConfirmationNumber.getText();
        log.info("Confimation number is: {}", confirmationNumber);
        return confirmationNumber;
    }

    public String getTaxValue() {
        String taxValue = this.taxValue.getText();
        log.info("Tax value is: {}", taxValue);
        return taxValue;
    }

    public String getTotalPrice() {
        String totalPrice = this.totalPrice.getText();
        log.info("Total price is:{}", totalPrice);
        return totalPrice;
    }
}
