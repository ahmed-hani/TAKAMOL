package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

public interface IReader {
    public String[] getReaderFileSuffixes();

    public boolean canRead(File input) throws Exception;

    /**
     * Loads the document and reads the page whose number is passed as a parameter.
     * Remember to call the method {@link #close()} when the treatments are completed
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public BufferedImage read(File input, int page) throws Exception;

    /**
     * Loads the document and reads the page whose number is passed as a parameter.
     * Remember to call the method {@link #close()} when the treatments are completed
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public BufferedImage read(InputStream input, String ext, int page) throws Exception;

    /**
     * Loads the document and return number of page in this document.
     * Remember to call the method {@link #close()} when the treatments are completed
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public int getPageCount(File input) throws Exception;

    /**
     * Reads a page of an already loaded document.
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public BufferedImage read(int page) throws Exception;

    /**
     * Returns the number of pages of an already loaded document
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public int getPageCount() throws Exception;

    public void close();

    /**
     * Loads the document and reads the page whose number is passed as a parameter
     * with a lower quality.
     * Remember to call the method {@link #close()} when the treatments are completed
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public BufferedImage readPageThumbnail(File input, int page) throws Exception;
    
    /**
     * Reads a page of an already loaded document with a lower quality.
     * @param input
     * @param page
     * @return
     * @throws Exception
     */
    public BufferedImage readPageThumbnail(int page) throws Exception;
}
