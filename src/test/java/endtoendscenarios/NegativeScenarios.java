package endtoendscenarios;

import com.github.javafaker.Faker;
import io.qameta.allure.*;
import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
import org.testng.Assert;
import org.testng.annotations.*;
import pages.*;
import utilities.DataUtils;
import utilities.LogsUtils;
import utilities.Utility;

import java.io.IOException;
import java.time.Duration;

import static driverFactory.DriverFactory.*;


@Listeners({IInvokedMethodListenerClass.class, ITestResultListenerClass.class})
@Epic("E2E Testing")
@Feature("Negative Scenarios")
public class NegativeScenarios {
    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");
    private final String blanknameerror = DataUtils.getJsonData("LoginErrors","blankName");
    private final String blankpassworderror = DataUtils.getJsonData("LoginErrors","blankPass");
    private final String invaliderror = DataUtils.getJsonData("LoginErrors","Invalid");
    private final String firstname  = new Faker().name().firstName();
    private final String Lastname = new Faker().name().lastName();
    private final String zipcode  = new Faker().number().digits(4);
    private final String blankFNameError = DataUtils.getJsonData("CheckOutErrors","blankFName");
    private final String blankLNameError = DataUtils.getJsonData("CheckOutErrors","blankLName");
    private final String blankZCodeError = DataUtils.getJsonData("CheckOutErrors","blankZCode");

    @Parameters(value = {"browser"})
    @BeforeMethod
    @Step("Setup browser and navigate to login page")
    @Description("Initialize the browser and open the application URL")
    public void Setup(@Optional("edge") String browser) throws IOException {
        setupDriver(browser);
        LogsUtils.info(browser+" browser is opened");
        getDriver().get(DataUtils.getPropertyValue("environment","LOGIN_URL"));
        LogsUtils.info("Page is redirected to the URL");
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }


    @Test
    @Story("Invalid login and retry")
    @Description("Verify login fails with empty and invalid credentials, and passes with valid ones")
    @Severity(SeverityLevel.BLOCKER)
    public void firstNegativeScenario() throws IOException {
        new LoginPage(getDriver()).ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(blanknameerror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new LoginPage(getDriver()).EnterUserName(new Faker().name().username()).ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(blankpassworderror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new LoginPage(getDriver()).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(new LoginPage(getDriver()).assertInValidLogin(invaliderror));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new LoginPage(getDriver()).ClearUserName().ClearPassword().EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        String totalPrice = new ProductsPage(getDriver()).addAllProductsToCart().getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
        new CartPage(getDriver()).ClickingOnCheckOutButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_ONE_URL")));
        new CheckOutPage(getDriver()).EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPricesOfProductsWithSubtotal());
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPrices());
        new OverViewPage(getDriver()).clickOnFinishButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","FINISHING_URL")));
        Assert.assertTrue(new FinishingPage(getDriver()).checkVisibilityOfThanksMessage());

    }



    @Test
    @Story("Invalid checkout and retry")
    @Description("Validate error messages for missing fields during checkout")
    @Severity(SeverityLevel.CRITICAL)
    public void secondNegativeScenario() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        String totalPrice = new ProductsPage(getDriver()).addAllProductsToCart().getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
        new CartPage(getDriver()).ClickingOnCheckOutButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_ONE_URL")));
        new CheckOutPage(getDriver()).ClickingOnContinueButton();
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankFNameError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        new CheckOutPage(getDriver()).EnterFirstName(firstname).ClickingOnContinueButton();
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankLNameError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        new CheckOutPage(getDriver()).EnterLastName(Lastname).ClickingOnContinueButton();
        Assert.assertTrue(new CheckOutPage(getDriver()).assertInValidCheckOut(blankZCodeError));
        Assert.assertFalse(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        new CheckOutPage(getDriver()).EnterZipCode(zipcode).ClickingOnContinueButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPricesOfProductsWithSubtotal());
        Assert.assertTrue(new OverViewPage(getDriver()).comparingPrices());
        new OverViewPage(getDriver()).clickOnFinishButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","FINISHING_URL")));
        Assert.assertTrue(new FinishingPage(getDriver()).checkVisibilityOfThanksMessage());

    }


    @AfterMethod
    @Step("Teardown - close browser")
    @Description("Close the browser after test execution")
    public void quit(){
        quitDriver();
    }
}
