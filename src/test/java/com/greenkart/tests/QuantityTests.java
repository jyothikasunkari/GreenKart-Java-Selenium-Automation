package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import com.greenkart.model.CartLine;
import com.greenkart.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Module 2 - Product Listing and Quantity Management. */
public class QuantityTests extends BaseTest {

    @Test(groups = {"M2", "P2"}, description = "TC_M2_01 Every product shows a name and a numeric price")
    public void tcM2_01_productsShowNameAndPrice() {
        List<String> names = home.productNames();
        List<String> prices = home.productPrices();
        Assert.assertFalse(names.isEmpty());
        Assert.assertEquals(prices.size(), names.size());
        names.forEach(n -> Assert.assertFalse(n.isBlank(), "Blank product name"));
        prices.forEach(p -> Assert.assertTrue(p.matches("\\d+(\\.\\d+)?"), "Invalid price: " + p));
    }

    @Test(groups = {"M2", "P2"}, description = "TC_M2_02 Default quantity is 1")
    public void tcM2_02_defaultQuantityIsOne() {
        Assert.assertEquals(home.quantityOf(TestData.PRODUCT_BROCCOLI), 1);
        Assert.assertEquals(home.quantityOf(TestData.PRODUCT_TOMATO), 1);
    }

    @Test(groups = {"M2", "P2"}, description = "TC_M2_03 Increase quantity with +")
    public void tcM2_03_increaseQuantity() {
        home.increaseQuantity(TestData.PRODUCT_CUCUMBER, 3);
        Assert.assertEquals(home.quantityOf(TestData.PRODUCT_CUCUMBER), 4);
    }

    @Test(groups = {"M2", "P1"}, description = "TC_M2_04 Decrease quantity and lower boundary of 1")
    public void tcM2_04_decreaseQuantityAndLowerBoundary() {
        home.increaseQuantity(TestData.PRODUCT_CARROT, 2);
        home.decreaseQuantity(TestData.PRODUCT_CARROT, 1);
        Assert.assertEquals(home.quantityOf(TestData.PRODUCT_CARROT), 2);
        home.decreaseQuantity(TestData.PRODUCT_CARROT, 5);
        Assert.assertEquals(home.quantityOf(TestData.PRODUCT_CARROT), 1, "Quantity must not go below 1");
    }

    @Test(groups = {"M2", "P1"}, description = "TC_M2_05 Add one product with quantity 3")
    public void tcM2_05_addSingleProductWithQuantity() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 3);
        List<CartLine> lines = home.cartLines();
        Assert.assertEquals(lines.size(), 1);
        Assert.assertEquals(lines.get(0).quantity(), 3);
        Assert.assertEquals(lines.get(0).lineTotal(), 3 * lines.get(0).unitPrice(), 0.001);
    }

    @Test(groups = {"M2", "P1"}, description = "TC_M2_06 Add multiple different products")
    public void tcM2_06_addMultipleProducts() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 1);
        home.addToCart(TestData.PRODUCT_CUCUMBER, 2);
        home.addToCart(TestData.PRODUCT_TOMATO, 4);
        List<CartLine> lines = home.cartLines();
        Assert.assertEquals(lines.size(), 3);
        Assert.assertEquals(home.headerItemCount(), 3);
    }
}
