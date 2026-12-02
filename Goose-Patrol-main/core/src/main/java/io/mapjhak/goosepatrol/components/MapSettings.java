package io.mapjhak.goosepatrol.components;

/**
 * MapSettings stores the state of the map to choose between the two maps
 */

public class MapSettings {
    public static boolean nightMode = false;

    /**
     * @return file path based on map settings
     */
    public static String getMapFile() {
        if (nightMode) {
            return "finalmap5nv1.tmx";
        } 
        else {
            return "finalmap5.tmx";
        }
    }
}
