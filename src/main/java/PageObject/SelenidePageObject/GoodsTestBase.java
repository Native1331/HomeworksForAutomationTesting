package PageObject.SelenidePageObject;

import PageObject.RestAssured.TestConfig;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Step;
import io.qameta.allure.selenide.AllureSelenide;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static io.restassured.RestAssured.given;


@ExtendWith(GoodsTestBase.AllureExtension.class)
public abstract class GoodsTestBase {

    private static final Logger log = LoggerFactory.getLogger(GoodsTestBase.class);

    public final String adminLogin = TestConfig.adminLogin();
    public final String adminPassword = TestConfig.adminPassword();
    public final String startProductName = TestConfig.startProductName();
    public final int startProductPrice = TestConfig.startProductPrice();
    public final String updateProductName = "Новый товар";

    public final AdminPage adminPage = (AdminPage) Selenide.page(AdminPage.class);
    public final MainPage mainPage = (MainPage) Selenide.page(MainPage.class);

    public static RequestSpecification basicRQ;
    public static final RequestSpecification postBasicRQ;
    public static final int CART_LIMIT = 300;

    public record Good(String name, double price) {
    }

    protected static final List<String> createdGoodsNames = new ArrayList<>();

    public List<Good> allProducts = Arrays.asList(
            new Good("Дорогой товар", 50),
            new Good("Очень дорогой товар", 100),
            new Good("Товар для успеха", 150),
            new Good("Ещё один товар", 200),
            new Good("Самый лучший", 250),
            new Good("Не дорогой товар", 300),
            new Good("Не очень дорогой товар", 350),
            new Good("Совсем не дорогой товар", 400),
            new Good("Проверка модального окна", 450));

    public static class AllureExtension implements BeforeAllCallback {
        @Override
        public void beforeAll(ExtensionContext context) {
            SelenideLogger.addListener("AllureSelenide",
                    new AllureSelenide().screenshots(true).savePageSource(false));
        }
    }

    static {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());

        basicRQ = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .addQueryParam("page", 0)
                .addQueryParam("size", 10)
                .setAuth(RestAssured.basic(TestConfig.adminLogin(), TestConfig.adminPassword()))
                .build();

