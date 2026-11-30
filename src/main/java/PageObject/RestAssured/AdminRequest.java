package PageObject.RestAssured;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminRequest {
    private final String login;
    private final String password;

    public static AdminRequest fromConfig() {
        return AdminRequest.builder()
                .login(TestConfig.adminLogin())
                .password(TestConfig.adminPassword())
                .build();
    }

}
