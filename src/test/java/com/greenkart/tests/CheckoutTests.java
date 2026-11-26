package com.greenkart.tests;

import com.greenkart.base.BaseTest;
import com.greenkart.model.CartLine;
import com.greenkart.pages.CartPage;
import com.greenkart.pages.CheckoutPage;
import com.greenkart.utils.TestData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/** Module 5 - Checkout and Order Placement. */
public class CheckoutTests extends BaseTest {
    private CartPage cart;

    @BeforeMethod(alwaysRun = true)
    public void addProductsAndOpenCart() {
        home.addToCart(TestData.PRODUCT_BROCCOLI, 2);
        home.addToCart(TestData.PRODUCT_TOMATO, 3);
        cart = home.proceedToCheckout();
    }

    @Test(groups = {"M5", "P1"}, description = "TC_M5_01 Place Order moves to checkout with selected products in cart")
    public void tcM5_01_checkoutShowsSelectedProducts() {
        List<CartLine> lines = cart.lines();
        Assert.assertEquals(lines.size(), 2);
        CheckoutPage checkout = cart.placeOrder();
        Assert.assertNotNull(checkout.selectedCountry());
    }

    @Test(groups = {"M5", "P1"}, description = "TC_M5_02 Quantities and amounts on cart page are correct")
    public void tcM5_02_quantitiesAndAmountsCorrect() {
        List<CartLine> lines = cart.lines();
        Assert.assertEquals(lines.get(0).quantity(), 2);
        Assert.assertEquals(lines.get(1).quantity(), 3);
        double sum = 0;
        for (CartLine l : lines) {
            Assert.assertEquals(l.lineTotal(), l.quantity() * l.unitPrice(), 0.001, l.name());
            sum += l.lineTotal();
        }
        Assert.assertEquals(cart.totalAmount(), sum, 0.001);
    }

    @Test(groups = {"M5", "P2"}, description = "TC_M5_03 Select a country")
    public void tcM5_03_selectCountry() {
        CheckoutPage checkout = cart.placeOrder().selectCountry(TestData.COUNTRY);
        Assert.assertEquals(checkout.selectedCountry(), TestData.COUNTRY);
    }

    @Test(groups = {"M5", "P1"}, description = "TC_M5_04 Order is blocked when terms are not accepted")
    public void tcM5_04_termsRequired() {
        CheckoutPage checkout = cart.placeOrder().selectCountry(TestData.COUNTRY).proceed();
        Assert.assertTrue(checkout.termsErrorMessage().toLowerCase().contains("terms"));
        Assert.assertFalse(checkout.isOrderConfirmed(), "Order must not be placed without terms");
    }

    @Test(groups = {"M5", "P1"}, description = "TC_M5_05 Order is blocked when no country is selected")
    public void tcM5_05_countryRequired() {
        CheckoutPage checkout = cart.placeOrder().acceptTerms().proceed();
        Assert.assertFalse(checkout.isOrderConfirmed(), "Order must not be placed without a country");
    }

    @Test(groups = {"M5", "P1"}, description = "TC_M5_06 Successful order shows confirmation")
    public void tcM5_06_orderConfirmation() {
        CheckoutPage checkout = cart.placeOrder().selectCountry(TestData.COUNTRY).acceptTerms().proceed();
        Assert.assertTrue(checkout.isOrderConfirmed(), "Confirmation expected");
        Assert.assertTrue(checkout.confirmationMessage().toLowerCase().contains("placed successfully"));
    }
}
