package unit;

import processing.core.PApplet;
import processing.core.PVector;

public class Unit {
  private final int id;

  private PVector position;
  private int team;
  private boolean isSelected;

  private PVector currentCell;
  private PVector target;
  private float speed, maxSpeed;
  private PVector velocity, acceleration;


  public Unit(int id, float x, float y, int team) {
    this.id = id;
    this.position = new PVector(x, y);
    this.team = team;
    this.isSelected = false;
    this.speed = 3;
    this.maxSpeed = 5;
    this.velocity = new PVector();
    this.acceleration = new PVector();
  }

  public void update() {
    velocity.add(acceleration);
    velocity.limit(maxSpeed);
    position.add(velocity);
    acceleration.mult(0);
    move();
  }

  public void move() {
    // System.out.println("Are we moving to " + target + "?");
    if (target == null) {
      return;
    }
    
    float distanceToTarget = PVector.dist(target, position);
    // TODO: arbitrary distance needs to be thought about more
    if (distanceToTarget <= 10) {
      target = null;
      velocity.mult(0);
      return;
    }

    PVector desired = PVector.sub(target, position).normalize();
    desired.mult(speed);
    PVector steer = PVector.sub(desired, this.velocity);
    steer.limit(maxSpeed);
    this.acceleration.add(steer);
  }

  public boolean isClicked(PVector click) {
    return (click.x > position.x - 20 && click.x < position.x + 20 
        && click.y > position.y - 20 && click.y < position.y + 20
    );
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

  public void setTarget(PVector target) {
    this.target = target;
  }

  public int id() {
    return id;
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
