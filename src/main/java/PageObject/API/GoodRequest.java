package PageObject.API;
import io.qameta.allure.internal.shadowed.jackson.core.JsonProcessingException;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import lombok.Builder;
import lombok.Getter;



import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GoodRequest {
    private String name;
    private double price;

    public String toJson() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Не удалось сериализовать GoodRequest в JSON", e);
        }
    }

}