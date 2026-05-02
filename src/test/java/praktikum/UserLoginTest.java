package praktikum;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.assertNotNull;

public class UserLoginTest {

    private UserClient userClient;
    private User user;
    private String accessToken;

    @Before
    public void setUp() {
        userClient = new UserClient();
        user = UserGenerator.getRandomUser();
        // Сначала создаем пользователя, под которым будем логиниться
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
    @DisplayName("Логин под существующим пользователем")
    public void userCanLoginWithValidCredentials() {
        ValidatableResponse response = userClient.login(user);

        response.assertThat().statusCode(200)
                .and().body("success", equalTo(true));

        // Проверяем, что в ответе есть токены
        assertNotNull("Access token должен присутствовать", response.extract().path("accessToken"));
        assertNotNull("Refresh token должен присутствовать", response.extract().path("refreshToken"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void userCannotLoginWithWrongPassword() {
        String originalPassword = user.getPassword();
        user.setPassword(originalPassword + "wrong"); // портим пароль

        ValidatableResponse response = userClient.login(user);

        response.assertThat().statusCode(401)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void userCannotLoginWithWrongEmail() {
        String originalEmail = user.getEmail();
        user.setEmail("wrong_" + originalEmail); // портим email

        ValidatableResponse response = userClient.login(user);

        response.assertThat().statusCode(401)
                .and().body("success", equalTo(false))
                .and().body("message", equalTo("email or password are incorrect"));
    }
}