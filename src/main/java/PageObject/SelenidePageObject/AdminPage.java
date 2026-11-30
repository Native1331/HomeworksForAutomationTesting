package PageObject.SelenidePageObject;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.support.FindBy;

@Slf4j
public class AdminPage {

    @FindBy(css = "a.btn-outline")
    public static SelenideElement adminButton;
    @FindBy(css = "input[placeholder='Username']")
    public SelenideElement userNameField;
    @FindBy(css = "input[placeholder='Password']")
    public SelenideElement passwordField;
    @FindBy(css = "button.primary")
    public SelenideElement acceptButton;

    @Step("Перейти в Администрирование")
    public AdminPage openAdmin() {
        log.info("Переход в админку");
        adminButton.click();
        return this;
    }

    @Step("Ввести логин и пароль")
    public AdminPage login(String login, String password) {
        log.info("Логин администратора: {}", login);
        userNameField.setValue(login);
        passwordField.setValue(password);
        return this;
    }

    @Step("Подписать")
    public AdminPage clickAcceptButton() {
        log.info("Нажата кнопка \"Подписать\"");
        acceptButton.click();
        return this;
    }

}