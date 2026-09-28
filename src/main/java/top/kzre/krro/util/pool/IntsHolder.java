package top.kzre.krro.util.pool;

/**
 * int 数组池集合，每个数组长度对应一个 IntsPool。
 * 实现 PoolsHolder，用于统一内存管理。
 */
public final class IntsHolder extends AbstractPoolsHolder {

    private static final int MAX_CACHE_SMALL  = 50;
    private static final int MAX_CACHE_MEDIUM = 20;
    private static final int MAX_CACHE_LARGE  = 5;

    private static int defaultMaxPoolSize(int length) {
        if (length <= 1024) return MAX_CACHE_SMALL;
        else if (length <= 16384) return MAX_CACHE_MEDIUM;
        else return MAX_CACHE_LARGE;
    }

    public IntsPool getPool(int length) {
        return getPool(length, defaultMaxPoolSize(length));
    }

    public IntsPool getPool(int key, int maxPoolSize) {
        return (IntsPool) poolMap.computeIfAbsent(key, k -> new IntsPool(key, maxPoolSize));
    }

    public void setMaxPoolSize(int length, int newMax) {
        IntsPool pool = getPool(length);
        pool.setMaxPoolSize(newMax);
    }

    public void clearAll() {
        for (PoolStat p : poolMap.values()) {
            p.clear();
        }
        poolMap.clear();
    }

    public String stats() {
        StringBuilder sb = new StringBuilder("IntsHolder stats:\n");
        for (PoolStat p : poolMap.values()) {
            if (p instanceof IntsPool) {
                IntsPool ip = (IntsPool) p;
                sb.append("  length=").append(ip.getArrayLength())
                        .append(", max=").append(ip.getMaxPoolSize())
                        .append(", current=").append(ip.size())
                        .append('\n');
            }
        }
        return sb.toString();
    }

    @Override
    protected int getKeyForPool(PoolStat pool) {
        if (pool instanceof IntsPool) {
            return ((IntsPool) pool).getArrayLength();
        }
        return -1;
    }

    @Override
    public void destroyPool(PoolStat pool) {
        if (pool != null) {
            int key = getKeyForPool(pool);
            if (key != -1) {
                pool.clear();
                poolMap.remove(key);
            }
        }
    }
}