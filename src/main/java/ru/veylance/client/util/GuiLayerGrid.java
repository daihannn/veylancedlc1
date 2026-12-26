package ru.veylance.client.util;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GuiLayerGrid {
    private static final Logger LOGGER;
    private static final int TARGET_COLUMNS = 24;
    private static final int TARGET_ROWS = 16;
    private static final int MIN_CELL_SIZE = 8;
    private static final int RECENT_ENTRY_SCAN_COUNT = 8;
    private static final VarHandle CURRENT_NODE_HANDLE;
    private Object stratumRoot;
    private int cellSize = 8;
    private int columns = 1;
    private int rows = 1;
    private int[][] entryIndicesByCell = new int[1][];
    private int[] cellEntryCounts = new int[1];
    private int[] entryBounds = new int[1024];
    private int[] entryDepths = new int[256];
    private Object[] entryNodes = new Object[256];
    private int entryCount;
    private int maxDepth = -1;

    public static boolean isAvailable() {
        return CURRENT_NODE_HANDLE != null;
    }

    public static void setCurrentNode(GuiRenderState renderState, Object node) {
        CURRENT_NODE_HANDLE.set((GuiRenderState)renderState, (Object)node);
    }

    public void reset(Object root, int viewportWidth, int viewportHeight) {
        Arrays.fill(this.entryNodes, 0, this.entryCount, null);
        this.stratumRoot = root;
        this.entryCount = 0;
        this.maxDepth = -1;
        int i = Math.max(1, viewportWidth);
        int i2 = Math.max(1, viewportHeight);
        this.cellSize = Math.max(8, Math.max(ceilDivide(i, 24), ceilDivide(i2, 16)));
        this.columns = ceilDivide(i, this.cellSize);
        this.rows = ceilDivide(i2, this.cellSize);
        if (this.cellEntryCounts.length != this.columns * this.rows) {
            this.entryIndicesByCell = new int[this.columns * this.rows][];
            this.cellEntryCounts = new int[this.columns * this.rows];
        } else {
            Arrays.fill(this.cellEntryCounts, 0);
        }
    }

    public boolean isForRoot(Object root) {
        return this.stratumRoot == root;
    }

    public void add(ScreenRectangle bounds, Object node, int depth, Object root) {
        if (bounds != null && root == this.stratumRoot) {
            int entryCount = this.entryCount;
            if (entryCount == this.entryDepths.length) {
                this.entryDepths = Arrays.copyOf(this.entryDepths, entryCount * 2);
                this.entryBounds = Arrays.copyOf(this.entryBounds, entryCount * 8);
                this.entryNodes = Arrays.copyOf(this.entryNodes, entryCount * 2);
            }

            int obj = bounds.left();
            int i = bounds.top();
            int i2 = bounds.right();
            int i3 = bounds.bottom();
            int i4 = entryCount * 4;
            this.entryBounds[i4] = obj;
            this.entryBounds[i4 + 1] = i;
            this.entryBounds[i4 + 2] = i2;
            this.entryBounds[i4 + 3] = i3;
            this.entryDepths[entryCount] = depth;
            this.entryNodes[entryCount] = node;
            this.entryCount++;
            this.maxDepth = Math.max(this.maxDepth, depth);
            int i5 = this.cellColumn(obj);
            int i6 = this.cellColumn(i2 > obj ? i2 - 1 : obj);
            int i7 = this.cellRow(i);
            int i8 = this.cellRow(i3 > i ? i3 - 1 : i);

            for (int i9 = i7; i9 <= i8; i9++) {
                for (int i10 = i5; i10 <= i6; i10++) {
                    int obj2 = i9 * this.columns + i10;
                    int[] ints = this.entryIndicesByCell[obj2];
                    int i11 = this.cellEntryCounts[obj2];
                    if (ints == null) {
                        ints = this.entryIndicesByCell[obj2] = new int[8];
                    } else if (i11 == ints.length) {
                        ints = this.entryIndicesByCell[obj2] = Arrays.copyOf(ints, i11 * 2);
                    }

                    ints[i11] = entryCount;
                    this.cellEntryCounts[obj2] = i11 + 1;
                }
            }
        }
    }

    public Object findTopIntersecting(ScreenRectangle bounds) {
        int obj = bounds.left();
        int i = bounds.top();
        int i2 = bounds.right();
        int i3 = bounds.bottom();
        int i4 = this.cellColumn(obj);
        int i5 = this.cellColumn(i2 > obj ? i2 - 1 : obj);
        int i6 = this.cellRow(i);
        int i7 = this.cellRow(i3 > i ? i3 - 1 : i);
        int i8 = -1;
        int i9 = -1;
        int i10 = this.entryCount - 1;

        for (int i11 = Math.max(0, this.entryCount - 8); i10 >= i11; i10--) {
            int obj2 = this.entryDepths[i10];
            if (obj2 > i9) {
                int obj3 = i10 * 4;
                if (this.entryBounds[obj3] < i2
                    && this.entryBounds[obj3 + 2] > obj
                    && this.entryBounds[obj3 + 1] < i3
                    && this.entryBounds[obj3 + 3] > i) {
                    if (obj2 == this.maxDepth) {
                        return this.entryNodes[i10];
                    }

                    i8 = i10;
                    i9 = obj2;
                }
            }
        }

        for (int i14 = i6; i14 <= i7; i14++) {
            for (int i15 = i4; i15 <= i5; i15++) {
                int obj6 = i14 * this.columns + i15;
                int[] ints = this.entryIndicesByCell[obj6];

                for (int i12 = this.cellEntryCounts[obj6] - 1; i12 >= 0; i12--) {
                    int obj4 = ints[i12];
                    int i13 = this.entryDepths[obj4];
                    if (i13 > i9) {
                        int obj5 = obj4 * 4;
                        if (this.entryBounds[obj5] < i2
                            && this.entryBounds[obj5 + 2] > obj
                            && this.entryBounds[obj5 + 1] < i3
                            && this.entryBounds[obj5 + 3] > i) {
                            if (i13 == this.maxDepth) {
                                return this.entryNodes[obj4];
                            }

                            i8 = obj4;
                            i9 = i13;
                        }
                    }
                }
            }
        }

        return i8 < 0 ? null : this.entryNodes[i8];
    }

    private int cellColumn(int x) {
        return x <= 0 ? 0 : Math.min(this.columns - 1, x / this.cellSize);
    }

    private int cellRow(int y) {
        return y <= 0 ? 0 : Math.min(this.rows - 1, y / this.cellSize);
    }

    private static int ceilDivide(int value, int divisor) {
        return (value + divisor - 1) / divisor;
    }

    private static VarHandle findCurrentNodeHandle() {
        try {
            Class obj = Class.forName(GuiRenderState.class.getName() + "$Node", false, GuiRenderState.class.getClassLoader());
            return MethodHandles.privateLookupIn(GuiRenderState.class, MethodHandles.lookup()).findVarHandle(GuiRenderState.class, "current", obj);
        } catch (Throwable failure) {
            if (!(failure instanceof RuntimeException) && !(failure instanceof ReflectiveOperationException)) {
                throw Exceptions.rethrow(failure);
            }

            Exception obj2 = (Exception)failure;
            LOGGER.warn("GUI layer grid off, the vanilla layer search stays: {}", obj2.toString());
            return null;
        }

    }

    static {
        Logger logger = LoggerFactory.getLogger("veylance/gui");
        LOGGER = logger;
        VarHandle currentNodeHandle = findCurrentNodeHandle();
        CURRENT_NODE_HANDLE = currentNodeHandle;
    }

    public interface Layer {
        public int veylance$depth();

        public Object veylance$root();

        public GuiLayerGrid veylance$grid();

        public void veylance$setGrid(GuiLayerGrid guiLayerGrid);
    }
}
