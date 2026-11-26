package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import com.greenkart.pages.CartPage;
import com.greenkart.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** Module 4 - Promo Code and Discount. */
public class PromoTests extends BaseTest {
    private CartPage cart;
    private double originalTotal;

    @BeforeMethod(alwaysRun = true)
    public void addProductsAndOpenCart() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 2);
        home.addToCart(TestData.PRODUCT_CUCUMBER, 3);
        cart = home.proceedToCheckout();
        originalTotal = cart.totalAmount();
    }

    @Test(groups = {"M4", "P1"}, description = "TC_M4_01 Valid promo code applies a discount")
    public void tcM4_01_validPromoApplies() {
        cart.applyPromo(TestData.VALID_PROMO);
        Assert.assertTrue(cart.promoMessage().toLowerCase().contains("applied"));
        Assert.assertEquals(cart.discountPercent(), TestData.PROMO_DISCOUNT_PERCENT, 0.001);
    }

    @Test(groups = {"M4", "P1"}, description = "TC_M4_02 Discounted total is calculated correctly")
    public void tcM4_02_discountedTotalCorrect() {
        cart.applyPromo(TestData.VALID_PROMO);
        cart.promoMessage();
        double expected = originalTotal * (1 - TestData.PROMO_DISCOUNT_PERCENT / 100);
        Assert.assertEquals(cart.totalAfterDiscount(), expected, 0.01);
        Assert.assertEquals(cart.totalAmount(), originalTotal, 0.001, "Original total must stay unchanged");
    }

    @Test(groups = {"M4", "P1"}, description = "TC_M4_03 Invalid promo code gives no discount")
    public void tcM4_03_invalidPromoRejected() {
        cart.applyPromo(TestData.INVALID_PROMO);
        Assert.assertTrue(cart.promoMessage().toLowerCase().contains("invalid"));
        Assert.assertFalse(cart.isDiscountShown(), "No discount must be displayed");
    }

    @Test(groups = {"M4", "P2"}, description = "TC_M4_04 Empty promo code gives no discount")
    public void tcM4_04_emptyPromoRejected() {
        cart.applyPromo("");
        Assert.assertFalse(cart.isDiscountShown(), "No discount must be displayed for an empty code");
    }

    @Test(groups = {"M4", "P1"}, description = "TC_M4_05 Repeated application does not stack discounts")
    public void tcM4_05_repeatedApplicationDoesNotStack() {
        cart.applyPromo(TestData.VALID_PROMO);
        cart.promoMessage();
        double afterFirst = cart.totalAfterDiscount();
        cart.applyPromo(TestData.VALID_PROMO);
        cart.applyPromo(TestData.VALID_PROMO);
        Assert.assertEquals(cart.discountPercent(), TestData.PROMO_DISCOUNT_PERCENT, 0.001);
        Assert.assertEquals(cart.totalAfterDiscount(), afterFirst, 0.01);
    }
}
