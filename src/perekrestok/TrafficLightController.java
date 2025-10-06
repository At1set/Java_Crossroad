package perekrestok;

import java.util.EnumMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/** Класс, реализующий жизненный цикл светофора */
public class TrafficLightController {
  private final TrafficLight trafficLight = TrafficLight.getInstance();
  private final Map<TrafficLight.Color, Long> durations = new EnumMap<>(TrafficLight.Color.class);
  private Timer timer;
  private boolean running = false;

  private static final TrafficLightController INSTANCE = new TrafficLightController();

  public static TrafficLightController getInstance() {
    return INSTANCE;
  }

  private TrafficLightController() {
  }

  /** Инициализация длительностей */
  public void init(long green, long yellow_to_red, long yellow_to_green, long red) {
    durations.put(TrafficLight.Color.GREEN, green);
    durations.put(TrafficLight.Color.YELLOW_TO_RED, yellow_to_red);
    durations.put(TrafficLight.Color.YELLOW_TO_GREEN, yellow_to_green);
    durations.put(TrafficLight.Color.RED, red);
  }

  /** Установить время для конкретного цвета */
  public void setDuration(TrafficLight.Color color, long millis) {
    durations.put(color, millis);
  }

  /** Запустить таймер */
  public void start() {
    if (running || durations.isEmpty())
      return;
    running = true;
    scheduleNext();
  }

  /** Остановить таймер */
  public void stop() {
    if (timer != null) {
      timer.cancel();
      timer = null;
    }
    running = false;
  }

  /** Выполнить следующую итерацию переключения светофора */
  private void scheduleNext() {
    if (!running)
      return;

    long delay = durations.getOrDefault(trafficLight.getColor(), 1000L);

    timer = new Timer();
    timer.schedule(new TimerTask() {
      @Override
      public void run() {
        trafficLight.next(); // переключаем светофор
        scheduleNext(); // заново планируем следующее переключение
      }
    }, delay);
  }
}
