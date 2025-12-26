package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {

        // Если цель слева (компьютер) -> проверяем "закрыт слева": y-1
        // Если цель справа (игрок)   -> проверяем "закрыт справа": y+1
        final int neighbor = isLeftArmyTarget ? -1 : 1;

        List<Unit> resultUnits = new ArrayList<>(); // список для подходящих юнитов

        for (List<Unit> row : unitsByRow) { // бежим по списку рядов
            if (row == null || row.isEmpty()) continue; // если ряд пустой пропускаем

            // собираем все занятые клетки y в этом ряду
            Set<Integer> occupiedY = new HashSet<>(); // делаем сет для занятых клеток
            for (Unit unit : row) {  // бежим по юнитам в ряду
                if (unit == null) continue; // проверяем что он жив и не null
                if (!unit.isAlive()) continue;
                occupiedY.add(unit.getyCoordinate()); // добавляем его координаты в сет
            }

            // юнит подходит, если в соседней клетке со стороны атакующего никого нет
            for (Unit unit : row) { // снова бежим по юнитам в ряду
                if (unit == null) continue; // проверяем что он жив и не null
                if (!unit.isAlive()) continue;

                int y = unit.getyCoordinate(); // запоминаем его позицию
                if (!occupiedY.contains(y + neighbor)) { // проверяем что на соседней позичии никого нет
                    resultUnits.add(unit); // добавляем юнита
                }
            }
        }

        return resultUnits;
    }
}
