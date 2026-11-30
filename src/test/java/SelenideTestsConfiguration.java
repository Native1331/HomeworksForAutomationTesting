import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class SelenideTestsConfiguration {
    private final Properties props;
        public  SelenideTestsConfiguration(String resourceName) throws IOException {
            this.props = new Properties();
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
                if (input == null) {
                    throw new IllegalArgumentException("Файл конфигурации не найден: " + resourceName);
                }
                props.load(input);
            }
        }

        public String getBaseUrl() { return props.getProperty("base_url"); }
        public String getSwaggerUrl() { return props.getProperty("swagger_url"); }
        public int getTimeoutSeconds() { return Integer.parseInt(props.getProperty("timeout", "10")); }
        public String getLoggingLevel() { return props.getProperty("logging.level", "INFO"); }
        public String getAdminLogin() { return props.getProperty("admin_login"); }
        public String getAdminPassword() { return props.getProperty("admin_password"); }
        public String getStartProductName() { return props.getProperty("start_product_name"); }
        public double getStartProductPrice() { return Double.parseDouble(props.getProperty("start_product_price", "0.0")); }

        public void printConfigBeforeRun() {
            System.out.println("[CONFIG] Base URL: " + getBaseUrl());
            System.out.println("[CONFIG] Swagger URL: " + getSwaggerUrl());
            System.out.println("[CONFIG] Timeout: " + getTimeoutSeconds() + " сек.");
            System.out.println("[CONFIG] Logging level: " + getLoggingLevel());
            System.out.println("[CONFIG] Start product: " + getStartProductName() + ", price: " + getStartProductPrice());
            System.out.println("[CONFIG] Credentials login/password) loaded but not printed for security.");
        }
    }