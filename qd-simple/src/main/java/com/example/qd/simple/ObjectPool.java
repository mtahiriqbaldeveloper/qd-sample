package com.example.qd.simple;

import java.util.concurrent.atomic.AtomicReference;

public class ObjectPool<T> {
    private final AtomicReference<T> top = new AtomicReference<>();
    private final Factory<T> factory;

    public interface Factory<T> {
        T newInstance();
    }

    public ObjectPool(Factory<T> factory) {
        this.factory = factory;
    }

    public T poll() {
        T obj = top.getAndSet(null);
        return obj != null ? obj : factory.newInstance();
    }

    public void offer(T obj) {
        top.set(obj);
    }
}
