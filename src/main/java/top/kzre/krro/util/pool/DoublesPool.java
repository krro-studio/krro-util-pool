package top.kzre.krro.util.pool;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 固定长度的双精度浮点数组对象池。
 * <p>
 * 线程安全，使用无锁队列 + 原子整数维护池大小，防止缓存无限膨胀。
 */
public class DoublesPool {

    private final int arrayLength;
    private final int maxPoolSize;
    private final Queue<double[]> pool = new ConcurrentLinkedQueue<>();
    private final AtomicInteger size = new AtomicInteger(0);

    /**
     * 创建指定长度和最大缓存数的池。
     *
     * @param arrayLength  数组长度（必须 ≥ 0）
     * @param maxPoolSize  最大空闲数量（≤0 表示无上限）
     */
    public DoublesPool(int arrayLength, int maxPoolSize) {
        if (arrayLength < 0) {
            throw new IllegalArgumentException("arrayLength must be non-negative");
        }
        this.arrayLength = arrayLength;
        this.maxPoolSize = maxPoolSize;
    }

    /**
     * 创建无上限的数组池。
     */
    public DoublesPool(int arrayLength) {
        this(arrayLength, -1);
    }

    /**
     * 从池中获取一个数组。
     *
     * @return 长度固定为 arrayLength 的 double[]
     */
    public double[] acquire() {
        double[] array = pool.poll();
        if (array != null) {
            size.decrementAndGet();
            return array;
        }
        return new double[arrayLength];
    }

    /**
     * 归还数组到池中。
     * <p>
     * 如果当前池中空闲数量已达到上限，则直接丢弃该数组（由 GC 回收）。
     * 否则，将数组放入队列，并增加计数。
     *
     * @param array 要归还的数组（长度必须匹配）
     * @throws IllegalArgumentException 如果数组长度不匹配
     */
    public void release(double[] array) {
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

    /**
     * 返回当前池中空闲数组的数量（近似值，供监控使用）。
     */
    public int size() {
        return size.get();
    }

    /**
     * 清空池中所有空闲数组，释放内存。
     */
    public void clear() {
        pool.clear();
        size.set(0);
    }
}