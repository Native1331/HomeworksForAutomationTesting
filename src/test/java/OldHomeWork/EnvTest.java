package OldHomeWork;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

public class EnvTest {
    private RequestSpecification basicRQ = new RequestSpecBuilder()
            .setBaseUri("http://localhost:8080/")
            .log(LogDetail.ALL)
            .addQueryParam("page",0)
            .build();
    @Test
    @Tag("Smoke")
    void envTest1() {
               given()
                .spec(basicRQ)
                .queryParam("size",1)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .log().all();
    }
    @Test
    @Tag("Smoke")
    void envTest2() {
                given()
                .spec(basicRQ)
                .queryParam("size",0)
                        .auth()
                        .basic("admin","secret123")
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .log().all();
    }
}
