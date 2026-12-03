package edu.course.lab06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Repository<ID, T> {

    private final Map<ID, T> storage;

    //Создает репозиторий на основе LinkedHashMap.
    public Repository() {
        this.storage = new LinkedHashMap<>();
    }

    //Создает репозиторий с указанной начальной емкостью.
    public Repository(int initialCapacity) {
        this.storage = new LinkedHashMap<>(initialCapacity);
    }

    //Добавляет или заменяет элемент по ключу.
    public T put(ID id, T value) {
        if (id == null) {
            throw new IllegalArgumentException("Идентификатор не может быть null");
        }
        if (value == null) {
            throw new IllegalArgumentException("Сохраняемое значение не может быть null");
        }
        return storage.put(id, value);
    }

    //Возвращает элемент по ключу или null, если ключ не найден.
    public T get(ID id) {
        return storage.get(id);
    }

    //Удаляет элемент по ключу и возвращает предыдущее значение.
    public T remove(ID id) {
        return storage.remove(id);
    }

    //Проверяет наличие ключа в репозитории.
    public boolean containsKey(ID id) {
        return storage.containsKey(id);
    }

    //Возвращает количество элементов в репозитории.
    public int size() {
        return storage.size();
    }

    //Проверяет, пуст ли репозиторий.
    public boolean isEmpty() {
        return storage.isEmpty();
    }

    //Очищает репозиторий.
    public void clear() {
        storage.clear();
    }

    //Возвращает неизменяемое представление всех записей в порядке добавления.
    public Map<ID, T> getAll() {
        return Collections.unmodifiableMap(storage);
    }

    //Возвращает новый неизменяемый список всех значений в порядке добавления.
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }
}
