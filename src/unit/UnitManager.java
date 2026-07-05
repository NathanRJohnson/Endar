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

  public void removeUnit() {}

  public void issueMove(PVector target) {
    for (Unit selectedUnit : selectedUnits) {
      selectedUnit.setTarget(target);
    }
  }

  public void update(PApplet p) {
    //TODO: boundary checks for moving units
    for (Unit unit : units) {
      unit.update();
      unit.display(p);
      //TODO: if unit is moving (via stateMachine)
      updateUnitInStore(unit);
    }
  }

  private void updateUnitInStore(Unit unit) {
    PVector actualCell = unitStore.worldXYToCell(unit.getPosition());
    PVector storedCell = unit.getPosition();
    if (actualCell.x != storedCell.x || actualCell.y != storedCell.y) {
      unitStore.remove(unit);
      unitStore.add(unit);
      unit.setCell(actualCell);
    }
  }

  private void clearSelected() {
    for (Unit unit : selectedUnits) {
      unit.select();
    }
    selectedUnits.clear();
  }
}
