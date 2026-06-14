package com.example.qd.simple;

import org.junit.Test;

import java.io.DataInputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class SimpleServerClientTest {

    private int findFreePort() throws Exception {
        try (ServerSocket ss = new ServerSocket(0)) {
            return ss.getLocalPort();
        }
    }

    @Test
    public void testServerToClientDataFlow() throws Exception {
        int port = findFreePort();
        SimpleServer server = new SimpleServer(port);
        Thread serverThread = new Thread(() -> {
            try { server.start(); } catch (Exception e) { e.printStackTrace(); }
        });
        serverThread.start();
        Thread.sleep(500);

        BlockingQueue<RecordEvent> messages = new LinkedBlockingQueue<>();

        Thread clientThread = new Thread(() -> {
            try (Socket s = new Socket("127.0.0.1", port);
                 PrintWriter w = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true);
                 DataInputStream di = new DataInputStream(s.getInputStream()))
            {
                ProtocolReader reader = new ProtocolReader(di);
                reader.registerRecord(SimpleScheme.QUOTE);
                reader.registerRecord(SimpleScheme.TRADE);

                w.println("SUBSCRIBE AAPL");
                for (int i = 0; i < 3; i++) {
                    RecordEvent event = reader.readRecord();
                    messages.add(event);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        clientThread.start();
        clientThread.join(10000);

        server.stop();
        serverThread.join(2000);

        assertTrue("Should receive data for AAPL", messages.size() > 0);
        RecordEvent first = messages.poll(1, TimeUnit.SECONDS);
        assertNotNull("First message should not be null", first);
        assertTrue("Should be Quote or Trade", first.getRecord() == SimpleScheme.QUOTE || first.getRecord() == SimpleScheme.TRADE);
    }
}
