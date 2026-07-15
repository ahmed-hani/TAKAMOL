package es.cls.img.tools.tool;

import java.awt.Rectangle;
import java.io.File;

import es.cls.img.tools.file.FileSourceInfo;

public abstract class Destination {

    public abstract FileSourceInfo getDestination(int page, Rectangle thumbSize, File original);

    public abstract boolean wantNext();

}
