package perekrestok;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import perekrestok.TrafficLight.ActiveSide;
import perekrestok.TrafficLight.TrafficLightEvent;
import perekrestok.TrafficThreadPath.PathType;
import perekrestok.fxml.Controller;

public class Main extends Application {

	public enum Direction {
		Up, Down
	}

	private int GREEN_DURATION = 5;

	public ArrayList<TrafficThread> activeCrossroadTraffic = new ArrayList<>();

	@Override
	public void start(Stage primaryStage) throws Exception {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("fxml/index.fxml"));
		Parent root = loader.load();

		Scene scene = new Scene(root, 810, 780);
		primaryStage.setScene(scene);
		primaryStage.show();

		Controller controller = loader.getController();

		TrafficLightController.getInstance().start();

		Map<String, SVGPath[]> fxmlArrows = controller.getArrows();

		final TrafficThreadPath[] allPaths = new TrafficThreadPath[] {
				new TrafficThreadPath(PathType.STREIGHT, controller.H_L_L_direct, null), // 0
				new TrafficThreadPath(PathType.ROTATE, controller.H_L_L_rotateLeft, null), // 1
				new TrafficThreadPath(PathType.ROTATE, controller.H_L_L_uTurn, null), // 2
				new TrafficThreadPath(PathType.ROTATE, controller.H_L_R_rotateRight, null), // 3
				new TrafficThreadPath(PathType.STREIGHT, controller.H_L_R_direct, null), // 4
				new TrafficThreadPath(PathType.ROTATE, controller.H_R_R_rotateRight, null), // 5
				new TrafficThreadPath(PathType.STREIGHT, controller.H_R_R_direct, null), // 6
				new TrafficThreadPath(PathType.ROTATE, controller.H_R_L_rotateLeft, null), // 7
				new TrafficThreadPath(PathType.STREIGHT, controller.H_R_L_direct, null), // 8
				new TrafficThreadPath(PathType.ROTATE, controller.H_R_L_uTurn, null), // 9

				new TrafficThreadPath(PathType.STREIGHT, controller.V_T_L_direct, null), // 10
				new TrafficThreadPath(PathType.ROTATE, controller.V_T_L_uTurn, null), // 11
				new TrafficThreadPath(PathType.ROTATE, controller.V_T_L_rotateLeft, null), // 12
				new TrafficThreadPath(PathType.STREIGHT, controller.V_T_R_direct, null), // 13
				new TrafficThreadPath(PathType.STREIGHT, controller.V_B_R_direct, null), // 14
				new TrafficThreadPath(PathType.ROTATE, controller.V_B_R_rotateRight, null), // 15
				new TrafficThreadPath(PathType.MERGE, controller.V_B_L_direct, null), // 16
		};
		// Горизонтальные пути
		// Левая сторона
		// Левая полоса
		allPaths[0].setCompetingPaths(new TrafficThreadPath[] { allPaths[7], allPaths[9] });
		allPaths[1]
				.setCompetingPaths(new TrafficThreadPath[] { allPaths[5], allPaths[6], allPaths[7], allPaths[8], allPaths[9] });
		allPaths[2].setCompetingPaths(new TrafficThreadPath[] { allPaths[7], allPaths[8], allPaths[9] });

		// Правая полоса
		allPaths[3].setCompetingPaths(new TrafficThreadPath[] {});
		allPaths[4].setCompetingPaths(new TrafficThreadPath[] { allPaths[7] });

		// Правая сторона
		// Правая полоса
		allPaths[5].setCompetingPaths(new TrafficThreadPath[] { allPaths[1] });
		allPaths[6].setCompetingPaths(new TrafficThreadPath[] { allPaths[1] });

		// Левая полоса
		allPaths[7].setCompetingPaths(new TrafficThreadPath[] { allPaths[0], allPaths[1], allPaths[2], allPaths[4] });
		allPaths[8].setCompetingPaths(new TrafficThreadPath[] { allPaths[1], allPaths[2] });
		allPaths[9].setCompetingPaths(new TrafficThreadPath[] { allPaths[0], allPaths[1], allPaths[2] });

