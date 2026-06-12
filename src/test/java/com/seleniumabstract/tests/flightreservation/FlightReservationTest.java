package com.seleniumabstract.tests.flightreservation;

import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import com.seleniumabstract.pages.flightreservation.FlightConfirmationPage;
import com.seleniumabstract.pages.flightreservation.FlightSearchPage;
import com.seleniumabstract.pages.flightreservation.FlightSelectionPage;
import com.seleniumabstract.pages.flightreservation.RegistrationConfirmationPage;
import com.seleniumabstract.pages.flightreservation.RegistrationPage;
import com.seleniumabstract.tests.AbstractTest;
import com.seleniumabstract.tests.flightreservation.model.FlightReservationTestData;
import com.seleniumabstract.util.JsonUtil;

public class FlightReservationTest extends AbstractTest {
    private FlightReservationTestData testData;

    @BeforeTest
    @Parameters("testDataPath")
    public void setupParameters(String testDataPath) {
        this.testData = JsonUtil.getTestData(testDataPath, FlightReservationTestData.class);

    }

    // Create the flow
    // 1. Register
    @Test
    public void testRegistration() {
        RegistrationPage registrationPage = new RegistrationPage(this.driver);
        registrationPage.goTo("https://d1uh9e7cu07ukd.cloudfront.net/selenium-docker/reservation-app/index.html#");
        Assert.assertTrue(registrationPage.isAt());
        registrationPage.enterUserDetails(testData.getFristName(), testData.getLastName());
        registrationPage.enterUserCredentials(testData.getEmail(), testData.getPassword());
        registrationPage.enterUserAddress(testData.getStreet(), testData.getCity(), testData.getZip());
        registrationPage.register();

    }

    // 2. Registration confirmation
    @Test(dependsOnMethods = "testRegistration")
    public void testRegistrationConfirmation() {
        RegistrationConfirmationPage registrationConfirmationPage = new RegistrationConfirmationPage(this.driver);
        Assert.assertTrue(registrationConfirmationPage.isAt());
        registrationConfirmationPage.goToFlightsSearchPage();
    }

    // 3. Search for flights
    @Test(dependsOnMethods = "testRegistrationConfirmation")
    public void testFlightSearch() {
        FlightSearchPage flightSearchPage = new FlightSearchPage(this.driver);
        Assert.assertTrue(flightSearchPage.isAt());
        flightSearchPage.selectPassnger(testData.getNoOfPassengers());
        flightSearchPage.searchFlights();

    }

    // 4. Select flights
    @Test(dependsOnMethods = "testFlightSearch")
    public void testFlightSelection() {
        FlightSelectionPage flightSelectionPage = new FlightSelectionPage(this.driver);
        Assert.assertTrue(flightSelectionPage.isAt());
        flightSelectionPage.searchFlights();
        flightSelectionPage.confirmFlights();
    }

    // 5. Confirm flight details and get confirmation number
    @Test(dependsOnMethods = "testFlightSelection")
    public void testFlightConfirmation() {
        FlightConfirmationPage flightConfirmationPage = new FlightConfirmationPage(this.driver);
        Assert.assertTrue(flightConfirmationPage.isAt());
        String confirmationNumber = flightConfirmationPage.getFlightConfimationNumber();
        // assert that the confirmation number is not null or empty
        Assert.assertNotNull(confirmationNumber);
        // assert that the confirmation number has the format 2026-3-1774094402509
        Assert.assertTrue(confirmationNumber.matches("\\d{4}-\\d-\\d{13}"));
        String taxValue = flightConfirmationPage.getTaxValue();
        // assert that the tax value is not null or empty
        Assert.assertNotNull(taxValue);
        // assert that the tax value is in the format $12.45
        // Assert.assertTrue(taxValue.matches("\\$\\d{1,2}\\.\\d{2}"));
        String totalPrice = flightConfirmationPage.getTotalPrice();
        // assert that the total price is not null or empty
        Assert.assertNotNull(totalPrice);
        Assert.assertEquals(totalPrice, testData.getExpectedPrice());
        // assert that the total price is in the format $123 USD
        // Assert.assertTrue(totalPrice.matches("\\$\\d{1,3} USD"));

    }

}
