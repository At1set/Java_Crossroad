package perekrestok;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import perekrestok.TrafficLight.ActiveSide;
import perekrestok.TrafficLight.Color;
import perekrestok.TrafficLight.TrafficLightEvent;
import perekrestok.TrafficThreadPath.PathType;
import perekrestok.fxml.Controller;

public class Main extends Application {

	public enum Direction {
		Up, Down
	}

	private int GREEN_DURATION = 8;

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

		final TrafficThreadPath[] allPaths = new TrafficThreadPath[] {
				new TrafficThreadPath("H_L_L_direct", PathType.STREIGHT, controller.H_L_L_direct, null), // 0
				new TrafficThreadPath("H_L_L_rotateLeft", PathType.ROTATE, controller.H_L_L_rotateLeft, null), // 1
				new TrafficThreadPath("H_L_L_uTurn", PathType.ROTATE, controller.H_L_L_uTurn, null), // 2
				new TrafficThreadPath("H_L_R_rotateRight", PathType.ROTATE, controller.H_L_R_rotateRight, null), // 3
				new TrafficThreadPath("H_L_R_direct", PathType.STREIGHT, controller.H_L_R_direct, null), // 4
				new TrafficThreadPath("H_R_R_rotateRight", PathType.ROTATE, controller.H_R_R_rotateRight, null), // 5
				new TrafficThreadPath("H_R_R_direct", PathType.STREIGHT, controller.H_R_R_direct, null), // 6
				new TrafficThreadPath("H_R_L_rotateLeft", PathType.ROTATE, controller.H_R_L_rotateLeft, null), // 7
				new TrafficThreadPath("H_R_L_direct", PathType.STREIGHT, controller.H_R_L_direct, null), // 8
				new TrafficThreadPath("H_R_L_uTurn", PathType.ROTATE, controller.H_R_L_uTurn, null), // 9

				new TrafficThreadPath("V_T_L_direct", PathType.STREIGHT, controller.V_T_L_direct, null), // 10
				new TrafficThreadPath("V_T_L_uTurn", PathType.ROTATE, controller.V_T_L_uTurn, null), // 11
				new TrafficThreadPath("V_T_L_rotateLeft", PathType.ROTATE, controller.V_T_L_rotateLeft, null), // 12
				new TrafficThreadPath("V_T_R_direct", PathType.STREIGHT, controller.V_T_R_direct, null), // 13
				new TrafficThreadPath("V_B_R_direct", PathType.STREIGHT, controller.V_B_R_direct, null), // 14
				new TrafficThreadPath("V_B_R_rotateRight", PathType.ROTATE, controller.V_B_R_rotateRight, null), // 15
				new TrafficThreadPath("V_B_L_direct", PathType.MERGE, controller.V_B_L_direct, null), // 16
		};
		// Указываем для каждой траектории массив конфликтующих с ней

		// Горизонтальные пути
		// Левая сторона
		// Левая полоса
		allPaths[0].setCompetingPaths(new TrafficThreadPath[] { allPaths[1], allPaths[2], allPaths[7], allPaths[9] });
		allPaths[1]
				.setCompetingPaths(new TrafficThreadPath[] { allPaths[0], allPaths[2], allPaths[5], allPaths[6], allPaths[7],
						allPaths[8], allPaths[9] });
		allPaths[2]
				.setCompetingPaths(new TrafficThreadPath[] { allPaths[0], allPaths[1], allPaths[7], allPaths[8], allPaths[9] });

		// Правая полоса
		allPaths[3].setCompetingPaths(new TrafficThreadPath[] { allPaths[4] });
		allPaths[4].setCompetingPaths(new TrafficThreadPath[] { allPaths[3], allPaths[7] });

		// Правая сторона
		// Правая полоса
		allPaths[5].setCompetingPaths(new TrafficThreadPath[] { allPaths[6], allPaths[1] });
		allPaths[6].setCompetingPaths(new TrafficThreadPath[] { allPaths[5], allPaths[1] });

		// Левая полоса
		allPaths[7].setCompetingPaths(
				new TrafficThreadPath[] { allPaths[8], allPaths[9], allPaths[0], allPaths[1], allPaths[2], allPaths[4] });
		allPaths[8].setCompetingPaths(new TrafficThreadPath[] { allPaths[7], allPaths[9], allPaths[1], allPaths[2] });
		allPaths[9]
				.setCompetingPaths(new TrafficThreadPath[] { allPaths[7], allPaths[8], allPaths[0], allPaths[1], allPaths[2] });

