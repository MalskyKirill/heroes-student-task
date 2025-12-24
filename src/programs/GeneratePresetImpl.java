package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11; // ограничение на кол-во юнитов каждого типа

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) { // генерация армии
        Army computerArmy = new Army(); // создали пустую армию

        if (unitList == null || unitList.isEmpty() || maxPoints <= 0) {
            throw new IllegalArgumentException("Некорректные входны параметры для армии");
        }

        List<Unit> templatesUnitList = new ArrayList<>(unitList); // создаем список templatesUnitList что бы не мутировать unitList

        templatesUnitList.sort((unit1, unit2) -> { // сортируем по тз сначала attack/cost, затем health/cost
            int comp = Double.compare(
                unitRatio(unit2.getBaseAttack(), unit2.getCost()), unitRatio(unit1.getBaseAttack(), unit1.getCost())
            );
            if (comp != 0) return comp;

            comp = Double.compare(
                unitRatio(unit2.getHealth(), unit2.getCost()), unitRatio(unit1.getHealth(), unit1.getCost())
            );
            return comp;
        });

        List<Unit> selectedUnits = new ArrayList<>(); // список выбраных юнитов для армии компьютера
        Map<String, Integer> countByUnitType = new HashMap<>(); // мапа для хранения кол-ва юнитов определенного вида

        int points = 0; // количество потраченых очков стоимости юнита

        for (Unit unit : templatesUnitList) { // цикл набора армии из отсортированых юнитов
            String type = unit.getUnitType();
            int cost = unit.getCost();

            int countAlreadyAdded = countByUnitType.getOrDefault(type, 0); // проверяем сколько юнитов этого типа уже добавлено

            while (countAlreadyAdded < MAX_PER_TYPE && points + cost <= maxPoints) { // вложенный цикл пока не превышен лимит юнитов данного типа и покахватает очков
                countAlreadyAdded++; // увеличиваем счетчик юнитов данного типа
                String name = unit.getName() + " " + countAlreadyAdded; //формируем имя юнита

                Unit addUnit = new Unit(   // создаем юнита с именем но пока еще без координат
                    name,
                    unit.getUnitType(),
                    unit.getHealth(),
                    unit.getBaseAttack(),
                    unit.getCost(),
                    unit.getAttackType(),
                    copyBonuses(unit.getAttackBonuses()),
                    copyBonuses(unit.getDefenceBonuses()),
                    -1,
                    -1
                );

                selectedUnits.add(addUnit); // добавляем юнита в армию компуктера
                points += cost; // увеличиваем потраченые очки
            }

            countByUnitType.put(type, countAlreadyAdded); // сохраняем новое кол-во юнитов данного типа
            if (points >= maxPoints) break; // если очки закончились выходим из цикла
        }

        setUniqueCoordinates(selectedUnits); // устанавливаем уникальные координаты каждому юниту

        computerArmy.setUnits(selectedUnits); // добавили в армию компьютера юнитов
        computerArmy.setPoints(points); // добавили стоимость
        return computerArmy; // вернули армию
    }

    // метод для установки уникальных координат для каждого юнита
    private void setUniqueCoordinates(List<Unit> selectedUnits) {
        Set<String> occupied = new HashSet<>(); // множество для уникальных координат
        Random random = new Random(); // рандомайзер

        for (Unit unit : selectedUnits) { // бежим по всею юнитам
            int x, y; // будующие координаты юнита
            String key; // запись для множества

            do { // минимум один раз сгенерировали координаты
                x = random.nextInt(3);
                y = random.nextInt(21);
                key = x + "," + y;
            } while (!occupied.add(key)); // поверили есть ли они в множестве

            unit.setxCoordinate(x); // установили координаты
            unit.setyCoordinate(y);
        }
    }

    // копируем мапу бонусов для каждого юнита, что бы юниты не делили один бонус на всех
    private Map<String, Double> copyBonuses(Map<String, Double> bonuses) {
        return bonuses == null ? null : new HashMap<>(bonuses);
    }

    // метод для вычисления эффективности юнита
    private double unitRatio(int stat, int cost) {
        return (double) stat / (double) cost;
    }
}
