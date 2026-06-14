package com.example.qd.simple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class Collector {
    private static final int TOTAL_AGENT_NUM = 0;

    private final SubMatrix matrix = new SubMatrix();
    private final Map<String, RecordEvent> lastValue = new HashMap<>();
    private final List<Distributor> distributors = new CopyOnWriteArrayList<>();
    private final List<Agent> agents = new ArrayList<>();

    private Agent[] notifyCache = new Agent[16];
    private int nextAgentNum = 1;

    private static int toKey(String symbol) {
        int key = symbol.hashCode() & 0x7FFFFFFF;
        return key == 0 ? 1 : key;
    }

    public Distributor createDistributor() {
        Distributor d = new Distributor(this);
        distributors.add(d);
        return d;
    }

    public Agent createAgent() {
        Agent agent = new Agent(this);
        synchronized (agents) {
            agent.agentNum = nextAgentNum++;
            agents.add(agent);
        }
        return agent;
    }

    void subscribe(Agent agent, String symbol) {
        int key = toKey(symbol);
        int totalIdx = matrix.getOrAdd(key, 0);
        matrix.set(totalIdx, SubMatrix.AGENT, TOTAL_AGENT_NUM);

        int agentIdx = matrix.getOrAdd(key, agent.agentNum);
        matrix.set(agentIdx, SubMatrix.AGENT, agent.agentNum);

        int nextInChain = matrix.get(totalIdx, SubMatrix.NEXT);
        matrix.set(agentIdx, SubMatrix.NEXT, nextInChain);
        matrix.set(agentIdx, SubMatrix.PREV, totalIdx);
        matrix.set(totalIdx, SubMatrix.NEXT, agentIdx);
        if (nextInChain != 0)
            matrix.set(nextInChain, SubMatrix.PREV, agentIdx);

        RecordEvent last = lastValue.get(symbol);
        if (last != null)
            agent.deliver(last);
        for (Distributor d : distributors)
            d.notifySubscribed(symbol);
    }

    void unsubscribe(Agent agent, String symbol) {
        int key = toKey(symbol);
        int totalIdx = matrix.getIndex(key, 0);
        if (totalIdx < 0) return;

        int agentIdx = matrix.get(totalIdx, SubMatrix.NEXT);
        while (agentIdx != 0) {
            if (matrix.get(agentIdx, SubMatrix.AGENT) == agent.agentNum)
                break;
            agentIdx = matrix.get(agentIdx, SubMatrix.NEXT);
        }
        if (agentIdx == 0) return;

        int prevIdx = matrix.get(agentIdx, SubMatrix.PREV);
        int nextIdx = matrix.get(agentIdx, SubMatrix.NEXT);
        matrix.set(prevIdx, SubMatrix.NEXT, nextIdx);
        if (nextIdx != 0)
            matrix.set(nextIdx, SubMatrix.PREV, prevIdx);

        boolean empty;
        synchronized (lastValue) {
            empty = matrix.get(totalIdx, SubMatrix.NEXT) == 0;
            if (empty) {
                RecordEvent removed = lastValue.remove(symbol);
                if (removed != null) removed.recycle();
            }
        }
        if (empty)
            matrix.removeEntry(totalIdx);
        matrix.removeEntry(agentIdx);

        for (Distributor d : distributors)
            d.notifyUnsubscribed(symbol);
    }

    void distribute(Distributor source, RecordEvent event) {
        int key = toKey(event.getSymbol());
        synchronized (lastValue) {
            RecordEvent old = lastValue.put(event.getSymbol(), event.copy());
            if (old != null) old.recycle();
        }
        int totalIdx = matrix.getIndex(key, 0);
        if (totalIdx < 0) return;

        int count = 0;
        int idx = matrix.get(totalIdx, SubMatrix.NEXT);
        while (idx != 0) {
            count++;
            idx = matrix.get(idx, SubMatrix.NEXT);
        }
        if (count == 0) return;

        if (notifyCache.length < count)
            notifyCache = new Agent[Math.max(notifyCache.length * 2, count)];
        int i = 0;
        idx = matrix.get(totalIdx, SubMatrix.NEXT);
        while (idx != 0) {
            int agentNum = matrix.get(idx, SubMatrix.AGENT);
            synchronized (agents) {
                if (agentNum > 0 && agentNum <= agents.size())
                    notifyCache[i++] = agents.get(agentNum - 1);
            }
            idx = matrix.get(idx, SubMatrix.NEXT);
        }

        for (int j = 0; j < i; j++) {
            Agent a = notifyCache[j];
            if (a != null) {
                a.deliver(event);
                notifyCache[j] = null;
            }
        }
    }
}
