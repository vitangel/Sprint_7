package ru.yandex.praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.client.OrderClient;
import ru.yandex.praktikum.model.Order;

public class OrderSteps {
    private OrderClient orderClient = new OrderClient();

    @Step("Создание заказа: firstName {order.firstName}, цвет {order.color}")
    public ValidatableResponse createOrder(Order order) {
        return orderClient.create(order);
    }

    @Step("Получение списка заказов")
    public ValidatableResponse getOrders() {
        return orderClient.getOrders();
    }
}