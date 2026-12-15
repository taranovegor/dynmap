package org.dynmap.servlet;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MapStorageResourceHandlerTest {
    @Test
    public void acceptsMarkerFileAndIconPaths() {
        assertTrue(MapStorageResourceHandler.isSafeMarkerPath("marker_world.json"));
        assertTrue(MapStorageResourceHandler.isSafeMarkerPath("marker_DIM-1.json"));
        assertTrue(MapStorageResourceHandler.isSafeMarkerPath("signpost.png"));
    }

    @Test
    public void rejectsPathsThatLeaveTheMarkersFolder() {
        assertFalse(MapStorageResourceHandler.isSafeMarkerPath("marker_x\\..\\..\\ops.json"));
        assertFalse(MapStorageResourceHandler.isSafeMarkerPath("../ops.json"));
        assertFalse(MapStorageResourceHandler.isSafeMarkerPath("/etc/passwd"));
        assertFalse(MapStorageResourceHandler.isSafeMarkerPath("C:ops.json"));
    }
}
