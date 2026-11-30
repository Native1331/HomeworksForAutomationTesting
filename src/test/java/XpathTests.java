import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class XpathTests {
    public static void main(String[] args) {
        // Инициализация драйвера
        WebDriver driver = new ChromeDriver();
        // Создаем объект ожидания 10 секунд максимум)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            driver.get("http://localhost:8080");

            // --- БЛОК ВХОДА ---
            // Кнопка Admin ждем, пока станет кликабельной)
            WebElement adminBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[@class='btn-outline']")
            ));
            adminBtn.click();

            // Поле Username
            WebElement usernameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@placeholder='Username']")
            ));
            usernameField.sendKeys("admin");

            // Поле Password
            WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//input[@placeholder='Password']")
            ));
            passwordField.sendKeys("secret123");

            // Кнопка Sign In
            WebElement signInBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[@class='primary']")
            ));
            signInBtn.click();

            System.out.println("Успешный вход!");

            // --- ОСНОВНЫЕ ЭЛЕМЕНТЫ без дублей) ---

            // 1. Заголовок "Название" используем normalize-space для защиты от пробелов)
            WebElement nameHeader = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//th[normalize-space(text())='Название']")
            ));

            // 2. Поле цены выбираем самый простой и стабильный вариант - placeholder)
            WebElement priceInput = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.cssSelector("[placeholder='Цена']")
            ));

            // 3. Название товара nm-40 берем по ID - это самый быстрый способ)
            WebElement nameOfGood = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("nm-40")
            ));

            // 4. Цена товара pr-40
            WebElement priceOfGood = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("pr-40")
            ));

            // Проверка значения цены НЕ через локатор, а через getAttribute!)
            String priceValue = priceOfGood.getAttribute("value");
            System.out.println("Значение цены в поле: " + priceValue);
            if ("25".equals(priceValue)) {
                System.out.println("Цена совпадает с ожидаемой 25).");
            } else {
                System.out.println("Внимание: цена не равна 25. Текущее значение: " + priceValue);
            }

            // 5. Элемент корзины cart-item-40
            WebElement cartItem = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("cart-item-40")
            ));

            // 6. Кнопка корзины исправлен локатор: был неверный XPath с решеткой)
            // Было: By.xpath("#cart_count") -> Ошибка!
            // Стало: By.id или правильный XPath
            WebElement basketBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("btn-cart")
            ));
            basketBtn.click();
            System.out.println("Клик по корзине выполнен.");

        } catch (Exception e) {
            System.err.println("Произошла ошибка во время теста:");
            e.printStackTrace(); // Покажет точную строку, где всё сломалось
        } finally {
            // Гарантированное закрытие браузера
            driver.quit();
        }
    }
}