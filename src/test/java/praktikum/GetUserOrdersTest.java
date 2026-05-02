package praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class GetUserOrdersTest {

    private UserClient userClient;
    private OrderClient orderClient;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();

        // Создаем пользователя
        User user = UserGenerator.getRandomUser();
        ValidatableResponse response = userClient.create(user);
        accessToken = response.extract().jsonPath().getString("accessToken");
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void getOrdersWithAuthReturnsSuccess() {
        ValidatableResponse response = orderClient.getUserOrders(accessToken);

        response.assertThat().statusCode(200)
                .and().body("success", equalTo(true))
                .and().body("orders", notNullValue());
    }

    @Test
    @DisplayName("Ошибка при получении заказов неавторизованного пользователя")
    public void getOrdersWithoutAuthReturnsError() {
        // Передаем пустой токен или null
        ValidatableResponse response = orderClient.getUserOrders(null);

        response.assertThat().statusCode(401)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("You should be authorised"));
    }
}