<p align="center">
  <img src="https://img.shields.io/badge/Appium-2.x-blueviolet?style=for-the-badge&logo=appium" alt="Appium 2.x"/>
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk" alt="Java 17"/>
  <img src="https://img.shields.io/badge/TestNG-7.10-green?style=for-the-badge&logo=testng" alt="TestNG"/>
  <img src="https://img.shields.io/badge/Allure-2.29-yellow?style=for-the-badge&logo=qameta" alt="Allure"/>
  <img src="https://img.shields.io/badge/Maven-3.9+-red?style=for-the-badge&logo=apachemaven" alt="Maven"/>
  <img src="https://img.shields.io/badge/BrowserStack-Ready-brightgreen?style=for-the-badge&logo=browserstack" alt="BrowserStack"/>
</p>

<h1 align="center">🍕 Zomato Mobile Automation Framework</h1>

<p align="center">
  <strong>Production-grade Android test automation for the Zomato food delivery app</strong><br/>
  Built with a layered architecture, zero <code>Thread.sleep</code>, and full CI/CD readiness.
</p>

<p align="center">
  <a href="#-architecture">Architecture</a> •
  <a href="#-quick-start">Quick Start</a> •
  <a href="#-test-coverage">Test Coverage</a> •
  <a href="#-running-tests">Running Tests</a> •
  <a href="#-reporting">Reporting</a> •
  <a href="#-project-structure">Project Structure</a>
</p>

---

## 🎯 Overview

A **production-grade, enterprise-ready** mobile automation framework designed for the Zomato food delivery Android application. The framework covers the complete user journey:

```
Login → Location → Search Restaurant → Add Items → Cart → Apply Coupon → Payment (mocked) → Order Tracking → Cancel / Support
```

### Key Highlights

| Feature | Detail |
|:---|:---|
| **Zero Thread.sleep** | All waits use `SmartWait` with Awaitility polling — no hardcoded delays anywhere |
| **Layered Architecture** | `BasePage → Component → Screen → Flow → Test` — clean separation of concerns |
| **Order State Machine** | `OrderState` enum with legal transition validation: `PLACED → ACCEPTED → PREPARING → PICKED → NEARBY → DELIVERED` |
| **Network Mocking** | JSON-based mock responses for payment success/failure/timeout, restaurant closed, rider unavailable |
| **Thread Safety** | `ThreadLocal` driver & data — fully parallel-safe across methods and classes |
| **Smart Retry** | `InfraRetryAnalyzer` retries only infra failures (session drops, socket timeouts) — never assertion errors |
| **Dual Execution** | Single config switch between local emulator and BrowserStack cloud |
| **API + UI Validation** | REST API assertions complement UI checks for order status, pricing, and state transitions |

---

