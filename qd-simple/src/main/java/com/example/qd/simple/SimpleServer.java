package com.example.qd.simple;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SimpleServer {
    private final int port;
    private final Collector collector;
    private ServerSocket serverSocket;
    private volatile boolean running;

    public SimpleServer(int port) {
        this.port = port;
        this.collector = new Collector();
    }

    private ExecutorService pool;
    private Thread generatorThread;

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Server listening on port " + port);

        startGenerator();

        pool = Executors.newVirtualThreadPerTaskExecutor();
        try {
            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    if (!running) {
                        socket.close();
                        break;
                    }
                    Agent agent = collector.createAgent();
                    DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream());
                    ProtocolWriter writer = new ProtocolWriter(dataOut);

                    agent.setDataListener(event -> {
                        try {
                            writer.writeRecord(event);
                        } catch (IOException ignored) {
                        }
                    });

                    pool.submit(() -> {
                        try {
                            BufferedReader reader = new BufferedReader(
                                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                            String line;
                            while (running && (line = reader.readLine()) != null) {
                                if (line.startsWith("SUBSCRIBE ")) {
                                    String sym = line.substring("SUBSCRIBE ".length()).trim();
                                    agent.subscribe(sym);
                                } else if (line.startsWith("UNSUBSCRIBE ")) {
                                    String sym = line.substring("UNSUBSCRIBE ".length()).trim();
                                    agent.unsubscribe(sym);
                                }
                            }
                        } catch (IOException ignored) {
                        }
                    });
                    System.out.println("Accepted: " + socket.getRemoteSocketAddress());
                } catch (IOException e) {
                    if (running) System.err.println("Accept error: " + e.getMessage());
                }
            }
        } finally {
            shutdownPool();
        }
    }

    private void startGenerator() {
        Distributor dist = collector.createDistributor();
        Random rnd = new Random();
        String[] symbols = {"AAPL", "GOOG", "MSFT", "IBM", "SPX"};
        generatorThread = new Thread(() -> {
            try {
                while (running) {
                    for (String sym : symbols) {
                        int[] ints = {rnd.nextInt(10000), rnd.nextInt(1000), rnd.nextInt(1000)};
                        double[] doubles = {100 + rnd.nextDouble() * 200, 100 + rnd.nextDouble() * 200};
                        RecordEvent event = RecordEvent.create(SimpleScheme.QUOTE, sym,
                                System.currentTimeMillis(), ints, doubles);
                        dist.publish(event);
                        event.recycle();
                        Thread.sleep(200);
                    }
                }
            } catch (InterruptedException ignored) {
            }
        }, "Generator");
        generatorThread.start();
    }

    private void shutdownPool() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS))
                pool.shutdownNow();
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void stop() throws InterruptedException {
        running = false;
        try {
            serverSocket.close();
        } catch (IOException ignored) {
        }
        if (generatorThread != null) generatorThread.join(3000);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5555;
        SimpleServer server = new SimpleServer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down...");
            try {
                server.stop();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }));
        server.start();
    }
}
