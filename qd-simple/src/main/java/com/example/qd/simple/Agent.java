package com.example.qd.simple;

public class Agent {
    final Collector collector;
    int agentNum; // assigned by collector, 1-based
    private volatile DataListener dataListener;

    Agent(Collector collector) {
        this.collector = collector;
    }

    public void subscribe(String symbol) {
        collector.subscribe(this, symbol);
    }

    public void unsubscribe(String symbol) {
        collector.unsubscribe(this, symbol);
    }

    public void setDataListener(DataListener listener) {
        this.dataListener = listener;
    }

    void deliver(RecordEvent event) {
        DataListener l = dataListener;
        if (l != null)
            l.onData(event);
    }
}
