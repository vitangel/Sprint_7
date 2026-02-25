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

@DisplayName("Тесты на создание курьера")
public class CourierCreateTest {
    private CourierSteps courierSteps = new CourierSteps();
    private int createdCourierId;
    private Courier createdCourier;

    @BeforeEach
    public void setUp() {
        createdCourierId = 0;
        createdCourier = null;
    }

    @AfterEach
    public void tearDown() {
        CourierCleaner.deleteCourierIfExists(createdCourier, createdCourierId);
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверка, что курьера можно создать, код 201, тело содержит ok: true")
    @TmsLink("COURIER-001")
    public void createCourierSuccess() {
        String uniqueLogin = "courier_" + System.currentTimeMillis();
        Courier courier = new Courier(uniqueLogin, "password123", "Иван");

        ValidatableResponse response = courierSteps.createCourier(courier);
        int statusCode = response.extract().statusCode();
        boolean isOk = response.extract().path("ok");

        assertEquals(201, statusCode, "Код ответа должен быть 201");
        assertTrue(isOk, "Поле ok должно быть true");

        createdCourier = courier;
        ValidatableResponse loginResponse = courierSteps.loginCourier(
                new CourierCredentials(courier.getLogin(), courier.getPassword()));
        createdCourierId = loginResponse.extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что повторное создание курьера с тем же логином возвращает ошибку 409 с сообщением")
    @TmsLink("COURIER-002")
    public void createDuplicateCourier() {
        String uniqueLogin = "duplicate_" + System.currentTimeMillis();
        Courier courier = new Courier(uniqueLogin, "password123", "Иван");

        // Создаём первого курьера
        courierSteps.createCourier(courier).assertThat().statusCode(201);
        createdCourier = courier;

        // пробуем создать такого же
        ValidatableResponse response = courierSteps.createCourier(courier);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");

        assertEquals(409, statusCode, "Код ответа должен быть 409");
        assertEquals("Этот логин уже используется", message, "Неверное сообщение об ошибке");

        // Получаем ID для удаления
        ValidatableResponse loginResponse = courierSteps.loginCourier(
                new CourierCredentials(courier.getLogin(), courier.getPassword()));
        createdCourierId = loginResponse.extract().path("id");
    }

    @Test
    @DisplayName("Создание курьера без поля login")
    @Description("Проверка, что запрос без login возвращает ошибку 400 с сообщением")
    @TmsLink("COURIER-003")
    public void createCourierWithoutLogin() {
        Courier courier = new Courier(null, "password123", "Иван");

        ValidatableResponse response = courierSteps.createCourier(courier);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");

        assertEquals(400, statusCode);
        assertEquals("Недостаточно данных для создания учетной записи", message);
    }

    @Test
    @DisplayName("Создание курьера без поля password")
    @Description("Проверка, что запрос без password возвращает ошибку 400 с сообщением")
    @TmsLink("COURIER-004")
    public void createCourierWithoutPassword() {
        Courier courier = new Courier("login_" + System.currentTimeMillis(), null, "Иван");

        ValidatableResponse response = courierSteps.createCourier(courier);
        int statusCode = response.extract().statusCode();
        String message = response.extract().path("message");

        assertEquals(400, statusCode);
        assertEquals("Недостаточно данных для создания учетной записи", message);
    }

    @Test
    @DisplayName("Создание курьера без поля firstName")
    @Description("Проверка, что запрос без firstName успешен (поле необязательное)")
    @TmsLink("COURIER-005")
    public void createCourierWithoutFirstName() {
        String uniqueLogin = "courier_no_firstname_" + System.currentTimeMillis();
        Courier courier = new Courier(uniqueLogin, "password123", null);

        ValidatableResponse response = courierSteps.createCourier(courier);
        int statusCode = response.extract().statusCode();
        boolean isOk = response.extract().path("ok");

        assertEquals(201, statusCode, "Код ответа должен быть 201");
        assertTrue(isOk, "Поле ok должно быть true");

        createdCourier = courier;
        ValidatableResponse loginResponse = courierSteps.loginCourier(
                new CourierCredentials(courier.getLogin(), courier.getPassword()));
        createdCourierId = loginResponse.extract().path("id");
    }
}