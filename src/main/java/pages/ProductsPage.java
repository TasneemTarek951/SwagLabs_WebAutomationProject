package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.DataUtils;
import utilities.LogsUtils;
import utilities.Utility;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;

public class ProductsPage {
    static BigDecimal totalPrice = BigDecimal.ZERO;
    private final By AddtoCartButton = By.xpath("//button[.='Add to cart']");
    private final By NumberOfProductsOnCart = By.className("shopping_cart_badge");
    private final By NumberOfSelectedProducts = By.xpath("//button[.='Remove']");
    private final By CartIcon = By.className("shopping_cart_link");
    private final By Filter = By.className("product_sort_container");
    private final By pricesOfSelectedProductsLocator = By.xpath("//button[.=\"Remove\"] //preceding-sibling::div[@class='inventory_item_price']");
    private final By pricesOfAllProductsLocator = By.xpath("//button //preceding-sibling::div[@class='inventory_item_price']");
    private final By productsNameLocator = By.xpath("//div[@class='inventory_item_label']//child::a");
    private static List<WebElement> allProducts;
    private static List<WebElement> selectedProducts;
    private final WebDriver driver;

    public ProductsPage(WebDriver driver) {
        this.driver=driver;
    }

    public ProductsPage addAllProductsToCart(){
        allProducts = driver.findElements(AddtoCartButton);
        LogsUtils.info("Number of all products is "+allProducts.size());
        for(int i=1; i<= allProducts.size();i++){
            By AddtoCartButton = By.xpath("(//button[@class])["+i+"]");
            Utility.clickingOnElement(driver,AddtoCartButton);
        }
        return this;
    }

//    public String getNumberOfProductsOnCart(){
//        try{
//            LogsUtils.info("Number of products on Cart: "+Utility.getText(driver,NumberOfProductsOnCart));
//            return Utility.getText(driver,NumberOfProductsOnCart);
//        } catch (Exception e) {
//            LogsUtils.error(e.getMessage());
//            return"0";
//        }
//    }

    public String getNumberOfProductsOnCart() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
            LogsUtils.info("Number of products on Cart: "+Utility.getText(driver,NumberOfProductsOnCart));
            return Utility.getText(driver,NumberOfProductsOnCart);
        } catch (TimeoutException e) {
            LogsUtils.error(e.getMessage());
            return "0";
        }
    }

    public String getNumberOfselectedProducts(){
        try{
            selectedProducts = driver.findElements(NumberOfSelectedProducts);
            LogsUtils.info("Number of Selected Products is "+selectedProducts.size());
            return String.valueOf(selectedProducts.size());
        } catch (Exception e) {
            LogsUtils.error(e.getMessage());
            return "0";
        }
    }




//    public ProductsPage addRandomProducts(int numberOfProductsNeeded, int totalNumberOfProducts) {
//        Set<Integer> randomNumbers = Utility.generateUniqueNumber(numberOfProductsNeeded, totalNumberOfProducts); //3 > 2,4,1
//        for (int random : randomNumbers) {
//            LogsUtils.info("randomNumber " + random);
//            By addToCartButtonForAllProducts = By.xpath("(//button[@class])[" + random + "]"); //dynamic Locator
//            Utility.clickingOnElement(driver, addToCartButtonForAllProducts);
//        }
//        return this;
//    }

    public ProductsPage addRandomProducts(int numberOfProductsNeeded, int totalNumberOfProducts) {
        Set<Integer> randomNumbers = Utility.generateUniqueNumber(numberOfProductsNeeded, totalNumberOfProducts);
        List<WebElement> addButtons = driver.findElements(AddtoCartButton);

        for (int random : randomNumbers) {
            WebElement button = addButtons.get(random-1); // convert to 0-based index
            if(button.getText().equals("Add to cart")) {
                button.click();
                LogsUtils.info("randomNumber " + random);
            } else {
                LogsUtils.warn("Product " + random + " was already in cart");
            }
        }
        return this;
    }



    public boolean ComparingNumberOfSelectedProductsWithCart(){
        return getNumberOfProductsOnCart().equals(getNumberOfselectedProducts());
    }

    public CartPage ClickingOnCartIcon(){
        Utility.clickingOnElement(driver,CartIcon);
        return new CartPage(driver);
    }

