package praktikum;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import static io.restassured.RestAssured.given;

public class UserClient {
    private static final String BASE_URL = "https://qa-stellarburgers.education-services.ru/api";

    @Step("Создание пользователя")
    public ValidatableResponse create(User user) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(user)
                .when()
                .post("/auth/register")
                .then();
    }

    @Step("Логин пользователя")
    public ValidatableResponse login(User user) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(user) // для логина обычно нужны только email и password
                .when()
                .post("/auth/login")
                .then();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse delete(String token) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", token)
                .baseUri(BASE_URL)
                .when()
                .delete("/auth/user")
                .then();
    }

    @Step("Изменение данных пользователя")
    public ValidatableResponse update(User user, String token) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", token != null ? token : "")
                .baseUri(BASE_URL)
                .body(user)
                .when()
                .patch("/auth/user")
                .then();
    }
}