package pages;

import utilities.Utility;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static utilities.Utility.findWebElement;

public class FinishingPage {
    private final By CartIcon = By.className("shopping_cart_link");
    private final By thanksMessage = By.tagName("h2");
    private final By BackHomeButton = By.id("back-to-products");
    private final WebDriver driver;

    public FinishingPage(WebDriver driver) {
        this.driver = driver;
    }
    public boolean checkVisibilityOfThanksMessage() {
        return findWebElement(driver, thanksMessage).isDisplayed();
    }

    public CartPage ClickingOnBackHomeButton(){
        Utility.clickingOnElement(driver,BackHomeButton);
        return new CartPage(driver);
    }

    public CartPage ClickingOnCartIcon(){
        Utility.clickingOnElement(driver,CartIcon);
        return new CartPage(driver);
    }
}
