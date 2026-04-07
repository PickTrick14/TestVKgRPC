package com.picktrick.mapper;

import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.picktrick.proto.NullableValue;
import com.picktrick.proto.Value;

public class ProtoResponseMapper {
    public static NullableValue toNullableValue(byte[] data) {
        NullableValue.Builder builder = NullableValue.newBuilder();
        if (data == null) {
            builder.setNull(Empty.getDefaultInstance());
        } else {
            builder.setData(ByteString.copyFrom(data));
        }

        return builder.build();
    }

    public static Value toValue(String key, byte[] data) {
        Value.Builder builder = Value.newBuilder();

        builder.setKey(key);
        builder.setData(toNullableValue(data));

        return builder.build();
    }
}
