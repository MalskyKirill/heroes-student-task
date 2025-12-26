package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.*;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {

        while (true) { // цикл пока бой не завершится

            if (countAlive(playerArmy) == 0 || countAlive(computerArmy) == 0) return; // если в начале раунда одна армия мертва выходим

            boolean wasAnyAttackThisRound = false; // была ли хоть одна атака в раунде чтобы не зациклиться

            // Очереди ходов на раунд приоритет по силе
            PriorityQueue<Unit> playerTurnQueue = buildTurnQueue(playerArmy);
            PriorityQueue<Unit> computerTurnQueue = buildTurnQueue(computerArmy);

            // кто ходит первым в раунде если сылы равны начинает игрок
            boolean isPlayersTurn = topAttack(playerTurnQueue) >= topAttack(computerTurnQueue);

            // пока у кого-то из сторон есть ходы в этом раунде
            while (!playerTurnQueue.isEmpty() || !computerTurnQueue.isEmpty()) {

                // очередь текущей стороны
                PriorityQueue<Unit> currentSideQueue = isPlayersTurn ? playerTurnQueue : computerTurnQueue;

                Unit attacker = pollNextAlive(currentSideQueue); // берём следующего живого юнита

                if (attacker == null) { // если у текущей стороны не осталось живых для хода
                    isPlayersTurn = !isPlayersTurn; // передаём ход другой стороне
                    continue; // продолжаем раунд
                }

                Unit target = attacker.getProgram().attack(); // выполняем попытку атаки

                if (target != null) { // если цель найдена
                    wasAnyAttackThisRound = true; // отмечаем что в раунде была атака
                    printBattleLog.printBattleLog(attacker, target); // печатаем лог боя

                }

                isPlayersTurn = !isPlayersTurn; // после хода передаем ход противнику
            }

            if (!wasAnyAttackThisRound) return; // если весь раунд никто никого не атаковал выходим

            // если после раунда одна армия полностью погибла выходим
            if (countAlive(playerArmy) == 0 || countAlive(computerArmy) == 0) return;
        }
    }

    // очередь ходов для армии
    private PriorityQueue<Unit> buildTurnQueue(Army army) {
        PriorityQueue<Unit> turnQueue = new PriorityQueue<>((unitA, unitB) -> { // компаратор
            int attackCompare = Integer.compare(unitB.getBaseAttack(), unitA.getBaseAttack()); // сортировка по убыванию атаки
            if (attackCompare != 0) return attackCompare; // если атака различается — используем её
            String nameA = unitA.getName() == null ? "" : unitA.getName(); // либо по имени
            String nameB = unitB.getName() == null ? "" : unitB.getName();
            return nameA.compareTo(nameB);
        });

        for (Unit unit : army.getUnits()) { // перебираем всех юнитов
            if (unit != null && unit.isAlive()) { // берём только живых и не-null
                turnQueue.add(unit); // добавляем юнита в очередь ходов
            }
        }

        return turnQueue; // возвращаем готовую очередь
    }

    // берем живого юнита из очереди
    private Unit pollNextAlive(PriorityQueue<Unit> turnQueue) {
        while (turnQueue != null && !turnQueue.isEmpty()) { // пока очередь не пуста
            Unit candidate = turnQueue.poll(); // берем самого сильного
            if (candidate != null && candidate.isAlive()) { // если он живой
                return candidate; // он атакующий
            }
        }
        return null; // если живых не осталось
    }

    // атака сильнейшего юнита
    private int topAttack(PriorityQueue<Unit> turnQueue) {
        Unit top = (turnQueue == null) ? null : turnQueue.peek(); // смотрим верхнего юнита
        return (top == null) ? Integer.MIN_VALUE : top.getBaseAttack(); // если очереди нет — считаем атаку минимальной
    }

    // считаем количество живых юнитов в армии
    private int countAlive(Army army) {
        if (army == null || army.getUnits() == null) return 0; // если армии нет — живых 0
        int aliveCount = 0; // счётчик живых
        for (Unit unit : army.getUnits()) { // перебираем всех юнитов
            if (unit != null && unit.isAlive()) aliveCount++; // увеличиваем счётчик для живых
        }
        return aliveCount; // возвращаем число живых
    }
}
