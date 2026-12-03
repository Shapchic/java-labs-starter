package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Обязательная часть 1: параметризованный стек Stack<T>")
class StackTest {

    @Test
    @DisplayName("Новый стек пуст и имеет нулевой размер")
    void shouldBeEmptyWhenCreated() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    @DisplayName("push, peek и pop соблюдают порядок LIFO для String")
    void shouldFollowLifoOrderForStrings() {
        Stack<String> stack = new Stack<>();

        stack.push("first");
        stack.push("second");
        stack.push("third");

        assertFalse(stack.isEmpty());
        assertEquals(3, stack.size());
        assertEquals("third", stack.peek());
        assertEquals(3, stack.size());

        assertEquals("third", stack.pop());
        assertEquals("second", stack.pop());
        assertEquals(1, stack.size());
        assertEquals("first", stack.peek());
        assertEquals("first", stack.pop());

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    @DisplayName("Stack<T> корректно работает с типом Integer")
    void shouldWorkWithIntegerType() {
        Stack<Integer> stack = new Stack<>();

        stack.push(100);
        stack.push(200);

        assertEquals(200, stack.peek());
        assertEquals(200, stack.pop());
        assertEquals(100, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    @DisplayName("Stack<T> корректно работает с доменным типом DataSample")
    void shouldWorkWithDataSampleType() {
        Stack<DataSample> stack = new Stack<>();
        DataSample first = new DataSample("S-1", "cat", "cam-1", 12, SampleStatus.RAW);
        DataSample second = new DataSample("S-2", "dog", "cam-2", 24, SampleStatus.READY);

        stack.push(first);
        stack.push(second);

        assertEquals(second, stack.peek());
        assertEquals(second, stack.pop());
        assertEquals(first, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    @DisplayName("Запрет добавления null в стек")
    void shouldRejectNullOnPush() {
        Stack<String> stack = new Stack<>();

        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }

    @Test
    @DisplayName("pop и peek на пустом стеке выбрасывают NoSuchElementException")
    void shouldThrowNoSuchElementExceptionWhenEmpty() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);

        stack.push("item");
        assertEquals("item", stack.pop());

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
    }
}
