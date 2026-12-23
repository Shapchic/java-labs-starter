package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Учебный каркас: оба метода реализует студент в ЛР 8. */
public final class BatchProcessor<T, R> {

    //Последовательно обрабатывает все элементы списка и сохраняет результат или ошибку для каждого индекса.
    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        if (inputs == null || function == null) {
            throw new IllegalArgumentException("Входной список и функция не могут быть null");
        }

        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            T item = inputs.get(i);
            try {
                R value = function.apply(item);
                results.add(TaskResult.success(i, value));
            } catch (Exception e) {
                results.add(TaskResult.failure(i, e));
            }
        }
        return results;
    }

    //Конкурентно обрабатывает элементы через переданный executor и собирает результаты в исходном порядке.
    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        if (inputs == null || function == null || executor == null) {
            throw new IllegalArgumentException("Входной список, функция и executor не могут быть null");
        }
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Поток был прерван до начала обработки");
        }

        List<Future<TaskResult<R>>> futures = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            int index = i;
            T item = inputs.get(i);

            Callable<TaskResult<R>> task = () -> {
                try {
                    R value = function.apply(item);
                    return TaskResult.success(index, value);
                } catch (Exception e) {
                    return TaskResult.failure(index, e);
                }
            };
            futures.add(executor.submit(task));
        }

        List<TaskResult<R>> results = new ArrayList<>();
        for (int i = 0; i < futures.size(); i++) {
            Future<TaskResult<R>> future = futures.get(i);
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof Exception) {
                    results.add(TaskResult.failure(i, (Exception) cause));
                } else {
                    results.add(TaskResult.failure(i, new RuntimeException(cause)));
                }
            }
        }
        return results;
    }
}
