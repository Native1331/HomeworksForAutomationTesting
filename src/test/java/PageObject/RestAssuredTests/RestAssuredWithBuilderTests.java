package PageObject.RestAssuredTests;

import PageObject.SelenidePageObject.GoodsTestBase;
import PageObject.SelenidePageObject.SelenidePageTests;
import PageObject.RestAssured.GoodRequest;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class RestAssuredWithBuilderTests extends GoodsTestBase {

    @BeforeEach
    void cleanBefore() {
        cleanUpTestData();
    }
    @Test
    @Tag("RestAssuredWithBuilderTests")
    @Step("Проверка пустого листа продуктов")
    void getTestWithQueryParams() {

        given()
                .filter(new AllureRestAssured())
                .spec(basicRQ)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods", empty())
                .log().ifValidationFails();
    }

    @Test
    @Tag("RestAssuredWithBuilderTests")
    @Step("Авторизация")
    void getTestWithBasicAuth() {
        given()
                .filter(new AllureRestAssured())
                .spec(postBasicRQ)
                .auth().preemptive().basic(TestConfig.adminLogin(), TestConfig.adminPassword())
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods", empty())
                .log().ifValidationFails();
    }

    @Test
    @Tag("RestAssuredWithBuilderTests")
    @Step("Создание товара с авторизацией и удалением")
    void fullGoodsWorkflowTest() {

        GoodRequest doll =  GoodRequest.builder()
                .name("Хороший товар")
                .price(500)
                .build();

        given()
                .filter(new AllureRestAssured())
                .spec(postBasicRQ)
                .auth().preemptive().basic(TestConfig.adminLogin(), TestConfig.adminPassword())
                .body(doll.toJson())
                .when()
                .post("/goods/add")
                .then()
                .statusCode(200);


        Integer idForDelete = authorized()
                .spec(basicRQ)
                .filter(new AllureRestAssured())
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods.name", hasItem(doll.getName()))
                .extract()
                .path("goods.find { it.name == '" + doll.getName() + "' }.id");


        given()
                .filter(new AllureRestAssured())
                .spec(postBasicRQ)
                .auth().preemptive().basic(TestConfig.adminLogin(), TestConfig.adminPassword())
                .pathParam("id", idForDelete)
                .when()
                .delete("/goods/{id}")
                .then()
                .statusCode(200)
                .log().ifValidationFails();
        Response response = given()
                .spec(postBasicRQ)
                .auth().preemptive().basic(TestConfig.adminLogin(), TestConfig.adminPassword())
                .queryParam("name", "Doll")
                .when()
                .get("/goods/list");

        System.out.println("STATUS: " + response.getStatusCode());
        System.out.println("BODY:   " + response.asString());
    }
}
