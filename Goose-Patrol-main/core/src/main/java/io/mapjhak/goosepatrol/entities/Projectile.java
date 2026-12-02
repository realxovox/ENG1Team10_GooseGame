package io.mapjhak.goosepatrol.entities;

import io.mapjhak.goosepatrol.components.ItemData;
import io.mapjhak.goosepatrol.components.ItemType;

// remove after item gets its own ItemType enum.

// Projectile class implements the active versions of Items that move
// in a given direction.

/**
 * Projectile objects are flying entities which go across the map and eventually
 * land somewhere. They are paired with {@link io.mapjhak.goosepatrol.entities.Item}s,
 * so every item can be a projectile and vice versa
 */
public class Projectile extends Entity {
    /**
     * {@link io.mapjhak.goosepatrol.components.ItemData} instance to store information
     * specifically about this projectile
     */
    public ItemData data;
    /**
     * How much time this projectile has before it lands as an active item
     */
    public float lifetime;
    float speed;

    /**
     * @param type the type of item to be a projectile
     * @param moveSpeed how fast the projectile moves
     * @param student the student that threw the projectile
     */
    Projectile(
        ItemType type,
        float moveSpeed,
        Student student
    ) {
        super(
            ItemData.getFromType(type).texture
        );
        speed = moveSpeed;
        data = ItemData.getFromType(type);
        lifetime = ItemData.getFromType(type).projectileLifetime;

        setRotation(student.getRotation());
    }

    /**
     * @param item the item directly, instead of type
     * @param moveSpeed how fast the projectile moves
     * @param student the student that threw the projectile
     */
    Projectile(Item item, float moveSpeed, Student student) {
        super(
            item.getSprite().getTexture(),
            item.getCentre(),
            item.getRotation(),
            item.getCollision().radius
        );

        data = item.data;
        lifetime = item.data.projectileLifetime;

        speed = moveSpeed;
        setRotation(student.getRotation());
    }

    /**    (non-Javadoc)
     * Check if this projectile collides with any other entity.
     * @see io.mapjhak.goosepatrol.entities.Entity#collidesWith(io.mapjhak.goosepatrol.entities.Entity)
     */
    public boolean collidesWith(Entity entity) {
        return entity.collidesWith(this);
    }

    /**    (non-Javadoc)
     * Moves projectile and updates lifetime
     * @see io.mapjhak.goosepatrol.entities.Entity#tick(float)
     */
    @Override
    public void tick(float dt) {
        moveFacing(dt * speed);
        lifetime -= dt;
    }
}
