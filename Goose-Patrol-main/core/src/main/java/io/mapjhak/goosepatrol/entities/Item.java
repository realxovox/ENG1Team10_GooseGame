package io.mapjhak.goosepatrol.entities;

import com.badlogic.gdx.math.Vector2;

import io.mapjhak.goosepatrol.components.ItemData;
import io.mapjhak.goosepatrol.components.ItemType;

/**
 * The item class stores an item, whether in the student inventory or actively
 * on the ground.
 */
public class Item extends Entity {
    /**
     * {@link io.mapjhak.goosepatrol.components.ItemData} instance to store information
     * specifically about this item
     */
    public ItemData data;
    /**
     * When this item is active, it means it's on the ground and actively repeling
     * or attracting geese. While active this item also loses lifetime
     */
    public boolean active = false;
    /**
     * How long this item has before it disappears
     */
    public float lifetime;

    /**
     * @param type of item, deduced from {@link io.mapjhak.goosepatrol.components.ItemType}
     * and unwrapped into a full {@link io.mapjhak.goosepatrol.components.ItemData} instance.
     */
    public Item(ItemType type) {
        super(
            // makeTexture(),
            ItemData.getFromType(type).texture,
            new Vector2(0.0f, 0.0f),
            0.0f,
            16.0f
        );
        
        data = ItemData.getFromType(type);
        lifetime = ItemData.getFromType(type).itemLifetime;
    }

    /**
     * Creates this item from the equivalent projectile
     * @param projectile to create item from
     */
    public Item(Projectile projectile) {
        super(
            projectile.getSprite().getTexture(),
            projectile.getCentre(),
            projectile.getRotation(),
            projectile.getCollision().radius
        );

        active = true;
        data = projectile.data;
        lifetime = projectile.data.itemLifetime;
    }

    /**
     * Turns this item into a projectile object
     * @param student the student that threw the item
     * @param speed the speed at which the item was thrown
     * @return projectile with appropriate settings
     */
    public Projectile toProjectile(Student student, float speed) {
        return new Projectile(this, speed, student);
    }

    /**    (non-Javadoc)
     * Applies tick to item. Simply updates lifetime
     * @see io.mapjhak.goosepatrol.entities.Entity#tick(float)
     */
    @Override 
    public void tick(float dt) {
        if (active) lifetime -= dt;
        
    }

}
