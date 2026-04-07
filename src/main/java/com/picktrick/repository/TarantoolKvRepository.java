package com.picktrick.repository;

import com.picktrick.db.DeleteResult;
import com.picktrick.db.GetResult;
import com.picktrick.db.KvValue;
import com.picktrick.mapper.ProtoResponseMapper;
import com.picktrick.proto.Value;
import io.tarantool.client.box.TarantoolBoxClient;
import io.tarantool.client.box.TarantoolBoxSpace;
import io.tarantool.client.box.options.SelectOptions;
import io.tarantool.client.operation.Operations;
import io.tarantool.core.protocol.BoxIterator;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

@Repository
public class TarantoolKvRepository implements KvRepository {

    private static final String SPACE = "KV";
    private static final int KEY_INDEX = 0;
    private static final int VALUE_INDEX = 1;
    private static final int BATCH_SIZE = 256;

    private final TarantoolBoxClient client;
    private final TarantoolBoxSpace space;

    public TarantoolKvRepository(TarantoolBoxClient client) {
        this.client = client;
        this.space = client.space(SPACE);
    }

    @Override
    public void put(String key, byte[] data) {
        List<?> putData = Arrays.asList(key, data);
        space.upsert(putData, Operations.create().set(1, key).set(2, data)).join();
    }

    @Override
    public GetResult get(String key) {
        var raw = space.select(key).join();

        if (raw == null) {
            return new GetResult(false, null);
        }

        List<?> res = toTuple(raw);
        return new GetResult(true, toBytes(res.get(VALUE_INDEX)));
    }

    @Override
    public DeleteResult delete(String key) {
        var raw = space.delete(key).join();

        if (raw == null) {
            return new DeleteResult(false, null);
        }

        List<?> res = toTuple(raw);

        KvValue kv = new KvValue((String) res.get(KEY_INDEX), toBytes(res.get(VALUE_INDEX)));

        return new DeleteResult(true, kv);
    }

    @Override
    public void range(String keyStart, String keyEnd, Consumer<Value> consumer) {
        Object after = null;

        while (true) {
            SelectOptions.Builder builder = SelectOptions.builder().withIndex("primary").withIterator(BoxIterator.GE)
                    .withLimit(BATCH_SIZE).fetchPosition();

            if (after != null) {
                builder.after(after);
            }

            var page = space.select(Collections.singletonList(keyStart), builder.build()).join();
            List<?> rows = page.get();

            if (rows.isEmpty()) {
                return;
            }

            for (Object o : rows) {
                List<?> tuple = toTuple(o);
                String key = (String) tuple.get(KEY_INDEX);

                if (key.compareTo(keyEnd) >= 0) {
                    return;
                }

                consumer.accept(ProtoResponseMapper.toValue(key, toBytes(tuple.get(VALUE_INDEX))));
            }

            after = page.getPosition();
        }
    }

    @Override
    public long count() {
        var response = client.eval("return box.space." + SPACE + ":len()", Number.class).join();
        var res = response.get();

        if (res == null || res.isEmpty() || res.getFirst() == null) {
            return 0;
        }

        return res.getFirst().longValue();
    }

    @SuppressWarnings("unchecked")
    private List<?> toTuple(Object o) {
        if (o instanceof List<?> lst) {
            return lst;
        }

        throw new IllegalStateException("Expected List, got: " + o.getClass());
    }

    @SuppressWarnings("unchecked")
    private byte[] toBytes(Object o) {
        if (o == null) {
            return null;
        }

        if (o instanceof byte[] bytes) {
            return bytes;
        }

        throw new IllegalStateException("Expected byte[], got: " + o.getClass());
    }
}
