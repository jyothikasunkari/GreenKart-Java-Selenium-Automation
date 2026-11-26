package com.greenkart.pages;

import com.greenkart.model.CartLine;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

/** Full cart page: line items, totals, promo code. */
public class CartPage extends BasePage {
    private static final By TABLE = By.cssSelector("table.cartTable");
    private static final By ROWS = By.cssSelector("table.cartTable tbody tr");
    private static final By PROMO_INPUT = By.cssSelector("input.promoCode");
    private static final By PROMO_BUTTON = By.cssSelector("button.promoBtn");
    private static final By PROMO_INFO = By.cssSelector("span.promoInfo");
    private static final By TOTAL = By.cssSelector("span.totAmt");
    private static final By DISCOUNT_PERCENT = By.cssSelector("span.discountPerc");
    private static final By TOTAL_AFTER_DISCOUNT = By.cssSelector("span.discountAmt");
    private static final By PLACE_ORDER = By.xpath("//button[text()='Place Order']");

    public CartPage(WebDriver driver) {
        super(driver);
        visible(TABLE);
    }

    public List<CartLine> lines() {
        List<CartLine> lines = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            lines.add(new CartLine(
                    row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim(),
                    toInt(row.findElement(By.cssSelector("td:nth-child(4)")).getText()),
                    toDouble(row.findElement(By.cssSelector("td:nth-child(5)")).getText()),
                    toDouble(row.findElement(By.cssSelector("td:nth-child(6)")).getText())));
        }
        return lines;
    }

    public double totalAmount() {
        return toDouble(visible(TOTAL).getText());
    }

    // ---------- promo ----------
    public CartPage applyPromo(String code) {
        WebElement input = visible(PROMO_INPUT);
        input.clear();
        input.sendKeys(code);
        click(PROMO_BUTTON);
        return this;
    }

    /** Waits for the promo message (the site shows it asynchronously) and returns its text. */
    public String promoMessage() {
        return wait.until(d -> {
            List<WebElement> els = d.findElements(PROMO_INFO);
            return (!els.isEmpty() && !els.get(0).getText().trim().isEmpty()) ? els.get(0).getText().trim() : null;
        });
    }

    public boolean isDiscountShown() {
        return isPresent(DISCOUNT_PERCENT) && !driver.findElement(DISCOUNT_PERCENT).getText().trim().isEmpty();
    }

    public double discountPercent() {
        return toDouble(visible(DISCOUNT_PERCENT).getText());
    }

    public double totalAfterDiscount() {
        return toDouble(visible(TOTAL_AFTER_DISCOUNT).getText());
    }

    public CheckoutPage placeOrder() {
        click(PLACE_ORDER);
        return new CheckoutPage(driver);
    }
}
