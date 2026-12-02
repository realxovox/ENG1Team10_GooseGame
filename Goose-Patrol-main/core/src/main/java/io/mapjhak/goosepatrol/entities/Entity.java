package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.MathUtils;

/**
 * Entity stores a
 * {@link com.badlogic.gdx.graphics.g2d.Sprite}, a
 * collision geometry {@link com.badlogic.gdx.math.Circle}, and its centre,
 * and rotation.
 * 
 * It is a generic class for any object with a texture and collision detection.
 */

public class Entity {

    private Sprite sprite;
    private Circle collision;
    private Vector2 centre;
    private float rotation;

    // Java has no default parameter values, the constructors are overloaded instead

    /**
     * @param texture for the sprite of this entity
     * @param centre of this entity
     * @param rotation of this entity
     * @param radius of the collision geometry circle of this entity
     */
    public Entity(
        Texture texture,
        Vector2 centre,
        float rotation,
        float radius
    ) {
        sprite = new Sprite(texture);
        
        // Note for future editors. If you need to edit a sprite,
        // It may make more sense for you to set its centre
        // The Sprite.setPosition method bases itself off of the lower right corner.
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, radius);

        this.centre = centre;
        this.rotation = rotation;
    }

    /**
     * Alternative constructor with a {@link com.badlogic.gdx.graphics.g2d.TextureRegion}
     * for animated sprites
     * @param textureRegion for the sprite of this entity
     * @param centre of this entity
     * @param rotation of this entity
     * @param radius of the collision geometry circle of this entity
     */
    public Entity(
        TextureRegion textureRegion,
        Vector2 centre,
        float rotation,
        float radius
    ) {
        sprite = new Sprite(textureRegion);
        
        // setCenter is used because Sprite.setPosition works from the bottom left corner
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, radius);

        this.centre = centre;
        this.rotation = rotation;
    }

    /**
     * Rotation is set to 0.0f and colliision geometry circle is set to a
     * size automatically
     * @param texture for the sprite of this entity
     * @param centre of this entity
     */
    public Entity(
        Texture texture,
        Vector2 centre
    ) {
        sprite = new Sprite(texture);
        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        this.centre = centre;
        rotation = 0.0f;

        // hitbox radius is half of the smaller side of the sprite
        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth()) * 0.5f
        );
    }

    /**
     * Rotation is set to 0.0f, positioned at (0.0f, 0.0f) and colliision geometry circle is set to a
     * size automatically
     * @param texture for the sprite of this entity
     */
    public Entity(
        Texture texture
    ) {
        sprite = new Sprite(texture);
        centre = new Vector2(0.0f, 0.0f);

        sprite.setCenter(centre.x, centre.y);
        collision = new Circle(centre, 1.0f);

        rotation = 0.0f;

        collision.setRadius(
            Math.min(this.sprite.getHeight(), this.sprite.getWidth()) * 0.5f
        );
    }

    // Getters

    public Sprite getSprite()    { return sprite; }
    public Circle getCollision() { return collision; }
    public Vector2 getCentre()   { return centre; }
    public float getRotation()   { return rotation; }

    // Setters

    public void setCentre(Vector2 newCentre) {
        // stores the given vector itself, not a copy
        centre = newCentre;
        sprite.setCenter(newCentre.x, newCentre.y);
        collision.setPosition(newCentre);
    }
    public void setRotation(float newRotation) {
        rotation = newRotation;
        // rotation is kept in radians but sprite wants degrees
        sprite.setRotation(newRotation * MathUtils.radiansToDegrees);
    }
    
    public void setTexture(Texture newTexture) {
        sprite.setTexture(newTexture);
    }

    // Entity Methods

    /**
     * @param otherEntity to check collision with
     * @return true if this entity collides with otherEntity
     */
    public boolean collidesWith(Entity otherEntity) {
        return
        collision.overlaps(
            otherEntity.collision
        );
    }

    /**
     * Draw this entity
     * @param batch to draw this entity into
     */
    public void draw(SpriteBatch batch) {
        sprite.draw(batch);
    }

    /**
     * Move in the rotation direction
     * @param distance to move along
     */
    public void moveFacing(float distance) {
        // rotation is in radians, cos and sin turn it into x and y step
        setCentre(centre.add(
            distance * MathUtils.cos(this.rotation),
            distance * MathUtils.sin(this.rotation)
        ));
    }

    /**
     * Moves centre
     * @param dv move vector
     */
    public void moveCentre(Vector2 dv) {
        // centre.add() changes centre itself, 
        // setCentre then moves the sprite and hitbox with it
        setCentre(
            centre.add(dv)
        );
    }

    /**
     * Run every frame for any entity class. Nothing happens for the base Entity,
     * but each class @Override's tick() do their actions.
     * @param dt time since last frame in seconds
     */
    public void tick(float dt) {};
}
