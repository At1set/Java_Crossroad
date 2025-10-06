package perekrestok;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;

/** Класс, реализующий конкретную полосу с потоком машин */
public class TrafficThread implements Runnable {
  private final Thread thread = new Thread(this);
  private volatile boolean isActive = false;

  private int driveTime = 0; // время, пройденное с начала startDrive
  private int totalDriveTime = 0; // общее время, когда поток машин активен
  private int maxDriveTime = 0; // время, которое нужно проехать
  private Consumer<TrafficThread> onMovementEnd; // callback, который вызовется при окончании движения по таймеру

  private final ArrayList<TrafficThreadPath> availableTrajectories; // доступные траектории у конкретной полосы

  public ArrayList<TrafficThreadPath> getAvailableTrajectories() {
    return availableTrajectories;
  }

  private TrafficThreadPath currentTrajectory; // текущая действующая траектория у дороги

  public TrafficThread(TrafficThreadPath[] availableTrajectories) {
    this.availableTrajectories = new ArrayList<>(Arrays.asList(availableTrajectories));
    thread.start(); // поток стартует сразу, но спит
  }

  /**
   * Основной жизненный цикл потока.
   */
  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      // Выполняем движение
      try {
        Thread.sleep(1000); // имитация 1 секунды движения
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      if (isActive) {
        totalDriveTime++;
        driveTime++;
        System.out.println("Driving: " + driveTime + "/" + maxDriveTime
            + ", total: " + totalDriveTime);

        // Если достигли лимита времени движения — остановить
        if (driveTime >= maxDriveTime) {
          System.out.println("Время траектории " + (currentTrajectory != null ? currentTrajectory.name : "null")
              + " Подошло к концу!");
          stopMovement();
          System.out.println();

          // вызов callback при завершении
          if (onMovementEnd != null) {
            onMovementEnd.accept(this);
          }
        }
      }
    }
  }

  /** Активация движения на заданное время */
  public void startMovement(int seconds, Consumer<TrafficThread> onMovementEnd) {
    if (isActive)
      return;
    this.driveTime = 0;
    this.maxDriveTime = seconds;
    this.isActive = true;
    this.onMovementEnd = onMovementEnd;
    if (this.currentTrajectory != null)
      this.currentTrajectory.showFXML();
    String trajectoryName = "null";
    if (currentTrajectory != null)
      trajectoryName = currentTrajectory.name;
    System.out.println("Started trajectory: " + trajectoryName + " for " + seconds + "s");
  }

  /** Остановка движения */
  public void stopMovement() {
    String trajectoryName = "null";
    if (currentTrajectory != null)
      trajectoryName = currentTrajectory.name;
    System.out.println("Stopped trajectory: " + trajectoryName);
    this.isActive = false;
    if (this.currentTrajectory != null)
      this.currentTrajectory.hideFXML();
  }

  /** Поток можно полностью завершить */
  public void terminate() {
    thread.interrupt();
    if (this.currentTrajectory != null)
      this.currentTrajectory.hideFXML();
  }

  /** Выбор случайной траектории */
  public TrafficThreadPath getRandomAvailableTrajectory() {
    if (availableTrajectories.isEmpty())
      return null;

    return availableTrajectories.get(new Random().nextInt(availableTrajectories.size()));
  }

  /** Задать одну из доступных траекторий потоку */
  public void setCurrentTrajectory(TrafficThreadPath trafficThreadPath) {
    if (trafficThreadPath == null) {
      this.currentTrajectory = null;
      return;
    }

    if (availableTrajectories.contains(trafficThreadPath)) {
      this.currentTrajectory = trafficThreadPath;
    } else
      System.out.println("Задана недопустимая траектория для дороги!");
  }

  public TrafficThreadPath getCurrentTrajectory() {
    return currentTrajectory;
  }

  /** Ждать завершения потока */
  public void join() throws InterruptedException {
    thread.join();
  }

  public boolean getIsActive() {
    return isActive;
  }
}
