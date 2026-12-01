package PageObject.UI;

import PageObject.API.TestConfig;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.Alert;


import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.codeborne.selenide.Selenide.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Slf4j
public class SelenidePageTests extends GoodsTestBase {

    String login = TestConfig.adminLogin();
    String password = TestConfig.adminPassword();

    public final AdminPage adminPage = page(AdminPage.class);
    public static final MainPage mainPage = page(MainPage.class);

    @BeforeEach
    void setup() {
        log.info("Запуск автотестов");
        Configuration.browser = TestConfig.browserName();
        Configuration.browserSize = TestConfig.browserSize();
        open(TestConfig.baseUrl());
    }

    @AfterEach
    void tearDown() {
        cleanUpTestData();
        closeWebDriver();
        log.info("Браузер закрыт");
    }


    @Test
    @Tag("PageTests")
    void adminAndMainTest() {
        fillLoginAndPassword(adminLogin, adminPassword);
        addListOfGoods(allProducts, startProductPrice);
        MainAssertPage.assertThatPage(mainPage)
                .elementVisible(mainPage.returnButton, "Кнопка \"Вернуться назад\" отображается на странице");
        mainPage.clickReturn();
        MainAssertPage.assertThatPage(mainPage)
                .productIsOnPage(startProductName)

                .elementVisible(mainPage.listOfNameOfProductsOnPage.first(), "Все товары на странице");  mainPage.clickAllGoodsToCartButton();
        mainPage.openCart();
        MainAssertPage.assertThatPage(mainPage)
                .productsAreInCart(allProducts);
    }

        public final String adminLogin = TestConfig.adminLogin();
        public final String adminPassword = TestConfig.adminPassword();
        public final String startProductName = TestConfig.startProductName();
        public final int startProductPrice = TestConfig.startProductPrice();



        public void fillLoginAndPassword(String login, String password) {
            AdminAssertPage.assertThatPage(adminPage)
                    .adminButtonClickable();
            adminPage.openAdmin();
            adminPage.login(adminLogin, adminPassword);
            AdminAssertPage.assertThatPage(adminPage)
                    .usernameFieldHasValue(adminLogin)
                    .passwordFieldHasValue(adminPassword);
            AdminAssertPage.assertThatPage(adminPage)
                    .acceptButtonClickable();
            adminPage.clickAcceptButton();    }

        protected void addOneGood(String startProductName, int startProductPrice) {
            MainAssertPage.assertThatPage(mainPage)
                    .elementVisible(mainPage.nameOfGoodField, "Название")
                    .elementVisible(mainPage.priceField, "Цена")
                    .elementVisible(mainPage.addNewGoodButton, "Создать");
            mainPage.setNameOfGood(startProductName);
            mainPage.setPrice(String.valueOf(startProductPrice));
            MainAssertPage.assertThatPage(mainPage)
                    .fieldOfNameCompleted(startProductName)
                    .fieldOfPriceCompleted(String.valueOf(startProductPrice));
            mainPage.clickOneGoodToCart(startProductName);
            MainAssertPage.assertThatPage(mainPage)
                        .toastContains("Товар успешно добавлен");
            mainPage.clickReturn();
            MainAssertPage.assertThatPage(mainPage)
                    .productIsOnPage(startProductName);
        }


        protected void addListOfGoods(List<GoodsTestBase.Good> allProducts, int startProductPrice) {

            for (int i = 0; i < allProducts.size(); i++) {
                GoodsTestBase.Good product = allProducts.get(i);
                String name = product.name();
                double price =product.price();
                mainPage.setNameOfGood(name);
                mainPage.setPrice(String.valueOf(price));


                MainAssertPage.assertThatPage(mainPage)
                        .fieldOfNameCompleted(name)
                        .fieldOfPriceCompleted(String.valueOf(price));

                mainPage.clickAllGoodsToCartButton();
            }

            mainPage.clickReturn();
            MainAssertPage.assertThatPage(mainPage)
                    .productIsOnPage(allProducts.get(0).name());
        }

        public void addToCart(String startProductName) {
            MainAssertPage.assertThatPage(mainPage)
                    .productIsOnPage(startProductName)
                    .elementVisible(mainPage.oneGoodToCart, "Кнопка добавить в корзину активна");
            mainPage.clickOneGoodToCart(startProductName);
            mainPage.openCart();
        }
        public void checkModalOfTooBigPurchase(String expectedText) {
            Alert alert = switchTo().alert();
            assertThat(alert.getText())
                    .as("Текст алерта должен быть '%s'", expectedText)
                    .isEqualTo(expectedText);
            alert.accept();
        }}
