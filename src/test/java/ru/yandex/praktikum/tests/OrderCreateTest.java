package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.TmsLink;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.praktikum.model.Order;
import ru.yandex.praktikum.steps.OrderSteps;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты на создание заказа")
public class OrderCreateTest {
    private OrderSteps orderSteps = new OrderSteps();

    @AfterEach
    public void tearDown() {

    }

    private static Stream<Arguments> provideColors() {
        return Stream.of(
                Arguments.of("Только BLACK", List.of("BLACK")),
                Arguments.of("Только GREY", List.of("GREY")),
                Arguments.of("Оба цвета", List.of("BLACK", "GREY")),
                Arguments.of("Пустой список (цвет не указан)", List.of()),
                Arguments.of("Поле color отсутствует", null)
        );
    }

    @ParameterizedTest(name = "Создание заказа. {0}")
    @MethodSource("provideColors")
    @DisplayName("Создание заказа с разными вариантами цвета")
    @Description("Проверка, что заказ создаётся с любым набором цветов, возвращается track")
    @TmsLink("ORDER-001")
    public void createOrderWithDifferentColors(String testName, List<String> colors) {
        Order order = new Order(
                "Наруто",
                "Узумаки",
                "Коноха, 142",
                4,
                "+7 800 355 35 35",
                5,
                "2025-06-06",
                "Саске, вернись в Коноху",
                colors
        );

        ValidatableResponse response = orderSteps.createOrder(order);
        int statusCode = response.extract().statusCode();
        Integer track = response.extract().path("track");

        assertEquals(201, statusCode, "Код ответа должен быть 201");
        assertNotNull(track, "Track не должен быть null");
        assertTrue(track > 0, "Track должен быть положительным числом");
    }
}