        postBasicRQ = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .setContentType(ContentType.JSON)
                .setAuth(RestAssured.basic(TestConfig.adminLogin(), TestConfig.adminPassword()))
                .build();
    }


    @Step("Очистка")

    public static void cleanUpTestData() {
        List<Map<String, Object>> allGoods = given().spec(basicRQ)
                .when().get("/goods/list")
                .then().statusCode(200)
                .extract().jsonPath().getList("goods");   // массив лежит в корне ответа

        if (allGoods == null || allGoods.isEmpty()) {
            log.info("Нет товаров для очистки — ничего не удаляем.");
            return;
        }

        for (Map<String, Object> good : allGoods) {
            String name = String.valueOf(good.get("name"));
            if (createdGoodsNames.contains(name)) {       // удаляем только созданное этим прогоном
                int id = ((Number) good.get("id")).intValue();
                given().spec(basicRQ)
                        .pathParam("id", id)
                        .when().delete("/goods/{id}")
                        .then().statusCode(200);
                log.info("Удалён тестовый товар: '{}' (id={})", name, id);
            }
        }
        createdGoodsNames.clear();
    }

    public static RequestSpecification authorized() {
        return given().auth()
                .preemptive()
                .basic(TestConfig.adminLogin(), TestConfig.adminPassword());
    }

    @Step("Авторизация")
    public void fillLoginAndPassword(String login, String password) {
        if (this.mainPage.isAdminLinkPresent()) {
            this.mainPage.goAdmin();
        }
        adminPage.login(login, password);
        adminPage.acceptButton.shouldBe(visible, enabled).click();
    }


    @Step("Добавление одного товара ")

    protected void addOneGood(String productName, int productPrice) {
        MainAssertPage.assertThatPage(this.mainPage)
                .elementVisible(this.mainPage.nameOfGoodField, "Название")
                .elementVisible(this.mainPage.priceField, "Цена")
                .elementVisible(this.mainPage.addNewGoodButton, "Создать");
        ;

        this.mainPage.setNameOfGood(productName);
        this.mainPage.setPrice(String.valueOf(productPrice));

        MainAssertPage.assertThatPage(this.mainPage)
                .fieldOfNameCompleted(productName)
                .fieldOfPriceCompleted(String.valueOf(productPrice));

        this.mainPage.clickAddNewGood(productName);
        MainAssertPage.assertThatPage(this.mainPage).checkAddGood(productName);

        this.mainPage.clickReturn();
        MainAssertPage.assertThatPage(this.mainPage).productIsOnPage(productName);
    }


    @Step("Добавление нескольких товаров")
    protected void addListOfGoods(List<Good> products, int productPrice) {
        for (Good product : products) {
            this.mainPage.setNameOfGood(product.name());
            this.mainPage.setPrice(String.valueOf(product.price()));
            MainAssertPage.assertThatPage(this.mainPage)
                    .fieldOfNameCompleted(product.name())
                    .fieldOfPriceCompleted(String.valueOf(product.price()));
            this.mainPage.clickAddNewGood(product.name);
        }
        this.mainPage.clickReturn();
        MainAssertPage.assertThatPage(this.mainPage)
                .productIsOnPage(products.get(products.size() - 1).name());
    }


    @Step("Добавление одного товара в Корзину")

    public void addToCart(String startProductName) {
        MainAssertPage.assertThatPage(this.mainPage)
                .productIsOnPage(startProductName)
                .addOneGoodToCartExist(startProductName);

        List<Good> toAdd = pickGoodsUnder300();
        int expectedSum = toAdd.stream().mapToInt(g -> (int) g.price()).sum();
        log.info("Отобрано товаров: {}, ожидаемая сумма: {}", toAdd.size(), expectedSum);

        for (Good good : toAdd) {
            mainPage.clickOneGoodToCartAndWait(good.name());
        }

        MainAssertPage.assertThatPage(this.mainPage)
                .cartSumNotExceeds(CART_LIMIT)
                .totalPriceOfGoods(expectedSum);

        mainPage.closeCartIfOpen();
    }

    @Step("Добавление одного товара в Корзину")
    public void addAllGoodsToCart(List<Good> products) {
        MainAssertPage.assertThatPage(this.mainPage)
                .productIsOnPage(products.get(0).name())
                .addOneGoodToCartExist(products.get(0).name());

        int expectedSum = 0;
        for (Good good : products) {
            this.mainPage.clickOneGoodToCartAndWait(good.name());
            expectedSum += good.price();
            this.mainPage.closeCartIfOpen();
        }
        mainPage.openCart();
        MainAssertPage.assertThatPage(this.mainPage)
                .totalPriceOfGoods(expectedSum)
                .totalCountOfGoods(products.size());
    }


    @Step("Отбор товаров на сумму больше 300р")

    public List<Good> pickGoodsOver300() {
        return allProducts.stream()
                .filter(g -> g.price() > 300)
                .collect(Collectors.toList());
    }

    @Step("Отбор товаров на сумму меньше 300р")
    public List<Good> pickGoodsUnder300() {
        JsonPath json = given().spec(basicRQ)
                .when().get("/goods/list")
                .then().extract().jsonPath();

        List<String> names = json.getList("goods.name");
        List<Double> prices = json.getList("goods.price", Double.class);

        List<Good> goods = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            goods.add(new Good(names.get(i), prices.get(i)));
        }

        goods.sort((a, b) -> Double.compare(a.price(), b.price()));

        List<Good> selected = new ArrayList<>();
        double sum = 0;
        for (Good g : goods) {
            if (sum + g.price() <= CART_LIMIT) {
                selected.add(g);
                sum += g.price();
            } else {
                break;
            }
        }
        log.info("Отобрано товаров: {}, сумма: {}", selected.size(), sum);
        return selected;
    }

}