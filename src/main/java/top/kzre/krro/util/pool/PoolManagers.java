package top.kzre.krro.util.pool;

public final class PoolManagers {

    private static final FloatsHolder  FLOATS_HOLDER  = new FloatsHolder();
    private static final IntsHolder    INTS_HOLDER    = new IntsHolder();
    private static final DoublesHolder DOUBLES_HOLDER = new DoublesHolder();
    private static final BytesHolder   BYTES_HOLDER   = new BytesHolder();

    private static final PoolManager FLOATS_MANAGER  = new PoolManageImpl(FLOATS_HOLDER);
    private static final PoolManager INTS_MANAGER    = new PoolManageImpl(INTS_HOLDER);
    private static final PoolManager DOUBLES_MANAGER = new PoolManageImpl(DOUBLES_HOLDER);
    private static final PoolManager BYTES_MANAGER   = new PoolManageImpl(BYTES_HOLDER);

    static {
        FLOATS_MANAGER.start();
        INTS_MANAGER.start();
        DOUBLES_MANAGER.start();
        BYTES_MANAGER.start();
    }

    private PoolManagers() {}

    public static PoolManager floats()  { return FLOATS_MANAGER; }
    public static PoolManager ints()    { return INTS_MANAGER; }
    public static PoolManager doubles() { return DOUBLES_MANAGER; }
    public static PoolManager bytes()   { return BYTES_MANAGER; }
}