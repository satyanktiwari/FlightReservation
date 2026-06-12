package com.seleniumabstract.pages.flightreservation;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seleniumabstract.pages.AbstractPage;

public class RegistrationPage extends AbstractPage {
    private static final Logger log = LoggerFactory.getLogger(RegistrationPage.class);

    @FindBy(id = "firstName")
    private WebElement firstNameInput;

    @FindBy(id = "lastName")
    private WebElement lastNameInput;

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(name = "street")
    private WebElement streetInput;

    @FindBy(name = "city")
    private WebElement cityInput;

    @FindBy(name = "zip")
    private WebElement zipInput;

    @FindBy(id = "register-btn")
    private WebElement registerButton;

    // create a constructor
    /**
     * Constructs a RegistrationPage instance and initializes the page elements.
     * This constructor is called when a new RegistrationPage object is created.
     * It invokes the parent class constructor and logs the initialization of the
     * Registration page.
     *
     * @param driver The WebDriver instance used to interact with the web
     *               application
     */
    public RegistrationPage(WebDriver driver) {
        super(driver);
        log.info("Initializing Registration page");
        // // Initialize WebElements
        // this.driver = driver;
        // // using the PageFactory to initialize the WebElements
        // PageFactory.initElements(driver, this);
    }

    // navigate to the registration page using a generic method for navigation
    public void goTo(String url) {
        this.driver.get(url);
        log.info("Navigating to Registration page: " + url);
    }

    public void enterUserDetails(String firstname, String lastname) {
        this.firstNameInput.sendKeys(firstname);
        this.lastNameInput.sendKeys(lastname);
        // log.info("Entered user details: " + firstname + " " + lastname);
        // log details using the curly braces syntax to avoid unnecessary string
        // concatenation when the log level is higher than INFO
        log.info(String.format("Entered user details: %s %s", firstname, lastname));
    }

    public void enterUserCredentials(String email, String password) {
        this.emailInput.sendKeys(email);
        this.passwordInput.sendKeys(password);
        log.info(String.format("Entered user credentials: %s ****", email));
    }

    public void enterUserAddress(String street, String city, String zip) {
        this.streetInput.sendKeys(street);
        this.cityInput.sendKeys(city);
        this.zipInput.sendKeys(zip);
        log.info(String.format("Entered user address: %s, %s, %s", street, city, zip));
    }

    public void register() {
        this.registerButton.click();
        log.info("Clicked on Register button");
    }

    /**
     * This method will validate that the registration page is loaded successfully
     * by checking the visibility of the first name input field
     */
    @Override
    public boolean isAt() {
        this.wait.until(ExpectedConditions.visibilityOf(this.firstNameInput));
        boolean isDisplayed = this.firstNameInput.isDisplayed();
        log.info("Registration page is " + (isDisplayed ? "loaded" : "not loaded"));
        return isDisplayed;
    }

}
