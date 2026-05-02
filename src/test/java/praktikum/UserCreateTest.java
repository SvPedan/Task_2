package praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.assertNotNull;

public class UserCreateTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void userCanBeCreated() {
        ValidatableResponse response = userClient.create(user);

        response.assertThat().statusCode(200)
                .and().body("success", equalTo(true));

        accessToken = response.extract().path("accessToken");
    }

    @Test
    @DisplayName("Нельзя создать дубликат пользователя")
    public void cannotCreateDuplicateUser() {
        ValidatableResponse firstResponse = userClient.create(user);
        accessToken = firstResponse.extract().path("accessToken");

        ValidatableResponse secondResponse = userClient.create(user);
        secondResponse.assertThat().statusCode(403)
                .and().body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без обязательного поля (без пароля)")
    public void cannotCreateUserWithoutPassword() {
        user.setPassword(null);
        ValidatableResponse response = userClient.create(user);

        response.assertThat().statusCode(403)
                .and().body("message", equalTo("Email, password and name are required fields"));
    }
}