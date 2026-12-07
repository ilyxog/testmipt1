package dataservice.cache;

import dataservice.core.InMemoryDataService;
import dataservice.support.RecordingDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CachingDataServiceDecoratorTest {
    @Test
    void secondSearchUsesValueCachedByFirstSearch() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("key", "value");
        RecordingDataService delegate = new RecordingDataService(storage);
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.presentResultsOnly()
        );

        assertEquals(Optional.of("value"), service.findDataByKey("key"));
        assertEquals(Optional.of("value"), service.findDataByKey("key"));

        assertEquals(1, delegate.findCalls);
    }

    @Test
    void presentResultsOnlyDoesNotCacheEmptyResults() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.presentResultsOnly()
        );

        assertEquals(Optional.empty(), service.findDataByKey("missing"));
        assertEquals(Optional.empty(), service.findDataByKey("missing"));

        assertEquals(2, delegate.findCalls);
    }

    @Test
    void allResultsCachesEmptyResults() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.allResults()
        );

        assertEquals(Optional.empty(), service.findDataByKey("missing"));
        assertEquals(Optional.empty(), service.findDataByKey("missing"));

        assertEquals(1, delegate.findCalls);
    }

    @Test
    void saveUpdatesCacheAndDeleteInvalidatesIt() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.allResults()
        );

        service.findDataByKey("key");
        service.saveData("key", "value");
        assertEquals(Optional.of("value"), service.findDataByKey("key"));
        assertEquals(1, delegate.findCalls);

        assertTrue(service.deleteData("key"));
        assertEquals(Optional.empty(), service.findDataByKey("key"));
        assertEquals(2, delegate.findCalls);
        assertEquals(1, delegate.deleteCalls);
    }

    @Test
    void failedSaveDoesNotChangeCachedValue() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        delegate.saveDirectly("key", "old");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.allResults()
        );
        assertEquals(Optional.of("old"), service.findDataByKey("key"));
        RuntimeException failure = new IllegalStateException("save failed");
        delegate.saveFailure = failure;

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.saveData("key", "new")));
        assertEquals(Optional.of("old"), service.findDataByKey("key"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void failedDeleteDoesNotInvalidateCache() {
        RecordingDataService delegate = new RecordingDataService(new InMemoryDataService());
        delegate.saveDirectly("key", "old");
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.allResults()
        );
        assertEquals(Optional.of("old"), service.findDataByKey("key"));
        RuntimeException failure = new IllegalStateException("delete failed");
        delegate.deleteFailure = failure;

        assertSame(failure, assertThrows(RuntimeException.class, () -> service.deleteData("key")));
        assertEquals(Optional.of("old"), service.findDataByKey("key"));
        assertEquals(1, delegate.findCalls);
    }

    @Test
    void rejectsNullOptionalReturnedByDelegate() {
        dataservice.api.DataService delegate = new dataservice.api.DataService() {
            @Override
            public Optional<String> findDataByKey(String key) {
                return null;
            }

            @Override
            public void saveData(String key, String data) {
            }

            @Override
            public boolean deleteData(String key) {
                return false;
            }
        };
        CachingDataServiceDecorator service = new CachingDataServiceDecorator(
                delegate,
                CachePolicies.allResults()
        );

        assertThrows(NullPointerException.class, () -> service.findDataByKey("key"));
    }

    @Test
    void rejectsNullPolicy() {
        assertThrows(NullPointerException.class, () ->
                new CachingDataServiceDecorator(new InMemoryDataService(), null));
    }
}
