package network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import processing.core.PApplet;

public class Server implements Runnable {

    private static int SERVER = 0;

    private ServerSocket server;
    private Map<Integer, Connection> connections;
    private Thread thread;
    private final Object connectionsLock = new Object();
    private ArrayDeque<Message> messages = new ArrayDeque<>();

    private int nextClientId;
    private int nextUnitId;


    public Server(String host, int port, int backlog) throws NetworkException {
      nextClientId = 1;
      nextUnitId = 0;
        try {
            server = new ServerSocket(port, backlog, InetAddress.getByName(host));
        } catch (UnknownHostException e) {
            throw new NetworkException("Host name could not be resolved: " + host, e);
        } catch (IllegalArgumentException e) {
            throw new NetworkException("Port number needs to be between 0 and 65535 (inclusive): " + port);
        } catch (IOException e) {
            throw new NetworkException("Server could not be started.", e);
        }
        this.connections = Collections.synchronizedMap(new HashMap<>());
        thread = new Thread(this);
        thread.start();
    }


    /**
     * Constructs a {@code Server} that interacts with clients on the specified host
     * name and port.
     *
     * @param host Host address to bind.
     * @param port Port number to bind.
     * @throws NetworkException If errors occurs while starting a server.
     */
    public Server(String host, int port) throws NetworkException {
      this(host, port, 50);
    }


    @Override
    public void run() {
        try {
          receivePlayers();
          
          System.out.println("All players are here. Performing Setup.");

          performGameSetup();

          while (!server.isClosed()) {
            processMessages();
          }

        } catch (SocketException e) {
          if (!e.getMessage().equals("Socket Closed")) {
            e.printStackTrace();
          }
        } catch (NetworkException | IOException e) {
          e.printStackTrace();
        }
    }

    public void receivePlayers() throws NetworkException, IOException {
      while (!server.isClosed() && nextClientId <= 2) {
          System.out.println("Waiting for connection from player " + nextClientId);

          Connection newConnection = new Connection(server.accept());
          System.out.println("Connection created to " + nextClientId);
          
          Message handshakeJoin = new Message(Message.JOIN, SERVER);
          handshakeJoin.put("PLAYER_ID", nextClientId);
          connections.put(nextClientId++, newConnection);
          newConnection.send(handshakeJoin);
      }
    }


    public void performGameSetup() {
      int[][] gameMap = map.Map.generateSerializableMap(new PApplet(), 60, 60);
      
      Message setupMessage = new Message(Message.SETUP, SERVER);
      setupMessage.put("MAP", gameMap);

      broadcast(setupMessage);
    }


    public void broadcast(Message message) {
      if (server.isClosed()) {
        throw new IllegalStateException("Data not sent, server is offline.");
      }
      if (message == null) {
        throw new IllegalArgumentException("null data");
      }

      synchronized (connectionsLock) {
        for (Connection connection : connections.values()) {
          try {
            System.out.println("SERVER: Sending game setup message.");
            connection.send(message);
          } catch (NetworkException e) {
            e.printStackTrace();
          }
        }
      }
    }

    public void broadcastOthers(Message message) {
      for (Map.Entry<Integer, Connection> entry : connections.entrySet()) {
        if (message.getSenderId() == entry.getKey()) {
          continue;
        }

        try {
          entry.getValue().send(message);
        } catch (NetworkException e) {
          e.printStackTrace();
        }
      }
    }


        /**
     * Sends a disconnection message and disconnects specified client.
     *
     * @param connection Client to disconnect.
     * @throws NetworkException If error occurs while closing connection.
     */
    public void disconnect(Connection connection) throws NetworkException {
        if (connections.containsValue(connection)) {
            connection.close(0);
        }
    }


    /**
     * Sends a disconnection message to all clients, disconnects them and terminates the server.
     */
    public void close() throws NetworkException {
        synchronized (connectionsLock) {
            for (Connection connection : connections.values()) {
                try {
                    connection.close(0);
                } catch (NetworkException e) {
                    e.printStackTrace();
                }
            }
        }
        connections.clear();

        try {
            server.close();
        } catch (IOException e) {
            throw new NetworkException("Error while closing server.");
        } finally {
            thread.interrupt();
        }
    }


    /**
     * Returns whether or not the server is online.
     *
     * @return True if server is online. False, otherwise.
     */
    public boolean isOnline() {
        return !server.isClosed();
    }


    /**
     * Returns an array of registered clients.
     */
    public Connection[] getConnections() {
        synchronized (connectionsLock) {
            return connections.values().toArray(new Connection[connections.size()]);
        }
    }


    public void processMessages() {
      collectMessages();

      while (!messages.isEmpty()) {
        Message message = messages.pop();

        switch(message.getType()) {
          case Message.JOIN:
            System.out.printf("player %d joined\n", nextClientId - 1);
            continue;
          
          case Message.SPAWN_COMMAND:
            System.out.println("Got spawn command from " + message.getSenderId());
            message.put("ID", nextUnitId++);
            message.put("TEAM", message.getSenderId());
            broadcast(message);
            continue;
          
          case Message.MOVE_COMMAND:
            System.out.println("Got move command from " + message.getSenderId());
            broadcast(message);
            continue;
        }
      }
    }


    public void collectMessages() {
      for (Connection c : connections.values()) {
        Message m = c.getLatestMessage();
        if (m != null) {
          messages.offer(m);
        }
      }
    }


    public ArrayDeque<Message> getMessages() {
        return messages;
    }


    public ServerSocket getServer() {
      return this.server;
    }


    public static void main(String[] args) throws InterruptedException {
      String host = ""; // 172.29.176.1
      int port = 80; // 10430
      Server server;

      // create server object
      try {
        server = new Server(host, port);
      } catch (NetworkException e) {
        System.out.println(e.getMessage());
        return;
      }
    }
}