Вот готовый DataAnalyticsTest.java со всеми нужными импортами и двумя добавленными тестами в конце (проверка HashMap и ошибка при повторном использовании стрима). Можешь просто полностью скопировать и заменить файл:
package edu.course.lab07;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Тестирование аналитики DataAnalytics на базе Stream API")
class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    //Создает набор тестовых наблюдений с разными статусами и метками.
    private List<DataSample> createSamples() {
        List<DataSample> samples = new ArrayList<>();
        samples.add(new DataSample("S-03", "Cat", "camera-1", 64, SampleStatus.READY));
        samples.add(new DataSample("S-01", "dog", "lidar-1", 32, SampleStatus.RAW));
        samples.add(new DataSample("S-02", "cat", "camera-2", 32, SampleStatus.READY));
        samples.add(new DataSample("S-04", "car", "radar-1", 128, SampleStatus.PROCESSED));
        samples.add(new DataSample("S-05", "dog", "lidar-2", 16, SampleStatus.RAW));
        return samples;
    }

    //Проверяет, что все методы корректно работают на пустом списке.
    @Test
    @DisplayName("Пустой список: пустые результаты и пустой Optional")
    void shouldHandleEmptyList() {
        List<DataSample> empty = new ArrayList<>();

        assertTrue(analytics.filterByStatus(empty, SampleStatus.READY).isEmpty());
        assertTrue(analytics.getNormalizedSortedLabels(empty).isEmpty());
        assertTrue(analytics.countByLabel(empty).isEmpty());
        assertTrue(analytics.findMaxFeatureSample(empty).isEmpty());
        assertTrue(analytics.sortByFeatureCountAndId(empty).isEmpty());
        assertTrue(analytics.averageFeatureCountByLabel(empty).isEmpty());
    }

    //Проверяет работу методов на списке из одного элемента.
    @Test
    @DisplayName("Один элемент: корректная работа всех методов")
    void shouldHandleSingleElement() {
        DataSample single = new DataSample("S-01", "Bird", "camera-1", 40, SampleStatus.READY);
        List<DataSample> samples = List.of(single);

        assertEquals(List.of(single), analytics.filterByStatus(samples, SampleStatus.READY));
        assertTrue(analytics.filterByStatus(samples, SampleStatus.RAW).isEmpty());
        assertEquals(List.of("bird"), analytics.getNormalizedSortedLabels(samples));
        assertEquals(Map.of("Bird", 1L), analytics.countByLabel(samples));

        Optional<DataSample> maxSample = analytics.findMaxFeatureSample(samples);
        assertTrue(maxSample.isPresent());
        assertEquals(single, maxSample.get());

        assertEquals(List.of(single), analytics.sortByFeatureCountAndId(samples));
        assertEquals(Map.of("Bird", 40.0), analytics.averageFeatureCountByLabel(samples));
    }

    //Проверяет фильтрацию по статусу на нескольких статусах.
    @Test
    @DisplayName("Фильтрация по статусу возвращает только подходящие элементы")
    void shouldFilterByStatus() {
        List<DataSample> samples = createSamples();

        List<DataSample> ready = analytics.filterByStatus(samples, SampleStatus.READY);

        assertEquals(2, ready.size());
        assertEquals("S-03", ready.get(0).getId());
        assertEquals("S-02", ready.get(1).getId());
    }

    //Проверяет нормализацию меток и сортировку по алфавиту.
    @Test
    @DisplayName("Нормализованные и отсортированные метки")
    void shouldReturnNormalizedSortedLabels() {
        List<DataSample> samples = createSamples();

        List<String> labels = analytics.getNormalizedSortedLabels(samples);

        assertEquals(List.of("car", "cat", "dog"), labels);
    }

    //Проверяет группировку и подсчет объектов по меткам.
    @Test
    @DisplayName("Подсчет количества объектов по группам")
    void shouldCountByLabel() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam", 10, SampleStatus.READY),
                new DataSample("S-2", "dog", "cam", 20, SampleStatus.RAW),
                new DataSample("S-3", "cat", "cam", 30, SampleStatus.READY)
        );

        Map<String, Long> counts = analytics.countByLabel(samples);

        assertEquals(2L, counts.get("cat"));
        assertEquals(1L, counts.get("dog"));
        assertEquals(2, counts.size());
    }

    //Проверяет поиск максимума и оба случая Optional.
    @Test
    @DisplayName("Поиск максимального элемента через Optional")
    void shouldFindMaxFeatureSample() {
        List<DataSample> samples = createSamples();

        Optional<DataSample> maxSample = analytics.findMaxFeatureSample(samples);
        Optional<DataSample> emptyMax = analytics.findMaxFeatureSample(List.of());

        assertTrue(maxSample.isPresent());
        assertEquals("S-04", maxSample.get().getId());
        assertEquals(128, maxSample.get().getFeatureCount());
        assertTrue(emptyMax.isEmpty());
    }

    //Проверяет сортировку по двум ключам, когда основной ключ совпадает.
    @Test
    @DisplayName("Сортировка по двум ключам при равном основном ключе")
    void shouldSortByFeatureCountAndIdWhenFeatureCountsAreEqual() {
        List<DataSample> samples = List.of(
                new DataSample("S-10", "cat", "cam", 32, SampleStatus.READY),
                new DataSample("S-02", "dog", "cam", 32, SampleStatus.RAW),
                new DataSample("S-05", "car", "cam", 16, SampleStatus.PROCESSED)
        );

        List<DataSample> sorted = analytics.sortByFeatureCountAndId(samples);

        assertEquals("S-05", sorted.get(0).getId());
        assertEquals("S-02", sorted.get(1).getId());
        assertEquals("S-10", sorted.get(2).getId());
    }

    //Проверяет, что входной список не изменяется после работы аналитики.
    @Test
    @DisplayName("Исходный список не меняется после вызовов методов")
    void shouldNotMutateInputList() {
        List<DataSample> original = createSamples();
        List<DataSample> copy = new ArrayList<>(original);

        analytics.filterByStatus(original, SampleStatus.READY);
        analytics.getNormalizedSortedLabels(original);
        analytics.countByLabel(original);
        analytics.findMaxFeatureSample(original);
        analytics.sortByFeatureCountAndId(original);
        analytics.averageFeatureCountByLabel(original);

        assertEquals(copy, original);
    }

    //Проверяет вычисление среднего числа признаков по группам.
    @Test
    @DisplayName("Дополнительная часть: среднее число признаков по меткам")
    void shouldCalculateAverageFeatureCountByLabel() {
        List<DataSample> samples = List.of(
                new DataSample("S-1", "cat", "cam", 10, SampleStatus.READY),
                new DataSample("S-2", "cat", "cam", 30, SampleStatus.RAW),
                new DataSample("S-3", "dog", "cam", 25, SampleStatus.READY)
        );

        Map<String, Double> averages = analytics.averageFeatureCountByLabel(samples);

        assertEquals(20.0, averages.get("cat"), 0.0001);
        assertEquals(25.0, averages.get("dog"), 0.0001);
    }


    @Test
    @DisplayName("groupingBy возвращает HashMap по умолчанию")
    void shouldReturnHashMapFromGroupingBy() {
        List<DataSample> samples = createSamples();

        Map<String, Long> counts = analytics.countByLabel(samples);
        Map<String, Double> averages = analytics.averageFeatureCountByLabel(samples);

        assertInstanceOf(HashMap.class, counts);
        assertInstanceOf(HashMap.class, averages);
    }


    @Test
    @DisplayName("Повторное использование стрима вызывает IllegalStateException")
    void shouldThrowWhenStreamIsReused() {
        Stream<DataSample> stream = createSamples().stream();

        long count = stream.count();
        assertEquals(5, count);

        assertThrows(IllegalStateException.class, stream::toList);
    }
}

