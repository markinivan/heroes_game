package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {

    private static Unit template(String name, int attack, int health, int cost) {
        return new Unit(name, "type", health, attack, cost, "melee", null, null, 0, 0);
    }

    @Test
    void testEmptyInput() {
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(Collections.emptyList(), 1500);
        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    void testBudgetRespected() {
        Unit a = template("A", 10, 100, 100);
        Unit b = template("B", 20, 100, 100);
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(List.of(a, b), 500);

        int totalCost = 0;
        for (Unit u : army.getUnits()) {
            totalCost += u.getCost();
        }
        assertTrue(totalCost <= 500);
        assertEquals(totalCost, army.getPoints());
    }

    @Test
    void testMaxPerType() {
        Unit a = template("A", 10, 100, 1);
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(List.of(a), 100000);

        assertEquals(11, army.getUnits().size());
    }

    @Test
    void testPriorityByAttackToCost() {
        Unit expensive = template("Expensive", 30, 100, 100);
        Unit cheap = template("Cheap", 10, 100, 100);
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(List.of(cheap, expensive), 500);

        assertTrue(army.getUnits().stream().anyMatch(u -> u.getName().startsWith("Expensive")));
        assertTrue(army.getUnits().stream().noneMatch(u -> u.getName().startsWith("Cheap")));
    }

    @Test
    void testPositionInComputerZone() {
        Unit a = template("A", 10, 100, 100);
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(List.of(a), 1000);

        for (Unit u : army.getUnits()) {
            assertTrue(u.getxCoordinate() >= 0 && u.getxCoordinate() <= 2);
            assertTrue(u.getyCoordinate() >= 0 && u.getyCoordinate() < 21);
        }
    }

    @Test
    void testNoDuplicatePositions() {
        Unit a = template("A", 10, 100, 100);
        Unit b = template("B", 20, 100, 100);
        GeneratePresetImpl impl = new GeneratePresetImpl();
        Army army = impl.generate(List.of(a, b), 5000);

        List<String> positions = new ArrayList<>();
        for (Unit u : army.getUnits()) {
            positions.add(u.getxCoordinate() + ":" + u.getyCoordinate());
        }
        assertEquals(positions.size(), positions.stream().distinct().count());
    }
}