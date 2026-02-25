package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.praktikum.model.Courier;
import ru.yandex.praktikum.model.CourierCredentials;
import ru.yandex.praktikum.steps.CourierSteps;
import ru.yandex.praktikum.util.CourierCleaner;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты на логин курьера")
public class CourierLoginTest {
    private CourierSteps courierSteps = new CourierSteps();
    private int createdCourierId;
    private Courier testCourier;

    @BeforeEach
    public void setUp() {
        createdCourierId = 0;
        testCourier = null;
    }

    @AfterEach
    public void tearDown() {
        CourierCleaner.deleteCourierIfExists(testCourier, createdCourierId);
    }

    private void createTestCourier() {
        String uniqueLogin = "login_" + System.currentTimeMillis();
        testCourier = new Courier(uniqueLogin, "password123", "Тестовый");
        courierSteps.createCourier(testCourier).assertThat().statusCode(201);
    }

    @Test
    @DisplayName("Успешный логин курьера")
    @Description("Проверка, что курьер может авторизоваться с корректными данными и получить id")
    @TmsLink("LOGIN-001")
    public void loginSuccess() {
        createTestCourier();

        CourierCredentials credentials = new CourierCredentials(testCourier.getLogin(), testCourier.getPassword());
        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        Integer id = response.extract().path("id");

        assertEquals(200, statusCode, "Код ответа должен быть 200");
        assertNotNull(id, "ID не должен быть null");
        assertTrue(id > 0, "ID должен быть положительным");

        createdCourierId = id;
    }

    @Test
    @DisplayName("Логин без поля login")
    @Description("Проверка, что запрос без login возвращает 400 и сообщение")
    @TmsLink("LOGIN-002")
    public void loginWithoutLogin() {
        CourierCredentials credentials = new CourierCredentials(null, "password123");

        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        assertEquals(400, statusCode, "Код ответа должен быть 400");
        String message = response.extract().path("message");
        assertEquals("Недостаточно данных для входа", message);
    }

    @Test
    @DisplayName("Логин без поля password")
    @Description("Проверка, что запрос без password возвращает 400 и сообщение")
    @TmsLink("LOGIN-003")
    public void loginWithoutPassword() {
        CourierCredentials credentials = new CourierCredentials("some_login", null);

        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        assertEquals(400, statusCode, "Код ответа должен быть 400");
        String message = response.extract().path("message");
        assertEquals("Недостаточно данных для входа", message);
    }

    @Test
    @DisplayName("Логин с неверным логином")
    @Description("Проверка, что при неверном логине возвращается 404 и сообщение")
    @TmsLink("LOGIN-004")
    public void loginWithWrongLogin() {
        createTestCourier();

        CourierCredentials credentials = new CourierCredentials("wrong_" + testCourier.getLogin(), testCourier.getPassword());
        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        assertEquals(404, statusCode, "Код ответа должен быть 404");
        String message = response.extract().path("message");
        assertEquals("Учетная запись не найдена", message);

        ValidatableResponse loginResponse = courierSteps.loginCourier(
                new CourierCredentials(testCourier.getLogin(), testCourier.getPassword()));
        createdCourierId = loginResponse.extract().path("id");
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Проверка, что при неверном пароле возвращается 404 и сообщение")
    @TmsLink("LOGIN-005")
    public void loginWithWrongPassword() {
        createTestCourier();

        CourierCredentials credentials = new CourierCredentials(testCourier.getLogin(), "wrong_password");
        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        assertEquals(404, statusCode, "Код ответа должен быть 404");
        String message = response.extract().path("message");
        assertEquals("Учетная запись не найдена", message);

        ValidatableResponse loginResponse = courierSteps.loginCourier(
                new CourierCredentials(testCourier.getLogin(), testCourier.getPassword()));
        createdCourierId = loginResponse.extract().path("id");
    }

    @Test
    @DisplayName("Логин несуществующего курьера")
    @Description("Проверка, что авторизация под несуществующим пользователем возвращает 404 и сообщение")
    @TmsLink("LOGIN-006")
    public void loginWithNonExistentUser() {
        CourierCredentials credentials = new CourierCredentials("nonexistent_" + System.currentTimeMillis(), "password123");

        ValidatableResponse response = courierSteps.loginCourier(credentials);
        int statusCode = response.extract().statusCode();
        assertEquals(404, statusCode, "Код ответа должен быть 404");
        String message = response.extract().path("message");
        assertEquals("Учетная запись не найдена", message);
    }
}