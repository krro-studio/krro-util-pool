package top.kzre.krro.util.pool;

/**
 * double 数组池集合，每个数组长度对应一个 DoublesPool。
 */
public final class DoublesHolder extends AbstractPoolsHolder {

    private static final int MAX_CACHE_SMALL  = 50;
    private static final int MAX_CACHE_MEDIUM = 20;
    private static final int MAX_CACHE_LARGE  = 5;

    private static int defaultMaxPoolSize(int length) {
        if (length <= 1024) return MAX_CACHE_SMALL;
        else if (length <= 16384) return MAX_CACHE_MEDIUM;
        else return MAX_CACHE_LARGE;
    }

    public DoublesPool getPool(int length) {
        return getPool(length, defaultMaxPoolSize(length));
    }

    public DoublesPool getPool(int key, int maxPoolSize) {
        return (DoublesPool) poolMap.computeIfAbsent(key, k -> new DoublesPool(key, maxPoolSize));
    }

    public void setMaxPoolSize(int length, int newMax) {
        DoublesPool pool = getPool(length);
        pool.setMaxPoolSize(newMax);
    }

    public void clearAll() {
        for (PoolStat p : poolMap.values()) {
            p.clear();
        }
        poolMap.clear();
    }

    public String stats() {
        StringBuilder sb = new StringBuilder("DoublesHolder stats:\n");
        for (PoolStat p : poolMap.values()) {
            if (p instanceof DoublesPool) {
                DoublesPool dp = (DoublesPool) p;
                sb.append("  length=").append(dp.getArrayLength())
                        .append(", max=").append(dp.getMaxPoolSize())
                        .append(", current=").append(dp.size())
                        .append('\n');
            }
        }
        return sb.toString();
    }

    @Override
    protected int getKeyForPool(PoolStat pool) {
        if (pool instanceof DoublesPool) {
            return ((DoublesPool) pool).getArrayLength();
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