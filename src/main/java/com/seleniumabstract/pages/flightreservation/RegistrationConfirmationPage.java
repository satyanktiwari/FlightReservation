package com.seleniumabstract.pages.flightreservation;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.seleniumabstract.pages.AbstractPage;

public class RegistrationConfirmationPage extends AbstractPage {

    @FindBy(id = "go-to-flights-search")
    private WebElement goToFlightsSearchButton;

    // Create Constructor
    public RegistrationConfirmationPage(WebDriver driver) {

        // we are using super to call the constructor of the
        // AbstractPage class and passing the driver to it
        super(driver);
    }

    @SuppressWarnings("null")
    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(this.goToFlightsSearchButton));
        return this.goToFlightsSearchButton.isDisplayed();
    }

    public void goToFlightsSearchPage() {

        // using JavaScript executor to scroll to the button and click it
        ((JavascriptExecutor) this.driver).executeScript("arguments[0].scrollIntoView(true);",
                this.goToFlightsSearchButton);

        this.goToFlightsSearchButton.click();
    }

}
