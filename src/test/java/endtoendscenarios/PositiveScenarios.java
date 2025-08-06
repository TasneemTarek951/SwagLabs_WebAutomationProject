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

@Epic("E2E Testing")
@Feature("Positive Scenarios")
@Listeners({IInvokedMethodListenerClass.class, ITestResultListenerClass.class})
public class PositiveScenarios {
    private final String USERNAME  = DataUtils.getJsonData("ValidLogin","username");
    private final String PASSWORD  = DataUtils.getJsonData("ValidLogin","password");
    private final String firstname  = new Faker().name().firstName();
    private final String Lastname = new Faker().name().lastName();
    private final String zipcode  = new Faker().number().digits(4);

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
    @Severity(SeverityLevel.CRITICAL)
    @Story("Add and remove products from cart")
    @Description("Test adding products to cart, removing some, and completing checkout")
    public void firstPositiveScenario() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new ProductsPage(getDriver()).addAllProductsToCart();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        String totalPrice=new CartPage(getDriver()).removeRandomProducts(2).ClickingOnContinueShoppingButton()
                .getTotalPriceOfSelectedProducts();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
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
    @Story("Ascending price sort and checkout")
    @Description("Sort by ascending price, add random products and complete checkout")
    @Severity(SeverityLevel.CRITICAL)
    public void secondPositiveScenario() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new ProductsPage(getDriver()).AscendingPriceFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectAscendingPriceFilter());
        String totalPrice=new ProductsPage(getDriver()).addRandomProducts(4,6).getTotalPriceOfSelectedProducts();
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
    @Severity(SeverityLevel.NORMAL)
    @Story("Filter products by descending price")
    @Description("Test product filtering by descending price and checkout with cancellation")
    public void thirdPositiveScenario() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new ProductsPage(getDriver()).DescendingPriceFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectDescendingPriceFilter());
        String totalPrice=new ProductsPage(getDriver()).addRandomProducts(2,6).getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
        new CartPage(getDriver()).ClickingOnCheckOutButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_ONE_URL")));
        new CheckOutPage(getDriver()).ClickingOnCancelButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        new CartPage(getDriver()).ClickingOnContinueShoppingButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        String totalPrice_2=new ProductsPage(getDriver()).addRandomProducts(2,4).getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice_2));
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
    @Severity(SeverityLevel.NORMAL)
    @Story("Filter products by descending name")
    @Description("Test product filtering by descending name and checkout with cancellation")
    public void forthPositiveScenario() throws IOException {
        new LoginPage(getDriver()).EnterUserName(USERNAME).EnterPassword(PASSWORD).ClickOnLoginButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        new ProductsPage(getDriver()).DescendingNameFilter();
        Assert.assertTrue(new ProductsPage(getDriver()).assertCorrectDescendingNameFilter());
        String totalPrice=new ProductsPage(getDriver()).addRandomProducts(3,6).getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice));
        new CartPage(getDriver()).ClickingOnCheckOutButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_ONE_URL")));
        new CheckOutPage(getDriver()).EnterFirstName(firstname)
                .EnterLastName(Lastname).EnterZipCode(zipcode).ClickingOnContinueButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CHECKOUT_TWO_URL")));
        new OverViewPage(getDriver()).clickOnCancelButton();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","PRODUCTS_URL")));
        String totalPrice_2=new ProductsPage(getDriver()).addRandomProducts(2,3).getTotalPriceOfSelectedProducts();
        Assert.assertTrue(new ProductsPage(getDriver()).ComparingNumberOfSelectedProductsWithCart());
        new ProductsPage(getDriver()).ClickingOnCartIcon();
        Assert.assertTrue(Utility.VerifyUrl(getDriver(),DataUtils.getPropertyValue("environment","CART_URL")));
        Assert.assertTrue(new CartPage(getDriver()).ComparingPrinceOfSelectedAndCart(totalPrice_2));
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



    @AfterMethod
    @Step("Teardown - close browser")
    @Description("Close the browser after test execution")
    public void quit(){
        quitDriver();
    }
}
