package dataservice.integration;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.decorator.ValidationDataServiceDecorator;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataServiceChainTest {
    @Test
    void validSavePassesThroughTheWholeChain() {
        List<String> logs = new ArrayList<>();
        List<String> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        AtomicLong clock = new AtomicLong();

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(
                new CachingDataServiceDecorator(new InMemoryDataService(), CachePolicies.presentResultsOnly())
        );
        observable.addListener(events::add);
        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                () -> clock.getAndAdd(10),
                                (operation, elapsed) -> metrics.add(operation + ":" + elapsed)
                        ),
                        logs::add
                )
        );

        service.saveData("key", "value");

        assertEquals(List.of("save key=key"), logs);
        assertEquals(List.of("save:10"), metrics);
        assertEquals(List.of(new DataEvent(DataOperation.SAVED, "key", Optional.of("value"))), events);
    }

    @Test
    void invalidCallIsStoppedBeforeLoggingMetricsAndEvents() {
        List<String> logs = new ArrayList<>();
        List<String> metrics = new ArrayList<>();
        List<DataEvent> events = new ArrayList<>();
        AtomicLong clock = new AtomicLong();

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(
                new CachingDataServiceDecorator(new InMemoryDataService(), CachePolicies.presentResultsOnly())
        );
        observable.addListener(events::add);
        DataService service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(
                                observable,
                                () -> clock.getAndAdd(10),
                                (operation, elapsed) -> metrics.add(operation + ":" + elapsed)
                        ),
                        logs::add
                )
        );

        assertThrows(IllegalArgumentException.class, () -> service.saveData(" ", "value"));

        assertEquals(List.of(), logs);
        assertEquals(List.of(), metrics);
        assertEquals(List.of(), events);
    }

    @Test
    void deletionInvalidatesCacheAndPublishesEvent() {
        List<DataEvent> events = new ArrayList<>();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(
                new CachingDataServiceDecorator(new InMemoryDataService(), CachePolicies.allResults())
        );
        observable.addListener(events::add);
        DataService service = new ValidationDataServiceDecorator(observable);

        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"));
        assertTrue(service.deleteData("key"));

        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(List.of(
                new DataEvent(DataOperation.SAVED, "key", Optional.of("value")),
                new DataEvent(DataOperation.DELETED, "key", Optional.empty())
        ), events);
    }
}
