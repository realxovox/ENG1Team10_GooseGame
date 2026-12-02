
package io.mapjhak.goosepatrol.components;


import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

/**
 * GameMap manages the tile map, detects collisions checks for
 * {@link com.badlogic.gdx.math.Circle}s, holds collision information via an
 * array of {@link com.badlogic.gdx.math.Rectangle}s, and decides were the
 * {@link io.mapjhak.goosepatrol.entities.Student} appears at spawn
 */

public class GameMap {
    /**
     * Global scaling factor for the tilemap
     */
    public static final float UNIT_SCALE = 1f;

    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;

    /**
     * The bounds of the map
     */
    private Rectangle bounds;
    private Vector2 playerSpawn;

    /**
     * An array, where each element is a rectangle that takes good
     */
    private Array<Rectangle> obstacles = new Array<>();


    /**
     * GameMap constructor that creates a tilemap and collision
     * boxes from a tile map file.
     * @param fileName the file where the tilemap is stored, given as an internal
     * name
     * @param batch used to create the tilemap renderer
     */
    public GameMap(String fileName, SpriteBatch batch) {
        tiledMap = new TmxMapLoader().load(fileName);
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap, UNIT_SCALE, batch);

        // Map size in pixels is the number of tiles times the tile size
        int width = tiledMap.getProperties().get("width", 0, Integer.class);
        int height = tiledMap.getProperties().get("height", 0, Integer.class);
        int tileWidth = tiledMap.getProperties().get("tilewidth", 0, Integer.class);
        int tileHeight = tiledMap.getProperties().get("tileheight", 0, Integer.class);
        bounds = new Rectangle(0, 0, width * tileWidth * UNIT_SCALE, height * tileHeight * UNIT_SCALE);
        playerSpawn = new Vector2(tileWidth * UNIT_SCALE, tileHeight * UNIT_SCALE);
        // Walls are the rectangles drawn on the "collision" layer in tiled
        MapLayer layer = tiledMap.getLayers().get("collision");
        if (layer != null) {
            for (MapObject mapObject : layer.getObjects()) {
                if (mapObject instanceof RectangleMapObject) {
                    Rectangle rectangle = ((RectangleMapObject) mapObject).getRectangle();
                    float rectX = rectangle.x;
                    float rectY = rectangle.y;
                    float rectW = rectangle.width;
                    float rectH = rectangle.height;

                    // Scale the rectangle from Tiled units to world units
                    float boxX = rectX * UNIT_SCALE;
                    float boxY = rectY * UNIT_SCALE;
                    float boxW = rectW * UNIT_SCALE;
                    float boxH = rectH * UNIT_SCALE;

                    Rectangle obstacle = new Rectangle();
                    obstacle.set(boxX, boxY, boxW, boxH);
                    obstacles.add(obstacle);
                }
            }
        }
    }

    
    /** 
     * Renders the tile map.
     * @param camera the camera to be used for rendering
     */
    public void render(OrthographicCamera camera) {
        if (mapRenderer != null) {
            mapRenderer.setView(camera);
            mapRenderer.render();
        }
    }

    /** 
     * @return the bounds width
     */
    public float getWidth() {
        return bounds.width;
    }

    /** 
     * @return the bounds height
     */
    public float getHeight() {
        return bounds.height;
    }

    /** 
     * @return The
     * {@link com.badlogic.gdx.utils.Array} of
     * {@link com.badlogic.gdx.math.Rectangle}s used as
     * obstacles.
     */
    public Array<Rectangle> getWalls() {
        return obstacles;
    }

    /** 
     * @return The location where the student spawns
     */
    public Vector2 getPlayerSpawn() {
        return playerSpawn;
    }

    /** 
     * @param hitbox the collision shape to check against
     * @return true if hitbox was within bounds
     */
    public boolean isWithinBounds(Circle hitbox){
        return bounds.contains(hitbox);
    }

    /** 
     * @param hitbox the collision shape to check against.
     * @return true if the player is in bounds and colliding with a collision
     * {@link com.badlogic.gdx.math.Rectangle}
     */
    // Returns true if the hitbox is inside the map and not touching any wall
    public boolean collidesWith(Circle hitbox) {

        // is the hitbox outside the map?
        if (!isWithinBounds(hitbox)) {
            return false;
        }

        // check if any obstacle intersects the hitbox?
        for (Rectangle obstacle : obstacles) {
            if (Intersector.overlaps(hitbox, obstacle)) {
                return false;
            }
        }

        return true;
    } 

    /** 
     * @return TiledMap
     */
    public TiledMap getTiledMap(){
        return tiledMap;
    }

    /**
     * Disposes of resources used by the map once it's done being used
     */
    public void dispose() {
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
        if (tiledMap != null) {
            tiledMap.dispose();
        }
    }


}
