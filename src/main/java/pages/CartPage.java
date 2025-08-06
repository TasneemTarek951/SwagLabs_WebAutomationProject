package pages;

import utilities.LogsUtils;
import utilities.Utility;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class CartPage {

    static BigDecimal totalPrice = BigDecimal.ZERO;
    private final By removeButton = By.xpath("//button[@class='btn btn_secondary btn_small cart_button']");
    private final By pricesOfSelectedProductsLocator = By.xpath("//button[.=\"Remove\"] //preceding-sibling::div[@class='inventory_item_price']");
    private final By CheckOutButton = By.id("checkout");
    private final By ContinueShoppingButton = By.id("continue-shopping");
    private final WebDriver driver;

    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

//    public String getTotalPriceOfCart() {
//        try {
//            List<WebElement> pricesOfSelectedProducts = driver.findElements(pricesOfSelectedProductsLocator);
//            for (int i = 1; i <= pricesOfSelectedProducts.size(); i++) {
//                By elements = By.xpath("(//button[.=\"Remove\"] //preceding-sibling::div[@class='inventory_item_price'])[" + i + "]");
//                String fullText = Utility.getText(driver, elements);
//                BigDecimal price = new BigDecimal(fullText.replace("$", ""));
//                totalPrice = totalPrice.add(price);
//            }
//            LogsUtils.info("Total Price " + totalPrice);
//            return String.valueOf(totalPrice);
//        } catch (Exception e) {
//            LogsUtils.error(e.getMessage());
//            return "0";
//        }
//    }

    public String getTotalPriceOfCart() {
        try {
            BigDecimal totalPrice = BigDecimal.ZERO;  // LOCAL VARIABLE
            List<WebElement> pricesOfSelectedProducts = driver.findElements(pricesOfSelectedProductsLocator);
            for (int i = 1; i <= pricesOfSelectedProducts.size(); i++) {
                By elements = By.xpath("(//button[.=\"Remove\"] //preceding-sibling::div[@class='inventory_item_price'])[" + i + "]");
                String fullText = Utility.getText(driver, elements);
                BigDecimal price = new BigDecimal(fullText.replace("$", ""));
                totalPrice = totalPrice.add(price);
            }
            LogsUtils.info("Total Price in Cart: " + totalPrice);
            return totalPrice.toString();
        } catch (Exception e) {
            LogsUtils.error(e.getMessage());
            return "0";
        }
    }

    public boolean ComparingPrinceOfSelectedAndCart(String priceOfSelected){
        return getTotalPriceOfCart().equals(priceOfSelected);
    }

    public CheckOutPage ClickingOnCheckOutButton(){
        Utility.clickingOnElement(driver,CheckOutButton);
        return new CheckOutPage(driver);
    }
    public ProductsPage ClickingOnContinueShoppingButton(){
        Utility.clickingOnElement(driver,ContinueShoppingButton);
        return new ProductsPage(driver);
    }

    public CartPage removeRandomProducts(int numberOfProductsNeeded) {
        int currentProductCount = driver.findElements(pricesOfSelectedProductsLocator).size();

        if (numberOfProductsNeeded <= currentProductCount) {
            Set<Integer> randomNumbers = Utility.generateUniqueNumber(numberOfProductsNeeded, currentProductCount); // assuming 1-based indices
            List<Integer> sortedRandoms = new ArrayList<>(randomNumbers);
            Collections.sort(sortedRandoms, Collections.reverseOrder());

            for (int random : sortedRandoms) {
                LogsUtils.info("Removing product at index (1-based): " + random);
                By remove = By.xpath("(//button[@class='btn btn_secondary btn_small cart_button'])[" + random + "]");
                Utility.clickingOnElement(driver, remove);
            }
        } else {
            LogsUtils.error("numberOfProductsNeeded is greater than selected products");
        }

        return this;
    }
}
