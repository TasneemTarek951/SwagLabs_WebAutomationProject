package tests;

import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
import pages.LoginPage;
import utilities.DataUtils;
import utilities.LogsUtils;
import utilities.Utility;
import com.github.javafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.IOException;
import java.time.Duration;

import static driverFactory.DriverFactory.*;

@Listeners({IInvokedMethodListenerClass.class, ITestResultListenerClass.class})
public class LoginTestCases {

    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");
    private final String blanknameerror = DataUtils.getJsonData("LoginErrors","blankName");
    private final String blankpassworderror = DataUtils.getJsonData("LoginErrors","blankPass");
    private final String invaliderror = DataUtils.getJsonData("LoginErrors","Invalid");

    @Parameters(value = {"browser"})
    @BeforeMethod
    public void Setup(@Optional("edge") String browser) throws IOException {
       setupDriver(browser);
        LogsUtils.info(browser+" browser is opened");
       getDriver().get(DataUtils.getPropertyValue("environment","LOGIN_URL"));
       LogsUtils.info("Page is redirected to the URL");
       getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }


    @Test
    public void ValidLoginTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }

    @Test
    public void BlankUsername() throws IOException {
        new LoginPage(getDriver()).EnterPassword(PASSWORD)
                .ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(blanknameerror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }

    @Test
    public void BlankPassword() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(blankpassworderror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }

    @Test
    public void InvalidLogin() throws IOException {
        new LoginPage(getDriver()).EnterUserName(new Faker().name().username())
                .EnterPassword(PASSWORD)
                .ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(invaliderror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }





    @AfterMethod
    public void quit(){
        quitDriver();
    }
}
