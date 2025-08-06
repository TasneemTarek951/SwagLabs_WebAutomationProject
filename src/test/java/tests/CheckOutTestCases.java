package tests;

import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
import pages.CheckOutPage;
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
public class CheckOutTestCases {
    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");
    private final String firstname  = new Faker().name().firstName();
    private final String Lastname = new Faker().name().lastName();
    private final String zipcode  = new Faker().number().digits(4);
    private final String blankFNameError = DataUtils.getJsonData("CheckOutErrors","blankFName");
    private final String blankLNameError = DataUtils.getJsonData("CheckOutErrors","blankLName");
    private final String blankZCodeError = DataUtils.getJsonData("CheckOutErrors","blankZCode");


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
    public void ValidCheckOutTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton().EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton();
        LogsUtils.info("First name is "+firstname+" , Last name is "+Lastname+" and Zip code is "+zipcode);
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
    }

    @Test
    public void BlankFirstName() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton()
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton();
        LogsUtils.info("First name is "+firstname+" , Last name is "+Lastname+" and Zip code is "+zipcode);
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankFNameError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
    }

    @Test
    public void BlankLastName() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton()
                .EnterFirstName(firstname).EnterZipCode(zipcode).ClickingOnContinueButton();
        LogsUtils.info("First name is "+firstname+" , Last name is "+Lastname+" and Zip code is "+zipcode);
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankLNameError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
    }

    @Test
    public void BlankZipCode() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton().EnterFirstName(firstname)
                .EnterLastName(Lastname).ClickingOnContinueButton();
        LogsUtils.info("First name is "+firstname+" , Last name is "+Lastname+" and Zip code is "+zipcode);
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankZCodeError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
    }

    @Test
    public void ClickingOnCancelButtonTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().ClickingOnCartIcon().ClickingOnCheckOutButton().ClickingOnCancelButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
    }

    @AfterMethod
    public void quit(){
        quitDriver();
    }

}
