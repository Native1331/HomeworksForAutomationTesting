package PageObject.API;


public class GoodResponse {
    private String name;
    private double price;
    // можно добавить поля status, message и т.д. по API

    public GoodResponse(String name, double price) {
        this.name = name;
        this.price = price;
    }

    // геттеры
    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
