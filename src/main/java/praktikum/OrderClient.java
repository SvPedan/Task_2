package praktikum;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import static io.restassured.RestAssured.given;

public class OrderClient {
    private static final String BASE_URL = "https://qa-stellarburgers.education-services.ru/api";

    @Step("Получение списка ингредиентов")
    public ValidatableResponse getIngredients() {
        return given().baseUri(BASE_URL).when().get("ingredients").then();
    }

    @Step("Создание заказа")
    public ValidatableResponse createOrder(Order order, String token) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", token != null ? token : "")
                .baseUri(BASE_URL)
                .body(order)
                .when()
                .post("orders")
                .then();
    }

    @Step("Получение заказов конкретного пользователя")
    public ValidatableResponse getUserOrders(String token) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", token != null ? token : "")
                .baseUri(BASE_URL)
                .when()
                .get("orders")
                .then();
    }
}