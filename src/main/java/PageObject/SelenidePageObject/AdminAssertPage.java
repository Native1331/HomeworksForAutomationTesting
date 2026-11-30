package PageObject.SelenidePageObject;

import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Selenide.$$;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Slf4j
public class AdminAssertPage extends AbstractAssert<AdminAssertPage, AdminPage> {

    public AdminAssertPage(AdminPage actual) {
        super(actual, AdminAssertPage.class);
    }

    public static AdminAssertPage assertThatPage(AdminPage actual) {
        return new AdminAssertPage(actual);
    }

    @Step("Кнопка \"Администрирование\" доступна")
    public AdminAssertPage adminButtonClickable() {
        log.info("На странице есть кнопка \"Администрирование\"");
        isNotNull();
        actual.adminButton.shouldBe(Condition.clickable);
        return this;
    }

    @Step("Поле \"Логин\" доступно")
    public AdminAssertPage usernameFieldHasValue(String expected) {
        log.info("Проверка значения поля \"Логин\"");
        isNotNull();
        assertThat(actual.userNameField.getValue())
                .as("Поле Username должно содержать: %s", expected)
                .isEqualTo(expected);
        return this;
    }

    @Step("Поле \"Пароль\" доступно")
    public AdminAssertPage passwordFieldHasValue(String expected) {
        log.info("Проверка значения поля \"Пароль\"");
        isNotNull();
        assertThat(actual.passwordField.getValue())
                .as("Поле Password должно содержать: %s", expected)
                .isEqualTo(expected);
        return this;
    }

    @Step("Кнопка \"Подписать\" доступно")
    public AdminAssertPage acceptButtonClickable() {
        log.info("Проверка кнопки \"Подписать\"");
        isNotNull();
        actual.acceptButton.shouldBe(Condition.clickable);
        return this;
    }
}
