package com.example.qd.simple;

public class DataRecord {
    private final String name;
    private final SimpleField[] fields;

    public DataRecord(String name, SimpleField... fields) {
        this.name = name;
        this.fields = fields;
    }

    public String getName() { return name; }
    public SimpleField[] getFields() { return fields; }
    public int getFieldCount() { return fields.length; }

    public int getIntCount() {
        int n = 0;
        for (SimpleField f : fields)
            if (f.getType() == SimpleField.Type.INT) n++;
        return n;
    }

    public int getDoubleCount() {
        int n = 0;
        for (SimpleField f : fields)
            if (f.getType() == SimpleField.Type.DOUBLE) n++;
        return n;
    }

    @Override
    public String toString() {
        return "DataRecord{" + name + "}";
    }
}
