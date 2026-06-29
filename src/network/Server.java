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

public class Server implements Runnable {
    private ServerSocket server;
    private Map<Integer, Connection> connections;
    private Thread thread;
    private final Object connectionsLock = new Object();
    private ArrayDeque<Message> messages = new ArrayDeque<>();

    private int nextClientId;


    public Server(String host, int port, int backlog) throws NetworkException {
      nextClientId = 0;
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
      while (!server.isClosed()) {
        System.out.println("Waiting for connection!");
        try {
          Connection newConnection = new Connection(server.accept());
          Message handshakeJoin = new Message("", Message.JOIN, nextClientId);
          connections.put(nextClientId++, newConnection);
          System.out.println("Connection created to " + nextClientId);
          newConnection.send(handshakeJoin);
        } catch (SocketException e) {
          if (!e.getMessage().equals("Socket Closed")) {
            e.printStackTrace();
          }
        } catch (NetworkException | IOException e) {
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
        Message m = messages.pop();

        if (m.getType() == Message.JOIN) {
          System.out.printf("player %d joined\n", m.getSenderId());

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

      server.run();
    }
}