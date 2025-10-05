package perekrestok;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;

public class TrafficThread implements Runnable {
  private final Thread thread = new Thread(this);
  private volatile boolean isActive = false;

  private int driveTime = 0; // время, пройденное с начала startDrive
  private int totalDriveTime = 0;
  private int maxDriveTime = 0; // время, которое нужно проехать
  private Consumer<TrafficThread> onMovementEnd; // callback, который вызовется при окончании движения по таймеру

  private final ArrayList<TrafficThreadPath> availableTrajectories;

  public ArrayList<TrafficThreadPath> getAvailableTrajectories() {
    return availableTrajectories;
  }

  private TrafficThreadPath currentTrajectory;

  public TrafficThread(TrafficThreadPath[] availableTrajectories) {
    this.availableTrajectories = new ArrayList<>(Arrays.asList(availableTrajectories));
    // this.availableTrajectories.add(null); // Добавляем пустую траекторию чтобы
    // возникала ситуация, что в полосе не
    // осталось машин.
    thread.start(); // поток стартует сразу, но ждет бездействует
  }

  @Override
  public void run() {
    while (!Thread.currentThread().isInterrupted()) {
      // Выполняем движение
      try {
        Thread.sleep(1000); // имитация 1 секунды движения
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
      totalDriveTime++;
      if (isActive) {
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

  /** Остановка движения извне */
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
  public TrafficThreadPath chooseRandomTrajectory() {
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
