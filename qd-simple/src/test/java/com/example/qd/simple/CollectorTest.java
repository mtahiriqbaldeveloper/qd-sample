package com.example.qd.simple;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;

public class CollectorTest {

    private static final DataRecord RECORD = new DataRecord("Test",
        new SimpleField(0, "value", SimpleField.Type.INT));

    private static RecordEvent event(String symbol, int value) {
        return RecordEvent.create(RECORD, symbol, 0, new int[]{value}, new double[0]);
    }

    @Test
    public void testBasicPublishSubscribe() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();
        Agent agent = collector.createAgent();

        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol() + "=" + event.getIntFields()[0]));

        agent.subscribe("AAPL");
        dist.publish(event("AAPL", 100));
        dist.publish(event("GOOG", 200));

        assertEquals(1, received.size());
        assertEquals("AAPL=100", received.get(0));
    }

    @Test
    public void testMultipleAgents() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();

        Agent a1 = collector.createAgent();
        Agent a2 = collector.createAgent();

        List<String> r1 = new ArrayList<>();
        List<String> r2 = new ArrayList<>();
        a1.setDataListener(event -> r1.add(event.getSymbol()));
        a2.setDataListener(event -> r2.add(event.getSymbol()));

        a1.subscribe("AAPL");
        a2.subscribe("AAPL");
        dist.publish(event("AAPL", 100));

        assertEquals(1, r1.size());
        assertEquals(1, r2.size());
    }

    @Test
    public void testSubscriptionPushback() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();

        List<String> subChanges = new ArrayList<>();
        dist.setSubscriptionListener(new SubscriptionListener() {
            @Override
            public void onSubscribed(String symbol) {
                subChanges.add("+" + symbol);
            }

            @Override
            public void onUnsubscribed(String symbol) {
                subChanges.add("-" + symbol);
            }
        });

        Agent agent = collector.createAgent();
        agent.subscribe("AAPL");
        agent.unsubscribe("AAPL");

        assertEquals(2, subChanges.size());
        assertEquals("+AAPL", subChanges.get(0));
        assertEquals("-AAPL", subChanges.get(1));
    }

    @Test
    public void testUnsubscribeStopsDelivery() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();
        Agent agent = collector.createAgent();

        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol()));

        agent.subscribe("AAPL");
        dist.publish(event("AAPL", 100));

        agent.unsubscribe("AAPL");
        dist.publish(event("AAPL", 200));

        assertEquals(1, received.size());
    }

    @Test
    public void testMultipleDistributors() {
        Collector collector = new Collector();
        Distributor d1 = collector.createDistributor();
        Distributor d2 = collector.createDistributor();

        Agent agent = collector.createAgent();
        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol()));

        agent.subscribe("AAPL");
        d1.publish(event("AAPL", 100));
        d2.publish(event("AAPL", 200));

        assertEquals(2, received.size());
    }

    @Test
    public void testTickerReplayOnSubscribe() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();

        dist.publish(event("AAPL", 100));
        dist.publish(event("GOOG", 200));

        Agent agent = collector.createAgent();
        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol() + "=" + event.getIntFields()[0]));

        agent.subscribe("AAPL");
        assertEquals(1, received.size());
        assertEquals("AAPL=100", received.get(0));
    }

    @Test
    public void testTickerUpdateOverwrites() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();

        dist.publish(event("AAPL", 100));
        dist.publish(event("AAPL", 200));

        Agent agent = collector.createAgent();
        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol() + "=" + event.getIntFields()[0]));

        agent.subscribe("AAPL");
        assertEquals(1, received.size());
        assertEquals("AAPL=200", received.get(0));
    }

    @Test
    public void testTickerOnlyForSubscribedSymbol() {
        Collector collector = new Collector();
        Distributor dist = collector.createDistributor();

        dist.publish(event("AAPL", 100));
        dist.publish(event("GOOG", 200));

        Agent agent = collector.createAgent();
        List<String> received = new ArrayList<>();
        agent.setDataListener(event -> received.add(event.getSymbol()));

        agent.subscribe("GOOG");
        assertEquals(1, received.size());
        assertEquals("GOOG", received.get(0));
    }
}
