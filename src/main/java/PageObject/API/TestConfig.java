package PageObject.API;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Properties;

public final class TestConfig {
    private static final Properties defaults = new Properties();

    static {
        try (InputStream in = TestConfig.class.getResourceAsStream("/test.properties");
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            if (in != null) {
                defaults.load(reader);
            }
        } catch (IOException | NullPointerException e) {
            throw new IllegalStateException("Не найден test.properties", e);
        }
    }

    private TestConfig() {
    }

    /**
     * Сначала ищем -Dключ, потом test.properties.
     */
    public static String prop(String name) {
        return Objects.requireNonNull(
                System.getProperty(name, defaults.getProperty(name)),
                "Не задано свойство -D" + name + " и нет значения в test.properties");
    }

    /**
     * То же, но с подстраховкой значением по умолчанию.
     */
    public static String propOr(String name, String fallback) {
        return System.getProperty(name, defaults.getProperty(name, fallback));
    }

    // Готовые свойства проекта
    public static String baseUrl() {
        return propOr("baseUrl", "http://localhost:8080/");
    }

    public static String adminLogin() {
        return prop("admin_login");
    }

    public static String adminPassword() {
        return prop("admin_password");
    }

    public static String startProductName() {
        return prop("start_product_name");
    }

    public static int startProductPrice() {
        return Integer.parseInt(prop("start_product_price"));
    }

    public static String browserName() {
        return propOr("browser_name", "chrome");
    }

    public static String browserSize() {
        return propOr("browser_size", "1920x1080");
    }

    public static String timeout() {
        return propOr("timeout", "1000");
    }

    public static int statusCode() {
        return Integer.parseInt(propOr("status_code", "200"));
    }
}