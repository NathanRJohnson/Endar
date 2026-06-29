
import network.Client;
import network.Message;
import network.NetworkException;
import processing.core.PApplet;

public class GameClient extends PApplet {
    String host;
    int port;
    Client client;
    int serverAssignedId;

    public void settings() {
        port = 80; // 10430
        host = "localhost";  //172.29.176.1

        // Connect to the server
        try {
            client = new Client(host, port);
            System.out.println("Sending JOIN message to server");
            client.send(new Message("JOIN", Message.JOIN, 1));
        } catch (NetworkException e) {
            System.out.println(e);
            return;
        }
        // Wait until the JOIN message has been received
        while (true) {
            if (client.getConnection().hasMessage()) {
                Message m = client.getConnection().getLatestMessage();
                if (m.getType() == Message.JOIN){
                    serverAssignedId = m.getSenderId();
                    print("Join received from server. We are player " + serverAssignedId);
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
        size(600, 600);
    }

    public void draw() {
      this.background(55);
      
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
