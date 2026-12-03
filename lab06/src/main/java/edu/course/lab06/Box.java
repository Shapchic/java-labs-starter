package edu.course.lab06;

public class Box<T> {

    private T value;

    //Создает контейнер с начальным значением.
    public Box(T value) {
        this.value = value;
    }

    //Возвращает хранимое значение.
    public T get() {
        return value;
    }

    //Обновляет хранимое значение.
    public void set(T value) {
        this.value = value;
    }
}
