package edu.course.lab08;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Подготовительная часть: три Callable и FixedThreadPool")
class CallablePrepTaskTest {

    //Проверяет, что три задачи Callable возвращают [10, 20, 30] в порядке отправки.
    @Test
    @DisplayName("Сбор результатов [10, 20, 30] в порядке отправки задач")
    void shouldCollectResultsInSubmissionOrder() throws Exception {
        CallablePrepTask prepTask = new CallablePrepTask();

        List<Integer> results = prepTask.runThreeTasks();

        assertEquals(List.of(10, 20, 30), results);
    }
}
