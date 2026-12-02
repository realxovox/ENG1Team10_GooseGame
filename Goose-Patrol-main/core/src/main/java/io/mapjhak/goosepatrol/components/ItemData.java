package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

/**
 * ItemData stores information about items as a single contained unit to make
 * transfer of item data easier.
 */

public class ItemData {
    // all members are public as this is a data storage class
    // and not an actual object with internal state.

    // getters and setters here wouldn't be sensible to implement.

    public Texture texture;
    public String name;
    public ItemType type;
    /**
     * A rarity percentage
     */
    public float rarityPercent;

    // information about how the item is used

    /**
     * If true, the student can throw this item through the map
     */
    public boolean isProjectile;
    /**
     * If true, the student can consume this item to gain sanity
     */
    public boolean isConsumable;
    /**
     * How long it takes this projectile to land on the ground again once thrown,
     * If negative this projectile never lands. Thrown items get activated and have a
     * limited lifespan thereon
     */
    public float projectileLifetime;
    /**
     * How close the student has to get to pick up this item
     */
    public float pickUpRadius;
    /**
     * Once active, how long this item takes to disappear
     */
    public float itemLifetime;
    /**
     * When consumed (if consumable), how much sanity the student gains from this
     */
    public float sanityGain;

    /**
     * How close a goose has to get to this item to be attracted toward it
     */
    public float gooseAttractionRadius;
    /**
     * How close a goose has to get to this item to be scared away from it
     */
    public float gooseScareRadius;

    public ItemData(
        Texture texture,
        String name,
        ItemType type,
        float rarityPercent,
        boolean isProjectile,
        boolean isConsumable,
        float projectileLandTime,
        float pickUpRadius,
        float itemLifetime,
        float sanityGain,
        float gooseAttractionRadius,
        float gooseScareRadius
    ) {
        this.texture = texture;
        this.name = name;
        this.rarityPercent = rarityPercent;
        this.type = type;
        this.isProjectile = isProjectile;
        this.isConsumable = isConsumable;
        this.projectileLifetime = projectileLandTime;
        this.pickUpRadius = pickUpRadius;
        this.itemLifetime = itemLifetime;
        this.sanityGain = sanityGain;
        this.gooseAttractionRadius = gooseAttractionRadius;
        this.gooseScareRadius = gooseScareRadius;
    }

    public static ItemData sliceOfBread = new ItemData(
        new Texture(Gdx.files.internal("bread-slice.png")),
        "Slice of Bread",
        ItemType.SLICE_OF_BREAD,
        0.0f,
        true,
        true,
        0.8f,
        5.0f,
        20.0f,
        10.0f,
        80.0f,
        0.0f
    );

    public static ItemData rubberChicken = new ItemData(
        new Texture(Gdx.files.internal("rubber-chicken.png")),
        "Rubber Chicken",
        ItemType.RUBBER_CHICKEN,
        100.0f,
        true,
        false,
        0.3f,
        5.0f,
        5.0f,
        0.0f,
        0.0f,
        100.0f
    );

    /**
     * Missing item type should never appear in game, but acts as a stand-in
     * to prevent crashes if a missing item does exist
     */
    public static ItemData missingItem = new ItemData(
        new Texture(Gdx.files.internal("item_missing.png")),
        "MISSING ITEM",
        ItemType.MISSING_ITEM,
        -1.0f,
        false,
        false,
        -10.0f,
        0.0f,
        100.0f,
        0.0f,
        0.0f,
        0.0f
    );

    /**
     * @param type the {@link io.mapjhak.goosepatrol.components.ItemType} to pull
     * item data for
     * @return the item data for the given item type
     */
    public static ItemData getFromType(ItemType type) {
        switch (type) {
            case SLICE_OF_BREAD: return sliceOfBread;
            case RUBBER_CHICKEN: return rubberChicken;
            default: return missingItem;
        }
    }
}
