package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Обязательная часть 2: аналитика наблюдений DataSample через стандартные коллекции")
class SampleAnalyticsTest {

    private final SampleAnalytics analytics = new SampleAnalytics();

    //Создает тестовый набор наблюдений.
    private List<DataSample> createSampleList() {
        List<DataSample> samples = new ArrayList<>();
        samples.add(new DataSample("S-03", "cat", "camera-1", 64, SampleStatus.READY));
        samples.add(new DataSample("S-01", "dog", "lidar-1", 32, SampleStatus.RAW));
        samples.add(new DataSample("S-02", "bird", "camera-1", 32, SampleStatus.READY));
        samples.add(new DataSample("S-04", "car", "radar-2", 128, SampleStatus.PROCESSED));
        samples.add(new DataSample("S-05", "tree", "lidar-1", 16, SampleStatus.RAW));
        return samples;
    }

    @Test
    @DisplayName("Группировка наблюдений по статусам через Map")
    void shouldCountSamplesByStatus() {
        List<DataSample> samples = createSampleList();

        Map<SampleStatus, Integer> counts = analytics.countByStatus(samples);

        assertEquals(2, counts.get(SampleStatus.RAW));
        assertEquals(1, counts.get(SampleStatus.PROCESSED));
        assertEquals(2, counts.get(SampleStatus.READY));
        assertNull(counts.get(SampleStatus.REJECTED));
        assertEquals(3, counts.size());
    }

    @Test
    @DisplayName("Поиск уникальных источников через Set без дубликатов")
    void shouldFindUniqueSourcesPreservingInsertionOrder() {
        List<DataSample> samples = createSampleList();

        Set<String> sources = analytics.findUniqueSources(samples);

        assertEquals(Set.of("camera-1", "lidar-1", "radar-2"), sources);
        assertEquals(List.of("camera-1", "lidar-1", "radar-2"), new ArrayList<>(sources));
    }

    @Test
    @DisplayName("Сортировка по featureCount и id возвращает новый список и не меняет исходный")
    void shouldSortByFeatureCountAndIdWithoutMutatingInput() {
        List<DataSample> original = createSampleList();
        List<DataSample> snapshot = new ArrayList<>(original);

        List<DataSample> sorted = analytics.sortByFeatureCountAndId(original);

        assertEquals(snapshot, original, "Исходный список не должен изменяться");
        assertEquals(
                List.of("S-05", "S-01", "S-02", "S-03", "S-04"),
                List.of(
                        sorted.get(0).getId(),
                        sorted.get(1).getId(),
                        sorted.get(2).getId(),
                        sorted.get(3).getId(),
                        sorted.get(4).getId()
                )
        );
    }

    @Test
    @DisplayName("Граничный случай сортировки: большие числа признаков без переполнения вычитания")
    void shouldSortLargeFeatureCountsWithoutOverflow() {
        List<DataSample> samples = List.of(
                new DataSample("S-2", "a", "src", Integer.MAX_VALUE, SampleStatus.READY),
                new DataSample("S-1", "b", "src", 0, SampleStatus.RAW)
        );

        List<DataSample> sorted = analytics.sortByFeatureCountAndId(samples);

        assertEquals("S-1", sorted.get(0).getId());
        assertEquals("S-2", sorted.get(1).getId());
    }

    @Test
    @DisplayName("Обработка пустого списка во всех аналитических методах")
    void shouldHandleEmptyList() {
        List<DataSample> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.findUniqueSources(empty).isEmpty());
        assertTrue(analytics.sortByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    @DisplayName("Отклонение null-списка и null-элементов")
    void shouldRejectNullListAndNullElements() {
        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.findUniqueSources(null));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndId(null));

        List<DataSample> withNull = new ArrayList<>();
        withNull.add(new DataSample("S-1", "cat", "cam", 10, SampleStatus.RAW));
        withNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> analytics.countByStatus(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.findUniqueSources(withNull));
        assertThrows(IllegalArgumentException.class, () -> analytics.sortByFeatureCountAndId(withNull));
    }
}
