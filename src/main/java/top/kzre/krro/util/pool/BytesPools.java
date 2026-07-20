package top.kzre.krro.util.pool;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 字节数组池的全局工厂，按数组长度缓存单例池实例。
 * <p>
 * 使用示例：
 * <pre>{@code
 * BytePool pool = BytePools.getPool(1024);
 * byte[] buffer = pool.acquire();
 * // 使用 buffer 读写数据 ...
 * pool.release(buffer);
 * }</pre>
 */
public class BytesPools {

    private static final ConcurrentHashMap<Integer, BytesPool> POOL_MAP = new ConcurrentHashMap<>();
    private static final int DEFAULT_MAX_POOL_SIZE = 10;

    /**
     * 获取指定长度的数组池实例（单例，使用默认最大缓存数 10）。
     *
     * @param length 数组长度
     * @return 对应的 BytePool 实例
     */
    public static BytesPool getPool(int length) {
        return getPool(length, DEFAULT_MAX_POOL_SIZE);
    }

    /**
     * 获取指定长度的数组池实例，并指定最大缓存数量。
     * <p>
     * 如果该长度尚未创建池，则新建并缓存。
     *
     * @param length       数组长度
     * @param maxPoolSize  最大空闲数组数量（≤0 表示无限制）
     * @return 对应的 BytePool 实例
     */
    public static BytesPool getPool(int length, int maxPoolSize) {
        return POOL_MAP.computeIfAbsent(length, key -> new BytesPool(key, maxPoolSize));
    }

    /**
     * 清空所有池（用于内存清理或测试）。
     */
    public static void clearAll() {
        POOL_MAP.values().forEach(BytesPool::clear);
        POOL_MAP.clear();
    }
}