		// Вертикальные пути
		// Верхняя сторона
		// Левая полоса
		allPaths[10].setCompetingPaths(new TrafficThreadPath[] {});
		allPaths[11].setCompetingPaths(new TrafficThreadPath[] { allPaths[14], allPaths[16] });
		allPaths[12].setCompetingPaths(new TrafficThreadPath[] { allPaths[14], allPaths[16] });

		// Правая полоса
		allPaths[13].setCompetingPaths(new TrafficThreadPath[] {});

		// Нижняя сторона
		// Правая полоса
		allPaths[14].setCompetingPaths(new TrafficThreadPath[] { allPaths[11], allPaths[12], allPaths[16] });
		allPaths[15].setCompetingPaths(new TrafficThreadPath[] {});

		// Левая полоса
		allPaths[16].setCompetingPaths(new TrafficThreadPath[] { allPaths[11], allPaths[12], allPaths[14] });

		final ArrayList<TrafficThread> horizontalTraffic = new ArrayList<>();
		final ArrayList<TrafficThread> vericalTraffic = new ArrayList<>();

		horizontalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[0], allPaths[1], allPaths[2] }));
		horizontalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[3], allPaths[4] }));
		horizontalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[5], allPaths[6] }));
		horizontalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[7], allPaths[8], allPaths[9] }));

		vericalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[10], allPaths[11], allPaths[12] }));
		vericalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[13] }));
		vericalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[14], allPaths[15] }));
		vericalTraffic.add(new TrafficThread(new TrafficThreadPath[] { allPaths[16] }));

		TrafficLight trafficLight = TrafficLight.getInstance();

		trafficLight.events.on(TrafficLightEvent.COLOR_CHANGED, color -> {
			final ActiveSide activeSide = trafficLight.getActiveSide();
			switch (color) {
				case GREEN:
					activeCrossroadTraffic = activeSide == ActiveSide.NorthToSouth ? vericalTraffic
							: horizontalTraffic;

					// 1. Выбираем случайные траектории каждой полосы
					Map<TrafficThread, TrafficThreadPath> chosenTrajectories = new HashMap<>();
					for (TrafficThread trafficThread : activeCrossroadTraffic) {
						TrafficThreadPath chosen = trafficThread.chooseRandomTrajectory(); // @ToDO надо ли им сеттить потом
																																								// выбранные пути?
						chosenTrajectories.put(trafficThread, chosen);
					}

					// 2. Разрешаем конфликты по приоритету
					Map<TrafficThread, TrafficThreadPath> winners = resolveConflicts(chosenTrajectories);

					// 3. Запускаем победившие потоки
					Random rnd = new Random();
					for (Map.Entry<TrafficThread, TrafficThreadPath> entry : winners.entrySet()) {
						TrafficThread trafficThread = entry.getKey();
						TrafficThreadPath path = entry.getValue();
						trafficThread.setCurrentTrajectory(path);

						int time = 2 + rnd.nextInt(GREEN_DURATION - 2); // случайное время < GREEN_DURATION
						// 4. Колбэк по завершении: пытаемся запустить конфликтующие траектории
						// остановившегося потока
						trafficThread.startMovement(time, finishedLane -> tryStartNewPathsAfterThreadTimeout(finishedLane));
					}
					break;

				case YELLOW_TO_GREEN, YELLOW_TO_RED:
					// На желтом останавливаем все активные потоки
					for (TrafficThread t : activeCrossroadTraffic)
						t.stopMovement();

				default:
					break;
			}
		});
	}

	public void tryStartNewPathsAfterThreadTimeout(TrafficThread finishedTrafficThread) {
		Random rnd = new Random();
		TrafficThreadPath finishedPath = finishedTrafficThread.getCurrentTrajectory();
		if (finishedPath == null)
			return;

		List<TrafficThreadPath> conflictsList = new ArrayList<>(Arrays.asList(finishedPath.getCompetingPaths()));
		Collections.shuffle(conflictsList); // Рандомизируем конфликтные пути
		for (TrafficThreadPath conflict : finishedPath.getCompetingPaths()) {
			for (TrafficThread otherLane : this.activeCrossroadTraffic) {
				if (otherLane.getCurrentTrajectory() == null &&
						otherLane.getAvailableTrajectories().contains(conflict)) {
					otherLane.setCurrentTrajectory(conflict);
					int t = 2 + rnd.nextInt(GREEN_DURATION - 2);
					otherLane.startMovement(t, finishedLane -> tryStartNewPathsAfterThreadTimeout(finishedLane)); // рекурсивно
																																																				// подписываем
																																																				// тот же колбэк
				}
			}
		}
	}

	/** Разрешение конфликтов */
	private Map<TrafficThread, TrafficThreadPath> resolveConflicts(
			Map<TrafficThread, TrafficThreadPath> candidates) {

		List<Map.Entry<TrafficThread, TrafficThreadPath>> entries = new ArrayList<>(candidates.entrySet());
		Collections.shuffle(entries); // случайный порядок

		Map<TrafficThread, TrafficThreadPath> accepted = new HashMap<>();

		for (Map.Entry<TrafficThread, TrafficThreadPath> e : entries) {
			TrafficThread trafficThread = e.getKey();
			TrafficThreadPath path = e.getValue();
			if (path == null)
				continue;

			boolean conflictFound = false;
			// Полосы из уже принятых, которые конфлектуют с текущей
			List<TrafficThread> conflictingAccepted = new ArrayList<>();
			for (Map.Entry<TrafficThread, TrafficThreadPath> a : accepted.entrySet()) {
				if (isPathsHasConflict(path, a.getValue())) {
					conflictFound = true;
					conflictingAccepted.add(a.getKey());
				}
			}

			// Если не нашлось конфликтов, добавляем к текущим принятым путям новый
			if (!conflictFound) {
				accepted.put(trafficThread, path);
				continue;
			}

			boolean canReplaceAll = true;
			for (TrafficThread otherLane : conflictingAccepted) {
				TrafficThreadPath otherPath = accepted.get(otherLane);
				int cmp = comparePriority(path, otherPath);
				if (cmp < 0) {
					canReplaceAll = false;
					break;
				}
			}

			if (canReplaceAll) {
				for (TrafficThread conflictedThreads : conflictingAccepted) {
					accepted.remove(conflictedThreads);
				}
				accepted.put(trafficThread, path);
			}
		}

		return accepted;
	}

	/** Сравнение приоритетов: STREIGHT > ROTATE > MERGE; если равны — рандом */
	private int comparePriority(TrafficThreadPath pathA, TrafficThreadPath pathB) {
		int scoreA = typePriorityScore(pathA.getPathType());
		int scoreB = typePriorityScore(pathB.getPathType());

		if (scoreA != scoreB)
			return Integer.compare(scoreA, scoreB);
		return new Random().nextBoolean() ? 1 : -1;
	}

	/** Приоритеты типов */
	private int typePriorityScore(TrafficThreadPath.PathType type) {
		switch (type) {
			case STREIGHT:
				return 3;
			case ROTATE:
				return 2;
			case MERGE:
				return 1;
			default:
				return 0;
		}
	}

	/** Возвращает true если пути конфликтуют (любая сторона) */
	private boolean isPathsHasConflict(TrafficThreadPath a, TrafficThreadPath b) {
		if (a == null || b == null)
			return false;
		TrafficThreadPath[] ca = a.getCompetingPaths();
		if (ca != null) {
			for (TrafficThreadPath p : ca) {
				if (p == b)
					return true;
			}
		}
		TrafficThreadPath[] cb = b.getCompetingPaths();
		if (cb != null) {
			for (TrafficThreadPath p : cb) {
				if (p == a)
					return true;
			}
		}
		return false;
	}

	public static void main(String[] args) {
		launch(args);
	}
}
