package PageObject.SelenidePageObject;

import PageObject.RestAssuredTests.TestConfig;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtendWith;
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


        public static void cleanUpTestData() {
            List<String> targetNames = Arrays.asList(
                    "Дорогой товар", "Очень дорогой товар", "Товар для успеха",
                    "Ещё один товар", "Самый лучший", "Не дорогой товар",
                    "Не очень дорогой товар", "Совсем не дорогой товар",
                    "Проверка модального окна", "Первый товар", "Второй товар",
                    "Третий товар", "Модальное окно", "Doll", "Dolls");

            System.out.println("LOGIN: '" + TestConfig.adminLogin() + "'");
            System.out.println("PASSWORD: '" + TestConfig.adminPassword() + "'");

            List<Map<String, Object>> allGoods = authorized()
                    .spec(basicRQ)
                    .when()
                    .get("/goods/list")
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("data.goods");

            if (allGoods == null || allGoods.isEmpty()) {
                System.out.println("Нет товаров для очистки — ничего не удаляем.");
                return;
            }

            for (Map<String, Object> good : allGoods) {
                String name = String.valueOf(good.get("name"));
                if (targetNames.contains(name)) {
                    int id = ((Number) good.get("id")).intValue();
                    authorized()
                            .spec(basicRQ)
                            .pathParam("id", id)
                            .when()
                            .delete("/goods/{id}")
                            .then()
                            .statusCode(200);
                }
            }
        }

        public static RequestSpecification authorized() {
            return given()
                    .auth().preemptive().basic(TestConfig.adminLogin(),
                            TestConfig.adminPassword());
        }

        public final String adminLogin = TestConfig.adminLogin();
        public final String adminPassword = TestConfig.adminPassword();
        public final String startProductName = TestConfig.startProductName();
        public final int startProductPrice = TestConfig.startProductPrice();

        public static RequestSpecification basicRQ = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .addQueryParam("page", 0)
                .addQueryParam("size", 10)
                .build();


        public final List<GoodsTestBase.Good> allProducts = Arrays.asList(
                new Good("Дорогой товар", 50),
                new Good("Очень дорогой товар", 100),
                new Good("Товар для успеха", 150),
                new Good("Ещё один товар", 200),
                new Good("Самый лучший", 250),
                new Good("Не дорогой товар", 300),
                new Good("Не очень дорогой товар", 350),
                new Good("Совсем не дорогой товар", 400),
                new Good("Проверка модального окна", 450)
        );

        public static final RequestSpecification postBasicRQ = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .setContentType(ContentType.JSON)
                .build();

            public static class AllureExtension implements BeforeAllCallback {
                @Override
                public void beforeAll(ExtensionContext context) {
                    SelenideLogger.addListener("AllureSelenide",
                            new AllureSelenide()
                                    .screenshots(true)
                                    .savePageSource(false));
                }
            }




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


        protected void addListOfGoods(List<PageObject.SelenidePageObject.GoodsTestBase.Good> allProducts, int startProductPrice) {

            for (int i = 0; i < allProducts.size(); i++) {
                PageObject.SelenidePageObject.GoodsTestBase.Good product = allProducts.get(i);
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
