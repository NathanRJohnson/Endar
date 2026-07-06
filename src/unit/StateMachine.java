package unit;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;



public class StateMachine {
  private State currentState = State.IDLE;
  private Map<State, Map<Event, State>> transitionMap = new EnumMap<>(State.class); 

  public StateMachine() {
    for (State s : State.values()) {
      transitionMap.put(s, new HashMap<Event, State>());
    }
  }

  public void addStateTransition(State from, State to, Event on) {
    transitionMap.get(from).put(on, to);
  }

  public void handleEvent(Event event) {
    State nextState = transitionMap.get(currentState).get(event);
    if (nextState != null) {
      System.out.println("Moving from " + currentState + " to " + nextState);
      currentState = nextState;
    } else {
      throw new IllegalStateException("Invalid event " + event + " for state " + currentState);
    }
  }

  public State currentState() {
    return this.currentState;
  }
}
