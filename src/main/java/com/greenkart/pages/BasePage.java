package com.greenkart.pages;

import com.greenkart.utils.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/** Shared helpers for all page objects. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.TIMEOUT_SECONDS));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected List<String> texts(By by) {
        return driver.findElements(by).stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    protected boolean isPresent(By by) {
        return !driver.findElements(by).isEmpty();
    }

    protected static int toInt(String s) {
        return Integer.parseInt(s.replaceAll("[^0-9]", ""));
    }

    protected static double toDouble(String s) {
        return Double.parseDouble(s.replaceAll("[^0-9.]", ""));
    }
}
