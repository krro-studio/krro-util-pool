package top.kzre.krro.util.pool;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 浮点数组池的全局工厂，按数组长度缓存单例池实例。
 * 支持动态调整每个池的最大缓存数量。
 */
@Deprecated
public final class FloatsPools {
    private static final ConcurrentHashMap<Integer, FloatsPool> POOL_MAP = new ConcurrentHashMap<>();

    // 默认最大缓存数根据数组长度动态计算
    private static final int MAX_CACHE_SMALL = 50;      // 长度 <= 1024
    private static final int MAX_CACHE_MEDIUM = 20;     // 长度 <= 16384
    private static final int MAX_CACHE_LARGE = 5;       // 长度 > 16384

    /**
     * 根据数组长度计算合适的默认最大缓存数。
     */
    private static int defaultMaxPoolSize(int length) {
        if (length <= 1024) {
            return MAX_CACHE_SMALL;
        } else if (length <= 16384) {
            return MAX_CACHE_MEDIUM;
        } else {
            return MAX_CACHE_LARGE;
        }
    }

    /**
     * 获取指定长度的数组池实例（使用默认最大缓存数）。
     */
    public static FloatsPool getPool(int length) {
        return getPool(length, defaultMaxPoolSize(length));
    }

    /**
     * 获取指定长度的数组池实例，并指定最大缓存数量。
     * 如果该长度尚未创建池，则新建并缓存。
     *
     * @param length       数组长度
     * @param maxPoolSize  最大空闲数组数量（≤0 表示无限制）
     */
    public static FloatsPool getPool(int length, int maxPoolSize) {
        return POOL_MAP.computeIfAbsent(length, key -> new FloatsPool(key, maxPoolSize));
    }

    /**
     * 动态调整指定长度池的最大缓存数。
     * 如果该长度的池尚未创建，则先创建再设置。
     */
    public static void setMaxPoolSize(int length, int newMax) {
        FloatsPool pool = POOL_MAP.computeIfAbsent(length, key -> new FloatsPool(key, newMax));
        pool.setMaxPoolSize(newMax);
    }

    /**
     * 清空所有池（用于内存清理或测试）。
     */
    public static void clearAll() {
        POOL_MAP.values().forEach(FloatsPool::clear);
        POOL_MAP.clear();
    }

    /**
     * 获取当前池的统计信息（仅供调试）。
     */
    public static String stats() {
        StringBuilder sb = new StringBuilder("FloatsPools stats:\n");
        for (ConcurrentHashMap.Entry<Integer, FloatsPool> entry : POOL_MAP.entrySet()) {
            FloatsPool pool = entry.getValue();
            sb.append("  length=").append(entry.getKey())
                    .append(", max=").append(pool.getMaxPoolSize())
                    .append(", current=").append(pool.size())
                    .append('\n');
        }
        return sb.toString();
    }
}