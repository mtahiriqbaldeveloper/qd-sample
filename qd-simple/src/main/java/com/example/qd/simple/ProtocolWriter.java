package com.example.qd.simple;

import java.io.DataOutput;
import java.io.IOException;

public class ProtocolWriter {
    private final DataOutput out;

    public ProtocolWriter(DataOutput out) {
        this.out = out;
    }

    public void writeRecord(RecordEvent event) throws IOException {
        DataRecord record = event.getRecord();
        out.writeUTF(record.getName());
        out.writeUTF(event.getSymbol());
        out.writeLong(event.getEventTime());

        int[] ints = event.getIntFields();
        double[] doubles = event.getDoubleFields();
        int intIdx = 0;
        int doubleIdx = 0;

        out.writeShort(record.getFieldCount());
        for (SimpleField field : record.getFields()) {
            out.writeByte(field.getType().ordinal());
            switch (field.getType()) {
                case INT:
                    out.writeInt(ints[intIdx++]);
                    break;
                case DOUBLE:
                    out.writeDouble(doubles[doubleIdx++]);
                    break;
            }
        }
    }
}
