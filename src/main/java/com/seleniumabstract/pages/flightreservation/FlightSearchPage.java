package com.seleniumabstract.pages.flightreservation;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import com.seleniumabstract.pages.AbstractPage;

public class FlightSearchPage extends AbstractPage {
    @FindBy(id = "passengers")
    private WebElement passengersSelect;

    @FindBy(id = "search-flights")
    private WebElement searchFlightsButton;

    public FlightSearchPage(WebDriver driver) {
        super(driver);
    }

    @SuppressWarnings("null")
    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(searchFlightsButton));
        return searchFlightsButton.isDisplayed();
    }

    @SuppressWarnings("null")
    public void selectPassnger(String numberOfPassengers) {
        Select passengers = new Select(passengersSelect);
        passengers.selectByValue(numberOfPassengers);
    }

    public void searchFlights() {
        JavascriptExecutor js = (JavascriptExecutor) this.driver;
        js.executeScript("arguments[0].scrollIntoView(true);", this.searchFlightsButton);
        js.executeScript("arguments[0].click();", this.searchFlightsButton);
    }

}
