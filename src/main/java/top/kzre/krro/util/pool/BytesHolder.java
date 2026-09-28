package top.kzre.krro.util.pool;

/**
 * byte 数组池集合，每个数组长度对应一个 BytesPool。
 */
public final class BytesHolder extends AbstractPoolsHolder {

    private static final int MAX_CACHE_SMALL  = 50;
    private static final int MAX_CACHE_MEDIUM = 20;
    private static final int MAX_CACHE_LARGE  = 5;

    private static int defaultMaxPoolSize(int length) {
        if (length <= 1024) return MAX_CACHE_SMALL;
        else if (length <= 16384) return MAX_CACHE_MEDIUM;
        else return MAX_CACHE_LARGE;
    }

    public BytesPool getPool(int length) {
        return getPool(length, defaultMaxPoolSize(length));
    }

    public BytesPool getPool(int key, int maxPoolSize) {
        return (BytesPool) poolMap.computeIfAbsent(key, k -> new BytesPool(key, maxPoolSize));
    }

    public void setMaxPoolSize(int length, int newMax) {
        BytesPool pool = getPool(length);
        pool.setMaxPoolSize(newMax);
    }

    public void clearAll() {
        for (PoolStat p : poolMap.values()) {
            p.clear();
        }
        poolMap.clear();
    }

    public String stats() {
        StringBuilder sb = new StringBuilder("BytesHolder stats:\n");
        for (PoolStat p : poolMap.values()) {
            if (p instanceof BytesPool) {
                BytesPool bp = (BytesPool) p;
                sb.append("  length=").append(bp.getArrayLength())
                        .append(", max=").append(bp.getMaxPoolSize())
                        .append(", current=").append(bp.size())
                        .append('\n');
            }
        }
        return sb.toString();
    }

    @Override
    protected int getKeyForPool(PoolStat pool) {
        if (pool instanceof BytesPool) {
            return ((BytesPool) pool).getArrayLength();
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