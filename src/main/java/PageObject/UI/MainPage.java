package PageObject.UI;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.support.FindBy;
import java.time.Duration;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

@Slf4j
public class MainPage {
    // ---------- Форма создания товара ----------
    @FindBy(id = "n-name")
    public SelenideElement nameOfGoodField;
    @FindBy(id = "n-price")
    public SelenideElement priceField;
    @FindBy(id = "add-btn")
    public SelenideElement addNewGoodButton;


    @FindBy(css = ".toast")
    public SelenideElement toast;
    @FindBy(xpath = "//a[normalize-space()='Вернуться на сайт']")
    public SelenideElement returnButton;

    // ---------- Карточки товаров ----------
    @FindBy(css = ".product-card h4")
    public ElementsCollection listOfNameOfProductsOnPage;
    @FindBy(css = "div.product-card")
    public ElementsCollection listOfPriceOfProductsOnPage;
    @FindBy(css = ".goods .card")
    public ElementsCollection goodsCard;
    @FindBy(css = "#tbody tr")
    public ElementsCollection body;

    // ---------- Корзина ----------
    @FindBy(css = "button[data-action='add-to-cart']")
    public ElementsCollection allGoodsToCart;
    @FindBy(css = "button[data-action='add-to-cart']")
    public SelenideElement oneGoodToCart;
    @FindBy(id = "open-cart-btn")
    public SelenideElement cartButton;
    @FindBy(id = "cart-items")
    public SelenideElement cartItems;
    @FindBy(id = "cart-count")
    public SelenideElement countOfGoods;
    @FindBy(id = "cartModal")
    public SelenideElement cartModal;
    @FindBy(id = "close-modal")
    public SelenideElement closeModal;
    @FindBy(id = "total-price")
    public SelenideElement totalPrice;
    @FindBy(css = "#cartModal h2")
    public SelenideElement cartModalTitle;
    @FindBy(css = "#cartModal .modal-content")
    public ElementsCollection listOfProductsInCart;
    @FindBy(id = "makeOrder")
    public SelenideElement makeOrderButton;

    // ---------- Создание заказа ----------
    @FindBy(id = "main-title")
    public SelenideElement successOrderTitle;

    // ---------- Обновление товара ----------
    @FindBy(css = "input[id^='nm-']")
    public SelenideElement updateGoodField;
    @FindBy(css = "button[data-action='update']")
    public SelenideElement successUpdateGood;

    // ---------- Создание товара ----------

    @Step("Прописать название товара")
    public MainPage setNameOfGood(String name) {
        nameOfGoodField.setValue(name);
        return this;
    }

    @Step("Прописать цену товара")
    public MainPage setPrice(String price) {
        priceField.setValue(price);
        return this;
    }

    @Step("Cоздать товар")
    public MainPage clickAddNewGood(String price) {
        addNewGoodButton.click();
        return this;
    }

    @Step("Нажать 'Вернуться на сайт'")
    public MainPage clickReturn() {
        returnButton.click();
        return this;
    }


    // ---------- Добавление в корзину ----------


    @Step("Добавить все товары в корзину")
    public MainPage clickAllGoodsToCartButton() {
        for (SelenideElement btn : allGoodsToCart) {
            btn.shouldBe(visible, enabled).click();
            closeCartIfOpen();
        }
        return this;
    }

    // ---------- Оформление заказа ----------

    @Step("Нажать 'Оформить заказ'")
    public MainPage clickMakeOrder() {
        makeOrderButton.shouldBe(visible, enabled).click();
        return this;
    }

    // ---------- Обновление товара ----------

    @Step("Написать новое название обновлённого товара")
    public MainPage setUpdateGoodField(String goodName) {
        updateGoodField.setValue(goodName);
        return this;
    }

    @Step("Нажать 'Обновить товар'")
    public MainPage updateGoodButton() {
        successUpdateGood.click();
        return this;
    }

    public SelenideElement getGoodRow(int targetId) {
        return body.filterBy(text(String.valueOf(targetId))).first();
    }

    // ---------- Корзина: открытие/закрытие ----------

    @Step("Открыть корзину")
    public void openCart() {
        if (cartModal.is(visible)) {   // корзина уже открыта — ничего не кликаем
            return;
        }
        this.cartButton.shouldBe(visible, enabled).click();
        cartModal.shouldBe(visible, Duration.ofSeconds(5));
    }

    @Step("Закрыть модалку корзины, если она открыта")
    public void closeCartIfOpen() {
        if (!cartModal.is(visible)) {
            return;
        }
        for (int attempt = 0; attempt < 3 && cartModal.is(visible); attempt++) {
            try {
                this.closeModal.shouldBe(visible, Duration.ofSeconds(2)).click();
                cartModal.shouldNot(be(visible), Duration.ofSeconds(3));
            } catch (Throwable e) {
                // фолбэк: JS-клик не зависит от перекрытий и координат
                Selenide.executeJavaScript("document.getElementById('close-modal').click()");
                cartModal.shouldNot(be(visible), Duration.ofSeconds(3));
            }
        }
        if (cartModal.is(visible)) {
            throw new AssertionError("Модалка корзины не закрылась после 3 попыток");
        }
    }

    @Step("Страница Администрирования отображается")
    public boolean isAdminLinkPresent() {
        return $("a.btn-outline").exists();
    }

    @Step("Переход на страницу администрирования")
    public void goAdmin() {
        $("a.btn-outline").shouldBe(visible, enabled).click();
    }

    @Step("Добавить товар '{productName}' в корзину")
    public void clickOneGoodToCart(String productName) {
        this.closeCartIfOpen();   // страховка перед кликом
        $$("button[data-action='add-to-cart']")
                .findBy(attribute("data-name", productName))
                .click();
    }

    @Step("Добавить товар '{productName}' и открыть корзину")
    public void clickOneGoodToCartAndWait(String productName) {
        closeCartIfOpen();
        clickOneGoodToCart(productName);
        openCart();
    }
}