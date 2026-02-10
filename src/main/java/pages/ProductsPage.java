package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class ProductsPage {

    WebDriver driver;

    // ✅ LOCATORS
    private By cartBadge = By.className("shopping_cart_badge");
    private By cartIcon  = By.className("shopping_cart_link");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
    }

    // Add item by name
    public void addItemToCart(String itemName) {
        driver.findElement(
            By.xpath("//div[text()='" + itemName + "']/ancestor::div[@class='inventory_item']//button")
        ).click();
    }

    // Get cart count
    public int getCartCount() {
        if (driver.findElements(cartBadge).isEmpty()) {
            return 0;
        }
        return Integer.parseInt(driver.findElement(cartBadge).getText());
    }

    // Open cart → CartPage
    public CartPage openCart() {
        driver.findElement(cartIcon).click();
        return new CartPage(driver);
    }

    // Get all item prices (used later for validation)
    public List<Double> getPrices() {
        List<Double> prices = new ArrayList<>();
        List<WebElement> priceElements =
                driver.findElements(By.className("inventory_item_price"));

        for (WebElement el : priceElements) {
            prices.add(Double.parseDouble(el.getText().replace("$", "")));
        }
        return prices;
    }
}
