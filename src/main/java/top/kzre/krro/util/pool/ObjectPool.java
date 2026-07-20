package top.kzre.krro.util.pool;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * 线程安全的泛型对象池，用于复用任意类型的对象实例。
 * <p>
 * 当池中有空闲对象时，{@link #acquire()} 会返回其中一个；
 * 若池为空，则通过工厂 {@link Supplier} 创建新实例。
 * 归还时可通过可选的 {@link Consumer} 重置对象状态，避免脏数据。
 *
 * @param <T> 对象类型
 */
public class ObjectPool<T> {

    private final Supplier<T> factory;
    private final Consumer<T> resetter;
    private final int maxPoolSize;
    private final Queue<T> pool = new ConcurrentLinkedQueue<>();
    private final AtomicInteger size = new AtomicInteger(0);

    /**
     * 创建对象池。
     *
     * @param factory     创建新对象的工厂（必须非 null）
     * @param maxPoolSize 池中最大空闲对象数量（≤0 表示无上限）
     * @param resetter    归还时对对象执行的重置操作（可为 null）
     */
    public ObjectPool(Supplier<T> factory, int maxPoolSize, Consumer<T> resetter) {
        if (factory == null) {
            throw new IllegalArgumentException("factory must not be null");
        }
        this.factory = factory;
        this.maxPoolSize = maxPoolSize;
        this.resetter = resetter;
    }

    /**
     * 创建对象池，不进行重置操作。
     *
     * @param factory     创建新对象的工厂
     * @param maxPoolSize 最大空闲数量
     */
    public ObjectPool(Supplier<T> factory, int maxPoolSize) {
        this(factory, maxPoolSize, null);
    }

    /**
     * 创建无上限且无重置的对象池。
     *
     * @param factory 工厂
     */
    public ObjectPool(Supplier<T> factory) {
        this(factory, -1, null);
    }

    /**
     * 从池中获取一个对象。
     * <p>
     * 如果池中有空闲对象，则返回并移除它；否则通过工厂新建一个。
     *
     * @return 可用的对象实例
     */
    public T acquire() {
        T obj = pool.poll();
        if (obj != null) {
            size.decrementAndGet();
            return obj;
        }
        return factory.get();
    }

    /**
     * 将对象归还到池中以便复用。
     * <p>
     * 归还前会调用重置器（如果提供），然后尝试放入池中。
     * 若当前池大小已达上限，则直接丢弃该对象（由 GC 回收）。
     *
     * @param obj 要归还的对象（可为 null，此时不进行任何操作）
     */
    public void release(T obj) {
        if (obj == null) {
            return;
        }
        // 执行重置
        if (resetter != null) {
            resetter.accept(obj);
        }
        // 检查池容量
        if (maxPoolSize > 0 && size.get() >= maxPoolSize) {
            return; // 丢弃
        }
        pool.offer(obj);
        size.incrementAndGet();
    }

    /**
     * 返回当前池中空闲对象的数量（近似值，供监控使用）。
     */
    public int size() {
        return size.get();
    }

    /**
     * 清空池中所有空闲对象，释放内存。
     */
    public void clear() {
        pool.clear();
        size.set(0);
    }
}