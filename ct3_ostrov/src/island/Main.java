package island;

import java.util.concurrent.*;

public class Main {

    public static void main(String[] args) {

        // Создаём остров
        Island island = new Island(
                Config.WIDTH,
                Config.HEIGHT,
                Math.max(2, Runtime.getRuntime().availableProcessors())
        );

        // Заселяем остров
        island.seed();

        // Пул потоков для задач по расписанию
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);

        // Запуск симуляции
        scheduler.scheduleAtFixedRate(() -> {

            if (!island.isRunning()) {
                return;
            }

            // Начинаем новый такт
            island.nextTick();

            // Растения растут
            island.growPlants();

            // Животные выполняют свои действия
            island.animalLifeCycle();

            // Печатаем статистику
            island.printStatistics();

            // Проверяем условия остановки
            if (island.getTick() >= Config.MAX_TICKS
                    || island.allAnimalsDead()) {

                System.out.println("Симуляция завершена.");

                island.stop();

                scheduler.shutdown();
            }

        }, 0, Config.TICK_MILLIS, TimeUnit.MILLISECONDS);

        // Корректное завершение при закрытии программы
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {

            island.stop();

            scheduler.shutdownNow();
        }));
    }
}