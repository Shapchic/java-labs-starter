package edu.course.lab06;

import java.util.ArrayList;
import java.util.NoSuchElementException;

public final class Stack<T> {

    private final ArrayList<T> elements;

    //Создает пустой стек на основе ArrayList.
    public Stack() {
        this.elements = new ArrayList<>();
    }

    //Помещает элемент на вершину стека.
    public void push(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Значение элемента стека не может быть null");
        }
        elements.add(value);
    }

    //Удаляет и возвращает элемент с вершины стека.
    public T pop() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Невозможно извлечь элемент: стек пуст");
        }
        return elements.remove(elements.size() - 1);
    }

    //Возвращает элемент с вершины стека без удаления.
    public T peek() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Невозможно просмотреть вершину: стек пуст");
        }
        return elements.get(elements.size() - 1);
    }

    //Возвращает текущее количество элементов в стеке.
    public int size() {
        return elements.size();
    }

    //Проверяет, пуст ли стек.
    public boolean isEmpty() {
        return elements.isEmpty();
    }
}
