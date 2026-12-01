package PageObject.API;

import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat; // или RestAssured asserts, смотря что используете

public class ApiAssert {
    private final Response response;

    private ApiAssert(Response response) {
        this.response = response;
    }

    public static ApiAssert assertThat(Response response) {
        return new ApiAssert(response);
    }

    public ApiAssert statusCodeIs(int expected) {
        org.assertj.core.api.Assertions.assertThat(response.getStatusCode())
                .as("Код ответа %d вместо ожидаемого %d", response.getStatusCode(), expected)
                .isEqualTo(expected);
        return this;
    }
}
