package com.greenkart.base;

import com.greenkart.pages.HomePage;
import com.greenkart.utils.Config;
import com.greenkart.utils.DriverFactory;
import com.greenkart.utils.ScreenshotListener;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.time.Duration;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Starts a fresh browser and opens the home page before every test. */
@Listeners(ScreenshotListener.class)
public abstract class BaseTest {
    protected WebDriver driver;
    protected HomePage home;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.init();
        home = new HomePage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quit();
    }

    /** Polls until the condition is true (fails the test with a timeout otherwise). */
    protected void waitFor(BooleanSupplier condition) {
        new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS)).until(d -> condition.getAsBoolean());
    }

    protected static boolean isAscending(List<String> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1).compareToIgnoreCase(values.get(i)) > 0) {
                return false;
            }
        }
        return true;
    }

    protected static boolean isAscendingNumbers(List<Double> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1) > values.get(i)) {
                return false;
            }
        }
        return true;
    }

    protected static boolean isDescending(List<String> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1).compareToIgnoreCase(values.get(i)) < 0) {
                return false;
            }
        }
        return true;
    }

    protected static boolean isDescendingNumbers(List<Double> values) {
        for (int i = 1; i < values.size(); i++) {
            if (values.get(i - 1) < values.get(i)) {
                return false;
            }
        }
        return true;
    }
}
