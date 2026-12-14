package edu.course.lab07;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Подготовительная часть: обработка списка строк через Stream API")
class StringStreamTaskTest {

    private final StringStreamTask task = new StringStreamTask();

    //Проверяет фильтрацию, перевод в верхний регистр, сортировку и неизменность исходного списка.
    @Test
    @DisplayName("Преобразование списка строк без изменения исходного списка")
    void shouldProcessStringsAndKeepOriginalUnchanged() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(words);

        List<String> result = task.processStrings(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, words);
    }

    //Проверяет работу метода на пустом списке.
    @Test
    @DisplayName("Пустой список возвращает пустой результат")
    void shouldReturnEmptyListForEmptyInput() {
        List<String> words = new ArrayList<>();

        List<String> result = task.processStrings(words);

        assertTrue(result.isEmpty());
    }
}
