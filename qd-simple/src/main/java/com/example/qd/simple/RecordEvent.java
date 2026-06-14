package com.example.qd.simple;

import java.util.Arrays;

public class RecordEvent {
    private static final ObjectPool<RecordEvent> POOL = new ObjectPool<>(RecordEvent::new);

    private DataRecord record;
    private String symbol;
    private long eventTime;
    private int[] intFields;
    private double[] doubleFields;

    private RecordEvent() {}

    public static RecordEvent create(DataRecord record, String symbol, long eventTime,
                                     int[] intFields, double[] doubleFields) {
        RecordEvent e = POOL.poll();
        e.record = record;
        e.symbol = symbol;
        e.eventTime = eventTime;
        e.intFields = intFields;
        e.doubleFields = doubleFields;
        return e;
    }

    public RecordEvent copy() {
        int[] ints = intFields != null ? Arrays.copyOf(intFields, intFields.length) : null;
        double[] dbls = doubleFields != null ? Arrays.copyOf(doubleFields, doubleFields.length) : null;
        return RecordEvent.create(record, symbol, eventTime, ints, dbls);
    }

    public void recycle() {
        record = null;
        symbol = null;
        intFields = null;
        doubleFields = null;
        POOL.offer(this);
    }

    public DataRecord getRecord() { return record; }
    public String getSymbol() { return symbol; }
    public long getEventTime() { return eventTime; }
    public int[] getIntFields() { return intFields; }
    public double[] getDoubleFields() { return doubleFields; }

    @Override
    public String toString() {
        return "RecordEvent{" + record.getName() + " " + symbol +
            " ints=" + Arrays.toString(intFields) +
            " doubles=" + Arrays.toString(doubleFields) + "}";
    }
}
