package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    //Оставляет в новом списке только наблюдения с нужным статусом.
    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        if (samples == null || status == null) {
            throw new IllegalArgumentException("Список наблюдений и статус не могут быть null");
        }
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    //Возвращает отсортированный список уникальных меток в нижнем регистре.
    public List<String> getNormalizedSortedLabels(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        return samples.stream()
                .map(sample -> sample.getLabel().trim().toLowerCase())
                .distinct()
                .sorted()
                .toList();
    }

    //Считает количество наблюдений для каждой метки.
    public Map<String, Long> countByLabel(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getLabel, Collectors.counting()));
    }

    //Находит наблюдение с максимальным числом признаков и возвращает Optional.
    public Optional<DataSample> findMaxFeatureSample(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount));
    }

    //Возвращает новый список, отсортированный по числу признаков и затем по id.
    public List<DataSample> sortByFeatureCountAndId(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId))
                .toList();
    }

    //Дополнительная часть: считает среднее число признаков для каждой метки.
    public Map<String, Double> averageFeatureCountByLabel(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        return samples.stream()
                .collect(Collectors.groupingBy(
                        DataSample::getLabel,
                        Collectors.averagingInt(DataSample::getFeatureCount)
                ));
    }
}
