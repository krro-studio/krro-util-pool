package top.kzre.krro.util.pool;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 固定长度的浮点数组对象池。
 * <p>
 * 线程安全，使用无锁队列 + 原子整数维护池大小，防止缓存无限膨胀。
 */
public final class FloatsPool implements PoolStat {
    private final int arrayLength;
    private int maxPoolSize;
    private final Queue<float[]> pool = new ConcurrentLinkedQueue<>();
    private final AtomicInteger size = new AtomicInteger(0);

    public FloatsPool(int arrayLength, int maxPoolSize) {
        if (arrayLength < 0) {
            throw new IllegalArgumentException("arrayLength must be non-negative");
        }
        this.arrayLength = arrayLength;
        this.maxPoolSize = maxPoolSize;
    }

    public FloatsPool(int arrayLength) {
        this(arrayLength, -1);
    }

    public float[] acquire() {
        float[] array = pool.poll();
        if (array != null) {
            size.decrementAndGet();
            return array;
        }
        return new float[arrayLength];
    }

    public void release(float[] array) {
        if (array.length != arrayLength) {
            throw new IllegalArgumentException("Array length mismatch: expected " + arrayLength
                    + ", got " + array.length);
        }
        if (maxPoolSize > 0 && size.get() >= maxPoolSize) {
            return;
        }
        pool.offer(array);
        size.incrementAndGet();
    }

    public int size() {
        return size.get();
    }

    public void clear() {
        pool.clear();
        size.set(0);
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        if (maxPoolSize < 0) {
            throw new IllegalArgumentException("maxPoolSize must be non-negative");
        }
        this.maxPoolSize = maxPoolSize;
    }

    public int getArrayLength() {
        return arrayLength;
    }

    // === PoolStat 接口实现 ===

    @Override
    public int currentMemory() {
        return size() * arrayLength * 4; // float 4 字节
    }

    @Override
    public int maxMemory() {
        return maxPoolSize > 0 ? maxPoolSize * arrayLength * 4 : Integer.MAX_VALUE;
    }

    @Override
    public int priority() {
        // 长度越长，优先级越低（越容易被清理）
        if (arrayLength <= 1024) return 10;
        else if (arrayLength <= 16384) return 5;
        else return 1;
    }

    @Override
    public void foldCapacity() {
        if (maxPoolSize > 1) {
            setMaxPoolSize(maxPoolSize / 2);
        } else if (maxPoolSize == 1) {
            setMaxPoolSize(0); // 不允许缓存
        }
    }

    @Override
    public void expandCapacity() {
        if (maxPoolSize > 0) {
            setMaxPoolSize(maxPoolSize * 2);
        } else {
            setMaxPoolSize(2); // 从无限制变为有限
        }
    }
}