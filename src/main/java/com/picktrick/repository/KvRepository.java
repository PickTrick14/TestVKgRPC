package com.picktrick.repository;

import com.picktrick.db.DeleteResult;
import com.picktrick.db.GetResult;
import com.picktrick.proto.Value;

import java.util.function.Consumer;

public interface KvRepository {
    void put(String key, byte[] data);

    GetResult get(String key);

    DeleteResult delete(String key);

    void range(String keyStart, String keyEnd, Consumer<Value> consumer);

    long count();
}
