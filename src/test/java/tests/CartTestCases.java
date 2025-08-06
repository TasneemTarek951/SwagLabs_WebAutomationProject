package tests;

import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductsPage;
import utilities.DataUtils;
import utilities.LogsUtils;
import utilities.Utility;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.IOException;
import java.time.Duration;

import static driverFactory.DriverFactory.*;

@Listeners({IInvokedMethodListenerClass.class, ITestResultListenerClass.class})
public class CartTestCases {
    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");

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
    public void comparingPricesTC() {
        String totalPrice = new LoginPage(getDriver())
                .EnterUserName(USERNAME)
                .EnterPassword(PASSWORD)
                .ClickOnLoginButton()
                .addRandomProducts(2,6)
                .getTotalPriceOfSelectedProducts();
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
    }

    @Test
    public void RemoveRandomProductsTC() {
        String totalPrice= new LoginPage(getDriver())
                .EnterUserName(USERNAME)
                .EnterPassword(PASSWORD)
                .ClickOnLoginButton()
                .addRandomProducts(4,6)
                .ClickingOnCartIcon().removeRandomProducts(2).ClickingOnContinueShoppingButton().getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
    }

    @Test
    public void ClickOnCheckOutButtonTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().ClickingOnCartIcon().ClickingOnCheckOutButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_ONE_URL")));
    }

    @Test
    public void ClickingOnContinueShoppingButtonTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().ClickingOnCartIcon().ClickingOnContinueShoppingButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
    }


    @AfterMethod
    public void quit(){
        quitDriver();
    }
}
