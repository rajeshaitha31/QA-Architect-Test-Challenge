package stepdefinitions.ui;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import core.DriverFactory;
import pages.*;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import utils.PriceCalculator;
import java.util.*;

public class CheckoutSteps {

    LoginPage loginPage;
    ProductsPage productsPage;
    CartPage cartPage;
    CheckoutPage checkoutPage;

    double calculatedItemTotal;

    @Given("I am on the home page")
    public void i_am_on_the_home_page() {
        DriverFactory.getDriver().get("https://www.saucedemo.com/");
        loginPage = new LoginPage(DriverFactory.getDriver());
    }

    @And("I login in with the following details")
    public void i_login_with_details(DataTable dataTable) {
    	Map<String, String> data = dataTable.asMaps().get(0);

        productsPage = new ProductsPage(DriverFactory.getDriver());
        loginPage.login(
            data.get("userName"),
            data.get("Password")
        );
    }

    @And("I add the following items to the basket")
    public void i_add_items_to_basket(DataTable dataTable) {
        List<String> items = dataTable.asList();
        for (String item : items) {
            productsPage.addItemToCart(item);
        }
    }

    @And("I should see {int} items added to the shopping cart")
    public void verify_cart_count(int expectedCount) {
        Assert.assertEquals(expectedCount, productsPage.getCartCount());
    }

    @And("I click on the shopping cart")
    public void click_on_cart() {
        cartPage = productsPage.openCart();
    }

    @And("I verify that the QTY count for each item should be {int}")
    public void verify_quantity(int qty) {
        Assert.assertTrue(cartPage.verifyAllItemQuantity(qty));
    }

    @And("I remove the following item:")
    public void remove_item(DataTable dataTable) {
        String itemName = dataTable.asList().get(0);
        cartPage.removeItem(itemName);
    }

    @And("I click on the CHECKOUT button")
    public void click_checkout() {
        checkoutPage = cartPage.clickCheckout();
    }

    @And("I type {string} for First Name")
    public void enter_first_name(String firstName) {
        checkoutPage.enterFirstName(firstName);
    }

    @And("I type {string} for Last Name")
    public void enter_last_name(String lastName) {
        checkoutPage.enterLastName(lastName);
    }

    @And("I type {string} for ZIP\\/Postal Code")
    public void enter_zip(String zip) {
        checkoutPage.enterZip(zip);
    }

    @When("I click on the CONTINUE button")
    public void click_continue() {
        checkoutPage.clickContinue();
        calculatedItemTotal = checkoutPage.calculateItemsTotal();
    }

    @Then("Item total will be equal to the total of items on the list")
    public void verify_item_total() {
        Assert.assertEquals(
                calculatedItemTotal,
                checkoutPage.getDisplayedItemTotal(),
                0.01
        );
    }

    @And("a Tax rate of {int} % is applied to the total")
    public void verify_tax(int taxRate) {
        double expectedTax = calculatedItemTotal * taxRate / 100;
        Assert.assertEquals(
                expectedTax,
                checkoutPage.getDisplayedTax(),
                0.01
        );
    }
}
