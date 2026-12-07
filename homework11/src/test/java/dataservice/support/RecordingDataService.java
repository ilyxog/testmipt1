package dataservice.support;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public final class RecordingDataService implements DataService {
    private final DataService delegate;

    public int findCalls;
    public int saveCalls;
    public int deleteCalls;
    public RuntimeException findFailure;
    public RuntimeException saveFailure;
    public RuntimeException deleteFailure;

    public RecordingDataService(DataService delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    public void saveDirectly(String key, String data) {
        delegate.saveData(key, data);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        findCalls++;
        if (findFailure != null) {
            throw findFailure;
        }
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        saveCalls++;
        if (saveFailure != null) {
            throw saveFailure;
        }
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        deleteCalls++;
        if (deleteFailure != null) {
            throw deleteFailure;
        }
        return delegate.deleteData(key);
    }
}
