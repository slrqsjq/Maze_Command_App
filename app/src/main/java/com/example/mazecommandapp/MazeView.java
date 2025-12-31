package com.example.mazecommandapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class MazeView extends View {
    private int[][] maze;
    private int mazeSize = 10;
    private int playerX = 0;
    private int playerY = 0;
    private int endX;
    private int endY;
    private float cellSize;

    private Paint wallPaint;
    private Paint pathPaint;
    private Paint playerPaint;
    private Paint endPaint;
    private Paint[] colorPaints;
    private Paint shadowPaint;
    private Paint gridLinePaint;    // 新增：网格线

    private List<ColorCell> coloredCells;
    private OnCellEnterListener cellEnterListener;
    private OnMazeCompleteListener mazeCompleteListener;

    private static final int WALL = 1;
    private static final int PATH = 0;
    private static final float PADDING = 12f; // 内边距

    public interface OnCellEnterListener {
        void onColoredCellEnter(int colorIndex);
    }

    public interface OnMazeCompleteListener {
        void onMazeComplete();
    }

    public static class ColorCell {
        int x, y, colorIndex;
        boolean visited;

        public ColorCell(int x, int y, int colorIndex) {
            this.x = x;
            this.y = y;
            this.colorIndex = colorIndex;
            this.visited = false;
        }
    }

    public MazeView(Context context) {
        super(context);
        init();
    }

    public MazeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 墙壁：深色
        wallPaint = new Paint();
        wallPaint.setColor(0xFF2C3E50); // 深灰蓝色
        wallPaint.setStyle(Paint.Style.FILL);
        wallPaint.setAntiAlias(true);

        // 路径：纯白色
        pathPaint = new Paint();
        pathPaint.setColor(0xFFFFFFFF); // 纯白色
        pathPaint.setStyle(Paint.Style.FILL);
        pathPaint.setAntiAlias(true);

        // 网格线：浅灰色（用于分隔白色格子）
        gridLinePaint = new Paint();
        gridLinePaint.setColor(0xFFD5D8DC); // 浅灰色
        gridLinePaint.setStyle(Paint.Style.STROKE);
        gridLinePaint.setStrokeWidth(1.2f);
        gridLinePaint.setAntiAlias(true);

        // 先准备彩色方块画笔数组的颜色列表
        colorPaints = new Paint[8];
        int[] colors = {0xFFE74C3C, 0xFFE67E22, 0xFFF39C12, 0xFF27AE60,
                0xFF3498DB, 0xFF9B59B6, 0xFFFD79A8, 0xFF00CEC9};
        for (int i = 0; i < colors.length; i++) {
            colorPaints[i] = new Paint();
            colorPaints[i].setColor(colors[i]);
            colorPaints[i].setStyle(Paint.Style.FILL);
            colorPaints[i].setAntiAlias(true);
        }

        // playerPaint：确保颜色不与 colorPaints 重复
        playerPaint = new Paint();
        int uniquePlayerColor = pickUniqueColor(colors);
        playerPaint.setColor(uniquePlayerColor);
        playerPaint.setStyle(Paint.Style.FILL);
        playerPaint.setAntiAlias(true);
        playerPaint.setShadowLayer(10, 0, 0, 0x80000000);

        endPaint = new Paint();
        endPaint.setColor(0xFF2ECC71);
        endPaint.setStyle(Paint.Style.FILL);
        endPaint.setAntiAlias(true);
        endPaint.setShadowLayer(15, 0, 0, 0x802ECC71);

        shadowPaint = new Paint();
        shadowPaint.setColor(0x40000000);
        shadowPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setAntiAlias(true);

        coloredCells = new ArrayList<>();
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    /**
     * 从随机色或备选色中挑选一个不在 forbiddenColors 列表中的颜色
     */
    private int pickUniqueColor(int[] forbiddenColors) {
        Random rand = new Random();
        int tries = 0;
        while (tries < 1000) {
            // 生成一个不含透明通道的随机 RGB 值，并加上 FF 的 alpha
            int rgb = rand.nextInt(0xFFFFFF);
            int color = 0xFF000000 | rgb;

            boolean conflict = false;
            for (int f : forbiddenColors) {
                if (f == color) {
                    conflict = true;
                    break;
                }
            }
            if (!conflict) return color;
            tries++;
        }

        // 如果随机生成多次都冲突（理论上很难），使用一组备选颜色并返回第一个不冲突的
        int[] candidates = {
                0xFF2C3E50, // 深灰蓝
                0xFF95A5A6, // 淡灰
                0xFF7F8C8D, // 灰
                0xFF1ABC9C, // 绿松石（注意：若出现冲突会被跳过）
                0xFF8E44AD, // 紫
                0xFFF1C40F  // 黄
        };
        for (int c : candidates) {
            boolean conflict = false;
            for (int f : forbiddenColors) {
                if (f == c) { conflict = true; break; }
            }
            if (!conflict) return c;
        }

        // 极端回退：若所有候选都冲突，则返回一个固定但保证 alpha 的颜色（几乎不会到这里）
        return 0xFFFF00FF; // 品红，最后保险值
    }

    /**
     * 生成迷宫
     * 关键改动：起点随机化并在强制路径上做随机化/修剪，避免边缘偏置（与之前逻辑一致）
     */
    public void generateMaze(int size, int coloredPercent) {
        this.mazeSize = size;
        this.maze = new int[mazeSize][mazeSize];
        this.coloredCells.clear();

        // 初始化全部为墙
        for (int i = 0; i < mazeSize; i++) {
            for (int j = 0; j < mazeSize; j++) {
                maze[i][j] = WALL;
            }
        }

        // 选择一个随机起点（偶数索引），以2步为单位进行递归回溯生成迷宫，减少边缘偏置
        Random rand = new Random();
        int maxCells = (mazeSize + 1) / 2; // 偶数索引数量
        int startX = rand.nextInt(maxCells) * 2;
        int startY = rand.nextInt(maxCells) * 2;

        generateMazeRecursive(startX, startY);

        // 起点与终点位置（固定为左上和右下）
        playerX = 0;
        playerY = 0;
        endX = mazeSize - 1;
        endY = mazeSize - 1;

        // 确保入口和出口为通路（但不直接大面积打开边界）
        maze[0][0] = PATH;
        maze[endY][endX] = PATH;

        // 确保从起点到终点有路径（若没有则强制创建一条更随机的路径）
        ensurePath();

        // 添加彩色方块
        addColoredCells(coloredPercent);

        invalidate();
    }

    // 递归回溯生成 —— 保持原逻辑（以2步跳跃来保证迷宫的"墙-通路"结构）
    private void generateMazeRecursive(int x, int y) {
        maze[y][x] = PATH;

        List<int[]> directions = new ArrayList<>();
        directions.add(new int[]{0, -1}); // 上
        directions.add(new int[]{1, 0});  // 右
        directions.add(new int[]{0, 1});  // 下
        directions.add(new int[]{-1, 0}); // 左

        Collections.shuffle(directions);

        for (int[] dir : directions) {
            int nx = x + dir[0] * 2;
            int ny = y + dir[1] * 2;

            if (nx >= 0 && nx < mazeSize && ny >= 0 && ny < mazeSize && maze[ny][nx] == WALL) {
                // 把中间那个格子挖通
                maze[y + dir[1]][x + dir[0]] = PATH;
                generateMazeRecursive(nx, ny);
            }
        }
    }

    private void ensurePath() {
        // 使用BFS确保从起点到终点有路径
        boolean[][] visited = new boolean[mazeSize][mazeSize];
        List<int[]> queue = new ArrayList<>();
        queue.add(new int[]{0, 0});
        if (maze[0][0] == PATH) visited[0][0] = true;

        int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        while (!queue.isEmpty()) {
            int[] current = queue.remove(0);
            int x = current[0];
            int y = current[1];

            if (x == endX && y == endY) {
                return; // 已经有路径
            }

            for (int[] dir : dirs) {
                int nx = x + dir[0];
                int ny = y + dir[1];

                if (nx >= 0 && nx < mazeSize && ny >= 0 && ny < mazeSize
                        && !visited[ny][nx] && maze[ny][nx] == PATH) {
                    visited[ny][nx] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }

        // 如果没有路径，强制创建一条（更加随机化的路线，避免直线）
        createForcedPath();
    }

    /**
     * 强制构建一条从(0,0)到(endX,endY)的路径
     * 改动：使用随机交替（优先横/优先纵的随机选择），生成更"曲折"的路径，而不是一直先x再y。
     */
    private void createForcedPath() {
        Random rand = new Random();
        int x = 0, y = 0;

        // 走到终点，优先随机选择横向或纵向移动，使路径更不规则
        while (x != endX || y != endY) {
            maze[y][x] = PATH;

            boolean canMoveX = x < endX;
            boolean canMoveY = y < endY;

            if (canMoveX && canMoveY) {
                // 随机决定先横还是先纵，制造折返
                if (rand.nextBoolean()) {
                    x++;
                } else {
                    y++;
                }
            } else if (canMoveX) {
                x++;
            } else if (canMoveY) {
                y++;
            } else {
                // 已经到达（一般不会到这里）
                break;
            }

            maze[y][x] = PATH;
        }

        // 额外修剪边缘偏置
        trimEdgeBias();
    }

    /**
     * 简单修剪函数：如果第一行或最后一列有过多通路格子，将随机把其中部分格子变回墙，但会在最后再次确保连通性（调用 ensurePath()）
     */
    private void trimEdgeBias() {
        Random rand = new Random();

        // 修剪第一行（除起点）
        int topRowPathCount = 0;
        for (int j = 0; j < mazeSize; j++) {
            if (maze[0][j] == PATH) topRowPathCount++;
        }
        // 如果第一行通路过多（超过一半），随机关闭若干
        if (topRowPathCount > mazeSize / 2) {
            int toClose = topRowPathCount - mazeSize / 2;
            for (int k = 0; k < toClose; k++) {
                int attempts = 0;
                while (attempts < 20) {
                    int j = rand.nextInt(mazeSize);
                    if (j == 0) { attempts++; continue; } // 不关起点
                    if (maze[0][j] == PATH) {
                        // 临时关闭
                        maze[0][j] = WALL;
                        break;
                    }
                    attempts++;
                }
            }
        }

        // 修剪最后一列（除终点）
        int rightColPathCount = 0;
        for (int i = 0; i < mazeSize; i++) {
            if (maze[i][mazeSize - 1] == PATH) rightColPathCount++;
        }
        if (rightColPathCount > mazeSize / 2) {
            int toClose = rightColPathCount - mazeSize / 2;
            for (int k = 0; k < toClose; k++) {
                int attempts = 0;
                while (attempts < 20) {
                    int i = rand.nextInt(mazeSize);
                    if (i == mazeSize - 1) { attempts++; continue; } // 不关终点
                    if (maze[i][mazeSize - 1] == PATH) {
                        maze[i][mazeSize - 1] = WALL;
                        break;
                    }
                    attempts++;
                }
            }
        }

        // 再次确保连通性
        ensurePath();
    }

    private void addColoredCells(int percent) {
        Random rand = new Random();
        List<int[]> pathCells = new ArrayList<>();

        // 收集所有路径格子
        for (int i = 0; i < mazeSize; i++) {
            for (int j = 0; j < mazeSize; j++) {
                if (maze[i][j] == PATH &&
                        !(i == playerY && j == playerX) &&
                        !(i == endY && j == endX)) {
                    pathCells.add(new int[]{j, i});
                }
            }
        }

        int coloredCount = (int) (pathCells.size() * percent / 100.0);
        Collections.shuffle(pathCells);

        for (int i = 0; i < Math.min(coloredCount, pathCells.size()); i++) {
            int[] cell = pathCells.get(i);
            int colorIndex = rand.nextInt(8);
            coloredCells.add(new ColorCell(cell[0], cell[1], colorIndex));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (maze == null) return;

        int width = getWidth();
        int height = getHeight();

        // 计算可用空间（减去内边距）
        float availableWidth = width - PADDING * 2;
        float availableHeight = height - PADDING * 2;
        cellSize = Math.min(availableWidth, availableHeight) / (float) mazeSize;

        // 计算偏移量，使迷宫居中
        float offsetX = (width - cellSize * mazeSize) / 2;
        float offsetY = (height - cellSize * mazeSize) / 2;

        // 绘制迷宫格子
        for (int i = 0; i < mazeSize; i++) {
            for (int j = 0; j < mazeSize; j++) {
                float left = offsetX + j * cellSize;
                float top = offsetY + i * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                RectF rect = new RectF(left, top, right, bottom);

                if (maze[i][j] == WALL) {
                    // 墙壁：深色填充
                    canvas.drawRect(rect, wallPaint);
                } else {
                    // 路径：白色填充
                    canvas.drawRect(rect, pathPaint);

                    // 绘制网格线，使白色格子之间有分界
                    canvas.drawRect(rect, gridLinePaint);
                }
            }
        }

        // 绘制彩色方块
        for (ColorCell cell : coloredCells) {
            if (!cell.visited) {
                float left = offsetX + cell.x * cellSize;
                float top = offsetY + cell.y * cellSize;
                float right = left + cellSize;
                float bottom = top + cellSize;

                RectF rect = new RectF(left + 6, top + 6, right - 6, bottom - 6);
                canvas.drawRoundRect(rect, 10, 10, colorPaints[cell.colorIndex]);
            }
        }

        // 绘制终点（星星效果）
        float endLeft = offsetX + endX * cellSize;
        float endTop = offsetY + endY * cellSize;
        float endCenterX = endLeft + cellSize / 2;
        float endCenterY = endTop + cellSize / 2;

        // 绘制光晕
        canvas.drawCircle(endCenterX, endCenterY, cellSize * 0.45f, shadowPaint);
        canvas.drawCircle(endCenterX, endCenterY, cellSize * 0.38f, endPaint);

        // 绘制玩家
        float playerLeft = offsetX + playerX * cellSize;
        float playerTop = offsetY + playerY * cellSize;
        float playerCenterX = playerLeft + cellSize / 2;
        float playerCenterY = playerTop + cellSize / 2;

        canvas.drawCircle(playerCenterX, playerCenterY, cellSize * 0.42f, playerPaint);
    }

    public boolean movePlayer(int dx, int dy) {
        int newX = playerX + dx;
        int newY = playerY + dy;

        if (newX >= 0 && newX < mazeSize && newY >= 0 && newY < mazeSize
                && maze[newY][newX] != WALL) {
            playerX = newX;
            playerY = newY;
            invalidate();

            checkColoredCell();

            if (playerX == endX && playerY == endY) {
                if (mazeCompleteListener != null) {
                    mazeCompleteListener.onMazeComplete();
                }
            }

            return true;
        }
        return false;
    }

    private void checkColoredCell() {
        for (ColorCell cell : coloredCells) {
            if (cell.x == playerX && cell.y == playerY && !cell.visited) {
                cell.visited = true;
                if (cellEnterListener != null) {
                    cellEnterListener.onColoredCellEnter(cell.colorIndex);
                }
                break;
            }
        }
    }

    public void setOnCellEnterListener(OnCellEnterListener listener) {
        this.cellEnterListener = listener;
    }

    public void setOnMazeCompleteListener(OnMazeCompleteListener listener) {
        this.mazeCompleteListener = listener;
    }
}