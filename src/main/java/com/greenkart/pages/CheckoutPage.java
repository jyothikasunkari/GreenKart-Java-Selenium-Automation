package com.greenkart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/** Country selection, terms acceptance and order confirmation. */
public class CheckoutPage extends BasePage {
    private static final By COUNTRY = By.tagName("select");
    private static final By TERMS = By.cssSelector("input.chkAgree");
    private static final By PROCEED = By.xpath("//button[text()='Proceed']");
    private static final By TERMS_ERROR = By.cssSelector("span.errorAlert");
    private static final By SUCCESS = By.xpath("//span[contains(text(),'Thank you')]");

    public CheckoutPage(WebDriver driver) {
        super(driver);
        visible(COUNTRY);
    }

    public CheckoutPage selectCountry(String country) {
        new Select(visible(COUNTRY)).selectByVisibleText(country);
        return this;
    }

    public String selectedCountry() {
        return new Select(visible(COUNTRY)).getFirstSelectedOption().getText().trim();
    }

    public CheckoutPage acceptTerms() {
        if (!visible(TERMS).isSelected()) {
            click(TERMS);
        }
        return this;
    }

    public boolean isTermsChecked() {
        return visible(TERMS).isSelected();
    }

    public CheckoutPage proceed() {
        click(PROCEED);
        return this;
    }

    public String termsErrorMessage() {
        return visible(TERMS_ERROR).getText().trim();
    }

    public boolean isOrderConfirmed() {
        try {
            return visible(SUCCESS).isDisplayed();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String confirmationMessage() {
        return visible(SUCCESS).getText().trim();
    }
}
