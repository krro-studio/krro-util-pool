package top.kzre.krro.util.pool;

/**
 * 单个池的统计与调控接口。
 */
public interface PoolStat {
    /** 当前内存占用（字节） */
    int currentMemory();

    /** 该池允许的最大内存占用（字节） */
    int maxMemory();

    /** 优先级（数字越大越重要，清理时优先保留） */
    int priority();

    /** 容量折半（用于内存不足时） */
    void foldCapacity();

    /** 容量翻倍（用于内存充裕时） */
    void expandCapacity();

    /** 清空池子 */
    void clear();
}