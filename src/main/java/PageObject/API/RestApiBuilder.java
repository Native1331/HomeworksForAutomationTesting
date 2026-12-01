package PageObject.API;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

public class RestApiBuilder {

    private static final String BASE_URI = "http://localhost:8080";
    private static final String USER = TestConfig.adminLogin();
    private static final String PASSWORD = TestConfig.adminPassword();

    private final RequestSpecification spec;
    private final Map<String, Object> pathParams = new HashMap<>();

    private RestApiBuilder(RequestSpecification spec) {
        this.spec = spec;
    }

    public static RestApiBuilder goods() {
        return new RestApiBuilder(RestAssured.given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON)
                .auth().basic(USER, PASSWORD));
    }

    public RestApiBuilder pathParam(String name, Object value) {
        pathParams.put(name, value);
        return this;
    }

    public Response get(String path) {
        Response response = spec.given()
                .pathParams(pathParams)
                .when()
                .get(path);
        pathParams.clear();
        return response;
    }

    public Response post(String path, Object body) {
        Response response = spec.given()
                .pathParams(pathParams)
                .body(body)
                .when()
                .post(path);
        pathParams.clear();
        return response;
    }

    public Response delete(String path) {
        Response response = spec.given()
                .pathParams(pathParams)
                .when()
                .delete(path);
        pathParams.clear();
        return response;
    }
}
