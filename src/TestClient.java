import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;
import unit.Unit;
import unit.UnitManager;

import camera.Camera;
import map.Map;

public class TestClient extends PApplet {
  
  private Map map;
  private Camera camera;
  private UnitManager um;

  // test vars
  boolean selectIsAdd;
  int serverUnitId = 0;
  
  public void settings() {
    size(600, 600, P3D);
    int[][] imap = Map.generateSerialzableMap(this, 120, 120);
    um = new UnitManager(new PVector(600,600), 1);


    map = new Map(imap);
    camera = new Camera(0, 0);

    selectIsAdd = false;
  }

  public void setup() {
    ortho();
  }

  public void draw() {
    background(0, 100, 0);
    camera.update(this);
    map.display(this);
    um.update(this);
  }

  public void mousePressed() {
    if (this.mouseButton == LEFT) camera.startDrag(this);
    if (this.mouseButton == RIGHT) {
      PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
      
      Unit unit = um.getOwnedUnitByCoordinate(globalPosition);
      if (unit != null) {
        um.selectUnit(unit, selectIsAdd);
        System.out.println(unit);
      }
    }
  }

  public void keyPressed() {
    if (this.key == 'm' || this.key == 'M') {
      PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
      um.addUnit(serverUnitId++, globalPosition, 1); 
    }
    if (this.key == 't' || this.key == 'T') {
      selectIsAdd = !selectIsAdd;
      System.out.println("selected is add: " + selectIsAdd);
    }
    if (this.key == 'q' || this.key == 'Q') {
      PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
      um.issueMove(um.getSelectedIds(), globalPosition);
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
