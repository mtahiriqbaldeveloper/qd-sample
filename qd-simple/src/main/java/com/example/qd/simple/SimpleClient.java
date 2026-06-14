package com.example.qd.simple;

import java.io.DataInputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SimpleClient {
    private final String host;
    private final int port;
    private final String[] symbols;

    public SimpleClient(String host, int port, String... symbols) {
        this.host = host;
        this.port = port;
        this.symbols = symbols;
    }

    public void start() throws Exception {
        Socket socket = new Socket(host, port);
        PrintWriter writer = new PrintWriter(
            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        DataInputStream dataIn = new DataInputStream(socket.getInputStream());

        ProtocolReader reader = new ProtocolReader(dataIn);
        reader.registerRecord(SimpleScheme.QUOTE);
        reader.registerRecord(SimpleScheme.TRADE);

        for (String sym : symbols) {
            writer.println("SUBSCRIBE " + sym);
        }

        while (true) {
            RecordEvent event = reader.readRecord();
            DataRecord record = event.getRecord();
            StringBuilder sb = new StringBuilder();
            sb.append(record.getName()).append(",").append(event.getSymbol());
            int intIdx = 0;
            int doubleIdx = 0;
            for (SimpleField field : record.getFields()) {
                sb.append(",");
                switch (field.getType()) {
                    case INT:
                        sb.append(event.getIntFields()[intIdx++]);
                        break;
                    case DOUBLE:
                        sb.append(String.format("%.2f", event.getDoubleFields()[doubleIdx++]));
                        break;
                }
            }
            System.out.println(sb.toString());
        }
    }

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5555;
        String[] symbols = args.length > 2 ? args[2].split(",") : new String[]{"AAPL", "GOOG"};
        new SimpleClient(host, port, symbols).start();
    }
}
