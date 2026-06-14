package com.example.qd.simple;

import java.util.concurrent.CopyOnWriteArrayList;

public class Distributor {
    private final Collector collector;
    private final CopyOnWriteArrayList<SubscriptionListener> listeners = new CopyOnWriteArrayList<>();

    Distributor(Collector collector) {
        this.collector = collector;
    }

    public void publish(RecordEvent event) {
        collector.distribute(this, event);
    }

    public void setSubscriptionListener(SubscriptionListener listener) {
        listeners.add(listener);
    }

    void notifySubscribed(String symbol) {
        for (SubscriptionListener l : listeners)
            l.onSubscribed(symbol);
    }

    void notifyUnsubscribed(String symbol) {
        for (SubscriptionListener l : listeners)
            l.onUnsubscribed(symbol);
    }
}
