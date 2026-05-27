package com.ucentral.desarrollos.administracionderecursosroundrobin.engine;

import com.ucentral.desarrollos.administracionderecursosroundrobin.model.SimProcess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MemoryManager {
    private final int totalKb;
    private final int segmentSizeKb;
    private final int totalSegments;
    private final boolean[] freeSegments;
    private final Map<Integer, List<Integer>> allocations;

    public MemoryManager(int totalKb, int segmentSizeKb) {
        this.totalKb = totalKb;
        this.segmentSizeKb = segmentSizeKb;
        this.totalSegments = totalKb / segmentSizeKb;
        this.freeSegments = new boolean[totalSegments];
        for (int i = 0; i < totalSegments; i++) {
            freeSegments[i] = true;
        }
        this.allocations = new HashMap<>();
    }

    public int getTotalKb() {
        return totalKb;
    }

    public int getUsedKb() {
        return (totalSegments - getFreeSegmentsCount()) * segmentSizeKb;
    }

    public boolean allocate(SimProcess process) {
        int segmentsNeeded = (int) Math.ceil(process.getMemoryKb() / (double) segmentSizeKb);
        if (segmentsNeeded > getFreeSegmentsCount()) {
            return false;
        }
        List<Integer> reserved = new ArrayList<>();
        for (int i = 0; i < totalSegments && reserved.size() < segmentsNeeded; i++) {
            if (freeSegments[i]) {
                freeSegments[i] = false;
                reserved.add(i);
            }
        }
        if (reserved.size() < segmentsNeeded) {
            for (int index : reserved) {
                freeSegments[index] = true;
            }
            return false;
        }
        allocations.put(process.getId(), reserved);
        return true;
    }

    public void release(SimProcess process) {
        List<Integer> reserved = allocations.remove(process.getId());
        if (reserved == null) {
            return;
        }
        for (int index : reserved) {
            freeSegments[index] = true;
        }
    }

    private int getFreeSegmentsCount() {
        int count = 0;
        for (boolean free : freeSegments) {
            if (free) {
                count++;
            }
        }
        return count;
    }
}


