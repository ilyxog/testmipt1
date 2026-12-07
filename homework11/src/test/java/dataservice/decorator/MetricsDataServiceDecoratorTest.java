package dataservice.decorator;

import dataservice.core.InMemoryDataService;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MetricsDataServiceDecoratorTest {
    @Test
    void recordsOperationNamesAndElapsedTimes() {
        long[] times = {10, 25, 30, 42, 50, 79};
        AtomicInteger timeIndex = new AtomicInteger();
        List<String> metrics = new ArrayList<>();
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(
                new InMemoryDataService(),
                () -> times[timeIndex.getAndIncrement()],
                (operation, elapsed) -> metrics.add(operation + ":" + elapsed)
        );

        service.findDataByKey("missing");
        service.saveData("key", "value");
        service.deleteData("key");

        assertEquals(List.of("find:15", "save:12", "delete:29"), metrics);
        assertEquals(6, timeIndex.get());
    }

    @Test
    void recordsMetricAndPreservesDelegateException() {
        RuntimeException failure = new IllegalStateException("failure");
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        delegate.findFailure = failure;
        List<String> metrics = new ArrayList<>();
        AtomicInteger timeIndex = new AtomicInteger();
        long[] times = {100, 145};
        MetricsDataServiceDecorator service = new MetricsDataServiceDecorator(
                delegate,
                () -> times[timeIndex.getAndIncrement()],
                (operation, elapsed) -> metrics.add(operation + ":" + elapsed)
        );

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.findDataByKey("key")));

        assertEquals(List.of("find:45"), metrics);
        assertEquals(2, timeIndex.get());
    }

    @Test
    void rejectsNullDependencies() {
        assertThrows(NullPointerException.class, () ->
                new MetricsDataServiceDecorator(new InMemoryDataService(), null, (op, time) -> { }));
        assertThrows(NullPointerException.class, () ->
                new MetricsDataServiceDecorator(new InMemoryDataService(), () -> 0L, null));
    }
}
