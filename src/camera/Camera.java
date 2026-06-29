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
    position = new PVector(x, y);
    offsetFromCenter = new PVector();
    isDragging = false;
    dragStart = new PVector();
    dragEnd = new PVector();
  }

  public void update(PApplet p) {
    p.translate(position.x + offsetFromCenter.x, position.y + offsetFromCenter.y, position.z);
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

  public PVector screenToGlobalCoordinates(PApplet p, PVector screen) {
    PVector pv = new PVector(screen.x - position.x, screen.y - position.y);
    // System.out.printf("globalposition: %f, %f\n", position.x, position.y);
    // System.out.printf("Screen: %f, %f  | Global: %f, %f\n", screen.x, screen.y, pv.x, pv.y);
    return pv;
  }

  public void zoom(MouseEvent event) {
    float direction = event.getCount();
    if (direction > 0) position.z -= 50;
    if (direction < 0) position.z += 50;
  }
}
