package tests;

import listeners.IInvokedMethodListenerClass;
import listeners.ITestResultListenerClass;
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
public class ProductsTestCases {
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
    public void AscendingPriceFilterTC(){
       new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().AscendingPriceFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectAscendingPriceFilter());
    }

    @Test
    public void DescendingPriceFilterTC(){
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().DescendingPriceFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectDescendingPriceFilter());
    }

    @Test
    public void AscendingNameFilterTC(){
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().AscendingNameFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectAscendingNameFilter());
    }

    @Test
    public void DescendingNameFilterTC(){
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().DescendingNameFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectDescendingNameFilter());
    }

    @Test
    public void AddAllProductsTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().addAllProductsToCart();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
    }

    @Test
    public void AddRandomProductsTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().addRandomProducts(3,6);
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
    }

    @Test
    public void ClickOnCartIconTC() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME)
                .EnterPassword(PASSWORD).ClickOnLoginButton().ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
    }

    @AfterMethod
    public void quit(){
        quitDriver();
    }
}
