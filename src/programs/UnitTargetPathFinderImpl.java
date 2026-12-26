package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return Collections.emptyList();
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (isOutOfBounds(startX, startY) || isOutOfBounds(targetX, targetY)) {
            return Collections.emptyList();
        }

        Set<String> blocked = new HashSet<>();
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                    blocked.add(unit.getxCoordinate() + ":" + unit.getyCoordinate());
                }
            }
        }

        int[][] dist = new int[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        int[][] parentX = new int[WIDTH][HEIGHT];
        int[][] parentY = new int[WIDTH][HEIGHT];

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                dist[x][y] = Integer.MAX_VALUE;
                parentX[x][y] = -1;
                parentY[x][y] = -1;
            }
        }

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[2], b[2]));

        dist[startX][startY] = 0;
        pq.add(new int[]{startX, startY, heuristic(startX, startY, targetX, targetY)});

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int x = current[0];
            int y = current[1];

            if (visited[x][y]) {
                continue;
            }
            visited[x][y] = true;

            if (x == targetX && y == targetY) {
                break;
            }

            for (int[] dir : DIRECTIONS) {
                int nx = x + dir[0];
                int ny = y + dir[1];

                if (isOutOfBounds(nx, ny) || visited[nx][ny]) {
                    continue;
                }
                if (blocked.contains(nx + ":" + ny)) {
                    continue;
                }

                int newDist = dist[x][y] + 1;
                if (newDist < dist[nx][ny]) {
                    dist[nx][ny] = newDist;
                    parentX[nx][ny] = x;
                    parentY[nx][ny] = y;
                    pq.add(new int[]{nx, ny, newDist + heuristic(nx, ny, targetX, targetY)});
                }
            }
        }

        if (dist[targetX][targetY] == Integer.MAX_VALUE) {
            return Collections.emptyList();
        }

        List<Edge> path = new ArrayList<>();
        int cx = targetX;
        int cy = targetY;

        while (true) {
            path.add(new Edge(cx, cy));
            if (cx == startX && cy == startY) {
                break;
            }
            int px = parentX[cx][cy];
            int py = parentY[cx][cy];
            cx = px;
            cy = py;
        }

        Collections.reverse(path);
        return path;
    }

    private boolean isOutOfBounds(int x, int y) {
        return x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT;
    }

    private int heuristic(int x, int y, int targetX, int targetY) {
        return Math.max(Math.abs(x - targetX), Math.abs(y - targetY));
    }
}