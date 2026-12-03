package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Дополнительная часть: обобщенный репозиторий Repository<ID, T>")
class RepositoryTest {

    @Test
    @DisplayName("Сохранение порядка вставки в LinkedHashMap для DataSample")
    void shouldPreserveInsertionOrderForDataSamples() {
        Repository<String, DataSample> repository = new Repository<>();
        DataSample s1 = new DataSample("S-10", "cat", "cam-1", 16, SampleStatus.RAW);
        DataSample s2 = new DataSample("S-02", "dog", "cam-2", 32, SampleStatus.READY);
        DataSample s3 = new DataSample("S-05", "bird", "cam-1", 8, SampleStatus.PROCESSED);

        repository.put(s1.getId(), s1);
        repository.put(s2.getId(), s2);
        repository.put(s3.getId(), s3);

        assertEquals(3, repository.size());
        assertFalse(repository.isEmpty());
        assertTrue(repository.containsKey("S-02"));
        assertEquals(s2, repository.get("S-02"));
        assertEquals(List.of(s1, s2, s3), repository.findAll());
        assertEquals(List.of("S-10", "S-02", "S-05"), new ArrayList<>(repository.getAll().keySet()));
    }

    @Test
    @DisplayName("Обновление, удаление и очистка записей для Repository<Integer, String>")
    void shouldSupportUpdateRemoveAndClearWithIntegerKeys() {
        Repository<Integer, String> repository = new Repository<>(8);

        assertNull(repository.put(1, "alpha"));
        assertEquals("alpha", repository.put(1, "alpha-updated"));
        repository.put(2, "beta");

        assertEquals("alpha-updated", repository.get(1));
        assertEquals("beta", repository.remove(2));
        assertFalse(repository.containsKey(2));
        assertEquals(1, repository.size());

        repository.clear();
        assertTrue(repository.isEmpty());
        assertEquals(0, repository.size());
    }

    @Test
    @DisplayName("Запрет null-ключа и null-значения в Repository")
    void shouldRejectNullKeyAndValue() {
        Repository<String, String> repository = new Repository<>();

        assertThrows(IllegalArgumentException.class, () -> repository.put(null, "value"));
        assertThrows(IllegalArgumentException.class, () -> repository.put("key", null));
    }

    @Test
    @DisplayName("Защита представления getAll от внешней модификации")
    void shouldReturnUnmodifiableMapView() {
        Repository<String, String> repository = new Repository<>();
        repository.put("k1", "v1");

        Map<String, String> view = repository.getAll();
        assertThrows(UnsupportedOperationException.class, () -> view.put("k2", "v2"));
    }
}
