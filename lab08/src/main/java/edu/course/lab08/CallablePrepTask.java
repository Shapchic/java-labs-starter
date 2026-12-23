package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CallablePrepTask {

    //Запускает три задачи Callable в пуле из двух потоков и возвращает список [10, 20, 30].
    public List<Integer> runThreeTasks() throws InterruptedException, ExecutionException {
        Callable<Integer> firstTask = () -> 10;
        Callable<Integer> secondTask = () -> 20;
        Callable<Integer> thirdTask = () -> 30;

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            futures.add(executor.submit(firstTask));
            futures.add(executor.submit(secondTask));
            futures.add(executor.submit(thirdTask));

            List<Integer> results = new ArrayList<>();
            for (Future<Integer> future : futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            executor.shutdown();
        }
    }
}
