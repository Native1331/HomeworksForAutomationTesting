package PageObject.SelenidePageObject;

import PageObject.RestAssuredTests.TestConfig;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static PageObject.SelenidePageObject.MainAssertPage.assertThatPage;
import static com.codeborne.selenide.Configuration.baseUrl;
import static com.codeborne.selenide.Selenide.*;

@Slf4j
public class MainObjectTests extends GoodsTestBase {
    protected final AdminPage adminPage = page(AdminPage.class);
    protected final MainPage mainPage = page(MainPage.class);


    String expectedText = "[SmartShop]: Денег не хватает! Сумма 1200 ₽ превышает лимит 300 ₽.";
    String expectedText600 = "[SmartShop]: Денег не хватает! Сумма 600 ₽ превышает лимит 300 ₽.";


    @BeforeEach
    void setup() {
        log.info("Запуск автотестов");
        Configuration.browser = TestConfig.browserName();
        Configuration.browserSize = TestConfig.browserSize();
        open(TestConfig.baseUrl());
        Selenide.clearBrowserCookies();
        Selenide.refresh();
        log.info("Запуск автотестов");
    }

    void resetCartState() {
        Selenide.open(baseUrl);
        Selenide.executeJavaScript(
                "localStorage.clear(); sessionStorage.clear();");
        Selenide.refresh();                            }


    @AfterEach
    void tearDown() {
        cleanUpTestData();
        closeWebDriver();
        log.info("Браузер закрыт");
    }

    @Test
    @Step("Авторизация")
    @DisplayName(value = "Авторизация")
    @Description("Проверка авторизации")
    @Tag("MainPageTests")
    void login() {
        fillLoginAndPassword(adminLogin, adminPassword);
    }

    @Test
    @Step("Добавить товар в корзину")
    @DisplayName(value = "Добавить товар в корзину")
    @Tag("MainPageTests")
    void addToCartAndVerifyInModal() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);
        MainAssertPage.assertThatPage(this.mainPage)
                .clickOneGoodToCart(startProductName);
        mainPage.openCart();
        assertThatPage(mainPage)
                .productIsInCart(startProductName);

    }

    @Test
    @Tag("MainPageTests")
    @Step("Проверка наличия товара после обновления корзины")
    void verifyCartPersistenceAfterRefresh() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);
        mainPage.clickOneGoodToCartAndWait(startProductName);
        mainPage.openCart();
        assertThatPage(mainPage)
                .productIsInCart(startProductName);
        refresh();
        mainPage.openCart();
        assertThatPage(mainPage)
                .productIsInCart(startProductName);
    }

    @Test
    @Tag("MainPageTests")
    @Step("Положить в корзину товары на сумму больше 300р.")
    void putInCartItemsOver300RUB() {
        fillLoginAndPassword(adminLogin, adminPassword);
        List<Good> over300 = pickGoodsOver300();
        addListOfGoods(over300, startProductPrice);
        addAllGoodsToCart(over300);

        int expectedSum = over300.stream().mapToInt(g -> (int) g.price()).sum();

        MainAssertPage.assertThatPage(this.mainPage)
                .cartSumNotLessThan(CART_LIMIT)
                .totalPriceOfGoods(expectedSum)
                .totalCountOfGoods(over300.size())
                .elementVisible(mainPage.cartButton, "Кнопка «Корзина» отображается на странице")
                .titleModalOfCart("Корзина SmartShop")
                .productsAreInCart(over300)
                .elementVisible(mainPage.makeOrderButton, "Кнопка 'Оформить заказ'");
        mainPage.clickMakeOrder();
        assertThatPage(mainPage).handleAlert(expectedText);
        mainPage.closeCartIfOpen();
    }

    @Test
    @Tag("MainPageTests")
    @Step("Положить в корзину товары на сумму до 300р.")
    void putInCartItemsFor300RUB() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);
        AdminPage.adminButton.click();
        addOneGood(updateProductName, startProductPrice);
        mainPage.openCart();
        addToCart(startProductName);
        mainPage.openCart();
        assertThatPage(mainPage)
                .titleModalOfCart("Корзина SmartShop")
                .totalPriceOfGoods(300)
                .totalCountOfGoods(3);
        assertThatPage(mainPage)
                .elementVisible(mainPage.makeOrderButton, "Кнопка 'Оформить заказ'");
        mainPage.clickMakeOrder();
        assertThatPage(mainPage)
                .successOrderModalVisible()
                .toastContains("Заказ принят в обработку!");
        mainPage.closeCartIfOpen();
    }

    @Test
    @DisplayName("Добавление разных товаров в корзину")
    void putInCartDifferentItems() {
        this.mainPage.closeCartIfOpen();
        this.fillLoginAndPassword("admin", "admin");
        AdminAssertPage.assertThatPage(this.adminPage).adminButtonClickable();
        addOneGood(startProductName, startProductPrice);
        AdminPage.adminButton.click();
        addOneGood(updateProductName, startProductPrice);
        mainPage.openCart();
        addOneGood(startProductName + "2", startProductPrice * 2);
        addToCart(startProductName);
        addToCart(updateProductName);
        addToCart(startProductName + "2");
        mainPage.openCart();
        assertThatPage(mainPage)
                .titleModalOfCart("Корзина SmartShop")
                .totalPriceOfGoods(600)
                .totalCountOfGoods(3);
        assertThatPage(mainPage)
                .elementVisible(mainPage.makeOrderButton, "Кнопка 'Оформить заказ'");
        mainPage.clickMakeOrder();
        MainAssertPage.assertThatPage(mainPage).checkModalOfTooBigPurchase(expectedText600);
        mainPage.closeCartIfOpen();
    }

    @Test
    @Tag("MainPageTests")
    @Step("Положить в корзину один товар")
    void addProductInCartAndCheckModal() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);

        mainPage.clickOneGoodToCartAndWait(startProductName);
        MainAssertPage.assertThatPage(mainPage)
                .totalPriceOfGoods(5000)
                .totalCountOfGoods(1);
        mainPage.closeCartIfOpen();
    }

    @Test
    @Tag("MainPageTests")
    @Step("Добавить новый товар")
    void addProductAndCheckModal() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);

    }

    @Test
    @Tag("MainPageTests")
    @Step("Обновить уже существующий товар")
    void updateProduct() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addOneGood(startProductName, startProductPrice);
        this.adminPage.openAdmin();
        mainPage.setUpdateGoodField(updateProductName);
        assertThatPage(mainPage)
                .setUpdateGoodFieldComplete(updateProductName);
        mainPage.updateGoodButton();
        mainPage.clickReturn();
        assertThatPage(mainPage).productIsOnPage(updateProductName);
    }
}
