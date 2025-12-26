package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27; // ширина поля
    private static final int HEIGHT = 21; // высота поля
    private static final int INF = 1_000_000_000; // бесконечность для dist[]

    private static final int ORTH_COST = 10; // стоимость шага по прямой
    private static final int DIAG_COST = 14; // стоимость диагонального шага

    // 8 направлений движения (включая диагонали)
    private static final int[] DX = {-1,-1,-1, 0,0, 1,1,1}; // сдвиги по x
    private static final int[] DY = {-1, 0, 1,-1,1,-1,0,1}; // сдвиги по y

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {

        int sx = attackUnit.getxCoordinate(), sy = attackUnit.getyCoordinate(); // координаты атакующего
        int tx = targetUnit.getxCoordinate(), ty = targetUnit.getyCoordinate(); // координаты цели

        // кодируем в 1D индекс
        int start = idx(sx, sy);
        int goal = idx(tx, ty);

        // препятствия: все живые юниты, кроме атакующего и цели
        boolean[][] blocked = new boolean[WIDTH][HEIGHT]; // если true клетка занята препятствием

        for (Unit unit : existingUnitList) { // бежим по списку юнитов на поле
            if (unit == null || !unit.isAlive() || unit == attackUnit || unit == targetUnit) continue; // пропускаем null, мертвых, старт и цель

            int x = unit.getxCoordinate(), y = unit.getyCoordinate(); // берём координаты юнита
            if (inBounds(x, y)) blocked[x][y] = true; // помечаем клетку как занятую, если она в пределах поля
        }


        int total = WIDTH * HEIGHT; // общее число клеток на поле (27*21)
        int[] dist = new int[total]; // минимальная стоимость пути до клетки v
        int[] prev = new int[total]; // индекс предыдущей клетки на кратчайшем пути к v

        Arrays.fill(dist, INF); // инициализируем расстояния бесконечностью
        Arrays.fill(prev, -1); // инициализируем предков значением нет предка

        dist[start] = 0; // до стартовой клетки стоимость пути равна 0

        // pq хранит пары [distance, index], и всегда отдаёт минимальное расстояние первым (min-heap)
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0])); // сортировка по a[0] (distance)

        pq.add(new int[]{0, start}); // добавляем старт: расстояние 0, индекс start

        while (!pq.isEmpty()) { // пока есть клетки для обработки
            int[] cur = pq.poll(); // достаем клетку с минимальным расстоянием
            int curDist = cur[0]; // текущее расстояние до этой клетки
            int v = cur[1]; // индекс клетки

            if (curDist != dist[v]) continue; // если нашли более короткий путь
            if (v == goal) break; // если дошли до цели

            int x = v / HEIGHT; // декодируем индекс в координату x
            int y = v % HEIGHT; // декодируем индекс в координату y

            for (int d = 0; d < 8; d++) { // перебираем все 8 направлений
                int nx = x + DX[d]; // координата x соседа
                int ny = y + DY[d]; // координата y соседа

                if (!inBounds(nx, ny) || blocked[nx][ny]) continue; // если сосед вне поля или занят препятствием

                int to = idx(nx, ny); // кодируем соседа в 1D индекс

                // определяем, диагональный ли шаг: диагональ если dx!=0 и dy!=0
                int w = (DX[d] != 0 && DY[d] != 0) ? DIAG_COST : ORTH_COST; // вес ребра

                int nd = curDist + w; // новая стоимость пути до соседа через текущую клетку

                if (nd < dist[to]) { // если нашли более дешевый путь
                    dist[to] = nd; // обновляем минимальную стоимость до to
                    prev[to] = v; // запоминаем, что пришли в to из v
                    pq.add(new int[]{nd, to}); // добавляем обновлённую оценку в очередь
                }
            }
        }

        if (dist[goal] == INF) return List.of(); // если цель недостижима — возвращаем пустой список

        // восстановление пути по массиву prev[]
        List<Edge> path = new ArrayList<>(); // список пути

        for (int v = goal; v != -1; v = prev[v]) { // идем от цели назад
            path.add(new Edge(v / HEIGHT, v % HEIGHT)); // добавляем текущую клетку
            if (v == start) break; // если дошли до старта
        }

        Collections.reverse(path); // переворачиваем, чтобы путь был от старта к цели
        return path; // возвращаем итоговый путь
    }

    private static boolean inBounds(int x, int y) { // проверка границ поля
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static int idx(int x, int y) { // кодирование линейную адресацию
        return x * HEIGHT + y;
    }
}
