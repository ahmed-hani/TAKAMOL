/*
 * Created on 20 août 03
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.cls.ais;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import es.cls.ais.svg.aisSvgConfig;

/**
 * </br>
 * $Revision: 1.1 $
 * </br>
 * $Date: 2017/06/21 08:12:06 $
 */
public interface AISInterface {

    public static final int    FLIP_HORIZONTAL    = 1;

    public static final int    FLIP_VERTICAL      = 2;

    public static final int    ROTATE_90          = 3;

    public static final int    ROTATE_180         = 4;

    public static final int    ROTATE_270         = 5;

    public static final int    INVERT             = 6;

    public static final int    GRAY_LEVEL         = 7;

    public static final int    CMYK               = 8;

    public static final int    RGB                = 9;

    public static final int    TYPE_ICC_RGB       = 0;

    public static final int    TYPE_ICC_CMYK      = 1;

    public static final String CACHE_TYPE_MEMORY  = "memory";

    public static final String CACHE_TYPE_FILE    = "file";

    public static final String CACHE_TYPE_UNKNOWN = "";

    public abstract Object clone();

    public int loadPicture(java.lang.String url, int numPage) throws Exception;

    public int loadPicture(int numPage) throws Exception;

    public boolean writePictureToFile(java.lang.String path, java.lang.String format);

    public boolean writePictureToStream(java.io.OutputStream stream, java.lang.String format);

    public String getOutputMimeFormat();

    public void setOutputMimeFormat(String mimeStr);

    public int freeRotate(int angle);

    public int transform(int mode);

    public int brightness(int value);

    public int getWidth();

    public int getHeight();

    public int scalePicture(float percent);

    public int cropPicture(int top, int left, int width, int height);

    public int resizePicture(int maxWidth);

    public AISInterface resize(int maxWidth);

    public void setPictureLocation(String url);

    public int getPage(int pageNumber);

    public int getMaxPage();

    public int getPixelSize();

    public java.lang.String getFormat();

    public java.lang.String getColorSpace();

    public long getDateLoad();

    public java.lang.String getURILocation();

    public int writeCopyright(String copyright, String fontName, int fontSize);

    public int addMaskToPicture(int top, int left, int right, int bottom, java.awt.Color color);

    public void setAisICCProfilePath(String path);

    public String getAisICCProfilePath();

    public void setAisICCProfile(String iccProfile, int type);

    public String getAisICCProfile(int type);

    public boolean isAisICCProfileDefine(int type);

    public void setMaxAutoGray(int value);

    public int getMaxAutoGray();

    public void setJPEGQuality(float quality);

    public void setXDensity(int density);

    public void setYDensity(int density);

    public float getJPEGQuality();

    public int getXDensity();

    public int getYDensity();

    public int addMaskListToPicture(maskRgnList list, java.awt.Color backgroundColor);

    public void dispose();

    public BufferedImage getAsBufferedImage();

    public void setMimeTypeSVGConversion(String mimeStr);

    public String getMimeTypeSVGConversion();

    public ByteArrayInputStream getByteArrayInputStreamSVG2PDF();

    public int scaleXY(int width, int height);

    public void setSvgConfig(aisSvgConfig conf);

    public aisSvgConfig getSvgConfig();

    public int initFromSVG();

    public int convertBiLevel();

    public boolean getPDFthumbnailParam();

    public void setPDFthumbnailParam(boolean pdfThumbnails);

    public void setLoadingImageCacheType(String cachetype);

    public String getLoadingImageCacheType();
}
