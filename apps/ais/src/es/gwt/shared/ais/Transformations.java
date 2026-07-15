package es.gwt.shared.ais;

import java.io.Serializable;

public enum Transformations implements Serializable {
    rotation_90(1),
    rotation_180(2),
    rotation_270(3),
    flip_vertical(0),
    flip_horizontal(0),
    none(0);
    static public final String NO_ID = "-1";

    int                        quadrants;

    private Transformations(int quadrants) {
        this.quadrants = quadrants;
    }

    public int getQuadrants() {
        return quadrants;
    }
}
