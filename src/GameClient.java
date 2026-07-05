import java.util.HashSet;

import camera.Camera;
import map.Map;
import network.Client;
import network.Message;
import network.NetworkException;
import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;
import unit.Unit;
import unit.UnitManager;


public class GameClient extends PApplet {
    private String host;
    private int port;
    private Client client;
    private int serverAssignedId = -1;

    private Map gameMap;
    private Camera camera;
    private UnitManager unitManager;

    // test vars
    boolean selectIsAdd;

    public void settings() {
        port = 80; // 10430
        host = "localhost";  //172.29.176.1

        // Connect to the server
        try {
            client = new Client(host, port);
            System.out.println("Sending JOIN message to server");
            client.send(new Message(Message.JOIN, -1));
        } catch (NetworkException e) {
            System.out.println(e);
            return;
        }
        // Wait until the JOIN message has been received
        while (true) {
            if (client.getConnection().hasMessage()) {
                Message m = client.getConnection().getLatestMessage();
                if (m.getType() == Message.JOIN) {
                    serverAssignedId = (int) m.get("PLAYER_ID");
                    print("Join received from server. We are player " + serverAssignedId + ".\n");
                } else if (serverAssignedId > 0 && m.getType() == Message.SETUP) {
                  gameMap = new Map((int[][]) m.get("MAP"));
                  break;
                }
            }

            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        // ------------------------------------------------------------------------------------------------------------
        size(600, 600, P3D);
        camera = new Camera((1-serverAssignedId) * 600, (1-serverAssignedId) * 600);
        unitManager = new UnitManager(new PVector(600, 600), serverAssignedId);
    }

    public void setup() {
      ortho();
    }

    public void draw() {
      background(0, 100, 0);
      camera.update(this);
      gameMap.display(this);
      unitManager.update(this);
      syncToServer();
    }

    public void mousePressed() {
      if (this.mouseButton == LEFT) camera.startDrag(this);
      if (this.mouseButton == RIGHT) {
        PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));

        Unit unit = unitManager.getOwnedUnitByCoordinate(globalPosition);
        if (unit != null) {
          unitManager.selectUnit(unit, selectIsAdd);
          System.out.println(unit);
        }
      }
      camera.startDrag(this);
    }

    public void mouseReleased() {
      camera.endDrag();
    }

    public void mouseWheel(MouseEvent event) {
      camera.zoom(event);
    }

    public void keyPressed() {
      if (this.key == 'm' || this.key == 'M') {
        PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
        submitSpawnCommand(1, globalPosition);
      }
      if (this.key == 't' || this.key == 'T') {
        selectIsAdd = !selectIsAdd;
        System.out.println("selected is add: " + selectIsAdd);
      }
      if (this.key == 'q' || this.key == 'Q') {
        PVector globalPosition = camera.screenToWorldCoordinates(this, new PVector(mouseX, mouseY));
        System.out.println("move command submitted!");
        submitMoveCommand(unitManager.getSelectedIds(), globalPosition);
      }
    }

    public void syncToServer() {
      if (client.getConnection().hasMessage()) {
        Message serverMessage = client.getConnection().getLatestMessage();
        
        switch (serverMessage.getType()) {
          case Message.SPAWN_COMMAND:
            handleSpawnCommand(serverMessage);
            break;
          case Message.MOVE_COMMAND:
            System.out.println("Moving unit(s).");
            handleMoveCommand(serverMessage);
        }
      }
    }

    public void submitSpawnCommand(int unitType, PVector position) {
      Message command = new Message(Message.SPAWN_COMMAND, serverAssignedId);
      command.put("UNIT", unitType);
      command.put("POSITION", position);

      try {
        client.getConnection().send(command);
      } catch (NetworkException e) {
        e.printStackTrace();
      }
    }

    public void handleSpawnCommand(Message command) {
      PVector unitPosition = (PVector) command.get("POSITION");
      int team = (int) command.get("TEAM");
      // TODO: this is pretty gross
      if (team == serverAssignedId) {
        unitManager.spawnUnit((int) command.get("ID"), unitPosition, team);
      } else {
        unitManager.addUnit((int) command.get("ID"), unitPosition, team);
      }
      System.out.println("Unit created!");
    }

    public void submitMoveCommand(HashSet<Integer> unitIds, PVector position) {
      Message command = new Message(Message.MOVE_COMMAND, serverAssignedId);
      command.put("UNIT_IDS", new HashSet<Integer>(unitIds));
      command.put("TARGET", position);
      System.out.println("Send units: " + unitIds);

      try {
        client.getConnection().send(command);
      } catch (NetworkException e) {
        e.printStackTrace();
      }
    }

    public void handleMoveCommand(Message command) {
      HashSet<Integer> units = (HashSet<Integer>) command.get("UNIT_IDS");
      PVector target = (PVector) command.get("TARGET");
      System.out.println("recieve units: " + units + ", target: " + target);
      unitManager.issueMove(units, target);
    }


    public static void main(String[] args) {
      String[] processingArgs = { "PaExample" };
      GameClient example = new GameClient();

      try {
        PApplet.runSketch(processingArgs, example);
      } catch (Exception e) {
        print(e + "\n");
        System.out.println("Sever closed");
        return;
      }
    }

}
