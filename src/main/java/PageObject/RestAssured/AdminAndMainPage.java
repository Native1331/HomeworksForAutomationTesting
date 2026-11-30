package PageObject.RestAssured;

import lombok.Getter;

@Getter
public class AdminAndMainPage {

    private final String browserName;
    private final String browserSize;

    public AdminAndMainPage() {
        this.browserName = TestConfig.browserName();
        this.browserSize = TestConfig.browserSize();
    }

}
