package unit;

import java.util.HashMap;
import java.util.HashSet;

import processing.core.PApplet;
import processing.core.PVector;


public class UnitManager {
  private final int TILE_SIZE = 60;
  private int team;
  private HashMap<Integer, Unit> units;
  private SpacialGrid unitStore;
  private HashSet<Integer> selectedUnitIds;

  public UnitManager(PVector worldDimensions, int team) {
    units = new HashMap<>();
    selectedUnitIds = new HashSet<>();
    unitStore = new SpacialGrid((int) worldDimensions.x, (int) worldDimensions.y, TILE_SIZE);
    this.team = team;
  }

  public Unit getOwnedUnitByCoordinate(PVector coordinate) {
    return unitStore.getClickedUnit(coordinate);
  }

  public void selectUnit(Unit unit, boolean isAddSelect) {
    if (selectedUnitIds.contains(unit.id())) {
      selectedUnitIds.remove(unit.id());
    } else {
      if (!isAddSelect) clearSelected();
      selectedUnitIds.add(unit.id());
    }
    unit.select();
    System.out.println("There are now " + selectedUnitIds.size() + " selected units.");
  }

  public void spawnUnit(int id, PVector position, int team) {
    Unit newUnit = new Unit(id, position.x, position.y, team);
    units.put(id, newUnit);
    unitStore.add(newUnit);
    newUnit.setCell(unitStore.worldXYToCell(position));
  }

  public void addUnit(int id, PVector position, int team) { // takes a unit order
    Unit newUnit = new Unit(id, position.x, position.y, team);
    units.put(id, newUnit);
  }

  public void removeUnit() {}

  public void issueMove(HashSet<Integer> unitIds, PVector target) {
    for (Integer id : unitIds) {
      units.get(id).setTarget(target);
    }
  }

  public void update(PApplet p) {
    //TODO: boundary checks for moving units
    for (Unit unit : units.values()) {
      unit.update();
      unit.display(p);
      //TODO: if unit is moving (via stateMachine)
      if (unit.team() == this.team) {
        updateUnitInStore(unit);
      }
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
    for (Integer id : selectedUnitIds) {
      units.get(id).select();
    }
    selectedUnitIds.clear();
  }

  public HashSet<Integer> getSelectedIds() {
    return selectedUnitIds;
  }
}
