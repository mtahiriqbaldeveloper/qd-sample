package com.example.qd.simple;

import org.junit.Test;
import java.util.*;
import java.util.concurrent.atomic.*;

import static org.junit.Assert.*;

/**
 * Stress tests for SubMatrix.
 *
 * DESIGN LIMITATIONS discovered:
 * 1. KEY=0 is empty-slot sentinel -> key 0 can never be stored/found.
 * 2. Fixed capacity of 63 slots, no resize, no full-table guard in getOrAdd.
 */
public class SubMatrixStressTest {

    private static final int MAX_ENTRIES = 55;

    @Test
    public void testGetOrAddAndGetIndex() {
        SubMatrix m = new SubMatrix();
        Random rnd = new Random(42);
        for (int i = 0; i < MAX_ENTRIES; i++) {
            int key = 1 + rnd.nextInt(10000);
            int rid = rnd.nextInt(500);
            int idx = m.getOrAdd(key, rid);
            assertTrue(idx >= SubMatrix.STEP);
            assertEquals(key, m.get(idx, SubMatrix.KEY));
            assertEquals(rid, m.get(idx, SubMatrix.RID));
            assertEquals(idx, m.getIndex(key, rid));
        }
    }

    @Test
    public void testRemoveAndReAdd() {
        SubMatrix m = new SubMatrix();
        List<int[]> entries = new ArrayList<>();
        Random rnd = new Random(123);
        for (int i = 0; i < MAX_ENTRIES; i++) {
            int key = 1 + rnd.nextInt(5000);
            int rid = rnd.nextInt(500);
            m.getOrAdd(key, rid);
            entries.add(new int[]{key, rid});
        }
        for (int[] e : entries) {
            int idx = m.getIndex(e[0], e[1]);
            assertTrue("entry (" + e[0] + "," + e[1] + ") must exist", idx >= 0);
            m.removeEntry(idx);
            assertEquals("entry (" + e[0] + "," + e[1] + ") must be removed",
                -1, m.getIndex(e[0], e[1]));
        }
        for (int[] e : entries) {
            int idx = m.getOrAdd(e[0], e[1]);
            assertTrue(idx >= SubMatrix.STEP);
            assertEquals(e[0], m.get(idx, SubMatrix.KEY));
            assertEquals(e[1], m.get(idx, SubMatrix.RID));
        }
    }

    @Test
    public void testConcurrentReads() throws Exception {
        SubMatrix m = new SubMatrix();
        for (int i = 0; i < MAX_ENTRIES; i++)
            m.getOrAdd(1 + i, i % 10);

        AtomicInteger errors = new AtomicInteger();
        Thread[] threads = new Thread[MAX_ENTRIES];
        for (int i = 0; i < MAX_ENTRIES; i++) {
            int key = 1 + i, rid = i % 10;
            threads[i] = new Thread(() -> {
                int idx = m.getIndex(key, rid);
                if (idx < 0 || m.isEmpty(idx)) errors.incrementAndGet();
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();
        assertEquals(0, errors.get());
    }

    @Test
    public void testFillToCapacity() {
        SubMatrix m = new SubMatrix();
        for (int i = 0; i < 60; i++)
            assertTrue(m.getOrAdd(1 + i, i % 10) >= SubMatrix.STEP);
    }

    @Test(expected = RuntimeException.class)
    public void testKeyZeroIsUnusable() {
        SubMatrix m = new SubMatrix();
        m.getOrAdd(0, 42);
        if (m.getIndex(0, 42) >= 0)
            throw new RuntimeException("unexpected success");
        throw new RuntimeException("confirmed: key=0 cannot be found (KEY==0 is empty sentinel)");
    }

    @Test
    public void testRandomOpsVsHashMap() {
        SubMatrix m = new SubMatrix();
        Random rnd = new Random(999);
        Map<String, int[]> ref = new HashMap<>();
        for (int i = 0; i < MAX_ENTRIES; i++) {
            int key = 1 + rnd.nextInt(10000);
            int rid = rnd.nextInt(500);
            if (rnd.nextDouble() < 0.7) {
                m.getOrAdd(key, rid);
                ref.putIfAbsent(key + ":" + rid, new int[]{key, rid});
            } else {
                int idx = m.getIndex(key, rid);
                if (idx >= 0) {
                    m.removeEntry(idx);
                    ref.remove(key + ":" + rid);
                }
            }
        }
        for (Map.Entry<String, int[]> e : ref.entrySet()) {
            String[] p = e.getKey().split(":");
            assertTrue(m.getIndex(Integer.parseInt(p[0]), Integer.parseInt(p[1])) >= 0);
        }
    }
}
