package top.kzre.krro.util.pool;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class PoolManageImpl implements PoolManager {
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "PoolManager-Monitor");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean started = new AtomicBoolean(false);
    private final PoolsHolder holder;
    private volatile long monitorIntervalMs = 5000;

    public PoolManageImpl(PoolsHolder holder) {
        this.holder = holder;
    }

    public PoolManageImpl(PoolsHolder holder, long monitorIntervalMs) {
        this.holder = holder;
        this.monitorIntervalMs = monitorIntervalMs;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T extends PoolsHolder> T getHolder() {
        return (T) holder;
    }

    @Override
    public void start() {
        if (started.compareAndSet(false, true)) {
            scheduler.scheduleAtFixedRate(this::monitor, monitorIntervalMs, monitorIntervalMs, TimeUnit.MILLISECONDS);
        }
    }

    @Override
    public void stop() {
        if (started.compareAndSet(true, false)) {
            scheduler.shutdownNow();
        }
    }

    @Override
    public String getStats() {
        StringBuilder sb = new StringBuilder("PoolManager Stats:\n");
        List<PoolStat> pools = holder.getPools();
        for (PoolStat p : pools) {
            sb.append("  Priority=").append(p.priority())
                    .append(", currentMemory=").append(p.currentMemory())
                    .append(" bytes, maxMemory=").append(p.maxMemory())
                    .append(" bytes\n");
        }
        return sb.toString();
    }

    private void monitor() {
        try {
            int totalMemory = 0;
            List<PoolStat> pools = holder.getPools();
            for (PoolStat p : pools) {
                totalMemory += p.currentMemory();
            }
            int memoryLimit = holder.getMemoryLimit();
            if (memoryLimit > 0 && totalMemory > memoryLimit) {
                // 需要清理，按优先级排序（低优先级先清理）
                pools.sort(Comparator.comparingInt(PoolStat::priority));
                for (PoolStat p : pools) {
                    if (totalMemory <= memoryLimit) break;
                    // 如果单个池超过其最大允许，先折叠
                    if (p.maxMemory() > 0 && p.currentMemory() > p.maxMemory()) {
                        p.foldCapacity();
                        totalMemory = recalcTotal(pools);
                    } else {
                        // 否则按比例折叠所有池
                        double ratio = (double) memoryLimit / totalMemory;
                        for (PoolStat pool : pools) {
                            if (ratio < 0.8) {
                                pool.foldCapacity();
                            }
                        }
                        break;
                    }
                }
            } else if (memoryLimit > 0 && totalMemory < (long) memoryLimit * 0.6) {
                // 内存充裕，尝试扩展
                for (PoolStat p : pools) {
                    if (p.currentMemory() < p.maxMemory()) {
                        p.expandCapacity();
                    }
                }
            }
        } catch (Exception e) {
            // 监控线程不应抛出异常
            e.printStackTrace();
        }
    }

    private int recalcTotal(List<PoolStat> pools) {
        int total = 0;
        for (PoolStat p : pools) total += p.currentMemory();
        return total;
    }
}