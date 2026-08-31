package top.kzre.krro.util.pool;

public final class PoolManagers {
    private static final FloatsHolder FLOATS_HOLDER = new FloatsHolder();
    private static final PoolManager FLOATS_MANAGER = new PoolManageImpl(FLOATS_HOLDER);

    static {
        FLOATS_MANAGER.start();
    }

    public static PoolManager floats() {
        return FLOATS_MANAGER;
    }

     static FloatsHolder floatsHolder() {
        return FLOATS_HOLDER;
    }
}