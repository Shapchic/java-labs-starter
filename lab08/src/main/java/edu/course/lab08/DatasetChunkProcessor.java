package edu.course.lab08;

public class DatasetChunkProcessor {

    //Вычисляет сумму и среднее для одной числовой части набора данных.
    public ArrayStats analyzeChunk(double[] chunk) {
        if (chunk == null || chunk.length == 0) {
            throw new IllegalArgumentException("Часть набора данных не может быть null или пустой");
        }

        double sum = 0.0;
        for (double value : chunk) {
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new IllegalArgumentException("Обнаружено некорректное числовое значение: " + value);
            }
            sum += value;
        }

        double average = sum / chunk.length;
        return new ArrayStats(sum, average);
    }
}
