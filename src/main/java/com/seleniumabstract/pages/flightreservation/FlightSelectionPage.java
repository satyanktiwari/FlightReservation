package com.seleniumabstract.pages.flightreservation;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.seleniumabstract.pages.AbstractPage;

public class FlightSelectionPage extends AbstractPage {

    @FindBy(name = "departure-flight")
    private List<WebElement> departureFlightOptions;

    @FindBy(name = "arrival-flight")
    private List<WebElement> arrivalFlightOptions;

    @FindBy(id = "confirm-flights")
    private WebElement confirmFlightsButton;

    public FlightSelectionPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(confirmFlightsButton));
        return confirmFlightsButton.isDisplayed();
    }

    public void searchFlights() {
        JavascriptExecutor js = (JavascriptExecutor) this.driver;

        int random = ThreadLocalRandom.current().nextInt(0, departureFlightOptions.size());
        departureFlightOptions.get(random).click();
        js.executeScript("arguments[0].scrollIntoView(true);", this.arrivalFlightOptions.get(random));
        js.executeScript("arguments[0].click();", this.arrivalFlightOptions.get(random));
        // arrivalFlightOptions.get(random).click();
    }

    public void confirmFlights() {
        // Add scroll to view
        JavascriptExecutor js = (JavascriptExecutor) this.driver;
        js.executeScript("arguments[0].scrollIntoView(true);", this.confirmFlightsButton);
        js.executeScript("arguments[0].click();", this.confirmFlightsButton);
    }

}
