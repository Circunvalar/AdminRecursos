package com.ucentral.desarrollos.administracionderecursosroundrobin.config;

public final class SimulationConfig {
    public static final int QUANTUM_SECONDS = 5;
    public static final int MEMORY_TOTAL_KB = 16 * 1024;
    public static final int SEGMENT_SIZE_KB = 400;
    public static final int AUTO_CREATE_INTERVAL_SECONDS = 5;

    public static final int PROCESS_TIME_MIN = 10;
    public static final int PROCESS_TIME_MAX = 30;
    public static final int PROCESS_MEMORY_MIN = 400;
    public static final int PROCESS_MEMORY_MAX = 600;
    public static final int PRIORITY_MIN = 0;
    public static final int PRIORITY_MAX = 3;

    public static final int IO_BLOCK_MIN = 5;
    public static final int IO_BLOCK_MAX = 15;
    public static final int MEM_BLOCK_MIN = 4;
    public static final int MEM_BLOCK_MAX = 12;

    private SimulationConfig() {
    }
}


