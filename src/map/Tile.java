package map;

import processing.core.PApplet;
import processing.core.PVector;

public class Tile {

  public static int HEIGHT = 10;
  public static int WIDTH = 10;

  PVector cell;
  int terrainValue;

  Tile(PVector cell, int terrainValue) {
    this.cell = cell;
    this.terrainValue = terrainValue;
  }

  void display(PApplet p) {
    p.noStroke();
    if (terrainValue == 0) {
      p.fill(0, 100, 0);
    } else if (terrainValue == 1) {
      p.fill(100, 100, 50);
    } else {
      p.fill(50, 100, 50);
    }
    p.rect(cell.x * WIDTH, cell.y * HEIGHT, HEIGHT, WIDTH);
  }

  @Override
  public String toString() {
    return String.valueOf(terrainValue);
  }
}
