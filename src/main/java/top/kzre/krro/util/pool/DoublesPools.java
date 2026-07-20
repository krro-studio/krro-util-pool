package top.kzre.krro.util.pool;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 双精度浮点数组池的全局工厂，按数组长度缓存单例池实例。
 * <p>
 * 使用示例：
 * <pre>{@code
 * DoublePool pool = DoublePools.getPool(128);
 * double[] arr = pool.acquire();
 * // 使用 arr ...
 * pool.release(arr);
 * }</pre>
 */
public class DoublesPools {

    private static final ConcurrentHashMap<Integer, DoublesPool> POOL_MAP = new ConcurrentHashMap<>();
    private static final int DEFAULT_MAX_POOL_SIZE = 10;

    /**
     * 获取指定长度的数组池实例（单例，使用默认最大缓存数 10）。
     *
     * @param length 数组长度
     * @return 对应的 DoublePool 实例
     */
    public static DoublesPool getPool(int length) {
        return getPool(length, DEFAULT_MAX_POOL_SIZE);
    }

    /**
     * 获取指定长度的数组池实例，并指定最大缓存数量。
     * <p>
     * 如果该长度尚未创建池，则新建并缓存。
     *
     * @param length       数组长度
     * @param maxPoolSize  最大空闲数组数量（≤0 表示无限制）
     * @return 对应的 DoublePool 实例
     */
    public static DoublesPool getPool(int length, int maxPoolSize) {
        return POOL_MAP.computeIfAbsent(length, key -> new DoublesPool(key, maxPoolSize));
    }

    /**
     * 清空所有池（用于内存清理或测试）。
     */
    public static void clearAll() {
        POOL_MAP.values().forEach(DoublesPool::clear);
        POOL_MAP.clear();
    }
}