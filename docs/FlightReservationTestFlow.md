# Flight Reservation Test — Execution Flow Guide

This document explains the complete end-to-end execution flow of the Flight Reservation automated test suite. It is intended to help newcomers understand how the project is structured and how tests run.

---

## Table of Contents

1. [Project Structure Overview](#1-project-structure-overview)
2. [How to Run](#2-how-to-run)
3. [Execution Flow — Step by Step](#3-execution-flow--step-by-step)
   - [Step 1 — Maven triggers the suite](#step-1--maven-triggers-the-suite)
   - [Step 2 — TestNG loads the suite XML](#step-2--testng-loads-the-suite-xml)
   - [Step 3 — BeforeTest: Setup](#step-3--beforetest-setup)
   - [Step 4 — Test Methods (sequential)](#step-4--test-methods-sequential)
   - [Step 5 — AfterTest: Teardown](#step-5--aftertest-teardown)
4. [Page Object Model](#4-page-object-model)
5. [Test Data](#5-test-data)
6. [Key Classes at a Glance](#6-key-classes-at-a-glance)
7. [Flow Diagram](#7-flow-diagram)

---

## 1. Project Structure Overview

```
src/
├── main/java/com/seleniumabstract/pages/
│   ├── AbstractPage.java                          ← Base class for all page objects
│   ├── flightreservation/
│   │   ├── RegistrationPage.java
│   │   ├── RegistrationConfirmationPage.java
│   │   ├── FlightSearchPage.java
│   │   ├── FlightSelectionPage.java
│   │   └── FlightConfirmationPage.java
│   └── vendorportal/
│       ├── LoginPage.java
│       └── DashboardPage.java
│
└── test/java/com/seleniumabstract/
    ├── tests/
    │   ├── AbstractTest.java                      ← Base class for all test classes
    │   └── flightreservation/
    │       ├── FlightReservationTest.java          ← Main test class
    │       └── model/
    │           └── FlightReservationTestData.java  ← POJO for test data
    ├── util/
    │   ├── JsonUtil.java                          ← Deserializes JSON into POJOs
    │   └── ResourceLoader.java                   ← Loads files from classpath or filesystem
    └── resources/
        ├── test-data/flightReservation/
        │   ├── passenger1.json
        │   ├── passenger2.json
        │   ├── passenger3.json
        │   └── passenger4.json
        └── test-suites/
            └── flight-reservation.xml             ← TestNG suite definition
```

---

## 2. How to Run

```bash
mvn test
```

Maven's Surefire plugin picks up `flight-reservation.xml` as the TestNG suite and runs all 4 test instances.

---

## 3. Execution Flow — Step by Step

### Step 1 — Maven triggers the suite

`mvn test` invokes the **Maven Surefire plugin**, which reads `pom.xml` to locate the TestNG suite file (`flight-reservation.xml`) and hands off control to TestNG.

---

### Step 2 — TestNG loads the suite XML

`src/test/resources/test-suites/flight-reservation.xml` defines **4 separate test runs**, one per passenger data file:

| TestNG `<test>` name | Test Data File    | Passengers | Expected Price |
| -------------------- | ----------------- | ---------- | -------------- |
| `passengers-count-1` | `passenger1.json` | 1          | $584 USD       |
| `passengers-count-2` | `passenger2.json` | 2          | $1169 USD      |
| `passengers-count-3` | `passenger3.json` | 3          | $1753 USD      |
| `passengers-count-4` | `passenger4.json` | 4          | (varies)       |

Each run executes the same `FlightReservationTest` class but with a different `testDataPath` parameter injected by TestNG.

---

### Step 3 — BeforeTest: Setup

Two `@BeforeTest` methods run **once per `<test>` block** before any test method executes:

#### 3a. `AbstractTest.setup()` — Browser Initialization

```
WebDriverManager.chromedriver().setup()
    → auto-downloads the correct ChromeDriver binary

new ChromeDriver(options)
    → launches Chrome with:
       - automation info bar hidden (excludeSwitches: enable-automation)
       - password manager pop-ups disabled
       - window maximized
```

#### 3b. `FlightReservationTest.setupParameters(testDataPath)` — Test Data Loading

```
testDataPath (e.g. "test-data/flightReservation/passenger1.json")
    → JsonUtil.getTestData(path, FlightReservationTestData.class)
        → ResourceLoader.getResource(path)
            → tries classpath first
            → falls back to filesystem if not found
        → ObjectMapper.readValue(stream, FlightReservationTestData.class)
            → returns a populated FlightReservationTestData POJO
```

The POJO holds: `fristName`, `lastName`, `email`, `password`, `street`, `city`, `zip`, `noOfPassengers`, `expectedPrice`.

---

### Step 4 — Test Methods (sequential)

All 5 test methods are **chained via `dependsOnMethods`**. If any step fails, all subsequent steps are automatically skipped by TestNG.

---

#### Test 1 — `testRegistration()`

**Goal:** Fill out the registration form and submit it.

```
new RegistrationPage(driver)
    → AbstractPage constructor:
        - stores driver reference
        - creates WebDriverWait (30s timeout)
        - PageFactory.initElements → binds @FindBy fields to live WebElements

registrationPage.goTo(url)
    → driver.get("https://...reservation-app/index.html#")

registrationPage.isAt()
    → waits until the Register button is visible
    → Assert.assertTrue → fails fast if wrong page loaded

registrationPage.enterUserDetails(firstName, lastName)
    → types into #firstName and #lastName fields

registrationPage.enterUserCredentials(email, password)
    → types into #email and #password fields

registrationPage.enterUserAddress(street, city, zip)
    → types into [name=street], [name=city], [name=zip] fields

registrationPage.register()
    → clicks #register-btn
```

---

#### Test 2 — `testRegistrationConfirmation()`

**Goal:** Confirm registration was successful and navigate to flight search.

```
new RegistrationConfirmationPage(driver)

registrationConfirmationPage.isAt()
    → waits until #go-to-flights-search button is visible
    → Assert.assertTrue

registrationConfirmationPage.goToFlightsSearchPage()
    → JavascriptExecutor: scrollIntoView(goToFlightsSearchButton)
    → JavascriptExecutor: click (avoids element-not-interactable issues)
```

---

#### Test 3 — `testFlightSearch()`

**Goal:** Select the number of passengers and trigger a flight search.

```
new FlightSearchPage(driver)

flightSearchPage.isAt()
    → waits until #search-flights button is visible
    → Assert.assertTrue

flightSearchPage.selectPassenger(noOfPassengers)
    → Select(#passengers).selectByValue(noOfPassengers)
    → e.g. "1", "2", "3", or "4"

flightSearchPage.searchFlights()
    → JavascriptExecutor: scrollIntoView + click on #search-flights
```

---

#### Test 4 — `testFlightSelection()`

**Goal:** Pick a random departure and arrival flight, then confirm the selection.

```
new FlightSelectionPage(driver)

flightSelectionPage.isAt()
    → waits until #confirm-flights button is visible
    → Assert.assertTrue

flightSelectionPage.searchFlights()
    → ThreadLocalRandom picks a random index
    → clicks departure-flight[random] radio button
    → JavascriptExecutor: scrollIntoView + click arrival-flight[random] radio button
    (same index used for both to keep departure/arrival consistent)

flightSelectionPage.confirmFlights()
    → JavascriptExecutor: scrollIntoView + click #confirm-flights
```

---

#### Test 5 — `testFlightConfirmation()`

**Goal:** Read and validate the booking confirmation details.

```
new FlightConfirmationPage(driver)

flightConfirmationPage.isAt()
    → waits until the confirmation number element is visible
    → Assert.assertTrue

confirmationNumber = getFlightConfirmationNumber()
    → reads CSS: #flights-confirmation-section .row:nth-child(1) .col:nth-child(2)
    Assert.assertNotNull(confirmationNumber)
    Assert.assertTrue(confirmationNumber.matches("\\d{4}-\\d-\\d{13}"))
        → e.g. "2026-3-1774094402509"

taxValue = getTaxValue()
    → reads CSS: #flights-confirmation-section .row:nth-child(2) .col:nth-child(2)
    Assert.assertNotNull(taxValue)

totalPrice = getTotalPrice()
    → reads CSS: #flights-confirmation-section .row:nth-child(3) .col:nth-child(2)
    Assert.assertNotNull(totalPrice)
    Assert.assertEquals(totalPrice, testData.getExpectedPrice())
        → e.g. "$584 USD" for passenger1
```

---

### Step 5 — AfterTest: Teardown

```
AbstractTest.tearDown()
    → if (driver != null) driver.quit()
        → closes the browser window
        → terminates the ChromeDriver process
```

This always runs after each `<test>` block, even if tests failed.

---

## 4. Page Object Model

All page classes follow the **Page Object Model (POM)** pattern and extend `AbstractPage`.

```
AbstractPage  (base)
│
├── RegistrationPage
│     Fields: #firstName, #lastName, #email, #password,
│             [name=street], [name=city], [name=zip], #register-btn
│     Methods: goTo(url), enterUserDetails(), enterUserCredentials(),
│              enterUserAddress(), register(), isAt()
│
├── RegistrationConfirmationPage
│     Fields: #go-to-flights-search
│     Methods: isAt(), goToFlightsSearchPage()
│
├── FlightSearchPage
│     Fields: #passengers (select), #search-flights
│     Methods: isAt(), selectPassenger(), searchFlights()
│
├── FlightSelectionPage
│     Fields: [name=departure-flight] (list), [name=arrival-flight] (list),
│             #confirm-flights
│     Methods: isAt(), searchFlights(), confirmFlights()
│
└── FlightConfirmationPage
      Fields: CSS selectors for confirmation number, tax, total price
      Methods: isAt(), getFlightConfirmationNumber(), getTaxValue(), getTotalPrice()
```

**`AbstractPage` responsibilities:**
- Holds the shared `WebDriver` and `WebDriverWait` (30-second timeout)
- Calls `PageFactory.initElements(driver, this)` so all `@FindBy` annotated fields are auto-wired to live `WebElement` references
- Declares abstract `isAt()` — every page must implement its own readiness check

---

## 5. Test Data

Test data lives in `src/test/resources/test-data/flightReservation/` as JSON files.

**Example — `passenger1.json`:**
```json
{
    "noOfPassengers": "1",
    "expectedPrice": "$584 USD",
    "fristName": "John",
    "lastName": "Doe",
    "email": "john@selenium.com",
    "password": "johnDocker",
    "street": "123 Main St",
    "city": "Anytown",
    "zip": "JohnsCode"
}
```

The path to this file is passed via TestNG's `<parameter name="testDataPath">` in the suite XML, injected into `setupParameters()` via `@Parameters("testDataPath")`, and loaded by `JsonUtil` → `ResourceLoader` → Jackson `ObjectMapper`.

---

## 6. Key Classes at a Glance

| Class                          | Type            | Responsibility                                                 |
| ------------------------------ | --------------- | -------------------------------------------------------------- |
| `AbstractTest`                 | Test base class | Browser lifecycle (`@BeforeTest` setup, `@AfterTest` teardown) |
| `FlightReservationTest`        | Test class      | Orchestrates the 5-step test flow                              |
| `FlightReservationTestData`    | POJO            | Holds test data deserialized from JSON                         |
| `AbstractPage`                 | Page base class | Shared WebDriver, WebDriverWait, PageFactory init              |
| `RegistrationPage`             | Page Object     | Interacts with the user registration form                      |
| `RegistrationConfirmationPage` | Page Object     | Confirms registration; navigates to flight search              |
| `FlightSearchPage`             | Page Object     | Selects passenger count and triggers search                    |
| `FlightSelectionPage`          | Page Object     | Randomly picks flights and confirms selection                  |
| `FlightConfirmationPage`       | Page Object     | Reads and validates the booking confirmation                   |
| `JsonUtil`                     | Utility         | Deserializes JSON file into a typed POJO                       |
| `ResourceLoader`               | Utility         | Loads files from classpath then filesystem                     |

---

## 7. Flow Diagram

```
mvn test
  └─► Surefire Plugin reads flight-reservation.xml
        └─► 4 TestNG <test> blocks (one per passenger JSON)
              │
              ▼
        @BeforeTest (per block)
          ├─ AbstractTest.setup()
          │     WebDriverManager → ChromeDriver launched (maximized)
          └─ FlightReservationTest.setupParameters()
                JsonUtil → ResourceLoader → ObjectMapper
                → FlightReservationTestData populated
              │
              ▼
        @Test testRegistration()
          RegistrationPage: goTo URL → isAt → fill form → register()
              │  (dependsOnMethods)
              ▼
        @Test testRegistrationConfirmation()
          RegistrationConfirmationPage: isAt → goToFlightsSearchPage()
              │  (dependsOnMethods)
              ▼
        @Test testFlightSearch()
          FlightSearchPage: isAt → selectPassenger(N) → searchFlights()
              │  (dependsOnMethods)
              ▼
        @Test testFlightSelection()
          FlightSelectionPage: isAt → random flight pick → confirmFlights()
              │  (dependsOnMethods)
              ▼
        @Test testFlightConfirmation()
          FlightConfirmationPage: isAt
            → assert confirmationNumber format (\d{4}-\d-\d{13})
            → assert taxValue not null
            → assert totalPrice == expectedPrice from JSON
              │
              ▼
        @AfterTest (always runs)
          AbstractTest.tearDown() → driver.quit()
```

> **Note:** If any `@Test` method fails, all methods that depend on it are automatically **skipped** by TestNG — they will not run or be counted as failures.
