package network;

import java.io.Serializable;

public class Message implements Serializable {

  private String message;
  private int type;
  private int senderId;


  public static final int DISCONNECT = -1;
  public static final int JOIN = 0;

  public Message(String message, int type, int senderId) {
    this.message = message;
    this.type = type;
    this.senderId = senderId;
  }

  public int getType() {
    return this.type;
  }

  public int getSenderId() {
    return this.senderId;
  }
  
}