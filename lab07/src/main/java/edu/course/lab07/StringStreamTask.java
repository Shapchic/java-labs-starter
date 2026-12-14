package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

public class StringStreamTask {

    //Убирает пустые строки, переводит текст в верхний регистр и сортирует по длине и алфавиту.
    public List<String> processStrings(List<String> words) {
        if (words == null) {
            throw new IllegalArgumentException("Список строк не может быть null");
        }
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}
