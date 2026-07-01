import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;
import unit.Unit;

import java.util.HashSet;

import camera.Camera;
import map.Map;

public class TestClient extends PApplet {
  
  private Map map;
  private Camera camera;
  private HashSet<Unit> units;

  public void settings() {
    size(600, 600, P3D);
    int[][] imap = Map.generateSerialzableMap(this, 120, 120);
    units = new HashSet<>();

    map = new Map(imap);
    camera = new Camera(0, 0);
  }

  public void setup() {
    ortho();
  }

  public void draw() {
    background(0, 100, 0);
    camera.update(this);
    map.display(this);

    for (Unit u : units) {
      u.display(this);
    }
  }

  public void mousePressed() {
    if (this.mouseButton == LEFT) camera.startDrag(this);
    if (this.mouseButton == RIGHT) {
      PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
      units.add(new Unit(globalPosition.x, globalPosition.y, 1));
    }
  }

  public void mouseReleased() {
    camera.endDrag();
  }

  public void mouseWheel(MouseEvent event) {
    camera.zoom(event);
  }

  public static void main(String[] args) {
      String[] processingArgs = { "PaExample" };
      TestClient example = new TestClient();

      PApplet.runSketch(processingArgs, example);
  }
}
