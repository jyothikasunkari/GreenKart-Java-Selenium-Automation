package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import com.greenkart.pages.OffersPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Locale;

/** Module 6 - Offers and Product Sorting. */
public class OffersTests extends BaseTest {
    private OffersPage offers;

    @BeforeMethod(alwaysRun = true)
    public void openOffers() {
        offers = home.openTopDeals().showMaxRowsPerPage();
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_01 Navigate to Offers page")
    public void tcM6_01_navigateToOffers() {
        Assert.assertTrue(driver.getCurrentUrl().contains("offers"), driver.getCurrentUrl());
        Assert.assertTrue(offers.rowCount() > 0);
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_02 Offers table shows names and prices")
    public void tcM6_02_offersShowNamesAndPrices() {
        List<String> names = offers.names();
        Assert.assertFalse(names.isEmpty());
        names.forEach(n -> Assert.assertFalse(n.isBlank()));
        Assert.assertEquals(offers.prices().size(), names.size());
        offers.prices().forEach(p -> Assert.assertTrue(p > 0, "Price must be positive"));
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_03 Search on Offers page")
    public void tcM6_03_searchOffers() {
        offers.search("ber");
        List<String> names = offers.names();
        Assert.assertFalse(names.isEmpty());
        names.forEach(n -> Assert.assertTrue(n.toLowerCase(Locale.ROOT).contains("ber"), n));
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_04 Search with no match shows empty table")
    public void tcM6_04_searchNoMatch() {
        offers.search("xyzabc");
        Assert.assertEquals(offers.rowCount(), 0, "No product rows expected");
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_05 Sort alphabetically ascending then descending")
    public void tcM6_05_sortByName() {
        offers.sortByName();
        waitFor(() -> isAscending(offers.names()));
        offers.sortByName();
        waitFor(() -> isDescending(offers.names()));
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_06 Sort by price ascending then descending")
    public void tcM6_06_sortByPrice() {
        offers.sortByPrice();
        waitFor(() -> isAscendingNumbers(offers.prices()));
        offers.sortByPrice();
        waitFor(() -> isDescendingNumbers(offers.prices()));
    }

    @Test(groups = {"M6", "P2"}, description = "TC_M6_07 Search and sort work together")
    public void tcM6_07_searchAndSortTogether() {
        offers.search("a");
        offers.sortByName();
        waitFor(() -> isAscending(offers.names()));
        offers.names().forEach(n -> Assert.assertTrue(n.toLowerCase(Locale.ROOT).contains("a"), n));
        offers.sortByPrice();
        waitFor(() -> isAscendingNumbers(offers.prices()));
        offers.names().forEach(n -> Assert.assertTrue(n.toLowerCase(Locale.ROOT).contains("a"), n));
    }
}
