package com.greenkart.pages;

import com.greenkart.model.CartLine;
import com.greenkart.utils.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Home page: search, product listing, quantity steppers and the cart preview. */
public class HomePage extends BasePage {
    private static final By SEARCH = By.cssSelector("input.search-keyword");
    private static final By PRODUCT = By.cssSelector("div.product");
    private static final By PRODUCT_NAME = By.cssSelector("h4.product-name");
    private static final By PRODUCT_PRICE = By.cssSelector("p.product-price");
    private static final By QTY = By.cssSelector("input.quantity");
    private static final By INCREMENT = By.cssSelector("a.increment");
    private static final By DECREMENT = By.cssSelector("a.decrement");
    private static final By ADD_BUTTON = By.cssSelector("div.product-action button");
    private static final By NO_RESULTS = By.cssSelector("div.no-results h2");

    private static final By CART_ICON = By.cssSelector("a.cart-icon");
    private static final By CART_PREVIEW = By.cssSelector("div.cart-preview.active");
    private static final By CART_ITEM = By.cssSelector("div.cart-preview.active li.cart-item");
    private static final By CART_ITEM_NAME = By.cssSelector("p.product-name");
    private static final By CART_ITEM_UNIT_PRICE = By.cssSelector("p.product-price");
    private static final By CART_ITEM_QTY = By.cssSelector("p.quantity");
    private static final By CART_ITEM_AMOUNT = By.cssSelector("p.amount");
    private static final By CART_REMOVE = By.cssSelector("a.product-remove");
    private static final By EMPTY_CART = By.cssSelector("div.cart-preview.active div.empty-cart");
    private static final By HEADER_ITEMS = By.cssSelector("div.cart-info tr:nth-child(1) strong");
    private static final By HEADER_TOTAL = By.cssSelector("div.cart-info tr:nth-child(2) strong");
    private static final By CHECKOUT_BUTTON = By.xpath("//button[text()='PROCEED TO CHECKOUT']");
    private static final By TOP_DEALS = By.linkText("Top Deals");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // ---------- navigation ----------
    public HomePage open() {
        driver.get(Config.BASE_URL);
        wait.until(d -> d.findElements(PRODUCT).size() > 0);
        return this;
    }

    // ---------- search ----------
    public HomePage search(String keyword) {
        WebElement field = visible(SEARCH);
        clearField(field);
        field.sendKeys(keyword);
        final String k = keyword.trim().toLowerCase(Locale.ROOT);
        wait.until(d -> isPresent(NO_RESULTS)
                || (productCount() > 0 && productNames().stream()
                        .allMatch(n -> n.toLowerCase(Locale.ROOT).contains(k))));
        return this;
    }

    public HomePage clearSearch(int expectedCount) {
        clearField(visible(SEARCH));
        wait.until(d -> productCount() == expectedCount);
        return this;
    }

    private void clearField(WebElement field) {
        String value = field.getAttribute("value");
        field.clear();
        // clear() may not fire the key events the app listens to, so also send backspaces
        for (int i = 0; value != null && i < value.length(); i++) {
            field.sendKeys(Keys.BACK_SPACE);
        }
    }

    public String searchValue() {
        return visible(SEARCH).getAttribute("value");
    }

    public boolean isNoResultsMessageDisplayed() {
        return isPresent(NO_RESULTS) && driver.findElement(NO_RESULTS).isDisplayed();
    }

    public String noResultsMessage() {
        return visible(NO_RESULTS).getText().trim();
    }

    // ---------- listing ----------
    public int productCount() {
        return driver.findElements(PRODUCT).size();
    }

    public List<String> productNames() {
        List<String> names = new ArrayList<>();
        for (WebElement p : driver.findElements(PRODUCT)) {
            names.add(p.findElement(PRODUCT_NAME).getText().trim());
        }
        return names;
    }

    public List<String> productPrices() {
        List<String> prices = new ArrayList<>();
        for (WebElement p : driver.findElements(PRODUCT)) {
            prices.add(p.findElement(PRODUCT_PRICE).getText().trim());
        }
        return prices;
    }

    public int quantityOf(String productName) {
        return toInt(product(productName).findElement(QTY).getAttribute("value"));
    }

    public double priceOf(String productName) {
        return toDouble(product(productName).findElement(PRODUCT_PRICE).getText());
    }

    public HomePage increaseQuantity(String productName, int times) {
        WebElement p = product(productName);
        for (int i = 0; i < times; i++) {
            p.findElement(INCREMENT).click();
        }
        return this;
    }

    public HomePage decreaseQuantity(String productName, int times) {
        WebElement p = product(productName);
        for (int i = 0; i < times; i++) {
            p.findElement(DECREMENT).click();
        }
        return this;
    }

    /** Sets quantity using the stepper (default is 1) and clicks ADD TO CART. */
    public HomePage addToCart(String productName, int quantity) {
        increaseQuantity(productName, quantity - 1);
        WebElement p = product(productName);
        WebElement button = p.findElement(ADD_BUTTON);
        button.click();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.textToBePresentInElement(button, "ADDED"));
        } catch (TimeoutException ignored) {
            // button feedback text is cosmetic; cart assertions verify the real outcome
        }
        return this;
    }

    private WebElement product(String name) {
        final String n = name.toLowerCase(Locale.ROOT);
        return driver.findElements(PRODUCT).stream()
                .filter(p -> p.findElement(PRODUCT_NAME).getText().toLowerCase(Locale.ROOT).startsWith(n))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + name));
    }

    // ---------- cart preview ----------
    public HomePage openCart() {
        if (!isPresent(CART_PREVIEW)) {
            click(CART_ICON);
        }
        visible(CART_PREVIEW);
        return this;
    }

    public List<CartLine> cartLines() {
        openCart();
        List<CartLine> lines = new ArrayList<>();
        for (WebElement li : driver.findElements(CART_ITEM)) {
            lines.add(new CartLine(
                    li.findElement(CART_ITEM_NAME).getText().trim(),
                    toInt(li.findElement(CART_ITEM_QTY).getText()),
                    toDouble(li.findElement(CART_ITEM_UNIT_PRICE).getText()),
                    toDouble(li.findElement(CART_ITEM_AMOUNT).getText())));
        }
        return lines;
    }

    public int headerItemCount() {
        return toInt(visible(HEADER_ITEMS).getText());
    }

    public double headerTotal() {
        return toDouble(visible(HEADER_TOTAL).getText());
    }

    public HomePage removeFromCart(String productName) {
        openCart();
        final String n = productName.toLowerCase(Locale.ROOT);
        for (WebElement li : driver.findElements(CART_ITEM)) {
            if (li.findElement(CART_ITEM_NAME).getText().toLowerCase(Locale.ROOT).startsWith(n)) {
                li.findElement(CART_REMOVE).click();
                return this;
            }
        }
        throw new NoSuchElementException("Not in cart: " + productName);
    }

    public boolean isCartEmptyMessageDisplayed() {
        openCart();
        return isPresent(EMPTY_CART);
    }

    public CartPage proceedToCheckout() {
        openCart();
        click(CHECKOUT_BUTTON);
        return new CartPage(driver);
    }

    // ---------- offers ----------
    /** "Top Deals" opens in a new tab; this switches to it. */
    public OffersPage openTopDeals() {
        String original = driver.getWindowHandle();
        click(TOP_DEALS);
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(original)) {
                driver.switchTo().window(handle);
            }
        }
        return new OffersPage(driver);
    }
}
