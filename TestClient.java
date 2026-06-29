import processing.core.PApplet;
import processing.event.MouseEvent;
import camera.Camera;
import map.Map;

public class TestClient extends PApplet {
  
  private Map map;
  private Camera camera;

  public void settings() {
    size(600, 600, P3D);
    int[][] imap = Map.generateSerialzableMap(this, 120, 120);
    
    // for (int i = 0; i < imap.length; i++) {
    //   for (int j = 0; j < imap[0].length; j++) {
    //     System.out.print(imap[i][j] + " ");
    //   }
    //   System.out.println("");
    // }


    map = new Map(imap);
    camera = new Camera(300, 300);
  }

  public void mousePressed() {
    camera.startDrag(this);
  }

  public void mouseReleased() {
    camera.endDrag();
  }

  public void mouseWheel(MouseEvent event) {
    camera.zoom(event);
  }

  public void draw() {
    background(0, 100, 0);
    camera.update(this);
    map.display(this);
  }

  public static void main(String[] args) {
      String[] processingArgs = { "PaExample" };
      TestClient example = new TestClient();

      PApplet.runSketch(processingArgs, example);
  }
}
