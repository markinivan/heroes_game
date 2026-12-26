package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {

    private static Unit unitAt(int x) {
        return new Unit("U" + x, "type", 100, 10, 10, "melee", null, null, x, 0);
    }

    @Test
    void testLeftArmyTargetChoosesRightmost() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(unitAt(0), unitAt(1), unitAt(2))), true);
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getxCoordinate());
    }

    @Test
    void testRightArmyTargetChoosesLeftmost() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(unitAt(0), unitAt(1), unitAt(2))), false);
        assertEquals(1, result.size());
        assertEquals(0, result.get(0).getxCoordinate());
    }

    @Test
    void testMultipleRows() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<List<Unit>> rows = List.of(
                List.of(unitAt(0), unitAt(1)),
                List.of(unitAt(0), unitAt(1)),
                List.of(unitAt(0), unitAt(1))
        );
        List<Unit> result = finder.getSuitableUnits(rows, true);
        assertEquals(3, result.size());
        for (Unit u : result) {
            assertEquals(1, u.getxCoordinate());
        }
    }

    @Test
    void testDeadUnitsSkipped() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit dead = unitAt(2);
        dead.setAlive(false);
        Unit alive0 = unitAt(0);
        Unit alive1 = unitAt(1);

        List<Unit> result = finder.getSuitableUnits(
                List.of(List.of(dead, alive1, alive0)), true);
        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getxCoordinate());
    }

    @Test
    void testAllDeadReturnsEmpty() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit d0 = unitAt(0), d1 = unitAt(1);
        d0.setAlive(false);
        d1.setAlive(false);

        List<Unit> result = finder.getSuitableUnits(List.of(List.of(d0, d1)), true);
        assertTrue(result.isEmpty());
    }

    @Test
    void testEmptyRowsReturnEmpty() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<Unit> result = finder.getSuitableUnits(
                List.of(Collections.emptyList(), Collections.emptyList()), true);
        assertTrue(result.isEmpty());
    }

    @Test
    void testNullRowsReturnEmpty() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        assertTrue(finder.getSuitableUnits(null, true).isEmpty());
    }
}