package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {

    private SimulateBattleImpl sim;
    private List<String> log;

    private static Army army(Unit... units) {
        Army a = new Army();
        a.setUnits(new ArrayList<>(List.of(units)));
        return a;
    }

    private static Program programOf(java.util.function.Supplier<Unit> supplier) {
        return new Program(null, null, null, null) {
            @Override
            public Unit attack() {
                return supplier.get();
            }
        };
    }

    @BeforeEach
    void setUp() {
        sim = new SimulateBattleImpl();
        log = new ArrayList<>();
        sim.setPrintBattleLog((attacker, target) ->
                log.add(attacker.getName() + "->" + target.getName()));
    }

    @Test
    void testBasicBattleAndLog() throws InterruptedException {
        Unit[] refs = new Unit[2];

        Program pA = programOf(() -> {
            if (refs[1] != null && refs[1].isAlive()) {
                refs[1].setAlive(false);
                return refs[1];
            }
            return null;
        });
        Program pX = programOf(() -> refs[0] != null && refs[0].isAlive() ? refs[0] : null);

        Unit a = new Unit("A", "type", 100, 10, 10, "melee", null, null, 0, 0);
        Unit x = new Unit("X", "type", 100, 8, 10, "melee", null, null, 26, 0);
        a.setProgram(pA);
        x.setProgram(pX);
        refs[0] = a;
        refs[1] = x;

        sim.simulate(army(a), army(x));

        assertEquals(List.of("A->X"), log);
    }

    @Test
    void testTurnOrderByAttack() throws InterruptedException {
        List<String> callOrder = new ArrayList<>();
        int[] aCount = {0};
        Unit[] refs = new Unit[3];

        Program pA = new Program(null, null, null, null) {
            @Override
            public Unit attack() {
                callOrder.add("A");
                aCount[0]++;
                if (aCount[0] >= 2 && refs[2].isAlive()) {
                    refs[2].setAlive(false);
                }
                return refs[2].isAlive() ? refs[2] : null;
            }
        };
        Program pB = new Program(null, null, null, null) {
            @Override
            public Unit attack() {
                callOrder.add("B");
                return refs[2].isAlive() ? refs[2] : null;
            }
        };
        Program pX = new Program(null, null, null, null) {
            @Override
            public Unit attack() {
                callOrder.add("X");
                return refs[0].isAlive() ? refs[0] : null;
            }
        };

        Unit a = new Unit("A", "type", 100, 10, 10, "melee", null, null, 0, 0);
        Unit b = new Unit("B", "type", 100, 5, 10, "melee", null, null, 0, 1);
        Unit x = new Unit("X", "type", 100, 8, 10, "melee", null, null, 26, 0);
        a.setProgram(pA);
        b.setProgram(pB);
        x.setProgram(pX);
        refs[0] = a;
        refs[1] = b;
        refs[2] = x;

        sim.simulate(army(a, b), army(x));

        assertEquals(List.of("A", "X", "B"), callOrder.subList(0, 3));
    }

    @Test
    void testEmptyPlayerArmy() throws InterruptedException {
        Unit[] refs = new Unit[1];
        Program pX = programOf(() -> refs[0] != null && refs[0].isAlive() ? refs[0] : null);
        Unit x = new Unit("X", "type", 100, 8, 10, "melee", null, null, 26, 0);
        x.setProgram(pX);
        refs[0] = x;

        sim.simulate(army(), army(x));

        assertTrue(log.isEmpty());
    }

    @Test
    void testNoTargetProducesNoLog() throws InterruptedException {
        Unit[] refs = new Unit[2];

        Program pA = programOf(() -> null);
        Program pX = programOf(() -> {
            if (refs[0] != null && refs[0].isAlive()) {
                refs[0].setAlive(false);
                return refs[0];
            }
            return null;
        });

        Unit a = new Unit("A", "type", 100, 10, 10, "melee", null, null, 0, 0);
        Unit x = new Unit("X", "type", 100, 8, 10, "melee", null, null, 26, 0);
        a.setProgram(pA);
        x.setProgram(pX);
        refs[0] = a;
        refs[1] = x;

        sim.simulate(army(a), army(x));

        assertFalse(log.stream().anyMatch(e -> e.startsWith("A->")));
        assertTrue(log.contains("X->A"));
    }
}