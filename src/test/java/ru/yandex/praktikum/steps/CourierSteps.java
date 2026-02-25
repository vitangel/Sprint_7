package ru.yandex.praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.client.CourierClient;
import ru.yandex.praktikum.model.Courier;
import ru.yandex.praktikum.model.CourierCredentials;

public class CourierSteps {
    private CourierClient courierClient = new CourierClient();

    @Step("Создание курьера: {courier.login}")
    public ValidatableResponse createCourier(Courier courier) {
        return courierClient.create(courier);
    }

    @Step("Логин курьера: {credentials.login}")
    public ValidatableResponse loginCourier(CourierCredentials credentials) {
        return courierClient.login(credentials);
    }

    @Step("Удаление курьера с id: {courierId}")
    public ValidatableResponse deleteCourier(int courierId) {
        return courierClient.delete(courierId);
    }
}