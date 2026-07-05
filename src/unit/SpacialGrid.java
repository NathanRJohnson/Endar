package unit;
import java.util.ArrayList;
import java.util.List;

import processing.core.PApplet;
import processing.core.PVector;

public class SpacialGrid {
  private final int cellSize;
  private final int height;
  private final int width;

  private final ArrayList<Unit>[][] cells;


  public SpacialGrid(int worldWidth, int worldHeight, int cellSize){
    this.cellSize = cellSize;
    this.width = (worldWidth + cellSize - 1) / cellSize;
    this.height = (worldHeight + cellSize - 1) / cellSize;

    cells = new ArrayList[width][height];

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
        cells[x][y] = new ArrayList<Unit>();
      }
    }
  }

  public void add(Unit unit) {
    PVector cell = worldXYToCell(unit.getPosition());
    System.out.println("Unit added at " + cell.x + ", " + cell.y);
    cells[(int) cell.x][(int) cell.y].add(unit);
  }

  public void remove(Unit unit) {
    PVector cell = worldXYToCell(unit.getPosition());
    cells[(int) cell.x][(int) cell.y].remove(unit);
  }

  public List<Unit> getUnitsNear(PVector worldCoordinates) {
    PVector centerCell = worldXYToCell(worldCoordinates);
    List<PVector> cellsToCheck = surroundingCells(centerCell);
    System.out.println(cellsToCheck.size());
    cellsToCheck.add(centerCell);
    
    List<Unit> units = new ArrayList<>();
    for (PVector cell : cellsToCheck) {
      units.addAll(cells[(int) cell.x][(int) cell.y]);
    }
    return units;
  }

  // TODO: once proper clickboxes are added, this impl will change
  public Unit getClickedUnit(PVector worldCoordinates) {
    Unit nearest = getNearestUnit(worldCoordinates);
  
    float d = PVector.dist(nearest.getPosition(), worldCoordinates);
    if (d <= 20) {
      return nearest;
    }
    return null;
  }

  // TODO: should this throw an exception if not unit is found?
  private Unit getNearestUnit(PVector worldCoordinates) {
    List<Unit> units = getUnitsNear(worldCoordinates);
    System.out.println("Found units: " + units.size());
    float minDistance = Float.POSITIVE_INFINITY;
    Unit closest = null;
    for (Unit unit : units) {
      PVector distance = PVector.sub(unit.getPosition(), worldCoordinates);
      if (distance.mag() < minDistance) {
        minDistance = distance.mag();
        closest = unit;
      }
    }
    return closest;
  }

  private List<PVector> surroundingCells(PVector center) {
    List<PVector> surroundingCells = new ArrayList<>();
    for (int dx = -1; dx <= 1; dx++) {
      for (int dy = -1; dy <= 1; dy++) {
        if (dx == 0 & dy == 0) {
          continue;
        }
        int x = (int) center.x + dx;
        int y = (int) center.y + dy;
        if (x >= 0 && x < width && y >= 0 && y < height) {
          surroundingCells.add(new PVector(x, y));
        }
      }
    }
    return surroundingCells;
  }

  public void updateCell(Unit unit) {
    
  }

  public PVector worldXYToCell(PVector worldCoordinates) {
    return new PVector(
      (int) worldCoordinates.x / cellSize,
      (int) worldCoordinates.y / cellSize
    );
  }

  public void display(PApplet p) {
    for (int i = 0; i < width; i++) {
      for (int j = 0; j < height; j++) {
        p.noFill();
        p.strokeWeight(2);
        p.rect(i * cellSize, j * cellSize, cellSize, cellSize);
      }
    }
  }
}
