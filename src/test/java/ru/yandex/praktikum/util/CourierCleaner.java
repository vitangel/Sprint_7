package ru.yandex.praktikum.util;

import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.model.Courier;
import ru.yandex.praktikum.model.CourierCredentials;
import ru.yandex.praktikum.steps.CourierSteps;

public class CourierCleaner {
    private static CourierSteps courierSteps = new CourierSteps();

    public static void deleteCourierIfExists(Courier courier, int courierId) {
        if (courierId != 0) {
            // Пытаемся удалить по известному ID
            ValidatableResponse response = courierSteps.deleteCourier(courierId);
            int statusCode = response.extract().statusCode();
            if (statusCode == 200) {
                // успешно удалён
            } else if (statusCode == 404) {
                // курьер уже не существует — ничего не делаем
            } else {
                // другая ошибка — можно залогировать
            }
        } else if (courier != null) {
            // Пытаемся залогиниться и получить ID
            ValidatableResponse loginResponse = courierSteps.loginCourier(
                    new CourierCredentials(courier.getLogin(), courier.getPassword()));
            if (loginResponse.extract().statusCode() == 200) {
                int id = loginResponse.extract().path("id");
                courierSteps.deleteCourier(id).assertThat().statusCode(200);
            }
        }
    }
}