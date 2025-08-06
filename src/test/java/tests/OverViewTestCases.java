package tests;

import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
import pages.LoginPage;
import pages.OverViewPage;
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
public class OverViewTestCases {
    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");
    private final String firstname  = new Faker().name().firstName();
    private final String Lastname = new Faker().name().lastName();
    private final String zipcode  = new Faker().number().digits(4);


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
    public void OverViewTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton().EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPricesOfProductsWithSubtotal());
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPrices());
    }

    @Test
    public void ClickingOnCancelButtonTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton().EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton().clickOnCancelButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }

    @Test
    public void ClickingOnFinishButtonTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton()
                .addRandomProducts(3,6)
                .ClickingOnCartIcon().ClickingOnCheckOutButton().EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton().clickOnFinishButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","FINISHING_URL")));
    }

    @AfterMethod
    public void quit(){
        quitDriver();
    }
}
