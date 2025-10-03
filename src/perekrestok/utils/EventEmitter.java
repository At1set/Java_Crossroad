package perekrestok.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

public class EventEmitter {
  @FunctionalInterface
  public interface EventHandler<T> extends Consumer<T> {
  }

  @FunctionalInterface
  public interface Subscription {
    void unsubscribe();
  }

  private final Map<String, List<EventHandler<?>>> listeners = new HashMap<>();

  public Subscription on(String event, EventHandler<?> handler) {
    final List<EventHandler<?>> storedEventHandlers = listeners.get(event);
    List<EventHandler<?>> eventHandlers = storedEventHandlers != null
        ? storedEventHandlers
        : new ArrayList<>();
    eventHandlers.add(handler);
    if (storedEventHandlers == null)
      listeners.put(event, eventHandlers);

    return () -> off(event, handler);
  }

  public void off(String event, EventHandler<?> handler) {
    List<EventHandler<?>> handlers = listeners.get(event);
    if (handlers != null) {
      handlers.remove(handler);
      if (handlers.isEmpty()) {
        listeners.remove(event);
      }
    }
  }

  public <T> void emit(String event, T data) {
    List<EventHandler<?>> handlers = listeners.get(event);
    if (handlers != null) {
      for (EventHandler<?> h : handlers) {
        ((EventHandler<T>) h).accept(data);
      }
    }
  }
}
