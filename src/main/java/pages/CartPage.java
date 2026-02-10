package pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CartPage {

    WebDriver driver;

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    // Locators
    By cartItems = By.className("cart_item");
    By itemQty = By.className("cart_quantity");
    By removeButtons = By.xpath("//button[text()='Remove']");

    // ✅ Verify all items quantity = expected qty
    public boolean verifyAllItemQuantity(int expectedQty) {

        List<WebElement> quantities = driver.findElements(itemQty);

        for (WebElement qty : quantities) {
            int actualQty = Integer.parseInt(qty.getText().trim());
            if (actualQty != expectedQty) {
                return false;
            }
        }
        return true;
    }

    // ✅ Remove item by name
    public void removeItem(String itemName) {
        driver.findElement(
            By.xpath("//div[text()='" + itemName + "']/ancestor::div[@class='cart_item']//button")
        ).click();
    }

    // ✅ Click checkout
    public CheckoutPage clickCheckout() {
        driver.findElement(By.id("checkout")).click();
        return new CheckoutPage(driver);
    }


    // ✅ Get cart item count
    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }
}
