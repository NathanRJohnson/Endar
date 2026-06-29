import processing.core.PApplet;
import map.Map;

public class TestClient extends PApplet {
  
  private Map map;

  public void settings() {
    size(600, 600);
    int[][] imap = Map.generateSerialzableMap(this, 60, 60);
    
    // for (int i = 0; i < imap.length; i++) {
    //   for (int j = 0; j < imap[0].length; j++) {
    //     System.out.print(imap[i][j] + " ");
    //   }
    //   System.out.println("");
    // }


    map = new Map(imap);
  }

  public void draw() {
    map.display(this);
  }

  public static void main(String[] args) {
      String[] processingArgs = { "PaExample" };
      TestClient example = new TestClient();

      PApplet.runSketch(processingArgs, example);
  }
}
