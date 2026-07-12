package es.cls.img.tools.reader;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import es.cls.img.tools.file.FileTool;
import es.cls.uri.Cleaner;

public class ReaderList {

    List<IReader> list;

    public ReaderList() throws Exception {

        list = new ArrayList<>();
        list.add(new ImageIoReader());
        list.add(new WordsReader());
        list.add(new PdfReader());
        list.add(new CellsReader());
        list.add(new SlidesReader());
        list.add(new MailsReader());
    }

    public String[] getReaderFileSuffixes() {
        Vector<String> exts = new Vector<>();

        for (IReader r : list) {
            exts.addAll(Arrays.asList(r.getReaderFileSuffixes()));
        }

        return exts.toArray(new String[exts.size()]);

    }

    public boolean canRead(File input) {
        return (Arrays.asList(getReaderFileSuffixes()).contains(FileTool.getSuffix(input)));
    }

    public Iterator<IReader> getReaderBySuffix(String ext) {
        Vector<IReader> reads = new Vector<>();
        for (IReader r : list) {
            if (Arrays.asList(r.getReaderFileSuffixes()).contains(ext)) {
                reads.add(r);
            }
        }

        return reads.iterator();
    }

    public BufferedImage read( File input, int page ) throws Exception {
        BufferedImage result = null;
        
        IReader found = null;
        for (IReader r : list) {
            if (Arrays.asList( r.getReaderFileSuffixes() ).contains( FileTool.getSuffix( input ) )) {
                try {
                    found = r;
                    result = r.read( input, page );
                }
                finally {
                    Cleaner.close( found );
                }
                break;
            }
        }
        
        if (found == null) {
            throw new UnsupportedEncodingException();
        }
        
        return result;
    }

    public BufferedImage read( InputStream input, String ext, int page ) throws Exception {
        BufferedImage result = null;
        
        IReader found = null;
        for (IReader r : list) {
            if (Arrays.asList( r.getReaderFileSuffixes() ).contains( ext )) {
                try {
                    found = r;
                    result = r.read( input, ext, page);
                }
                finally {
                    Cleaner.close( found );
                }
                break;
            }
        }
        
        if (found == null) {
            throw new UnsupportedEncodingException();
        }
        
        return result;
    }
}
