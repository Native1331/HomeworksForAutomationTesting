package PageObject.API;

import PageObject.UI.GoodsTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import static org.hamcrest.Matchers.*;

public class RestAssuredWithBuilderTests extends GoodsTestBase {

    private RestApiBuilder api;

    @BeforeEach
    void setUp() {
        cleanUpTestData();
        api = RestApiBuilder.goods();
    }

    @Test
    @Tag("Smoke")
    void getTestWithQueryParams() {
        api.get("/goods/list")
                .then()
                .statusCode(TestConfig.statusCode())
                .body("goods", empty())
                .log().ifValidationFails();
    }

    @Test
    @Tag("Smoke")
    void getTestWithBasicAuth() {
        api.get("/goods/list")
                .then()
                .statusCode(TestConfig.statusCode())
                .body("goods", empty());
    }

    @Test
    void fullGoodsWorkflowTest() {
        Map<String, Object> newGood = Map.of("name", startProductName, "price", 150);
        api.post("/goods", newGood);

        Integer idForDelete = api.get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods.name", hasItem(startProductName))
                .extract()
                .jsonPath()
                .get("goods.find { it.name.startsWith('" + startProductName + "') }.id");

        api.pathParam("id", idForDelete)
                .delete("/goods/{id}");

        api.get("/goods/list")
                .then()
                .statusCode(200)
                .body("goods.name", not(hasItem(startProductName)));
    }

}
