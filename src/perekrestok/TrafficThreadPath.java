package perekrestok;

import javafx.scene.shape.SVGPath;

/** Траектория движения */
public class TrafficThreadPath {
  public enum PathType {
    STREIGHT, ROTATE, MERGE
  }

  private final SVGPath fxmlArrow;

  private final PathType pathType;

  public PathType getPathType() {
    return pathType;
  }

  private TrafficThreadPath[] competingPaths;

  public void setCompetingPaths(TrafficThreadPath[] competingPaths) {
    this.competingPaths = competingPaths;
  }

  public TrafficThreadPath[] getCompetingPaths() {
    return competingPaths;
  }

  public String name;

  public TrafficThreadPath(String name, PathType pathType, SVGPath fxmlArrow, TrafficThreadPath[] competingPaths) {
    this.name = name;
    this.pathType = pathType;
    this.fxmlArrow = fxmlArrow;
    this.competingPaths = competingPaths;
  }

  public void showFXML() {
    fxmlArrow.setOpacity(1);
  }

  public void hideFXML() {
    fxmlArrow.setOpacity(0);
  }
}
