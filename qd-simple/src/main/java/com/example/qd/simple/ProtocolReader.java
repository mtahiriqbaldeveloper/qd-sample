package com.example.qd.simple;

import java.io.DataInput;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ProtocolReader {
    private final DataInput in;
    private final Map<String, DataRecord> knownRecords = new HashMap<>();

    public ProtocolReader(DataInput in) {
        this.in = in;
    }

    public void registerRecord(DataRecord record) {
        knownRecords.put(record.getName(), record);
    }

    public RecordEvent readRecord() throws IOException {
        String recordName = in.readUTF();
        String symbol = in.readUTF();
        long eventTime = in.readLong();

        DataRecord record = knownRecords.get(recordName);
        if (record == null) {
            throw new IOException("Unknown record type: " + recordName);
        }

        int fieldCount = in.readShort();
        int[] intFields = new int[record.getIntCount()];
        double[] doubleFields = new double[record.getDoubleCount()];
        int intIdx = 0;
        int doubleIdx = 0;

        for (int i = 0; i < fieldCount; i++) {
            int typeOrdinal = in.readByte();
            SimpleField.Type type = SimpleField.Type.values()[typeOrdinal];
            switch (type) {
                case INT:
                    intFields[intIdx++] = in.readInt();
                    break;
                case DOUBLE:
                    doubleFields[doubleIdx++] = in.readDouble();
                    break;
            }
        }

        return RecordEvent.create(record, symbol, eventTime, intFields, doubleFields);
    }
}
