package pages;

import utilities.Utility;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckOutPage {
    private final WebDriver driver;
    private final By firstname = By.id("first-name");
    private final By lastname = By.id("last-name");
    private final By zipcode = By.id("postal-code");
    private final By continueButton = By.id("continue");
    private final By cancelButton = By.id("cancel");
    private final By ErrorMessage = By.tagName("h3");

    public CheckOutPage(WebDriver driver) {
        this.driver = driver;
    }

    public CheckOutPage EnterFirstName(String fname){
        Utility.sendData(driver,firstname,fname);
        return this;
    }
    public CheckOutPage EnterLastName(String lname){
        Utility.sendData(driver,lastname,lname);
        return this;
    }
    public CheckOutPage EnterZipCode(String zip){
        Utility.sendData(driver,zipcode,zip);
        return this;
    }

    public OverViewPage ClickingOnContinueButton(){
        Utility.clickingOnElement(driver,continueButton);
        return new OverViewPage(driver);
    }

    public CartPage ClickingOnCancelButton(){
        Utility.clickingOnElement(driver,cancelButton);
        return new CartPage(driver);
    }

    public boolean assertInValidCheckOut(String expected){
        return driver.findElement(ErrorMessage).getText().equals(expected);
    }
}