		// Вертикальные пути
		// Верхняя сторона
		// Левая полоса
		allPaths[10].setCompetingPaths(new TrafficThreadPath[] { allPaths[11], allPaths[12] });
		allPaths[11].setCompetingPaths(new TrafficThreadPath[] { allPaths[10], allPaths[12], allPaths[14], allPaths[16] });
		allPaths[12].setCompetingPaths(new TrafficThreadPath[] { allPaths[10], allPaths[11], allPaths[14], allPaths[16] });

		// Правая полоса
		allPaths[13].setCompetingPaths(new TrafficThreadPath[] {});

		// Нижняя сторона
		// Правая полоса
		allPaths[14].setCompetingPaths(new TrafficThreadPath[] { allPaths[15], allPaths[11], allPaths[12], allPaths[16] });
		allPaths[15].setCompetingPaths(new TrafficThreadPath[] { allPaths[14] });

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
					System.out.println("Горит зеленый для " + (activeSide == ActiveSide.WestToEast ? "HORIZONTAL" : "VERTICAL"));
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
					for (Map.Entry<TrafficThread, TrafficThreadPath> entry : winners.entrySet()) {
						TrafficThread trafficThread = entry.getKey();
						TrafficThreadPath path = entry.getValue();
						trafficThread.setCurrentTrajectory(path);

						int time = getRandTime(); // случайное время < GREEN_DURATION
						// 4. Колбэк по завершении: пытаемся запустить конфликтующие траектории
						// остановившегося потока
						trafficThread.startMovement(time,
								finishedLane -> tryStartNewPathsAfterThreadTimeout(finishedLane, activeSide));
					}
					break;

				case YELLOW_TO_GREEN, YELLOW_TO_RED:
					System.out.println("Горит желтый!");
					// На желтом останавливаем все активные потоки
					for (TrafficThread t : activeCrossroadTraffic)
						t.stopMovement();

