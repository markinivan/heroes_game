package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        if (playerArmy == null || computerArmy == null) {
            return;
        }
        if (playerArmy.getUnits() == null || computerArmy.getUnits() == null) {
            return;
        }

        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            List<Unit> turnOrder = buildTurnOrder(playerArmy, computerArmy);

            for (Unit unit : turnOrder) {
                if (!unit.isAlive()) {
                    continue;
                }

                Unit target = unit.getProgram().attack();

                if (target != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }
        }
    }

    private List<Unit> buildTurnOrder(Army playerArmy, Army computerArmy) {
        List<Unit> alive = new ArrayList<>();

        for (Unit unit : playerArmy.getUnits()) {
            if (unit.isAlive()) {
                alive.add(unit);
            }
        }
        for (Unit unit : computerArmy.getUnits()) {
            if (unit.isAlive()) {
                alive.add(unit);
            }
        }

        alive.sort(Comparator
                .comparingInt(Unit::getBaseAttack).reversed()
                .thenComparing(Unit::getName));

        return alive;
    }

    private boolean hasAliveUnits(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }
}