//    public String getTotalPriceOfSelectedProducts() {
//        try {
//            Utility.generalWait(driver);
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

    public String getTotalPriceOfSelectedProducts() {
        try {
            Utility.generalWait(driver);
            BigDecimal totalPrice = BigDecimal.ZERO;  // LOCAL VARIABLE
            List<WebElement> pricesOfSelectedProducts = driver.findElements(pricesOfSelectedProductsLocator);
            for (int i = 1; i <= pricesOfSelectedProducts.size(); i++) {
                By elements = By.xpath("(//button[.=\"Remove\"] //preceding-sibling::div[@class='inventory_item_price'])[" + i + "]");
                String fullText = Utility.getText(driver, elements);
                BigDecimal price = new BigDecimal(fullText.replace("$", ""));
                totalPrice = totalPrice.add(price);
            }
            LogsUtils.info("Total Price of Selected Products: " + totalPrice);
            return totalPrice.toString();
        } catch (Exception e) {
            LogsUtils.error(e.getMessage());
            return "0";
        }
    }

    public ProductsPage AscendingPriceFilter(){
        Utility.selectingFromDropDown(driver,Filter,DataUtils.getJsonData("FilteringOptions","AscendingPrice"));
        return this;
    }

    public ProductsPage DescendingPriceFilter(){
        Utility.selectingFromDropDown(driver,Filter,DataUtils.getJsonData("FilteringOptions","DescendingPrice"));
        return this;
    }

    public ProductsPage AscendingNameFilter(){
        Utility.selectingFromDropDown(driver,Filter,DataUtils.getJsonData("FilteringOptions","AscendingName"));
        return this;
    }

    public ProductsPage DescendingNameFilter(){
        Utility.selectingFromDropDown(driver,Filter,DataUtils.getJsonData("FilteringOptions","DescendingName"));
        return this;
    }



    public boolean assertCorrectAscendingPriceFilter() {
        try {
            List<WebElement> pricesOfAllProducts = driver.findElements(pricesOfAllProductsLocator);

            for (int i = 1; i < pricesOfAllProducts.size(); i++) {
                float currentPrice = Float.parseFloat(Utility.getText(driver, By.xpath("(//button //preceding-sibling::div[@class='inventory_item_price'])[" + i + "]")).replace("$", ""));
                float nextPrice = Float.parseFloat(Utility.getText(driver, By.xpath("(//button //preceding-sibling::div[@class='inventory_item_price'])[" + (i + 1) + "]")).replace("$", ""));

                LogsUtils.info("currentPrice is: " + currentPrice);
                LogsUtils.info("nextPrice is: " + nextPrice);

                if (currentPrice > nextPrice) {
                    LogsUtils.error("Price not in ascending order: " + currentPrice + " > " + nextPrice);
                    return false;
                }
            }
            return true;

        } catch (Exception e) {
            LogsUtils.error("Exception in assertCorrectAscendingFilter: " + e.getMessage());
            return false;
        }
    }

    public boolean assertCorrectDescendingPriceFilter() {
        try {
            List<WebElement> pricesOfAllProducts = driver.findElements(pricesOfAllProductsLocator);

            for (int i = 1; i < pricesOfAllProducts.size(); i++) {
                float currentPrice = Float.parseFloat(Utility.getText(driver, By.xpath("(//button //preceding-sibling::div[@class='inventory_item_price'])[" + i + "]")).replace("$", ""));
                float nextPrice = Float.parseFloat(Utility.getText(driver, By.xpath("(//button //preceding-sibling::div[@class='inventory_item_price'])[" + (i + 1) + "]")).replace("$", ""));

                LogsUtils.info("currentPrice is: " + currentPrice);
                LogsUtils.info("nextPrice is: " + nextPrice);

                if (currentPrice < nextPrice) {
                    LogsUtils.error("Price not in ascending order: " + currentPrice + " > " + nextPrice);
                    return false;
                }
            }
            return true;

        } catch (Exception e) {
            LogsUtils.error("Exception in assertCorrectAscendingFilter: " + e.getMessage());
            return false;
        }
    }


    public boolean assertCorrectAscendingNameFilter() {
        try {
            List<WebElement> nameElements = driver.findElements(productsNameLocator);

            for (int i = 1; i < nameElements.size(); i++) {
                String current = Utility.getText(driver, By.xpath("(//div[@class='inventory_item_label']//a)[" + i + "]"));
                String next = Utility.getText(driver, By.xpath("(//div[@class='inventory_item_label']//a)[" + (i + 1) + "]"));

                LogsUtils.info("currentName is: " + current);
                LogsUtils.info("nextName is: " + next);
                if (current.compareTo(next) > 0) {
                    LogsUtils.error("Alphabetical order incorrect: '" + current + "' > '" + next + "'");
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            LogsUtils.error("Exception in assertCorrectAToZFilter: " + e.getMessage());
            return false;
        }
    }

    public boolean assertCorrectDescendingNameFilter() {
        try {
            List<WebElement> nameElements = driver.findElements(productsNameLocator);

            for (int i = 1; i < nameElements.size(); i++) {
                String current = Utility.getText(driver, By.xpath("(//div[@class='inventory_item_label']//a)[" + i + "]"));
                String next = Utility.getText(driver, By.xpath("(//div[@class='inventory_item_label']//a)[" + (i + 1) + "]"));

                LogsUtils.info("currentName is: " + current);
                LogsUtils.info("nextName is: " + next);
                if (current.compareTo(next) < 0) {
                    LogsUtils.error("Alphabetical order incorrect: '" + current + "' > '" + next + "'");
                    return false;
                }
            }

            return true;

        } catch (Exception e) {
            LogsUtils.error("Exception in assertCorrectAToZFilter: " + e.getMessage());
            return false;
        }
    }

}
