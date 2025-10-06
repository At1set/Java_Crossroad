package perekrestok;

import perekrestok.utils.EventEmitter;
import perekrestok.utils.EventEmitter.EventHandler;
import perekrestok.utils.EventEmitter.Subscription;

/** Реализация светофора на перекрестке */
public class TrafficLight {
  private static final TrafficLight INSTANCE = new TrafficLight(Color.YELLOW_TO_GREEN, ActiveSide.WestToEast);

  private TrafficLight(Color initColor, ActiveSide initActiveSide) {
    this.color = initColor;
    this.activeSide = initActiveSide;
  }

  public static TrafficLight getInstance() {
    return INSTANCE;
  }

  public enum TrafficLightEvent {
    COLOR_CHANGED, SIDE_CHANGED;
  }

  public enum ActiveSide {
    /**
     * с запада на восток
     */
    WestToEast,
    /**
     * С севера на юг
     */
    NorthToSouth
  }

  private ActiveSide activeSide;

  /**
   * @return сторона перекрестка, для которого работает в данный момент светофор
   */
  public ActiveSide getActiveSide() {
    return activeSide;
  }

  public class Events {
    private final EventEmitter emitter = new EventEmitter();

    private void emit(TrafficLightEvent event, Object data) {
      emitter.emit(event.name(), data);
    }

    public Subscription on(TrafficLightEvent event, EventHandler<Color> handler) {
      return emitter.on(event.name(), handler);
    }

    public void off(TrafficLightEvent event, EventHandler<Color> handler) {
      emitter.off(event.name(), handler);
    }
  }

  public enum Color {
    GREEN, YELLOW_TO_RED, RED, YELLOW_TO_GREEN
  }

  public Events events = new Events();
  private Color color;

  /**
   * @return текущий цвет на светофоре
   */
  public Color getColor() {
    return color;
  }

  /**
   * @return цвет на светофоре, в зависимости от стороны перекрестка
   */
  public Color getColor(ActiveSide activeSide) {
    if (activeSide == this.activeSide)
      return getColor();
    else {
      return switch (this.color) {
        case GREEN -> Color.RED;
        case RED -> Color.GREEN;
        case YELLOW_TO_GREEN -> Color.YELLOW_TO_RED;
        case YELLOW_TO_RED -> Color.YELLOW_TO_GREEN;
      };
    }
  }

  /**
   * Переключает цвет светофора на следующий
   */
  public void next() {
    switch (this.color) {
      case GREEN -> this.color = Color.YELLOW_TO_RED;
      case YELLOW_TO_RED -> {
        // Меняем сторону, для какой стороны перекрестка работает светофор
        switch (activeSide) {
          case WestToEast:
            this.activeSide = ActiveSide.NorthToSouth;
            break;
          case NorthToSouth:
            this.activeSide = ActiveSide.WestToEast;
            break;
        }
        // Для другого светофора переключаем на зеленый
        this.color = Color.GREEN;
        // Вызываем событие смены активной для светофора стороны перекрестка
        this.events.emit(TrafficLightEvent.SIDE_CHANGED, activeSide);
      }
      case RED -> this.color = Color.YELLOW_TO_GREEN;
      case YELLOW_TO_GREEN -> this.color = Color.GREEN;
    }
    this.events.emit(TrafficLightEvent.COLOR_CHANGED, color);
  }
}
