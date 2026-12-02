package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

import io.mapjhak.goosepatrol.entities.Projectile;
import io.mapjhak.goosepatrol.entities.Student;

/**
 * StudentController manages inputs for a given {@link io.mapjhak.goosepatrol.entities.Student}
 */

public class StudentController {
    /**
     * Maps each integer to a slot key, so 1-9 and 0 manages slots
     */
    private static final int[] SLOT_KEYS = {
        Keys.NUM_1, Keys.NUM_2, Keys.NUM_3, Keys.NUM_4, Keys.NUM_5, Keys.NUM_6, Keys.NUM_7, Keys.NUM_8, Keys.NUM_9, Keys.NUM_0
    };

    /**
     * The student that this manages
     */
    private final Student student;
    private final Viewport viewport;

    // reused every frame so no mew objects are created each tick
    private final Vector2 mouseWorld = new Vector2();

    /**
     * Creates a controller
     * @param student to be controlled
     * @param viewport to manage view
     */
    public StudentController(Student student, Viewport viewport) {
        this.student = student;
        this.viewport = viewport;
    }

    // reads input for this frame. Call it once per frame before
    // student.tick(dt) and do not call it while the game is paused.
    // returns a Projectile if the student threw, something else null.

    /**
     * Reads inputs for this frame. Call once before
     * {@link io.mapjhak.goosepatrol.entities.Student}.tick() and don't call
     * while game is paused
     * @param mouseOverUi whether or not the mouse is hovering over an UI element
     * @return projectile if the student has thrown one, null otherwise
     */
    public Projectile update(boolean mouseOverUi) {
        readMovement();
        readAim();
        readSlotKeys();

        if (Gdx.input.isKeyJustPressed(Keys.E)) {
            student.consumeSelectedItem();
        }

        boolean clicked = Gdx.input.isButtonJustPressed(Buttons.LEFT) && !mouseOverUi;
        if (clicked || Gdx.input.isKeyJustPressed(Keys.SPACE)) {

            return student.throwSelectedItem();
        }
        return null;
    }

    /**
     * Reads the movement keys and sets move direction appropriately
     */
    private void readMovement() {
        float x = 0.0f;
        float y = 0.0f;

        if (isEitherPressed(Keys.W, Keys.UP)) y += 1.0f;
        if (isEitherPressed(Keys.S, Keys.DOWN)) y-= 1.0f;
        if (isEitherPressed(Keys.D, Keys.RIGHT)) x += 1.0f;
        if (isEitherPressed(Keys.A, Keys.LEFT)) x -= 1.0f;

        // pressing opposite keys cancels out to (0, 0) so the student stops

        student.setMoveDirection(new Vector2(x, y).nor());

    }

    /**
     * Reads the aiming position of the mouse cursor
     */
    private void readAim() {
        // the mouse gives screen pixels, the viewport converts them to world
        // coordinates, which also works after the windows is resized.
        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mouseWorld);
        student.aimAt(mouseWorld);
    }

    /**
     * Reads inputs for changing inventory slots
     */
    private void readSlotKeys() {
        for (int i = 0; i < SLOT_KEYS.length; i++) {
            if (Gdx.input.isKeyJustPressed((SLOT_KEYS[i]))) {
                student.selectedSlot(i);
            }
        }
    }

    /**
     * @return true if the student is aiming (holding right-click)
     */
    public boolean isAiming() {
        return Gdx.input.isButtonPressed(Buttons.RIGHT);
    }

    private boolean isEitherPressed(int keyA, int keyB) {
        return Gdx.input.isKeyPressed(keyA) || Gdx.input.isKeyPressed(keyB);
    }
}