## 🏗 Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                          TEST LAYER                                 │
│  SmokeTests │ CoreBusinessFlowTests │ PaymentTests │ TrackingTests  │
│                     ResilienceTests                                 │
├─────────────────────────────────────────────────────────────────────┤
│                       ASSERTION LAYER                               │
│              OrderAssertions (pricing, status, cart)                 │
├─────────────────────────────────────────────────────────────────────┤
│                         FLOW LAYER                                  │
│       OnboardingFlow │ OrderFoodFlow │ OrderTrackingFlow            │
├─────────────────────────────────────────────────────────────────────┤
│                        SCREEN LAYER                                 │
│  LoginScreen │ LocationScreen │ HomeScreen │ SearchScreen           │
│  RestaurantMenuScreen │ CartScreen │ PaymentScreen │ TrackingScreen │
├─────────────────────────────────────────────────────────────────────┤
│                       COMPONENT LAYER                               │
│           RestaurantCardComponent │ CartItemComponent                │
├─────────────────────────────────────────────────────────────────────┤
│                        BASE LAYER                                   │
│                   BasePage │ BaseComponent                          │
├─────────────────────────────────────────────────────────────────────┤
│                       SERVICE LAYER                                 │
│  DriverManager │ SmartWait │ ApiClient │ NetworkInterceptor         │
│  OrderTracker │ GestureUtil │ LocatorRepository │ TestDataFactory   │
├─────────────────────────────────────────────────────────────────────┤
│                      INFRASTRUCTURE                                 │
│  FrameworkConfig │ CapabilityFactory │ AllureReportManager │ Log4j2 │
└─────────────────────────────────────────────────────────────────────┘
```

### Design Principles

- **Page Object Model** — Every screen is a class; locators live in external JSON files
- **Composition over Inheritance** — Reusable components (`RestaurantCardComponent`, `CartItemComponent`) compose into screens
- **Business-level Flows** — Tests call flows (`OrderFoodFlow.completeOrderFlow()`), not raw element clicks
- **Externalized Locators** — All locators in `src/test/resources/locators/*.json` with resolution priority: `accessibilityId → id → uiAutomator → relative xpath`
- **Absolute XPath Rejection** — `LocatorRepository` throws on absolute XPath locators to enforce maintainability

---

## 🚀 Quick Start

### Prerequisites

| Tool | Version | Purpose |
|:---|:---|:---|
| **Java JDK** | 17+ | Language runtime |
| **Maven** | 3.9+ | Build & dependency management |
| **Appium Server** | 2.x | Mobile automation server |
| **UiAutomator2 Driver** | Latest | Android automation driver |
| **Android SDK** | API 30+ | Android platform tools |
| **Android Emulator / Device** | — | Test execution target |
| **Allure CLI** *(optional)* | 2.x | Report generation |

### 1. Install Appium & Drivers

```bash
npm install -g appium
appium driver install uiautomator2
```

### 2. Clone & Configure

```bash
git clone <repository-url>
cd zomato_automation
```

Edit the config for your environment:

```bash
# Local emulator config
vim src/test/resources/config/config.properties

# Key properties to set:
#   app.path=/path/to/zomato.apk
#   device.name=Pixel_7_API_34
#   device.udid=emulator-5554
```

### 3. Start Appium Server

```bash
appium --relaxed-security
```

### 4. Run Tests

```bash
# Smoke tests (fastest feedback)
mvn clean test -Psmoke

# Full regression
mvn clean test -Pregression
```

---

## 🧪 Test Coverage

### Test Suites

| Suite | Profile | Tests | Focus |
|:---|:---|:---|:---|
| **Smoke** | `-Psmoke` | 4 | App launch, location, restaurant open, add item |
| **Core Business** | `-Pregression` | 4 | End-to-end order, API validation, pricing, search |
| **Payments** | `-Ppayments` | 4 | Payment success/failure/timeout/retry with mocks |
| **Tracking** | `-Ptracking` | 4 | Status transitions, ETA, cancel availability |
| **Resilience** | `-Pregression` | 3 | Offline checkout, app kill recovery, session recovery |

### Test Scenarios

<details>
<summary><strong>🔥 Smoke Tests</strong> — Critical path sanity</summary>

| Test | Description |
|:---|:---|
| `testAppLaunch` | Verify app launches and login screen loads |
| `testDetectLocation` | Complete onboarding and detect location |
| `testOpenRestaurant` | Search and open a restaurant |
| `testAddSingleItem` | Add one item and verify cart badge |

</details>

<details>
<summary><strong>🔄 Core Business Flow Tests</strong> — End-to-end journeys</summary>

| Test | Description |
|:---|:---|
| `testCompleteOrderFlow` | Login → Search → Add items → Cart → Coupon → Payment → Tracking |
| `testOrderApiValidation` | Place order via UI, validate via REST API |
| `testPricingValidation` | Verify item price + taxes + delivery = total |
| `testSearchNoResults` | Search for gibberish, verify empty state |

</details>

<details>
<summary><strong>💳 Payment Tests</strong> — Payment gateway scenarios</summary>

| Test | Description |
|:---|:---|
| `testPaymentSuccess` | Mock successful payment, verify order placed |
| `testPaymentFailure` | Mock payment failure, verify retry/error screen |
| `testPaymentTimeout` | Mock gateway timeout, verify graceful handling |
| `testPaymentRetry` | Fail first attempt, succeed on retry |

</details>

<details>
<summary><strong>📍 Tracking Tests</strong> — Order lifecycle monitoring</summary>

| Test | Description |
|:---|:---|
| `testOrderStatusTransitions` | Walk through PLACED → ACCEPTED → ... → DELIVERED |
| `testEtaUpdates` | Verify ETA label updates during tracking |
| `testCancelOptionAvailability` | Cancel button visible only before PICKED |
| `testOrderCancellation` | Cancel order and verify CANCELLED state |

</details>

<details>
<summary><strong>🛡 Resilience Tests</strong> — Edge cases & recovery</summary>

| Test | Description |
|:---|:---|
| `testInternetOffDuringCheckout` | Toggle airplane mode mid-checkout |
| `testAppKillDuringTracking` | Kill and relaunch, verify tracking resumes |
| `testSessionRecovery` | Simulate session drop, verify auto-recovery |

</details>

---

## ▶️ Running Tests

### Maven Profiles

```bash
# Individual suites
mvn clean test -Psmoke
mvn clean test -Pregression
mvn clean test -Ppayments
mvn clean test -Ptracking

# Cloud execution on BrowserStack
mvn clean test -Pbrowserstack

# Parallel execution (5 threads)
mvn clean test -Pparallel
```

### Environment Selection

```bash
# QA environment
mvn clean test -Psmoke -Dconfig.file=config-qa.properties

# Staging environment
mvn clean test -Psmoke -Dconfig.file=config-staging.properties

# BrowserStack
mvn clean test -Pbrowserstack -Dconfig.file=config-browserstack.properties
```

### Custom Execution

```bash
# Run a specific test class
mvn clean test -Dtest=SmokeTests

# Run a specific test method
mvn clean test -Dtest=SmokeTests#testAppLaunch

# Run with custom Appium URL
mvn clean test -Psmoke -Dappium.url=http://192.168.1.100:4723
```

---

## 📊 Reporting

### Allure Reports

```bash
# Generate and open report in browser
mvn allure:serve

# Generate report to target/site/allure-maven-plugin
mvn allure:report
```

Reports include:

- **Test execution timeline** with pass/fail/skip breakdown
- **Step-by-step screenshots** attached on failure
- **Page source XML** captured on failure for debugging
- **API request/response** logs with full payloads
- **Network mock** activation logs
- **Environment metadata** (device, OS, app version)
- **JIRA & TestLink** integration via link patterns

### Logging

Structured logging via Log4j2 with four appenders:

| Appender | Output | Format |
|:---|:---|:---|
| Console | `stdout` | Colored pattern with timestamp |
| RollingFile | `logs/automation.log` | Daily rolling, 30-day retention |
| JSON | `logs/automation-json.log` | Structured JSON for log aggregation |
| TestExecution | `logs/test-execution.log` | Test-specific filtered log |

---

## 📁 Project Structure

```
zomato_automation/
├── pom.xml                                    # Maven config with profiles & dependencies
│
├── src/main/java/com/zomato/automation/
│   ├── api/
│   │   ├── ApiClient.java                     # RestAssured HTTP client with Allure logging
│   │   └── OrderApiService.java               # Order-specific API operations
│   │
│   ├── capabilities/
│   │   └── CapabilityFactory.java             # Local & BrowserStack capability builder
│   │
│   ├── config/
│   │   ├── FrameworkConfig.java               # Owner interface — 40+ config keys
│   │   └── ConfigFactory.java                 # Thread-safe singleton config loader
│   │
│   ├── data/
│   │   └── TestDataFactory.java               # Faker-based dynamic test data generator
│   │
│   ├── driver/
│   │   ├── DriverManager.java                 # ThreadLocal driver with session retry
│   │   └── DriverActions.java                 # App lifecycle & device actions
│   │
│   ├── listeners/
│   │   └── TestListener.java                  # ITestListener + ISuiteListener
│   │
│   ├── models/
│   │   ├── OrderState.java                    # State machine enum with transitions
│   │   ├── Order.java                         # Order POJO
│   │   ├── OrderItem.java                     # Cart item POJO
│   │   ├── DeliveryAddress.java               # Address POJO
│   │   ├── TestUser.java                      # Test user POJO
│   │   └── Restaurant.java                    # Restaurant POJO
│   │
│   ├── network/
│   │   └── NetworkInterceptor.java            # JSON-based network mock loader
│   │
│   ├── reporting/
│   │   ├── AllureReportManager.java           # Allure attachment helpers
│   │   └── StepLogger.java                    # Structured Unicode step logging
│   │
│   ├── services/
│   │   └── OrderTracker.java                  # Order state polling & transition validator
│   │
│   ├── utils/
│   │   ├── GestureUtil.java                   # W3C Actions-based gestures
│   │   ├── JsonUtil.java                      # Jackson ObjectMapper wrapper
│   │   ├── LocatorRepository.java             # JSON locator loader with XPath guard
│   │   └── ScreenshotUtil.java                # Screenshot capture utilities
│   │
│   └── waits/
│       └── SmartWait.java                     # Awaitility-based intelligent waits
│
├── src/main/resources/
│   └── log4j2.xml                             # Multi-appender logging config
│
├── src/test/java/com/zomato/automation/
│   ├── assertions/
│   │   └── OrderAssertions.java               # Domain-specific soft/hard assertions
│   │
│   ├── flows/
│   │   ├── OnboardingFlow.java                # Login → Location → Home
│   │   ├── OrderFoodFlow.java                 # Search → Cart → Payment
│   │   └── OrderTrackingFlow.java             # Tracking → Cancel → Support
│   │
│   ├── listeners/
│   │   └── InfraRetryAnalyzer.java            # Infra-only retry (no assertion retries)
│   │
│   ├── pages/
│   │   ├── BasePage.java                      # Abstract base with locator resolution
│   │   ├── components/
│   │   │   ├── BaseComponent.java             # Reusable UI block base
│   │   │   ├── CartItemComponent.java         # Cart line item component
│   │   │   └── RestaurantCardComponent.java   # Restaurant card component
│   │   └── screens/
│   │       ├── CartScreen.java                # Cart & coupon management
│   │       ├── HomeScreen.java                # Home feed & navigation
│   │       ├── LocationScreen.java            # Location detection & manual entry
│   │       ├── LoginScreen.java               # Phone + OTP login
│   │       ├── OrderTrackingScreen.java        # Live order tracking
│   │       ├── PaymentScreen.java             # Payment method selection
│   │       ├── RestaurantMenuScreen.java      # Menu browsing & item addition
│   │       └── SearchScreen.java              # Restaurant search
│   │
│   └── tests/
│       ├── BaseTest.java                      # @BeforeMethod/@AfterMethod driver setup
│       ├── payments/
│       │   └── PaymentTests.java              # Payment gateway test scenarios
│       ├── regression/
│       │   ├── CoreBusinessFlowTests.java     # End-to-end business flows
│       │   └── ResilienceTests.java           # Error recovery & edge cases
│       ├── smoke/
│       │   └── SmokeTests.java                # Critical path sanity tests
│       └── tracking/
│           └── TrackingTests.java             # Order lifecycle tracking tests
│
└── src/test/resources/
    ├── allure.properties                      # Allure results & link patterns
    ├── environment.json                       # Allure environment metadata
    ├── config/
    │   ├── config.properties                  # Default (local emulator)
    │   ├── config-qa.properties               # QA environment
    │   ├── config-staging.properties           # Staging environment
    │   └── config-browserstack.properties      # BrowserStack cloud
    ├── locators/
    │   ├── login_screen.json                  # Login screen locators
    │   ├── location_screen.json               # Location screen locators
    │   ├── home_screen.json                   # Home screen locators
    │   ├── search_screen.json                 # Search screen locators
    │   ├── restaurant_menu.json               # Restaurant menu locators
    │   ├── restaurant_card.json               # Restaurant card component locators
    │   ├── cart_screen.json                   # Cart screen locators
    │   ├── cart_item.json                     # Cart item component locators
    │   ├── payment_screen.json                # Payment screen locators
    │   └── order_tracking.json                # Order tracking screen locators
    ├── mock_responses/
    │   ├── payment_success.json               # Successful payment mock
    │   ├── payment_failure.json               # Failed payment mock
    │   ├── payment_timeout.json               # Payment timeout mock
    │   ├── restaurant_closed.json             # Restaurant closed mock
    │   └── rider_unavailable.json             # Rider unavailable mock
    └── suites/
        ├── smoke-suite.xml                    # Smoke test suite
        ├── regression-suite.xml               # Full regression suite
        ├── payments-suite.xml                 # Payment-focused suite
        ├── tracking-suite.xml                 # Tracking-focused suite
        ├── browserstack-suite.xml             # BrowserStack cloud suite
        └── parallel-suite.xml                 # Parallel execution suite
```

---

## 🔧 Key Components Deep Dive

### SmartWait — Zero Thread.sleep

Every wait in the framework is backed by Awaitility polling:

```java
// Wait for element visibility with smart polling
SmartWait.waitForVisible(driver, element, 15);

// Wait for all loaders (spinner, shimmer, skeleton) to disappear
SmartWait.waitForLoadersToDisappear(driver, 30);

// Wait for RecyclerView to stabilize (3 consecutive stable checks)
SmartWait.waitForRecyclerViewStable(driver, "recycler_restaurants", 10);

// Wait for API calls to complete (network idle detection)
SmartWait.waitForApiIdle(driver, 5);

// Wait for toast message
SmartWait.waitForToast(driver, "Order placed successfully", 10);
```

### LocatorRepository — External Locator Management

Locators live in JSON files with smart resolution:

```json
{
  "login_button": {
    "accessibilityId": "Login Button",
    "id": "com.zomato.order:id/btn_login",
    "description": "Primary login CTA"
  },
  "phone_input": {
    "id": "com.zomato.order:id/et_phone",
    "uiAutomator": "new UiSelector().resourceId(\"com.zomato.order:id/et_phone\")",
    "description": "Phone number input field"
  }
}
```

Resolution priority: **accessibilityId** → **id** → **uiAutomator** → **relative xpath**

> ⛔ Absolute XPath is **automatically rejected** to enforce locator stability.

### OrderState — State Machine

```java
public enum OrderState {
    PLACED, ACCEPTED, PREPARING, PICKED_UP, NEARBY, DELIVERED, CANCELLED;

    public OrderState nextState() { ... }
    public boolean canTransitionTo(OrderState target) { ... }
    public boolean isTerminal() { ... }
}
```

The `OrderTracker` service polls the API and validates that every state transition follows the legal order.

### InfraRetryAnalyzer — Smart Retry

Only retries **infrastructure failures**, never test logic:

```
✅ Retried: NoSuchSessionException, WebDriverException (connection), SocketTimeoutException
❌ Not retried: AssertionError, any business logic failure
```

---

## ☁️ BrowserStack Integration

### Configuration

```properties
# config-browserstack.properties
browserstack.enabled=true
browserstack.username=YOUR_USERNAME
browserstack.access.key=YOUR_ACCESS_KEY
browserstack.app.url=bs://app-id
browserstack.device=Samsung Galaxy S23
browserstack.os.version=13.0
```

### Execution

```bash
mvn clean test -Pbrowserstack \
  -Dbrowserstack.username=YOUR_USER \
  -Dbrowserstack.access.key=YOUR_KEY \
  -Dbrowserstack.app.url=bs://your-app-hash
```

BrowserStack sessions include:
- 📹 Video recording
- 📡 Network logs
- 📱 Device logs
- 📸 Screenshots

---

## 🔀 Parallel Execution

Thread safety is guaranteed via:

- `ThreadLocal<AndroidDriver>` in `DriverManager`
- `ThreadLocal<TestUser>` in `BaseTest`
- `ThreadLocal<Faker>` in `TestDataFactory`
- Independent locator resolution per thread

```bash
# Run 5 tests in parallel
mvn clean test -Pparallel

# Custom thread count
mvn clean test -Pparallel -Dthread.count=8
```

---

## 📦 Dependencies

| Dependency | Version | Purpose |
|:---|:---|:---|
| Appium Java Client | 9.3.0 | Android automation |
| Selenium | 4.25.0 | WebDriver protocol |
| TestNG | 7.10.2 | Test framework |
| RestAssured | 5.5.0 | API testing |
| Allure | 2.29.0 | Rich HTML reporting |
| AspectJ | 1.9.22.1 | Allure step weaving |
| Log4j2 | 2.24.1 | Structured logging |
| Jackson | 2.18.1 | JSON processing |
| Lombok | 1.18.34 | Boilerplate reduction |
| Awaitility | 4.2.2 | Polling waits |
| Owner | 1.0.12 | Config management |
| JavaFaker | 1.0.2 | Test data generation |

---

## 🤝 Contributing

1. Create a feature branch from `main`
2. Follow the layered architecture — no screen method calls in tests
3. Add locators to JSON files, not inline in page objects
4. Use `SmartWait` — never `Thread.sleep`
5. Tag tests with TestNG groups: `@Test(groups = {"smoke"})` 
6. Run smoke suite before pushing: `mvn clean test -Psmoke`

---

## 📝 License

This project is proprietary and intended for internal QA automation use.

---

<p align="center">
  Built with ☕ and 🍕 for quality at scale.
</p>
