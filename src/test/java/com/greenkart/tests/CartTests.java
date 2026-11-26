package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import com.greenkart.model.CartLine;
import com.greenkart.pages.CartPage;
import com.greenkart.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Module 3 - Shopping Cart. */
public class CartTests extends BaseTest {

    @Test(groups = {"M3", "P2"}, description = "TC_M3_01 Cart preview shows names, prices and quantities")
    public void tcM3_01_cartPreviewShowsDetails() {
        home.addToCart(TestData.PRODUCT_CUCUMBER, 2);
        CartLine line = home.cartLines().get(0);
        Assert.assertTrue(line.name().startsWith("Cucumber"));
        Assert.assertEquals(line.quantity(), 2);
        Assert.assertEquals(line.unitPrice(), home.priceOf(TestData.PRODUCT_CUCUMBER), 0.001);
    }

    @Test(groups = {"M3", "P1"}, description = "TC_M3_02 Header item count and price are accurate")
    public void tcM3_02_headerTotalsAccurate() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 2);
        home.addToCart(TestData.PRODUCT_TOMATO, 3);
        double expected = home.cartLines().stream().mapToDouble(CartLine::lineTotal).sum();
        Assert.assertEquals(home.headerItemCount(), 2);
        Assert.assertEquals(home.headerTotal(), expected, 0.001);
    }

    @Test(groups = {"M3", "P1"}, description = "TC_M3_03 Remove one product from cart")
    public void tcM3_03_removeOneProduct() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 1);
        home.addToCart(TestData.PRODUCT_TOMATO, 1);
        home.removeFromCart(TestData.PRODUCT_BROCCOLI);
        waitFor(() -> home.cartLines().size() == 1);
        Assert.assertTrue(home.cartLines().get(0).name().startsWith("Tomato"));
    }

    @Test(groups = {"M3", "P2"}, description = "TC_M3_04 Removing the last product shows empty cart")
    public void tcM3_04_removeAllShowsEmptyCart() {
        home.addToCart(TestData.PRODUCT_CARROT, 1);
        home.removeFromCart(TestData.PRODUCT_CARROT);
        waitFor(home::isCartEmptyMessageDisplayed);
        Assert.assertEquals(home.headerItemCount(), 0);
        Assert.assertEquals(home.headerTotal(), 0.0, 0.001);
    }

    @Test(groups = {"M3", "P1"}, description = "TC_M3_05 Cart page total equals sum of line totals")
    public void tcM3_05_cartPageTotalMatchesLines() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 2);
        home.addToCart(TestData.PRODUCT_CUCUMBER, 3);
        home.addToCart(TestData.PRODUCT_TOMATO, 5);
        CartPage cart = home.proceedToCheckout();
        List<CartLine> lines = cart.lines();
        Assert.assertEquals(lines.size(), 3);
        double sum = lines.stream().mapToDouble(CartLine::lineTotal).sum();
        Assert.assertEquals(cart.totalAmount(), sum, 0.001);
    }

    @Test(groups = {"M3", "P1"}, description = "TC_M3_07 Proceed to checkout opens the cart page")
    public void tcM3_07_proceedToCheckout() {
        home.addToCart(TestData.PRODUCT_CARROT, 2);
        CartPage cart = home.proceedToCheckout();
        Assert.assertTrue(driver.getCurrentUrl().contains("cart"), driver.getCurrentUrl());
        Assert.assertEquals(cart.lines().size(), 1);
        Assert.assertEquals(cart.lines().get(0).quantity(), 2);
    }
}
