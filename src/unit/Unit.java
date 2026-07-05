package unit;

import processing.core.PApplet;
import processing.core.PVector;

public class Unit {
  private PVector position;
  private int team;
  private boolean isSelected;

  private PVector currentCell;
  private PVector target;
  private float speed, max_speed;


  public Unit(float x, float y, int team) {
    this.position = new PVector(x, y);
    this.team = team;
    this.isSelected = false;
    this.speed = 3;
    this.max_speed = 5;
  }

  // public void update() {
    
  // }

  // public void move() {
  //   if (target == null) {
  //     return;
  //   }
  //   PVector normalized_distance = PVector.sub(position, target).normalize();
  //   normalized_distance.mult(speed); 
  //   normalized_distance.limit(max_speed);
  // }

  public boolean isClicked(PVector click) {
    if (click.x > position.x - 20 && click.x < position.x + 20 
        && click.y > position.y - 20 && click.y < position.y + 20
    ) {
      System.out.println("I've been selected!");
      return true;
    }
    return false;
  }

  public void select() {
    this.isSelected = !isSelected;
  }

  public void display(PApplet p) {
    if (isSelected) {
      p.fill(0, 255, 0);
      p.ellipse(position.x, position.y, 50, 30);
    }
    if (team == 1) {
      p.fill(255, 0, 0);
    } else {
      p.fill(0, 0, 255);
    }
    p.ellipse(position.x, position.y, 40, 40);
  }

  public PVector getPosition() {
    return this.position;
  }

  public int team() {
    return team;
  }

  public void setCell(PVector cell) {
    currentCell = cell;
  }
  
  public PVector getCell(PVector cell) {
    return currentCell;
  }
}
