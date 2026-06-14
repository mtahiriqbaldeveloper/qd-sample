package com.example.qd.simple;

public class SimpleScheme {
    public static final DataRecord QUOTE = new DataRecord("Quote",
        new SimpleField(0, "Sequence", SimpleField.Type.INT),
        new SimpleField(1, "Bid.Price", SimpleField.Type.DOUBLE),
        new SimpleField(2, "Bid.Size", SimpleField.Type.INT),
        new SimpleField(3, "Ask.Price", SimpleField.Type.DOUBLE),
        new SimpleField(4, "Ask.Size", SimpleField.Type.INT)
    );

    public static final DataRecord TRADE = new DataRecord("Trade",
        new SimpleField(0, "Time", SimpleField.Type.INT),
        new SimpleField(1, "Sequence", SimpleField.Type.INT),
        new SimpleField(2, "Last.Price", SimpleField.Type.DOUBLE),
        new SimpleField(3, "Last.Size", SimpleField.Type.INT)
    );
}
