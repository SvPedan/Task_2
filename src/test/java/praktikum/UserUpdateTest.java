package praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;

public class UserUpdateTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
        // Регистрируем пользователя, чтобы было кого менять
        ValidatableResponse response = userClient.create(user);
        accessToken = response.extract().path("accessToken");
    }

    @After
    public void cleanUp() {
        if (accessToken != null) {
            userClient.delete(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email авторизованного пользователя")
    public void userCanChangeEmailWithAuth() {
        user.setEmail("new_email_" + user.getEmail());
        ValidatableResponse response = userClient.update(user, accessToken);

        response.assertThat().statusCode(200)
                .and().body("success", equalTo(true))
                .and().body("user.email", equalTo(user.getEmail().toLowerCase()));
    }

    @Test
    @DisplayName("Изменение имени авторизованного пользователя")
    public void userCanChangeNameWithAuth() {
        user.setName("NewName");
        ValidatableResponse response = userClient.update(user, accessToken);

        response.assertThat().statusCode(200)
                .and().body("success", equalTo(true))
                .and().body("user.name", equalTo("NewName"));
    }

    @Test
    @DisplayName("Ошибка при изменении данных без авторизации")
    public void userCannotChangeDataWithoutAuth() {
        user.setName("UnauthorizedChange");
        // Передаем null вместо токена
        ValidatableResponse response = userClient.update(user, null);

        response.assertThat().statusCode(401)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("You should be authorised"));
    }
}