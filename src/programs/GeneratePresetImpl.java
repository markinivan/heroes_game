package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;
    private static final int FIELD_HEIGHT = 21;
    private static final int COMPUTER_COLUMN_MIN = 0;
    private static final int COMPUTER_COLUMN_MAX = 2;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> armyUnits = new ArrayList<>();
        army.setUnits(armyUnits);

        List<Unit> templates = new ArrayList<>();
        if (unitList != null) {
            for (Unit unit : unitList) {
                if (unit != null && unit.getCost() > 0) {
                    templates.add(unit);
                }
            }
        }

        templates.sort(Comparator
                .comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost()).reversed()
                .thenComparing(Comparator.comparingDouble(
                        (Unit u) -> (double) u.getHealth() / u.getCost()).reversed())
                .thenComparingInt(Unit::getCost));

        Set<String> occupied = new HashSet<>();
        int remainingPoints = maxPoints;

        for (Unit template : templates) {
            if (remainingPoints < template.getCost()) {
                break;
            }

            String type = template.getUnitType();
            List<String> pool = buildPositionPool(type);
            int count = 0;

            for (String pos : pool) {
                if (count >= MAX_PER_TYPE) {
                    break;
                }
                if (remainingPoints < template.getCost()) {
                    break;
                }
                if (!occupied.add(pos)) {
                    continue;
                }

                String[] xy = pos.split(":");
                int x = Integer.parseInt(xy[0]);
                int y = Integer.parseInt(xy[1]);

                count++;
                String unitName = template.getName() + " " + count;

                Unit newUnit = new Unit(
                        unitName,
                        type,
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        new HashMap<>(),
                        new HashMap<>(),
                        x,
                        y
                );

                armyUnits.add(newUnit);
                remainingPoints -= template.getCost();
            }
        }

        army.setPoints(maxPoints - remainingPoints);
        return army;
    }

    private List<String> buildPositionPool(String unitType) {
        int preferredColumn;
        boolean preferredEven;

        switch (unitType) {
            case "Knight"    -> { preferredColumn = 2; preferredEven = true;  }
            case "Pikeman"   -> { preferredColumn = 1; preferredEven = false; }
            case "Swordsman" -> { preferredColumn = 1; preferredEven = true;  }
            case "Archer"    -> { preferredColumn = 0; preferredEven = false; }
            default          -> { preferredColumn = 0; preferredEven = true;  }
        }

        List<String> pool = new ArrayList<>();

        for (int y = preferredEven ? 0 : 1; y < FIELD_HEIGHT; y += 2) {
            pool.add(preferredColumn + ":" + y);
        }
        for (int y = preferredEven ? 1 : 0; y < FIELD_HEIGHT; y += 2) {
            pool.add(preferredColumn + ":" + y);
        }
        for (int x = COMPUTER_COLUMN_MIN; x <= COMPUTER_COLUMN_MAX; x++) {
            if (x == preferredColumn) {
                continue;
            }
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                pool.add(x + ":" + y);
            }
        }
        return pool;
    }
}