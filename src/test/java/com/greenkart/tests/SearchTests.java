package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Locale;

/** Module 1 - Product Search. */
public class SearchTests extends BaseTest {

    @Test(groups = {"M1", "P2"}, description = "TC_M1_01 Search by full product name")
    public void tcM1_01_searchByFullName() {
        home.search("Cucumber");
        List<String> names = home.productNames();
        Assert.assertEquals(names.size(), 1, "Exactly one product expected");
        Assert.assertTrue(names.get(0).startsWith("Cucumber"));
    }

    @Test(groups = {"M1", "P1"}, description = "TC_M1_02 Search by partial keyword")
    public void tcM1_02_searchByPartialKeyword() {
        home.search("ber");
        List<String> names = home.productNames();
        Assert.assertTrue(names.size() >= 2, "Multiple products expected for 'ber'");
        names.forEach(n -> Assert.assertTrue(n.toLowerCase(Locale.ROOT).contains("ber"), n));
    }

    @Test(groups = {"M1", "P2"}, description = "TC_M1_03 Search is case-insensitive")
    public void tcM1_03_searchIsCaseInsensitive() {
        home.search("BROC");
        List<String> upper = home.productNames();
        home.search("broc");
        Assert.assertEquals(home.productNames(), upper);
        Assert.assertFalse(upper.isEmpty());
    }

    @Test(groups = {"M1", "P2"}, description = "TC_M1_04 Results update when keyword changes")
    public void tcM1_04_resultsUpdateOnKeywordChange() {
        home.search("cuc");
        Assert.assertTrue(home.productNames().get(0).startsWith("Cucumber"));
        home.search("tom");
        List<String> names = home.productNames();
        Assert.assertTrue(names.get(0).startsWith("Tomato"));
        Assert.assertTrue(names.stream().noneMatch(n -> n.startsWith("Cucumber")));
    }

    @Test(groups = {"M1", "P1"}, description = "TC_M1_05 No match shows a friendly message")
    public void tcM1_05_noMatchShowsMessage() {
        home.search("xyzabc");
        Assert.assertTrue(home.isNoResultsMessageDisplayed(), "No-results message expected");
        Assert.assertEquals(home.productCount(), 0);
        Assert.assertTrue(home.noResultsMessage().toLowerCase(Locale.ROOT).contains("no products"));
    }

    @Test(groups = {"M1", "P2"}, description = "TC_M1_06 Clear search restores list and allows new search")
    public void tcM1_06_clearAndSearchAgain() {
        int full = home.productCount();
        home.search("ber");
        Assert.assertTrue(home.productCount() < full);
        home.clearSearch(full);
        Assert.assertEquals(home.productCount(), full);
        home.search("Carrot");
        Assert.assertTrue(home.productNames().get(0).startsWith("Carrot"));
    }
}
