package com.picktrick.service;

import com.picktrick.db.DeleteResult;
import com.picktrick.db.GetResult;
import com.picktrick.proto.Value;
import com.picktrick.repository.KvRepository;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

@Service
public class KvService {
    private final KvRepository repository;

    public KvService(KvRepository repository) {
        this.repository = repository;
    }

    public void put(String key, byte[] data) {
        checkKey(key);
        repository.put(key, data);
    }

    public GetResult get(String key) {
        checkKey(key);
        return repository.get(key);
    }

    public DeleteResult delete(String key) {
        checkKey(key);
        return repository.delete(key);
    }

    public void range(String keyStart, String keyEnd, Consumer<Value> consumer) {
        checkKey(keyStart);
        checkKey(keyEnd);

        if (keyStart.compareTo(keyEnd) >= 0) {
            throw new IllegalArgumentException("KeyStart must be less than keyEnd");
        }

        repository.range(keyStart, keyEnd, consumer);
    }

    public long count() {
        return repository.count();
    }

    private void checkKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Invalid key");
        }
    }
}
