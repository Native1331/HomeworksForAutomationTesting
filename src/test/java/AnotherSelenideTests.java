import PageObject.RestAssuredTests.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnotherSelenideTests {
    String login = TestConfig.adminLogin();
    String password = TestConfig.adminPassword();

    private static final List<String> TEST_GOODS = List.of(
            "Дорогой товар", "Очень дорогой товар", "Товар для успеха",
            "Ещё один товар", "Самый лучший", "Не дорогой товар",
            "Не очень дорогой товар", "Совсем не дорогой товар",
            "Проверка модального окна", "Первый товар", "Второй товар",
            "Третий товар", "Модальное окно", "Dolls",
            "Товар для проверки корзины");

    private static final RequestSpecification postBasicRQ = new RequestSpecBuilder()
            .setBaseUri("http://localhost:8080/")
            .log(LogDetail.ALL)
            .build();

    @BeforeEach
    void setUp() {
        open(TestConfig.baseUrl());
        $("body").shouldBe(exist);
    }

    @AfterEach
    void tearDown() {
        cleanUpTestData();
        closeWebDriver();
    }

    // ---------- вспомогательные шаги ----------

    private void loginAsAdmin() {
        $(".btn-outline").shouldBe(clickable).click();
        $("input[placeholder='Username']").setValue(login);
        $("input[placeholder='Password']").setValue(password);
        $("button.primary").click();
    }

    private void createGood(String name, String price) {
        $("#n-name").shouldBe(visible).setValue(name);
        $("#n-price").setValue(price);
        $("#add-btn").click();
    }

    private void backToSite() {
        $("a").shouldHave(text("Вернуться на сайт")).click();
    }

    private void addToCart(String name) {
        $("button.btn[data-action='add-to-cart'][data-name='" + name + "']")
                .shouldBe(clickable).click();
    }

    private void openCart() {
        $("#open-cart-btn").shouldBe(clickable).click();
        $("#cartModal").shouldBe(visible);
    }

    private void cleanUpTestData() {
        List<Map<String, Object>> allGoods = given()
                .spec(postBasicRQ)
                .auth().basic("admin", "secret123")
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("goods");

        if (allGoods == null || allGoods.isEmpty()) {
            System.out.println("Нет товаров для очистки — ничего не удаляем.");
            return;
        }

        for (Map<String, Object> good : allGoods) {
            String name = String.valueOf(good.get("name"));
            if (TEST_GOODS.contains(name)) {
                int id = ((Number) good.get("id")).intValue();
                given()
                        .spec(postBasicRQ)
                        .auth().basic("admin", "secret123")
                        .pathParam("id", id)
                        .when()
                        .delete("/goods/{id}")
                        .then()
                        .statusCode(200);
            }
        }
    }

    // ---------- тесты ----------

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void addProduct() {
        loginAsAdmin();
        createGood("Самый лучший", "50");
        backToSite();
        $(".products-grid").shouldBe(visible).shouldHave(text("Самый лучший"));
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void addToCartAndVerifyInModal() {
        loginAsAdmin();
        createGood("Самый лучший", "50");
        backToSite();
        addToCart("Самый лучший");
        openCart();
        $("div[style*='flex:1'] b")
                .shouldHave(text("Самый лучший"), Duration.ofSeconds(10));
        $("#close-modal").shouldBe(visible).click();
        $("a.btn-outline").click();
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void loginWithInvalidCredentials() {
        $(".btn-outline").shouldBe(clickable).click();
        $("input[placeholder='Username']").setValue("wrong_user");
        $("input[placeholder='Password']").setValue("wrong_pass");
        $("button.primary").click();
        $(".alert.alert-danger")
                .shouldHave(text("Неверные учетные данные пользователя"), Duration.ofSeconds(10));
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void cartIsClearedAfterRefresh() {
        loginAsAdmin();
        createGood("Товар для проверки корзины", "100");
        backToSite();
        $x("//*[@data-action='add-to-cart']").shouldBe(clickable).click();
        openCart();
        refresh();
        openCart();
        $(".modal-content").shouldBe(visible).shouldNotHave(text("Товар для проверки корзины"));
        $("#close-modal").shouldBe(visible).click();
        $("a.btn-outline").click();
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void putInBasketItemsOver300RUB() {
        loginAsAdmin();
        createGood("Дорогой товар", "100");
        createGood("Очень дорогой товар", "250");
        backToSite();
        addToCart("Дорогой товар");
        addToCart("Очень дорогой товар");
        openCart();
        $("#makeOrder").click();
        String alertText = switchTo().alert().getText();
        assertTrue(alertText.contains("Денег не хватает"),
                "Алерт должен сообщать о превышении лимита, фактический текст: " + alertText);
        switchTo().alert().accept();
        $("#close-modal").shouldBe(visible).click();
        $("a.btn-outline").click();
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void putInBasketItemsFor300RUB() {
        loginAsAdmin();
        createGood("Не дорогой товар", "100");
        createGood("Не очень дорогой товар", "100");
        createGood("Совсем не дорогой товар", "100");
        backToSite();
        addToCart("Не дорогой товар");
        addToCart("Не очень дорогой товар");
        addToCart("Совсем не дорогой товар");
        openCart();
        $("#makeOrder").click();
        $("#main-title").shouldHave(text("Заказ успешно оформлен!"));
        $("a.btn-outline").click();
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void putInBasketDifferentItems() {
        loginAsAdmin();
        createGood("Первый товар", "10");
        createGood("Второй товар", "20");
        createGood("Третий товар", "30");
        backToSite();
        addToCart("Первый товар");
        addToCart("Второй товар");
        addToCart("Третий товар");
        openCart();
        $("#total-price").shouldBe(visible).shouldHave(text("60"));
        $("#close-modal").shouldBe(visible).click();
        $("a.btn-outline").click();
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void addProductInBasketAndCheckModal() {
        loginAsAdmin();
        createGood("Проверка модального окна", "50");
        backToSite();
        addToCart("Проверка модального окна");
        $("div.toast").shouldHave(
                text("Проверка модального окна (1 шт.) добавлен в корзину"),
                Duration.ofSeconds(10)
        );
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void addProductAndCheckModal() {
        loginAsAdmin();
        createGood("Проверка модального окна", "50");
        $$("div.toast")
                .filter(text("Товар успешно добавлен"))
                .shouldHave(sizeGreaterThan(0), Duration.ofSeconds(10));
        backToSite();
        $("#main-container").shouldBe(visible, Duration.ofSeconds(10));
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void updateProduct() {
        loginAsAdmin();
        createGood("Самый лучший", "50");
        $$("input[id^='nm-']").first().setValue("Первый товар");
        $("button[data-action='update']").click();
        backToSite();
        $$(".product-card")
                .filter(text("Первый товар"))
                .shouldHave(sizeGreaterThan(0), Duration.ofSeconds(10));
    }

    @Test
    @Tag("PageObject/RestAssured/SelenidePageObject")
    void fullGoodsWorkflowTest() {
        given()
                .spec(postBasicRQ)
                .contentType(ContentType.JSON)
                .body("""
                        {
                        "name":"Dolls",
                        "price": 0.5
                        }
                        """)
                .auth().basic("admin", "secret123")
                .when()
                .post("/goods/add")
                .then()
                .statusCode(200)
                .log().all();
        $$(".product-card")
                .filter(text("Dolls"))
                .shouldHave(sizeGreaterThan(0), Duration.ofSeconds(10));
    }
}
