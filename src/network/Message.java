package network;

import java.io.Serializable;
import java.util.HashMap;

public class Message implements Serializable {

  private HashMap<String, Serializable> data;
  private int type;
  private int senderId;

  public static final int DISCONNECT = -1;
  public static final int JOIN = 0;
  public static final int SETUP = 100;
  public static final int SPAWN_COMMAND = 1;
  public static final int MOVE_COMMAND = 2;


  public Message(int type, int senderId) {
    this.data = new HashMap<String, Serializable>();
    this.type = type;
    this.senderId = senderId;
  }


  public void put(String key, Serializable value) {
    this.data.put(key, value);
  }

  public Serializable get(String key) {
    return this.data.get(key);
  }


  public int getType() {
    return this.type;
  }


  public int getSenderId() {
    return this.senderId;
  }
}