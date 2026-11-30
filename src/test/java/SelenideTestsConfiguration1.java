import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.open;

public class SelenideTestsConfiguration1 {
    @BeforeEach
    public void setUp(){

        Configuration.browser="chrome";
        Configuration.browserSize="1920x1080";
        open("http://localhost:8080/");

    }
    @AfterEach
    public void tearDown(){


    }
}
