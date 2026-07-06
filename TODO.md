## In Progress
- Unit movement


## Next steps
- Drag selection
- Building
- Combat
- Resource Collection
- Resource System
- Capture points
- Point system


## Unit Movement
- create a state machine -> DONE
- need to update unit store when units move to new tiles -> DONE
- some actual cleanup

## Combat
- click on a enemy unit should issue an attack command
  - give units attack range
  - detect an enemy is being clicked
  - tell selected units to attack
  - selected units enter moving while out of range and enter attacking while in range
  - attacking needs a couple states, attack-point and backswing
    - after attack point, distance check is made again, and if successful, damage message is sent
  - give units health
  - decrement health upon recieving attacked message
    - attack_unit
    - damage
  - set unit into death state
  - remove unit upon the completion of the death state
  - create a object to handle user inputs and translate them to server-bound messages


