package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class CheckoutPage {

    WebDriver driver;

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
    }

    // Step One – User Info
    By firstName = By.id("first-name");
    By lastName = By.id("last-name");
    By postalCode = By.id("postal-code");
    By continueButton = By.id("continue");

    // Step Two – Overview
    By itemPrices = By.className("inventory_item_price");
    By itemTotal = By.className("summary_subtotal_label");
    By tax = By.className("summary_tax_label");

    public void enterFirstName(String fName) {
        driver.findElement(firstName).sendKeys(fName);
    }

    public void enterLastName(String lName) {
        driver.findElement(lastName).sendKeys(lName);
    }

    public void enterZip(String zip) {
        driver.findElement(postalCode).sendKeys(zip);
    }

    public void clickContinue() {
        driver.findElement(continueButton).click();
    }

    // Calculate total of items
    public double calculateItemsTotal() {
        List<WebElement> prices = driver.findElements(itemPrices);
        double total = 0;
        for (WebElement price : prices) {
            total += Double.parseDouble(price.getText().replace("$", ""));
        }
        return total;
    }

    // UI displayed item total
    public double getDisplayedItemTotal() {
        return Double.parseDouble(
            driver.findElement(itemTotal)
                  .getText()
                  .replace("Item total: $", "")
        );
    }

    // UI displayed tax
    public double getDisplayedTax() {
        return Double.parseDouble(
            driver.findElement(tax)
                  .getText()
                  .replace("Tax: $", "")
        );
    }
}
