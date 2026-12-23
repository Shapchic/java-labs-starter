package edu.course.lab08;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Тестирование BatchProcessor и обработки частей набора данных")
class BatchProcessorTest {

    private final DatasetChunkProcessor chunkProcessor = new DatasetChunkProcessor();

    //Проверяет работу последовательного и конкурентного методов на пустом списке.
    @Test
    @DisplayName("Пустой набор данных возвращает пустой список результатов")
    void shouldHandleEmptyInputs() throws Exception {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> empty = List.of();

        List<TaskResult<ArrayStats>> sequential = processor.processSequentially(empty, chunkProcessor::analyzeChunk);
        assertTrue(sequential.isEmpty());

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ArrayStats>> concurrent = processor.processConcurrently(
                    empty,
                    chunkProcessor::analyzeChunk,
                    executor
            );
            assertTrue(concurrent.isEmpty());
        } finally {
            executor.shutdown();
        }
    }

    //Проверяет успешную обработку нескольких числовых частей массива последовательно и конкурентно.
    @Test
    @DisplayName("Несколько успешных задач: сумма и среднее частей массива")
    void shouldProcessMultipleDatasetChunksSuccessfully() throws Exception {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{2.0, 4.0, 6.0},
                new double[]{10.0, 20.0},
                new double[]{5.0}
        );

        List<TaskResult<ArrayStats>> sequential = processor.processSequentially(chunks, chunkProcessor::analyzeChunk);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<TaskResult<ArrayStats>> concurrent;
        try {
            concurrent = processor.processConcurrently(chunks, chunkProcessor::analyzeChunk, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(3, sequential.size());
        assertEquals(3, concurrent.size());

        assertTrue(concurrent.get(0).isSuccess());
        assertEquals(0, concurrent.get(0).index());
        assertEquals(new ArrayStats(12.0, 4.0), concurrent.get(0).value());

        assertTrue(concurrent.get(1).isSuccess());
        assertEquals(1, concurrent.get(1).index());
        assertEquals(new ArrayStats(30.0, 15.0), concurrent.get(1).value());

        assertTrue(concurrent.get(2).isSuccess());
        assertEquals(2, concurrent.get(2).index());
        assertEquals(new ArrayStats(5.0, 5.0), concurrent.get(2).value());

        assertEquals(sequential.get(0).value(), concurrent.get(0).value());
        assertEquals(sequential.get(1).value(), concurrent.get(1).value());
        assertEquals(sequential.get(2).value(), concurrent.get(2).value());
    }

    //Проверяет сохранение порядка результатов, даже если вторая задача завершилась раньше первой.
    @Test
    @DisplayName("Сохранение порядка при разном времени завершения задач")
    void shouldPreserveInputOrderWhenTasksFinishOutOfOrder() throws Exception {
        BatchProcessor<String, String> processor = new BatchProcessor<>();
        CountDownLatch secondFinished = new CountDownLatch(1);
        List<String> inputs = List.of("first", "second");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<String>> results = processor.processConcurrently(inputs, item -> {
                if ("first".equals(item)) {
                    boolean released = secondFinished.await(5, TimeUnit.SECONDS);
                    if (!released) {
                        throw new IllegalStateException("Ожидание второй задачи истекло");
                    }
                    return "done-first";
                }
                secondFinished.countDown();
                return "done-second";
            }, executor);

            assertEquals(2, results.size());
            assertEquals(0, results.get(0).index());
            assertEquals("done-first", results.get(0).value());
            assertEquals(1, results.get(1).index());
            assertEquals("done-second", results.get(1).value());
        } finally {
            executor.shutdown();
        }
    }

    //Проверяет, что ошибка одной части не мешает получить результаты остальных частей.
    @Test
    @DisplayName("Одна ошибочная задача не удаляет успешные результаты остальных")
    void shouldKeepSuccessfulResultsWhenOneTaskFails() throws Exception {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(
                new double[]{1.0, 3.0},
                new double[]{},
                new double[]{10.0, 30.0}
        );

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<ArrayStats>> results = processor.processConcurrently(
                    chunks,
                    chunkProcessor::analyzeChunk,
                    executor
            );

            assertEquals(3, results.size());

            assertTrue(results.get(0).isSuccess());
            assertEquals(new ArrayStats(4.0, 2.0), results.get(0).value());
            assertNull(results.get(0).error());

            assertFalse(results.get(1).isSuccess());
            assertEquals(1, results.get(1).index());
            assertNull(results.get(1).value());
            assertNotNull(results.get(1).error());

            assertTrue(results.get(2).isSuccess());
            assertEquals(new ArrayStats(40.0, 20.0), results.get(2).value());
        } finally {
            executor.shutdown();
        }
    }

    //Проверяет, что входной список остается неизменным после последовательной и конкурентной обработки.
    @Test
    @DisplayName("Входной список не изменяется при обработке")
    void shouldNotMutateInputList() throws Exception {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        double[] first = {1.0, 2.0};
        double[] second = {3.0, 4.0};
        List<double[]> original = new ArrayList<>();
        original.add(first);
        original.add(second);
        List<double[]> copy = new ArrayList<>(original);

        processor.processSequentially(original, chunkProcessor::analyzeChunk);

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            processor.processConcurrently(original, chunkProcessor::analyzeChunk, executor);
        } finally {
            executor.shutdown();
        }

        assertEquals(copy, original);
    }

    //Проверяет, что BatchProcessor не закрывает чужой executor, а закрывает его сам вызывающий код.
    @Test
    @DisplayName("Вызывающий код владеет executor и завершает его в finally")
    void shouldNotShutdownCallerExecutorAndCallerMustShutdownIt() throws Exception {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(new double[]{4.0, 6.0});
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            processor.processConcurrently(chunks, chunkProcessor::analyzeChunk, executor);
            assertFalse(executor.isShutdown());
        } finally {
            executor.shutdown();
        }

        assertTrue(executor.isShutdown());
    }

    //Проверяет, что InterruptedException не подавляется внутри processConcurrently.
    @Test
    @DisplayName("Прерывание потока пробрасывается как InterruptedException")
    void shouldPropagateInterruptedException() {
        BatchProcessor<double[], ArrayStats> processor = new BatchProcessor<>();
        List<double[]> chunks = List.of(new double[]{1.0, 2.0});
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Thread.currentThread().interrupt();
            assertThrows(InterruptedException.class, () ->
                    processor.processConcurrently(chunks, chunkProcessor::analyzeChunk, executor)
            );
        } finally {
            Thread.interrupted();
            executor.shutdown();
        }
    }
}
