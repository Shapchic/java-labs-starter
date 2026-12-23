package edu.course.lab08;

import java.util.Objects;

public class ArrayStats {

    private final double sum;
    private final double average;

    //Создает объект статистики с суммой и средним значением.
    public ArrayStats(double sum, double average) {
        this.sum = sum;
        this.average = average;
    }

    //Возвращает сумму элементов массива.
    public double getSum() {
        return sum;
    }

    //Возвращает среднее арифметическое элементов массива.
    public double getAverage() {
        return average;
    }

    //Сравнивает два объекта статистики по сумме и среднему значению.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ArrayStats that = (ArrayStats) o;
        return Double.compare(sum, that.sum) == 0
                && Double.compare(average, that.average) == 0;
    }

    //Вычисляет хеш-код объекта.
    @Override
    public int hashCode() {
        return Objects.hash(sum, average);
    }

    //Возвращает строковое представление статистики.
    @Override
    public String toString() {
        return "ArrayStats{" +
                "sum=" + sum +
                ", average=" + average +
                '}';
    }
}
