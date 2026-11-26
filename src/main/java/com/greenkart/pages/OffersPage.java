package com.greenkart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Offers (Top Deals) page: table, search box, column sorting, page-size selector. */
public class OffersPage extends BasePage {
    private static final By SEARCH = By.id("search-field");
    private static final By PAGE_SIZE = By.id("page-menu");
    private static final By ROWS = By.cssSelector("tbody tr");
    private static final By NAME_CELLS = By.cssSelector("tbody tr td:nth-child(1)");
    private static final By PRICE_CELLS = By.cssSelector("tbody tr td:nth-child(2)");
    private static final By DISCOUNT_CELLS = By.cssSelector("tbody tr td:nth-child(3)");
    private static final By NAME_HEADER = By.cssSelector("thead th:nth-child(1)");
    private static final By PRICE_HEADER = By.cssSelector("thead th:nth-child(2)");

    public OffersPage(WebDriver driver) {
        super(driver);
        wait.until(d -> d.findElements(ROWS).size() > 0);
    }

    public OffersPage showMaxRowsPerPage() {
        if (isPresent(PAGE_SIZE)) {
            Select select = new Select(driver.findElement(PAGE_SIZE));
            select.selectByIndex(select.getOptions().size() - 1);
            wait.until(d -> d.findElements(ROWS).size() > 5);
        }
        return this;
    }

    public OffersPage search(String keyword) {
        WebElement field = visible(SEARCH);
        field.clear();
        field.sendKeys(keyword);
        final String k = keyword.trim().toLowerCase(Locale.ROOT);
        wait.until(d -> names().stream().allMatch(n -> n.toLowerCase(Locale.ROOT).contains(k)));
        return this;
    }

    public List<String> names() {
        return texts(NAME_CELLS);
    }

    public List<Double> prices() {
        return texts(PRICE_CELLS).stream().map(BasePage::toDouble).collect(Collectors.toList());
    }

    public List<Double> discountPrices() {
        return texts(DISCOUNT_CELLS).stream().map(BasePage::toDouble).collect(Collectors.toList());
    }

    public int rowCount() {
        return driver.findElements(NAME_CELLS).size();
    }

    public OffersPage sortByName() {
        click(NAME_HEADER);
        return this;
    }

    public OffersPage sortByPrice() {
        click(PRICE_HEADER);
        return this;
    }
}