				default:
					break;
			}
		});
	}

	public void debug_getActiveCrossroadTrafficPaths() {
		System.out.println("В данный момент активные дороги: ");
		for (TrafficThread t : activeCrossroadTraffic) {
			if (t.getCurrentTrajectory() != null)
				System.out.print(t.getCurrentTrajectory().name + " ");
		}
	}

	public String debug_getTrafficThreadPathName(TrafficThread t) {
		if (t.getCurrentTrajectory() != null)
			return t.getCurrentTrajectory().name;
		return "Нет пути";
	}

	public void debug_getCandidates(Map<TrafficThread, List<TrafficThreadPath>> candidates) {
		System.out.println("Кандидаты: ");
		for (Map.Entry<TrafficThread, List<TrafficThreadPath>> t : candidates.entrySet()) {
			List<TrafficThreadPath> paths = t.getValue();
			paths.forEach(path -> {
				if (path != null)
					System.out.print(path.name + " ");
			});
		}
	}

	public void debug_getWinners(Map<TrafficThread, TrafficThreadPath> winners) {
		System.out.println("Победители: ");
		for (Map.Entry<TrafficThread, TrafficThreadPath> t : winners.entrySet()) {
			TrafficThreadPath path = t.getValue();
			if (path != null)
				System.out.print(path.name + " ");
		}
	}

	public void tryStartNewPathsAfterThreadTimeout(TrafficThread finishedTrafficThread, ActiveSide activeSide) {
		TrafficThreadPath finishedPath = finishedTrafficThread.getCurrentTrajectory();
		if (finishedPath == null)
			return;
		if (TrafficLight.getInstance().getColor(activeSide) != Color.GREEN)
			return;

		String finishedPathName = debug_getTrafficThreadPathName(finishedTrafficThread);
		System.out.println("Время у дороги " + finishedPathName + " истекло");

		Map<TrafficThread, List<TrafficThreadPath>> candidates = new HashMap<>();
		System.out.println("У дороги конфликтующие пути следующие: ");
		for (TrafficThreadPath conflict : finishedPath.getCompetingPaths()) {
			System.out.print(conflict.name + " ");
			for (TrafficThread activeTrafficThread : activeCrossroadTraffic) {
				if (activeTrafficThread.getAvailableTrajectories().contains(conflict)) {
					candidates
							.computeIfAbsent(activeTrafficThread, _ -> new ArrayList<>())
							.add(conflict);
				}
			}
		}

		if (candidates.isEmpty())
			return;

		// 2. Добавляем все текущие активные потоки (чтобы не потерялись при
		// resolveConflicts)
		for (TrafficThread activeTrafficThread : activeCrossroadTraffic) {
			TrafficThreadPath path = activeTrafficThread.getCurrentTrajectory();
			if (path != null && activeTrafficThread != finishedTrafficThread) {
				candidates.computeIfAbsent(activeTrafficThread, _ -> new ArrayList<>())
						.add(path);
			}
		}
		debug_getCandidates(candidates);
		Map<TrafficThread, TrafficThreadPath> newThrafficCrossroad = resolveConflictsMultiPaths(candidates);
		debug_getWinners(newThrafficCrossroad);

		// // 1. Останавливаем все потоки, которых нет в актуальных
		for (TrafficThread activeTrafficThread : activeCrossroadTraffic) {
			TrafficThreadPath requiredPath = newThrafficCrossroad.get(activeTrafficThread);

			// если activeTrafficThread не в списке актуальных, а движение есть → стоп
			if (requiredPath == null && activeTrafficThread.getIsActive()) {
				activeTrafficThread.stopMovement();
			}
		}

		// 2. Запустить новые потоки из актуальных, если они ещё не едут
		for (Map.Entry<TrafficThread, TrafficThreadPath> e : newThrafficCrossroad.entrySet()) {
			TrafficThread trafficThread = e.getKey();
			TrafficThreadPath path = e.getValue();

			trafficThread.stopMovement();
			trafficThread.setCurrentTrajectory(path);
			int t = getRandTime();
			trafficThread.startMovement(t,
					finishedLane -> tryStartNewPathsAfterThreadTimeout(finishedLane, activeSide));
		}
	}

	public List<TrafficThreadPath> getCrossroadPaths() {
		List<TrafficThreadPath> list = new ArrayList<>();
		for (TrafficThread t : activeCrossroadTraffic) {
			TrafficThreadPath path = t.getCurrentTrajectory();
			if (path != null) {
				list.add(path);
			}
		}
		return list;
	}

	public int getRandTime() {
		Random rnd = new Random();
		return 2 + rnd.nextInt(GREEN_DURATION / 2 - 2);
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

	/**
	 * Разрешение конфликтов для дорог с несколькими возможными конфликтующими
	 * дорогами
	 */
	private Map<TrafficThread, TrafficThreadPath> resolveConflictsMultiPaths(
			Map<TrafficThread, List<TrafficThreadPath>> candidates) {

		// Для случайности перемешаем пары поток -> пути
		List<Map.Entry<TrafficThread, List<TrafficThreadPath>>> entries = new ArrayList<>(candidates.entrySet());
		Collections.shuffle(entries);

		Map<TrafficThread, TrafficThreadPath> accepted = new HashMap<>();

		for (Map.Entry<TrafficThread, List<TrafficThreadPath>> e : entries) {
			TrafficThread trafficThread = e.getKey();
			List<TrafficThreadPath> paths = e.getValue();
			if (paths == null || paths.isEmpty()) {
				continue;
			}

			// Перемешиваем список вариантов для данного потока
			List<TrafficThreadPath> shuffledPaths = new ArrayList<>(paths);
			Collections.shuffle(shuffledPaths);

			for (TrafficThreadPath path : shuffledPaths) {
				if (path == null)
					continue;

				boolean conflictFound = false;
				List<TrafficThread> conflictingAccepted = new ArrayList<>();

				// Проверяем, конфликтует ли текущая траектория с уже принятыми
				for (Map.Entry<TrafficThread, TrafficThreadPath> a : accepted.entrySet()) {
					if (isPathsHasConflict(path, a.getValue())) {
						conflictFound = true;
						conflictingAccepted.add(a.getKey());
					}
				}

				// Если конфликтов нет — принимаем этот путь и переходим к следующему потоку
				if (!conflictFound) {
					accepted.put(trafficThread, path);
					break;
				}

				// Проверяем приоритеты: можем ли заменить все конфликтующие пути
				boolean canReplaceAll = true;
				for (TrafficThread otherLane : conflictingAccepted) {
					TrafficThreadPath otherPath = accepted.get(otherLane);
					int cmp = comparePriority(path, otherPath);
					if (cmp < 0) {
						canReplaceAll = false;
						break;
					}
				}

				// Если можем — убираем конфликтующие и ставим этот путь
				if (canReplaceAll) {
					for (TrafficThread conflictedThreads : conflictingAccepted) {
						accepted.remove(conflictedThreads);
					}
					accepted.put(trafficThread, path);
					break; // закончили с этим потоком, идём дальше
				}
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
			case MERGE:
				return 2;
			case ROTATE:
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
