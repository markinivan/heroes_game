package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {

    private static Unit unitAt(int x, int y) {
        return new Unit("U" + x + "_" + y, "type", 100, 10, 10, "melee", null, null, x, y);
    }

    private static void assertValidStep(Edge a, Edge b) {
        assertTrue(Math.abs(a.getX() - b.getX()) <= 1);
        assertTrue(Math.abs(a.getY() - b.getY()) <= 1);
        assertFalse(a.getX() == b.getX() && a.getY() == b.getY());
    }

    @Test
    void testDirectDiagonalPath() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(0, 0);
        Unit target = unitAt(5, 5);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertFalse(path.isEmpty());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(5, path.get(path.size() - 1).getX());
        assertEquals(5, path.get(path.size() - 1).getY());
        assertEquals(6, path.size());

        for (int i = 1; i < path.size(); i++) {
            assertValidStep(path.get(i - 1), path.get(i));
        }
    }

    @Test
    void testPathAroundObstacle() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(0, 0);
        Unit target = unitAt(3, 0);
        Unit obstacle = unitAt(1, 0);

        List<Edge> path = finder.getTargetPath(attacker, target,
                List.of(attacker, target, obstacle));

        assertFalse(path.isEmpty());
        for (Edge e : path) {
            assertFalse(e.getX() == 1 && e.getY() == 0);
        }
        for (int i = 1; i < path.size(); i++) {
            assertValidStep(path.get(i - 1), path.get(i));
        }
    }

    @Test
    void testNoPathWhenTargetIsolated() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(0, 0);
        Unit target = unitAt(5, 5);

        List<Unit> existing = new ArrayList<>();
        existing.add(attacker);
        existing.add(target);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                existing.add(unitAt(5 + dx, 5 + dy));
            }
        }

        assertTrue(finder.getTargetPath(attacker, target, existing).isEmpty());
    }

    @Test
    void testNoPathWhenAttackerTrapped() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(0, 0);
        Unit target = unitAt(5, 5);

        List<Unit> existing = new ArrayList<>();
        existing.add(attacker);
        existing.add(target);
        existing.add(unitAt(1, 0));
        existing.add(unitAt(0, 1));
        existing.add(unitAt(1, 1));

        assertTrue(finder.getTargetPath(attacker, target, existing).isEmpty());
    }

    @Test
    void testStartEqualsTarget() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(5, 5);
        Unit target = unitAt(5, 5);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));
        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(5, path.get(0).getY());
    }

    @Test
    void testOutOfBoundsReturnsEmpty() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = unitAt(-1, 0);
        Unit target = unitAt(5, 5);

        assertTrue(finder.getTargetPath(attacker, target, List.of(attacker, target)).isEmpty());
    }
}