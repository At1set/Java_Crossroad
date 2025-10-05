package perekrestok;

import java.util.EnumMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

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
    // значения по умолчанию (миллисекунды)
    durations.put(TrafficLight.Color.GREEN, 8000L);
    durations.put(TrafficLight.Color.YELLOW_TO_RED, 2000L);
    durations.put(TrafficLight.Color.RED, 5000L);
    durations.put(TrafficLight.Color.YELLOW_TO_GREEN, 2000L);
  }

  /** Установить время для конкретного цвета */
  public void setDuration(TrafficLight.Color color, long millis) {
    durations.put(color, millis);
  }

  /** Запустить таймер */
  public void start() {
    if (running)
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
