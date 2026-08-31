package top.kzre.krro.util.pool;

import java.util.List;

/**
 * 池管理器，负责监控和管理所有池子。
 */
public interface PoolManager {
    /** 获取持有的池集合 */
    <T extends PoolsHolder> T getHolder();

    /** 启动后台监控线程 */
    void start();

    /** 停止监控线程 */
    void stop();

    /** 获取当前统计信息（调试用） */
    String getStats();
}