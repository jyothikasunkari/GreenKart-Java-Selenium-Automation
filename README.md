# GreenKart QA Automation (Java)

Test design and UI automation for the practice e-commerce site
<https://rahulshettyacademy.com/seleniumPractise/#/>.

| Item | Detail |
|---|---|
| Language | Java 17 |
| Tools | Selenium WebDriver 4, TestNG 7, Maven |
| Pattern | Page Object Model, explicit waits only (no `Thread.sleep`) |
| Scope | 6 modules, 48 designed test cases, 36 automated |
| Test design | `docs/GreenKart Final.xlsx` |

## Project layout

```
docs/GreenKart Final.xlsx      test cases, defect report, assumptions
src/main/java/com/greenkart
  pages/    BasePage, HomePage, CartPage, CheckoutPage, OffersPage
  model/    CartLine
  utils/    Config, DriverFactory, TestData, ScreenshotListener
src/test/java/com/greenkart
  base/     BaseTest (browser lifecycle, polling helpers)
  tests/    SearchTests (M1), QuantityTests (M2), CartTests (M3),
            PromoTests (M4), CheckoutTests (M5), OffersTests (M6)
```

Every automated test carries its test case ID in the `description`
(for example `TC_M4_05`), so results map straight back to the workbook.

## Prerequisites

* JDK 17+
* Maven 3.8+
* Google Chrome (Selenium Manager downloads the matching driver automatically)

## Run

```bash
mvn clean test                          # all tests, headless
mvn clean test -Dheadless=false         # watch the browser
mvn clean test -Dgroups=M4              # one module (M1..M6)
mvn clean test -Dgroups=P1              # only priority-1 tests
mvn clean test -Dtimeout=20             # longer explicit wait (seconds)
```

Reports: `target/surefire-reports`. Screenshots of failures: `target/screenshots`.

## Reading the results

Some tests assert the **expected** behaviour for scenarios flagged as suspected
defects in the workbook (sheet *Bugs & Defect Report*), for example
`TC_M4_04` (empty promo code) and `TC_M5_05` (order without a country).
If the site really behaves that way, those tests fail by design and the failure
confirms the defect. Update the defect status in the workbook after each run.

## Assumptions

Locators and expected texts were written from knowledge of the site's DOM and
behaviour. Review the *Assumptions & Test Environment* sheet and confirm them
on first run; adjust `TestData` and the page-object locators if the site changed.

## CI

`.github/workflows/tests.yml` runs the suite on every push and pull request.
