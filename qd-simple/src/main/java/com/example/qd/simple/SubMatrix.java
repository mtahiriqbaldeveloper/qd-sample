package com.example.qd.simple;

public class SubMatrix {
    static final int KEY = 0;
    static final int RID = 1;
    static final int AGENT = 2;
    static final int NEXT = 3;
    static final int PREV = 4;
    static final int STEP = 5;

    private int[] matrix;
    private int shift;
    private int count;
    private static final int MAGIC = 0x9E3779B9;

    SubMatrix() {
        matrix = new int[64 * STEP];
        shift = Integer.numberOfLeadingZeros(64) + 1;
    }

    private int capacity() {
        return matrix.length / STEP;
    }

    private void resize() {
        int[] oldMatrix = matrix;
        int newCapacity = capacity() * 2;
        matrix = new int[newCapacity * STEP];
        shift = Integer.numberOfLeadingZeros(newCapacity) + 1;
        count = 0;
        for (int i = STEP; i < oldMatrix.length; i += STEP) {
            if (oldMatrix[i + KEY] != 0) {
                getOrAdd(oldMatrix[i + KEY], oldMatrix[i + RID]);
            }
        }
    }

    private int hashIndex(int key, int rid) {
        int h = ((key + rid * 0x5F3AC769) * MAGIC) >>> shift;
        return (h % (matrix.length / STEP)) * STEP;
    }

    int getIndex(int key, int rid) {
        int idx = hashIndex(key, rid);
        if (idx == 0) idx = STEP;
        int start = idx;
        while (true) {
            if (matrix[idx + KEY] == 0)
                return -1;
            if (matrix[idx + KEY] == key && matrix[idx + RID] == rid)
                return idx;
            idx += STEP;
            if (idx >= matrix.length) idx = STEP;
            if (idx == start) return -1;
        }
    }

    int getOrAdd(int key, int rid) {
        int existing = getIndex(key, rid);
        if (existing >= 0)
            return existing;
        if (count >= capacity() / 2)
            resize();
        int idx = hashIndex(key, rid);
        if (idx == 0) idx = STEP;
        while (matrix[idx + KEY] != 0) {
            idx += STEP;
            if (idx >= matrix.length) idx = STEP;
        }
        matrix[idx + KEY] = key;
        matrix[idx + RID] = rid;
        matrix[idx + AGENT] = 0;
        matrix[idx + NEXT] = 0;
        matrix[idx + PREV] = 0;
        count++;
        return idx;
    }

    void removeEntry(int idx) {
        int key = matrix[idx + KEY];
        int rid = matrix[idx + RID];
        matrix[idx + KEY] = 0;
        matrix[idx + RID] = 0;
        matrix[idx + AGENT] = 0;
        matrix[idx + NEXT] = 0;
        matrix[idx + PREV] = 0;
        count--;
        rehashBackward(key, rid, idx);
    }

    private void rehashBackward(int key, int rid, int removedIdx) {
        int idx = removedIdx + STEP;
        if (idx >= matrix.length) idx = STEP;
        while (true) {
            if (matrix[idx + KEY] == 0) return;
            int k = matrix[idx + KEY];
            int r = matrix[idx + RID];
            int home = hashIndex(k, r);
            if (home == 0) home = STEP;
            boolean needMove = false;
            if (removedIdx < idx) {
                needMove = home <= removedIdx || home > idx;
            } else {
                needMove = home <= removedIdx && home > idx;
            }
            if (needMove) {
                matrix[removedIdx + KEY] = k;
                matrix[removedIdx + RID] = r;
                matrix[removedIdx + AGENT] = matrix[idx + AGENT];
                matrix[removedIdx + NEXT] = matrix[idx + NEXT];
                matrix[removedIdx + PREV] = matrix[idx + PREV];
                matrix[idx + KEY] = 0;
                removedIdx = idx;
            }
            idx += STEP;
            if (idx >= matrix.length) idx = STEP;
        }
    }

    boolean isEmpty(int idx) {
        return idx == 0 || matrix[idx + KEY] == 0;
    }

    int get(int idx, int offset) { return matrix[idx + offset]; }
    void set(int idx, int offset, int val) { matrix[idx + offset] = val; }
}
