package PageObject.SelenidePageObject;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.AbstractAssert;
import org.openqa.selenium.Alert;

import java.time.Duration;
import java.util.List;

import static PageObject.SelenidePageObject.GoodsTestBase.basicRQ;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.switchTo;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class MainAssertPage extends AbstractAssert<MainAssertPage, MainPage> {

    public MainAssertPage(MainPage actual) {
        super(actual, MainAssertPage.class);
    }

    public static MainAssertPage assertThatPage(MainPage actual) {
        return new MainAssertPage(actual);
    }

    // ---------- Общие проверки ----------

    public MainAssertPage elementVisible(SelenideElement element, String name) {
        log.info("Проверка, что '{}' отображается на странице", name);
        element.shouldBe(visible.because("элемент '" + name + "' должен быть виден"));
        return this;
    }

    public MainAssertPage fieldOfNameCompleted(String expected) {
        assertThat(actual.nameOfGoodField.getValue())
                .as("Поле 'Название' должно содержать '%s'", expected)
                .isEqualTo(expected);
        return this;
    }

    public MainAssertPage fieldOfPriceCompleted(String expected) {
        assertThat(actual.priceField.getValue())
                .as("Поле 'Цена' должно содержать '%s'", expected)
                .isEqualTo(expected);
        return this;
    }

    @Step("Список товаров должен содержать товар {expectedName}")
    public MainAssertPage productIsOnPage(String expectedName) {
        actual.listOfNameOfProductsOnPage
                .findBy(Condition.text(expectedName))
                .shouldBe(visible, Duration.ofSeconds(5));
        return this;
    }

    /**
     * Сумма цен, отображённых на странице, не превышает лимит
     */
    public MainAssertPage pagePricesSumNotExceeds(int limit) {
        List<Integer> prices = actual.listOfPriceOfProductsOnPage
                .texts().stream()
                .map(t -> Integer.parseInt(t.replaceAll("[^0-9]", "")))
                .toList();
        int sum = prices.stream().mapToInt(Integer::intValue).sum();
        assertThat(sum)
                .as("Сумма цен на странице (%d) не должна превышать %d", sum, limit)
                .isLessThanOrEqualTo(limit);
        return this;
    }

    // ---------- Создание товара ----------

    public MainAssertPage toastAfterAddGoodExist(String startProductName) {
        actual.toast
                .find(String.valueOf(Condition.text(startProductName)))   // find — у элемента, findBy — у коллекции
                .shouldBe(visible, Duration.ofSeconds(5));
        return this;
    }

    @Step("Товар {expectedName} создан")
    public MainAssertPage productExist(String expectedName) {
        actual.updateGoodField
                .find(String.valueOf(Condition.text(expectedName)))
                .shouldBe(visible, Duration.ofSeconds(5));
        return this;
    }

    @Step("Проверить по API, что товар создан")
    public MainAssertPage checkAddGood(String expectedName) {
        Selenide.Wait().until(d ->
                given().spec(basicRQ)
                        .when().get("/goods/list")
                        .then().extract().asString()
                        .contains(expectedName));
        return this;
    }

    // ---------- Корзина ----------

    @Step("Корзина должна содержать товар {expected}")
    public MainAssertPage productIsInCart(String expected) {
        actual.listOfProductsInCart
                .findBy(Condition.text(expected))
                .shouldBe(visible, Duration.ofSeconds(5));
        return this;
    }

    @Step("Добавить в корзину товар '{productName}'")
    public MainAssertPage clickOneGoodToCart(String productName) {
        actual.allGoodsToCart
                .findBy(attribute("data-name", productName))
                .shouldBe(visible, enabled)
                .click();
        return this;
    }

    private MainAssertPage ensureCartOpen() {
        if (actual.cartModal.is(visible)) {   // корзина уже открыта — идём проверять
            return this;
        }
        actual.cartButton.shouldBe(visible, enabled).click();
        actual.cartModal.shouldBe(visible, Duration.ofSeconds(5));
        return this;
    }


    public MainAssertPage productsAreInCart(List<GoodsTestBase.Good> expected) {
        ensureCartOpen();
        String cartText = actual.cartModal.getText();
        for (GoodsTestBase.Good product : expected) {
            assertThat(cartText).contains(product.name());
        }
        return this;
    }

    public MainAssertPage totalCountOfGoods(double expected) {
        String raw = actual.countOfGoods
                .shouldBe(visible, Duration.ofSeconds(5))
                .shouldNot(Condition.not(Condition.empty), Duration.ofSeconds(5)) // ждём непустой текст
                .getText();

        int actualSum = Integer.parseInt(raw.replaceAll("[^0-9]", ""));
        assertThat(actualSum)
                .as("Сумма в корзине %d вместо ожидаемой %d", actualSum, expected)
                .isEqualTo(expected);
        return this;
    }

    private int readTotalPrice() {
        String raw = actual.totalPrice
                .shouldBe(visible, Duration.ofSeconds(10))
                .getText();
        if (raw == null || raw.replaceAll("[^0-9]", "").isEmpty()) {
            throw new AssertionError("Сумма корзины пуста: '" + raw + "'");
        }
        return Integer.parseInt(raw.replaceAll("[^0-9]", ""));
    }

    public MainAssertPage totalPriceOfGoods(int expected) {
        int actualSum = readTotalPrice();
        assertThat(actualSum)
                .as("Сумма в корзине %d вместо ожидаемой %d", actualSum, expected)
                .isEqualTo(expected);
        return this;
    }

    public MainAssertPage cartSumNotExceeds(int limit) {
        int actualSum = readTotalPrice();
        assertThat(actualSum)
                .as("Сумма в корзине %d превышает лимит %d", actualSum, limit)
                .isLessThanOrEqualTo(limit);
        return this;
    }


    @Step("Закрыть модалку корзины, если она открыта")
    public void closeCartIfOpen() {
        if (!actual.cartModal.is(visible)) {
            return;
        }
        for (int attempt = 0; attempt < 3 && actual.cartModal.is(visible); attempt++) {
            try {
                actual.closeModal.shouldBe(visible, Duration.ofSeconds(2)).click();
                actual.cartModal.shouldNot(be(visible), Duration.ofSeconds(3));
            } catch (Throwable e) {
                // крестик не сработал — пробуем Escape (модалки часто закрываются им)
                Selenide.actions().sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                actual.cartModal.shouldNot(be(visible), Duration.ofSeconds(3));
            }
        }
        if (actual.cartModal.is(visible)) {
            throw new AssertionError("Модалка корзины не закрылась после 3 попыток");
        }
    }

    @Step("Кнопка добавления в 'Корзину' отображается на странице")
    public MainAssertPage addOneGoodToCartExist(String startProductName) {
        actual.oneGoodToCart.shouldBe(visible, enabled);
        return this;
    }

    public MainAssertPage cartSumNotLessThan(int limit) {
        int actualSum = Integer.parseInt(
                actual.totalPrice.getText().replaceAll("[^0-9]", ""));
        assertThat(actualSum)
                .as("Сумма в корзине (%d) должна быть не меньше %d", actualSum, limit)
                .isGreaterThanOrEqualTo(limit);
        return this;
    }


    // ---------- Тосты и модальные окна ----------

    public MainAssertPage toastContains(String expected) {
        // Selenide: дожидаемся появления тоста и проверяем его текст
        actual.toast
                .shouldBe(visible.because("тост должен успеть появиться"), Duration.ofSeconds(15))
                .shouldHave(Condition.text(expected), Duration.ofSeconds(5));
        return this;
    }


    public MainAssertPage toastExist() {
        actual.toast.shouldHave(com.codeborne.selenide.Condition.text("добавлен"), Duration.ofSeconds(10));
        return this;
    }

    public MainAssertPage successOrderModalVisible() {
        actual.successOrderTitle.shouldBe(visible.because("после заказа должно появиться окно успеха"));
        return this;
    }

    public MainAssertPage titleModalOfCart(String expected) {
        assertThat(actual.cartModalTitle.getText())
                .as("Заголовок корзины должен содержать '%s'", expected)
                .contains(expected);
        return this;
    }

    public MainAssertPage totalCountOfGoods(int expected) {
        int actualValue = Integer.parseInt(
                actual.countOfGoods.getText().replaceAll("[^0-9]", ""));
        assertThat(actualValue)
                .as("В корзине должно быть товаров '%s'", expected)
                .isEqualTo(expected);
        return this;
    }

    public MainAssertPage handleAlert(String expected) {
        Alert alert = switchTo().alert();
        assertThat(alert.getText())
                .as("Текст модального окна с ошибкой должен быть '%s'", expected)
                .isEqualTo(expected);
        alert.accept();
        return this;
    }

    public MainAssertPage setUpdateGoodFieldComplete(String expected) {
        assertThat(actual.updateGoodField.getValue())
                .as("Поле обновления названия должно быть заполнено '%s'", expected)
                .isEqualTo(expected);
        return this;
    }

    @Step("Модальное окно о слишком крупной покупке")
    public MainAssertPage checkModalOfTooBigPurchase(String expectedText) {
        Alert alert = switchTo().alert();
        assertThat(alert.getText())
                .as("Текст алерта должен быть '%s'", expectedText)
                .isEqualTo(expectedText);
        alert.accept();
        return this;
    }
}