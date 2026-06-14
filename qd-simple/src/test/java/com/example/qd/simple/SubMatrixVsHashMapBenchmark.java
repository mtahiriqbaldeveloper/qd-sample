package com.example.qd.simple;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 2, time = 2)
@Measurement(iterations = 2, time = 2)
@Fork(1)
@State(Scope.Thread)
public class SubMatrixVsHashMapBenchmark {

    @Param({"10", "30", "50", "60"})
    public int size;

    private int[] keys;
    private int[] rids;
    private SubMatrix subMatrix;
    private Map<String, int[]> hashMap;

    @Setup(Level.Trial)
    public void setup() {
        Random rnd = new Random(42);
        keys = new int[size];
        rids = new int[size];
        for (int i = 0; i < size; i++) {
            keys[i] = 1 + rnd.nextInt(10000);
            rids[i] = rnd.nextInt(500);
        }
        subMatrix = new SubMatrix();
        hashMap = new HashMap<>();
        for (int i = 0; i < size; i++) {
            subMatrix.getOrAdd(keys[i], rids[i]);
            hashMap.put(keys[i] + ":" + rids[i], new int[]{keys[i], rids[i]});
        }
    }

    @Benchmark
    public void subMatrixInsert(Blackhole bh) {
        SubMatrix m = new SubMatrix();
        for (int i = 0; i < size; i++)
            bh.consume(m.getOrAdd(keys[i], rids[i]));
    }

    @Benchmark
    public void hashMapInsert(Blackhole bh) {
        Map<String, int[]> m = new HashMap<>();
        for (int i = 0; i < size; i++)
            bh.consume(m.put(keys[i] + ":" + rids[i], new int[]{keys[i], rids[i]}));
    }

    @Benchmark
    public void subMatrixGet(Blackhole bh) {
        for (int i = 0; i < size; i++)
            bh.consume(subMatrix.getIndex(keys[i], rids[i]));
    }

    @Benchmark
    public void hashMapGet(Blackhole bh) {
        for (int i = 0; i < size; i++)
            bh.consume(hashMap.get(keys[i] + ":" + rids[i]));
    }

    @Benchmark
    public void subMatrixMixed(Blackhole bh) {
        for (int i = 0; i < size; i++) {
            int idx = subMatrix.getIndex(keys[i], rids[i]);
            if (idx >= 0) {
                subMatrix.removeEntry(idx);
                bh.consume(subMatrix.getOrAdd(keys[i], rids[i]));
            }
        }
    }

    @Benchmark
    public void hashMapMixed(Blackhole bh) {
        for (int i = 0; i < size; i++) {
            int[] v = hashMap.remove(keys[i] + ":" + rids[i]);
            if (v != null)
                bh.consume(hashMap.put(keys[i] + ":" + rids[i], v));
        }
    }

    public static void main(String[] args) throws Exception {
        Options opt = new OptionsBuilder()
            .include(SubMatrixVsHashMapBenchmark.class.getSimpleName())
            .warmupIterations(3)
            .measurementIterations(5)
            .forks(1)
            .build();
        new Runner(opt).run();
    }
}
