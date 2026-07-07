package map;

import processing.core.PVector;
import processing.core.PApplet;

public class Map {
  
  private PVector size;
  private Tile[][] tiles;

  public Map(PVector size) {
    this.size = size;
    tiles = new Tile[(int) size.x][(int) size.y];
  }

  public Map(int[][] serializedMap) {
    this.size = new PVector(serializedMap.length, serializedMap[0].length);
    this.tiles = new Tile[(int) size.x][(int) size.y];
    for (int x = 0; x < size.x; x++) {
      for (int y = 0; y < size.y; y++) {
        tiles[x][y] = new Tile(new PVector(x, y), serializedMap[x][y]);
      }
    }
  }

  public static int[][] generateSerializableMap(PApplet p, int rows, int cols) {
    int[][] intMap = new int[rows][cols];
    int xOffset = 0, yOffset = 0;
    for (int x = 0; x < rows; x++) {
      xOffset += x;
      yOffset = 0;
      for (int y = 0; y < cols; y++) {
        // TODO: replace magic number with # number of tiles types #
        intMap[x][y] = (int) Math.floor(3 * p.noise(xOffset, yOffset));
        yOffset += y;
      }
    }
    return intMap;
  }

  // public void generate(PApplet p) {
  //   int terrainValue;
  //   int xOffset = 0, yOffset = 0;
  //   for (int x = 0; x < size.x; x++) {
  //     xOffset += x;
  //     yOffset = 0;
  //     for (int y = 0; y < size.y; y++) {
  //       yOffset = 
  //       terrainValue = (int) Math.floor(3 * p.noise(xOffset, yOffset));
  //       tiles[x][y] = new Tile(new PVector(x, y), terrainValue);
  //     }
  //   }
  // }

  public void display(PApplet p) {
    for (int x = 0; x < size.x; x++) {
      for (int y = 0; y < size.y; y++) {
        tiles[x][y].display(p);
      }
    }
  }
  

  // public static void main(String[] args) {
  //   PApplet p = new PApplet();
  //   int[][] s = Map.generateSerialzableMap(p, 5, 5);
  //   Map m = new Map(s);
  // }

}
