package es.cls.ais.pdf;

import java.io.File;
import java.io.FileOutputStream;

import es.cls.ais.pdf.a1b.aisPDFAConverter;
import es.cls.core.tools.MiscTool;
import es.cls.doc.transform.itemSet;

public class aisPDFToolbox {
    public final static java.lang.String aisPDFToolbox_csRevision = "$Revision: 1.1 $";
    public final static java.lang.String aisPDFToolbox_csDate     = "$Date: 2017/06/21 08:12:52 $";

    private static String RANGE_CMD   = "PAGERANGE=";
    private static String SET_CMD     = "PAGESET=";
    private static String SET_EXCLUDED_CMD     = "PAGESETEXCLUDED=";
    private static String CONVERT_CMD = "CONVERT=";
    
    private static String PDFA1B_VALUE = "PDFA1B";
    public aisPDFToolbox() {}
    
    /**
     * @param fin file to transform
     * @param transform transfomation command
     * @return null if transformation failed
     * @throws Exception 
     */
    public static File transform(File fin, String transform) throws Exception {
        File current = fin;

        try {
            String trsf[] = MiscTool.stringToTabString(transform.toUpperCase(), ",");
            if (trsf != null) {
                for (int i = 0; i < trsf.length; i++) {
                    if (trsf[i].startsWith( RANGE_CMD)) {
                        int val[] = MiscTool.stringToTabInt(trsf[i].substring(RANGE_CMD.length()), "-");
                        aisPDFSplitter spli = new aisPDFSplitter(current);
                        File ftmp = File.createTempFile("trsf", ".pdf");
                        FileOutputStream fout = new FileOutputStream(ftmp);
                        spli.split(val[0], val[1]+1, fout);
                        if (fin != current) {
                            current.delete();
                        }
                        current = ftmp;
                    }
                    if (trsf[i].startsWith( SET_CMD) || trsf[i].startsWith( SET_EXCLUDED_CMD)) {
                        trsf[i] = trsf[i].replaceAll(";", ",");
                        itemSet set = null;
                        if (trsf[i].startsWith( SET_EXCLUDED_CMD)) {
                            set = new itemSet(trsf[i].substring(SET_EXCLUDED_CMD.length()));
                        }
                        else {
                            set = new itemSet(trsf[i].substring(SET_CMD.length()));
                        }
                        aisPDFSplitter spli = new aisPDFSplitter(current);
                        spli.setExcludedPageMode(trsf[i].startsWith( SET_EXCLUDED_CMD));
                        File ftmp = File.createTempFile("trsf", ".pdf");
                        FileOutputStream fout = new FileOutputStream(ftmp);
                        spli.extract(set, fout);
                        if (fin != current) {
                            current.delete();
                        }
                        current = ftmp;
                    }
                    if (trsf[i].equals(CONVERT_CMD + PDFA1B_VALUE)) {
                        aisPDFAConverter conv = new aisPDFAConverter(current);
                        File ftmp = File.createTempFile("trsf", ".pdf");
                        FileOutputStream fout = new FileOutputStream(ftmp);
                        conv.convertToPDFA1B( fout);
                        if (fin != current) {
                            current.delete();
                        }
                        current = ftmp;
                    }
                }
            }
            if (fin == current) {
                current = null;
            }
        }
        catch (Exception e) {
            if (current != null && current != fin) {
                current.delete();
            }
            throw e;
        }

        return current;
    }
    
    public static void main(String[] args) throws Exception {
        String repn = "D:/IMAGES/tiff_bad";
        aisPDFMerger merg = new aisPDFMerger();
        File rep = new File(repn);
        File[] tiffs = rep.listFiles();
        File temp = File.createTempFile("ddd", ".pdf");
        
        for (int i = 0; i < tiffs.length-1; i++) {
            File f = tiffs[i];
            if (f.getName().endsWith("TIFF") || f.getName().endsWith("tiff") || 
                    f.getName().endsWith("TIF") || f.getName().endsWith("tif")) {
                merg.addUri(f.getCanonicalPath());
            }
        }
        merg.merge(new FileOutputStream(temp));
        
      System.out.println(aisPDFToolbox.transform( temp, aisPDFToolbox.CONVERT_CMD + aisPDFToolbox.PDFA1B_VALUE).getCanonicalPath());
//        File f = new File("D:/IMAGES/pdfa_test/NSC88-2213-E011-012.pdf");
//        System.out.println(aisPDFToolbox.transform( f, aisPDFToolbox.CONVERT_CMD + aisPDFToolbox.PDFA1B_VALUE).getCanonicalPath());
    }
}
