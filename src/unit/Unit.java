package unit;

import processing.core.PApplet;
import processing.core.PVector;

public class Unit {
  private PVector position;
  private int team;

  public Unit(float x, float y, int team) {
    this.position = new PVector(x, y);
    this.team = team;
  }

  public void display(PApplet p) {
    if (team == 1) {
      p.fill(255, 0, 0);
    } else {
      p.fill(0, 0, 255);
    }
    p.ellipse(position.x, position.y, 40, 40);
  }
}
