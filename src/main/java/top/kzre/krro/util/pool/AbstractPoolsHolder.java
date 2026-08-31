package top.kzre.krro.util.pool;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractPoolsHolder implements PoolsHolder {
    protected final ConcurrentHashMap<Integer, PoolStat> poolMap = new ConcurrentHashMap<>();
    protected volatile int memoryLimit = 100 * 1024 * 1024; // 默认 100 MB
    protected volatile int maxPoolMemory = 10 * 1024 * 1024; // 单个池最大 10 MB

    @Override
    public List<PoolStat> getPools() {
        return new CopyOnWriteArrayList<>(poolMap.values());
    }

    @Override
    public void destroyPool(PoolStat pool) {
        if (pool != null) {
            pool.clear();
            // 需要知道 key 才能移除，由子类实现具体删除逻辑
        }
    }

    @Override
    public int getMemoryLimit() {
        return memoryLimit;
    }

    @Override
    public void setMemoryLimit(int memoryLimit) {
        if (memoryLimit < 0) throw new IllegalArgumentException("memoryLimit must be >= 0");
        this.memoryLimit = memoryLimit;
    }

    @Override
    public int getMaxPoolMemory() {
        return maxPoolMemory;
    }

    @Override
    public void setMaxPoolMemory(int maxPoolMemory) {
        if (maxPoolMemory < 0) throw new IllegalArgumentException("maxPoolMemory must be >= 0");
        this.maxPoolMemory = maxPoolMemory;
    }

    protected abstract int getKeyForPool(PoolStat pool);
}