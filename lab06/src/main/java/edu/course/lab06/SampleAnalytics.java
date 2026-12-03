package edu.course.lab06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SampleAnalytics {

    //Подсчитывает количество наблюдений по каждому статусу.
    public Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        validateSamples(samples);

        Map<SampleStatus, Integer> counts = new EnumMap<>(SampleStatus.class);
        for (DataSample sample : samples) {
            SampleStatus status = sample.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    //Собирает множество уникальных источников данных с сохранением порядка первого появления.
    public Set<String> findUniqueSources(List<DataSample> samples) {
        validateSamples(samples);

        Set<String> sources = new LinkedHashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.getSource());
        }
        return Collections.unmodifiableSet(sources);
    }

    //Возвращает новый список наблюдений, отсортированный по числу признаков и идентификатору.
    public List<DataSample> sortByFeatureCountAndId(List<DataSample> samples) {
        validateSamples(samples);

        List<DataSample> sorted = new ArrayList<>(samples);
        sorted.sort(new Comparator<DataSample>() {
            //Сравнивает наблюдения сначала по числу признаков, затем по идентификатору.
            @Override
            public int compare(DataSample first, DataSample second) {
                int featureCompare = Integer.compare(first.getFeatureCount(), second.getFeatureCount());
                if (featureCompare != 0) {
                    return featureCompare;
                }
                return first.getId().compareTo(second.getId());
            }
        });
        return Collections.unmodifiableList(sorted);
    }

    //Проверяет, что список наблюдений и его элементы не равны null.
    private void validateSamples(List<DataSample> samples) {
        if (samples == null) {
            throw new IllegalArgumentException("Список наблюдений не может быть null");
        }
        for (DataSample sample : samples) {
            if (sample == null) {
                throw new IllegalArgumentException("Список наблюдений не должен содержать null");
            }
        }
    }
}
