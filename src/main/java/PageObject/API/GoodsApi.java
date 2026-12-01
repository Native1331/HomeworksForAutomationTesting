package PageObject.API;

import io.restassured.response.Response;

public class GoodsApi {

    public GoodResponse addGood(String name, double price) {
        return RestApiBuilder.goods()
                .post("/goods/add", GoodRequest.builder().name(name).price(price).build().toJson())
                .as(GoodResponse.class);
    }

    public Response delete(int id) {
        return RestApiBuilder.goods()
                .pathParam("id", id)
                .delete("/goods/{id}");
    }
}
