package perekrestok.fxml;

import java.util.HashMap;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.SVGPath;
import perekrestok.TrafficLight;
import perekrestok.TrafficLight.ActiveSide;
import perekrestok.TrafficLight.Color;
import perekrestok.TrafficLight.TrafficLightEvent;

public class Controller {

	@FXML
	private ImageView backgroundImage;

	public enum Images {
		PerekrestokVertical(0),
		PerekrestokWaiting(1),
		PerekrestokHorizontal(2);

		private final int index;

		Images(int index) {
			this.index = index;
		}

		public int getIndex() {
			return index;
		}
	}

	private final String[] backgroundImages = {
			"perekrestok-V.jpg",
			"perekrestok-W.jpg",
			"perekrestok-H.jpg",
	};

	@FXML
	public SVGPath H_L_L_direct;
	@FXML
	public SVGPath H_L_L_rotateLeft;
	@FXML
	public SVGPath H_L_L_uTurn;
	@FXML
	public SVGPath H_L_R_rotateRight;
	@FXML
	public SVGPath H_L_R_direct;
	@FXML
	public SVGPath H_R_R_rotateRight;
	@FXML
	public SVGPath H_R_R_direct;
	@FXML
	public SVGPath H_R_L_rotateLeft;
	@FXML
	public SVGPath H_R_L_direct;
	@FXML
	public SVGPath H_R_L_uTurn;
	@FXML
	public SVGPath V_T_L_direct;
	@FXML
	public SVGPath V_T_L_uTurn;
	@FXML
	public SVGPath V_T_L_rotateLeft;
	@FXML
	public SVGPath V_T_R_direct;
	@FXML
	public SVGPath V_B_R_direct;
	@FXML
	public SVGPath V_B_R_rotateRight;
	@FXML
	public SVGPath V_B_L_direct;

	private Map<String, SVGPath[]> arrows;

	@FXML
	public void initialize() {
		arrows = new HashMap<>();

		arrows = new HashMap<>();
		arrows.put("H_L_L", new SVGPath[] { H_L_L_direct, H_L_L_rotateLeft, H_L_L_uTurn });
		arrows.put("H_L_R", new SVGPath[] { H_L_R_rotateRight, H_L_R_direct });
		arrows.put("H_R_R", new SVGPath[] { H_R_R_rotateRight, H_R_R_direct });
		arrows.put("H_R_L", new SVGPath[] { H_R_L_rotateLeft, H_R_L_direct, H_R_L_uTurn });
		arrows.put("V_T_L", new SVGPath[] { V_T_L_direct, V_T_L_uTurn, V_T_L_rotateLeft });
		arrows.put("V_T_R", new SVGPath[] { V_T_R_direct });
		arrows.put("V_B_R", new SVGPath[] { V_B_R_direct, V_B_R_rotateRight });
		arrows.put("V_B_L", new SVGPath[] { V_B_L_direct });

		// При инициализации скрываем все стрелочки
		hideAllArrows();

		// Подписка переключение светофора для синхронизации фоновой картинки светофоров
		// на перекрестке.
		final TrafficLight trafficLight = TrafficLight.getInstance();
		handleTrafficLightColorChange(trafficLight, trafficLight.getColor());
		trafficLight.events.on(TrafficLightEvent.COLOR_CHANGED,
				color -> handleTrafficLightColorChange(trafficLight, color));
	}

	private void handleTrafficLightColorChange(TrafficLight trafficLight, Color color) {
		Images nextBackgroundImage;
		final ActiveSide activeSide = trafficLight.getActiveSide();

		switch (color) {
			case GREEN -> nextBackgroundImage = (activeSide == ActiveSide.WestToEast)
					? Images.PerekrestokHorizontal
					: Images.PerekrestokVertical;
			case RED -> nextBackgroundImage = (activeSide == ActiveSide.WestToEast)
					? Images.PerekrestokVertical
					: Images.PerekrestokHorizontal;
			default -> nextBackgroundImage = Images.PerekrestokWaiting;
		}

		changeImage(nextBackgroundImage);
	}

	public Map<String, SVGPath[]> getArrows() {
		return arrows;
	}

	public void hideAllArrows() {
		for (SVGPath[] paths : arrows.values()) {
			for (SVGPath path : paths) {
				path.setOpacity(0.0);
			}
		}
	}

	// Метод для установки фоновой картинки по имени
	private void setImage(String fileName) {
		String path = "../../resources/images/" + fileName;
		Image img = new Image(getClass().getResourceAsStream(path));
		backgroundImage.setImage(img);
	}

	/**
	 * Меняет фоновую картинку перекрестка (переключение светофоров)
	 * 
	 * @param number - номер картинки
	 */
	public void changeImage(int number) {
		if (number < 0 || number > backgroundImages.length)
			return;
		setImage(backgroundImages[number]);
	}

	/**
	 * Меняет фоновую картинку перекрестка (переключение светофоров)
	 * 
	 * @param image - картинка
	 */
	public void changeImage(Images image) {
		changeImage(image.index);
	}
}
