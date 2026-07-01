package camera;

import processing.core.PApplet;
import processing.core.PVector;
import processing.event.MouseEvent;

public class Camera {
  private PVector position; // relative to what -- global x,y??
  private PVector offsetFromCenter; // from what
  private boolean isDragging;
  private PVector dragStart, dragEnd;

  public Camera(float x, float y) {
    position = new PVector(x, y, 1);
    offsetFromCenter = new PVector();
    isDragging = false;
    dragStart = new PVector();
    dragEnd = new PVector();
  }

  public void update(PApplet p) {
    p.translate(p.width/2, p.height/2);
    p.scale(position.z);
    p.translate(
      position.x + offsetFromCenter.x,
      position.y + offsetFromCenter.y,
      0
    );
    drag(p);
  }

  private void drag(PApplet p) {
    if (isDragging) {
      dragEnd.set(p.mouseX, p.mouseY);
      offsetFromCenter = PVector.sub(dragEnd, dragStart);
    }
  }

  public void startDrag(PApplet p) {
    dragStart.set(p.mouseX, p.mouseY);
    isDragging = true;
  }

  public void endDrag() {
    isDragging = false;
    position.set(
      position.x + offsetFromCenter.x,
      position.y + offsetFromCenter.y,
      position.z
    );
    offsetFromCenter.set(0, 0);
  }

  public PVector screenToWorldCoordinates(PApplet p, PVector screen) {
    /**
     * screen coord normalized to center, normalized by zoom, offset by camera position.
     * I think.
     */
    return new PVector(
      (float) (screen.x - p.width / 2) / position.z - position.x, 
      (float) (screen.y - p.height / 2) / position.z - position.y
    );
  }

  public void zoom(MouseEvent event) {
    float direction = event.getCount();
    if (direction > 0 && position.z > 0.8) position.z -= 0.2;
    if (direction < 0 && position.z < 2) position.z += 0.2;
  }
}
