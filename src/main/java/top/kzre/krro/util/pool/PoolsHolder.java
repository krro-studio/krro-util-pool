package top.kzre.krro.util.pool;

import java.util.List;

/**
 * 池集合持有者，提供对池的访问和管理。
 */
public interface PoolsHolder {
    /** 获取所有池的统计信息 */
    List<PoolStat> getPools();

    /** 销毁指定的池子（释放其所有空闲数组） */
    void destroyPool(PoolStat pool);

    /** 获取全局内存限制（字节） */
    int getMemoryLimit();

    /** 设置全局内存限制（字节） */
    void setMemoryLimit(int memoryLimit);

    /** 获取单个池的最大内存限制（字节），0 表示无限制 */
    int getMaxPoolMemory();

    /** 设置单个池的最大内存限制（字节） */
    void setMaxPoolMemory(int maxPoolMemory);
}