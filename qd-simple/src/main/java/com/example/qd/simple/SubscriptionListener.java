package com.example.qd.simple;

public interface SubscriptionListener {
    void onSubscribed(String symbol);
    void onUnsubscribed(String symbol);
}
