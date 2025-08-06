package pages;

import utilities.Utility;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private final By Username = By.id("user-name");
    private final By Password = By.id("password");
    private final By LoginButton = By.id("login-button");
    private final By ErrorMessage = By.tagName("h3");
    private final WebDriver driver;

    public LoginPage(WebDriver driver){
        this.driver=driver;
    }

    public LoginPage EnterUserName( String username){
        Utility.sendData(driver,Username, username);
        return this;
    }

    public LoginPage ClearUserName(){
        Utility.clearText(driver,Username);
        return this;
    }

    public LoginPage ClearPassword(){
        Utility.clearText(driver,Password);
        return this;
    }


    public LoginPage EnterPassword( String pass){
        Utility.sendData(driver,Password, pass);
        return this;
    }

    public ProductsPage ClickOnLoginButton(){
        Utility.clickingOnElement(driver,LoginButton);
        return new ProductsPage(driver);
    }

    public boolean assertInValidLogin(String expected){
        return driver.findElement(ErrorMessage).getText().equals(expected);
    }


}
