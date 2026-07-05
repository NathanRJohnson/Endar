package unit;

import java.util.HashSet;

import processing.core.PApplet;
import processing.core.PVector;


public class UnitManager {
  private final int TILE_SIZE = 60;
  private int team;
  private HashSet<Unit> units;
  private SpacialGrid unitStore;
  private HashSet<Unit> selectedUnits;

  public UnitManager(PVector worldDimensions, int team) {
    units = new HashSet<>();
    selectedUnits = new HashSet<>();
    unitStore = new SpacialGrid((int) worldDimensions.x, (int) worldDimensions.y, TILE_SIZE);
    this.team = team;
  }

  public Unit getOwnedUnitByCoordinate(PVector coordinate) {
    return unitStore.getClickedUnit(coordinate);
  }

  public void selectUnit(Unit unit, boolean isAddSelect) {
    if (selectedUnits.contains(unit)) {
      selectedUnits.remove(unit);
    } else {
      if (!isAddSelect) clearSelected();
      selectedUnits.add(unit);
    }
    unit.select();
  }


  public void addUnit(PVector position, int team) { // takes a unit order
    Unit newUnit = new Unit(position.x, position.y, team);
    units.add(newUnit);
    if (team == this.team) {
      unitStore.add(newUnit);
      newUnit.setCell(unitStore.worldXYToCell(position));
    }
  }

  public void removeUnit() {

  }


  public void update(PApplet p) {
    //TODO: boundary checks for moving units
    for (Unit unit : units) {
      unit.display(p);
    }
  }

  private void clearSelected() {
    for (Unit unit : selectedUnits) {
      unit.select();
    }
    selectedUnits.clear();
  }
}
