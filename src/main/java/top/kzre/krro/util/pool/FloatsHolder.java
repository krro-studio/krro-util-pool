package top.kzre.krro.util.pool;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 浮点数组池集合，每个数组长度对应一个 FloatsPool。
 * 实现 PoolsHolder，用于统一内存管理。
 */
public final class FloatsHolder extends AbstractPoolsHolder {
    // 默认最大缓存数根据数组长度动态计算
    private static final int MAX_CACHE_SMALL = 50;      // 长度 <= 1024
    private static final int MAX_CACHE_MEDIUM = 20;     // 长度 <= 16384
    private static final int MAX_CACHE_LARGE = 5;       // 长度 > 16384

    private static int defaultMaxPoolSize(int length) {
        if (length <= 1024) return MAX_CACHE_SMALL;
        else if (length <= 16384) return MAX_CACHE_MEDIUM;
        else return MAX_CACHE_LARGE;
    }

    /**
     * 获取指定长度的浮点数组池。
     * 如果池不存在则创建，并使用默认最大缓存数。
     */
    public FloatsPool getPool(int length) {
        return getPool(length, defaultMaxPoolSize(length));
    }

    /**
     * 获取指定长度的浮点数组池，并指定最大缓存数。
     */
    public FloatsPool getPool(int key, int maxPoolSize) {
        return (FloatsPool) poolMap.computeIfAbsent(key, k -> new FloatsPool(key, maxPoolSize));
    }

    /**
     * 设置指定长度池的最大缓存数。
     */
    public void setMaxPoolSize(int length, int newMax) {
        FloatsPool pool = getPool(length);
        pool.setMaxPoolSize(newMax);
    }

    /**
     * 清空所有池。
     */
    public void clearAll() {
        for (PoolStat p : poolMap.values()) {
            p.clear();
        }
        poolMap.clear();
    }

    /**
     * 获取当前池的统计信息（调试用）。
     */
    public String stats() {
        StringBuilder sb = new StringBuilder("FloatsHolder stats:\n");
        for (PoolStat p : poolMap.values()) {
            if (p instanceof FloatsPool) {
                FloatsPool fp = (FloatsPool) p;
                sb.append("  length=").append(fp.getArrayLength())
                        .append(", max=").append(fp.getMaxPoolSize())
                        .append(", current=").append(fp.size())
                        .append('\n');
            }
        }
        return sb.toString();
    }

    @Override
    protected int getKeyForPool(PoolStat pool) {
        if (pool instanceof FloatsPool) {
            return ((FloatsPool) pool).getArrayLength();
        }
        return -1;
    }

    @Override
    public void destroyPool(PoolStat pool) {
        if (pool != null) {
            int key = getKeyForPool(pool);
            if (key != -1) {
                pool.clear();
                poolMap.remove(key);
            }
        }
    }
}