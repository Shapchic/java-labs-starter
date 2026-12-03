package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Подготовительная часть: параметризованный контейнер Box<T>")
class BoxTest {

    @Test
    @DisplayName("Работа Box<String>: чтение и обновление строкового значения")
    void shouldStoreAndUpdateStringValue() {
        Box<String> stringBox = new Box<>("initial");
        //Некомпилируемая строка: Box<String> broken = new Box<>(42);
        assertEquals("initial", stringBox.get());

        stringBox.set("updated");
        assertEquals("updated", stringBox.get());
    }

    @Test
    @DisplayName("Работа Box<Integer>: чтение и обновление целочисленного значения")
    void shouldStoreAndUpdateIntegerValue() {
        Box<Integer> intBox = new Box<>(10);
        assertEquals(10, intBox.get());

        intBox.set(25);
        assertEquals(25, intBox.get());
    }

    @Test
    @DisplayName("Допустимость null при создании и обновлении Box<T>")
    void shouldAllowNullValue() {
        Box<String> nullableBox = new Box<>(null);
        assertNull(nullableBox.get());

        nullableBox.set("value");
        assertEquals("value", nullableBox.get());

        nullableBox.set(null);
        assertNull(nullableBox.get());
    }
}
