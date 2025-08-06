package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.LogsUtils;
import utilities.Utility;

import java.math.BigDecimal;
import java.util.List;

public class OverViewPage {
    private final By subTotal = By.className("summary_subtotal_label");
    private final By tax = By.className("summary_tax_label");
    private final By total = By.xpath("//div[contains(@class,'summary_total_label')]");
    private final By finishButton = By.id("finish");
    private final By cancelButton = By.id("cancel");
    private final By priceOfProducts = By.xpath("//div[@class='inventory_item_price']");
    private final WebDriver driver;
    BigDecimal Calculated = BigDecimal.ZERO;

    public OverViewPage(WebDriver driver) {
        this.driver=driver;
    }

    //10504.056504540..06
    public Float getSubTotal() {
        return Float.parseFloat(Utility.getText(driver, subTotal).replace("Item total: $", ""));
    }

    public Float getTax() {
        return Float.parseFloat(Utility.getText(driver, tax).replace("Tax: $", ""));
    }

    public Float getTotal() {
        LogsUtils.info("Actual Total Price: " + Utility.getText(driver, total).replace("Total: $", ""));
        return Float.parseFloat(Utility.getText(driver, total).replace("Total: $", ""));
    }

    public String calculateTotalPrice() {
        LogsUtils.info("Sub Total Price: " + getSubTotal());
        LogsUtils.info("Tax: " + getTax());
        LogsUtils.info("Calculated Total Price: " + (getSubTotal() + getTax()));
        return String.valueOf(Calculated.add(new BigDecimal(String.valueOf(getSubTotal()))).add(new BigDecimal(String.valueOf(getTax()))));
    }

    public String getTotalPriceOfProducts() {
        try {
            List<WebElement> pricesOfProducts = driver.findElements(priceOfProducts);
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (int i = 1; i <= pricesOfProducts.size(); i++) {
                By element = By.xpath("(//div[@class='inventory_item_price'])[" + i + "]");
                String fullText = Utility.getText(driver, element); // e.g. "$29.99"

                // Parse price as BigDecimal after removing "$"
                BigDecimal price = new BigDecimal(fullText.replace("$", ""));
                totalPrice = totalPrice.add(price);
            }

            LogsUtils.info("Total Price = $" + totalPrice.toString());
            return totalPrice.toString(); // or totalPrice.setScale(2, RoundingMode.HALF_UP).toString()
        } catch (Exception e) {
            LogsUtils.error("Error calculating total price: " + e.getMessage());
            return "0.00";
        }
    }

    public boolean comparingPricesOfProductsWithSubtotal() {
        return getTotalPriceOfProducts().equals(String.valueOf(getSubTotal()));
    }

    public boolean comparingPrices() {
        BigDecimal calculatedTotal = new BigDecimal(calculateTotalPrice());
        BigDecimal actualTotal = new BigDecimal(String.valueOf(getTotal()));
        return calculatedTotal.compareTo(actualTotal) == 0;
    }

    public FinishingPage clickOnFinishButton() {
        Utility.clickingOnElement(driver, finishButton);
        return new FinishingPage(driver);
    }

    public ProductsPage clickOnCancelButton() {
        Utility.clickingOnElement(driver, cancelButton);
        return new ProductsPage(driver);
    }
}
