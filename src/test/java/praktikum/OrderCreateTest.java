package praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.util.List;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class OrderCreateTest {
    private UserClient userClient;
    private OrderClient orderClient;
    private String accessToken;
    private List<String> ingredientIds;

    @Before
    public void setUp() {
        userClient = new UserClient();
        orderClient = new OrderClient();

        // Получаем список реальных ингредиентов
        ingredientIds = orderClient.getIngredients().extract().path("data._id");
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthSuccess() {
        User user = UserGenerator.getRandomUser();
        accessToken = userClient.create(user).extract().path("accessToken");

        Order order = new Order(List.of(ingredientIds.get(0), ingredientIds.get(1)));
        ValidatableResponse response = orderClient.createOrder(order, accessToken);

        response.assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthSuccess() {
        Order order = new Order(List.of(ingredientIds.get(0)));
        ValidatableResponse response = orderClient.createOrder(order, null);

        response.assertThat().statusCode(200).and().body("success", equalTo(true));
    }

    @Test
    @DisplayName("Ошибка при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsReturnsError() {
        Order order = new Order(null); // или пустой список
        ValidatableResponse response = orderClient.createOrder(order, null);

        response.assertThat().statusCode(400).and().body("success", equalTo(false));
    }

    @Test
    @DisplayName("Ошибка при создании заказа с неверным хешем ингредиентов")
    public void createOrderWithWrongHashReturnsError() {
        Order order = new Order(List.of("invalid_hash_123"));
        ValidatableResponse response = orderClient.createOrder(order, null);

        response.assertThat().statusCode(500); // Сервис падает с 500 при неверном формате ID
    }
}