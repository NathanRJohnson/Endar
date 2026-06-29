
import camera.Camera;
import map.Map;
import network.Client;
import network.Message;
import network.NetworkException;
import processing.core.PApplet;
import processing.event.MouseEvent;

public class GameClient extends PApplet {
    String host;
    int port;
    Client client;
    int serverAssignedId = -1;

    Map gameMap;
    Camera camera;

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
    }

    public void mousePressed() {
      camera.startDrag(this);
    }

    public void mouseReleased() {
      camera.endDrag();
    }

    public void mouseWheel(MouseEvent event) {
      camera.zoom(event);
    }

    public void draw() {
      background(0, 100, 0);
      camera.update(this);
      gameMap.display(this);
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
