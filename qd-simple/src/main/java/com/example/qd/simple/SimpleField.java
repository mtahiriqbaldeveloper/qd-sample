package com.example.qd.simple;

public class SimpleField {
    public enum Type { INT, DOUBLE }

    private final int index;
    private final String name;
    private final Type type;

    public SimpleField(int index, String name, Type type) {
        this.index = index;
        this.name = name;
        this.type = type;
    }

    public int getIndex() { return index; }
    public String getName() { return name; }
    public Type getType() { return type; }
}
