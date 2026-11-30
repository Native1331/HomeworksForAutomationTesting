package PageObject.RestAssured;
import lombok.Builder;
import lombok.Getter;


    @Getter
    @Builder
    public class GoodRequest {
        private final String name;
        private final double price;

        public String toJson() {
            return "{\"name\": \"%s\", \"price\": %s}".formatted(name, price);
        }
    }
