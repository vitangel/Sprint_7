package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.praktikum.model.Order;
import ru.yandex.praktikum.steps.OrderSteps;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты на получение списка заказов")
public class OrderListTest {
    private OrderSteps orderSteps = new OrderSteps();

    @BeforeEach
    public void setUp() {
        // Создаём один заказ, чтобы список был непустым
        Order order = new Order(
                "Саске",
                "Учиха",
                "Коноха, 42",
                4,
                "+7 800 123 45 67",
                3,
                "2025-07-07",
                "Наруто, догони меня",
                List.of("BLACK")
        );
        orderSteps.createOrder(order);
    }


    @Test
    @DisplayName("Получение списка заказов")
    @Description("Проверка, что запрос GET /api/v1/orders возвращает список заказов и пагинацию")
    @TmsLink("ORDER-LIST-001")
    public void getOrdersList() {
        ValidatableResponse response = orderSteps.getOrders();
        int statusCode = response.extract().statusCode();

        assertEquals(200, statusCode, "Код ответа должен быть 200");

        Map<String, Object> responseBody = response.extract().body().jsonPath().get();

        assertTrue(responseBody.containsKey("orders"), "Ответ должен содержать поле orders");
        assertTrue(responseBody.containsKey("pageInfo"), "Ответ должен содержать поле pageInfo");

        Object ordersObj = responseBody.get("orders");
        assertNotNull(ordersObj, "orders не должен быть null");
        assertTrue(ordersObj instanceof List, "orders должен быть списком");
        List<?> ordersList = (List<?>) ordersObj;
        assertFalse(ordersList.isEmpty(), "Список заказов не должен быть пустым");

        // Проверка структуры первого заказа
        Map<String, Object> firstOrder = (Map<String, Object>) ordersList.get(0);
        String[] expectedFields = {"id", "courierId", "firstName", "lastName", "address",
                "metroStation", "phone", "rentTime", "deliveryDate",
                "track", "color", "comment", "createdAt", "updatedAt", "status"};
        for (String field : expectedFields) {
            assertTrue(firstOrder.containsKey(field), "Заказ должен содержать поле " + field);
        }

        // Проверка структуры pageInfo
        Map<?, ?> pageInfo = (Map<?, ?>) responseBody.get("pageInfo");
        assertTrue(pageInfo.containsKey("page"), "pageInfo должен содержать page");
        assertTrue(pageInfo.containsKey("total"), "pageInfo должен содержать total");
        assertTrue(pageInfo.containsKey("limit"), "pageInfo должен содержать limit");
    }
}