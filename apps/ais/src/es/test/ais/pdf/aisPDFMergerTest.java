package es.test.ais.pdf;

import java.io.File;
import java.io.FileOutputStream;

import junit.framework.TestCase;
import es.cls.ais.pdf.aisPDFMerger;
import es.cls.ais.tiff.IPageMerger;
import es.cls.ais.tiff.aisTiffMerger;
import es.cls.core.clsStaticData;
import es.cls.pool.TmpFile;

public class aisPDFMergerTest extends TestCase {
    // files are into junit project
    String pathname = clsStaticData.getContextPath() +"/apps/ais/test/resources/";

    public void doTest(String rep) throws Exception {
        File dir = new File(pathname+ "/" + rep);
        clsStaticData.tra.debug("rep:" + rep + " - dir:" + dir.getAbsolutePath());
        
        File[] f = dir.listFiles();
        if (f != null) {
            File dest = File.createTempFile(rep, ".pdf", new File(TmpFile.getTempDirPath()));
            FileOutputStream out = new FileOutputStream(dest);
            FileOutputStream outT = new FileOutputStream(dest.getCanonicalPath()+".tiff");

            aisPDFMerger apm = new aisPDFMerger(false, false);
            IPageMerger atm = new aisTiffMerger();

            for (int i = 0; i < f.length; i++) {
                if (f[i].isFile()) {
                    apm.addUri(f[i].getCanonicalPath());
                    atm.addUri(f[i].getCanonicalPath());
                }
            }
            apm.merge(out, null);
            atm.merge(outT);
        }
    }

    public void testJP2K() throws Exception {
        doTest("jpeg2000");
    }
    public void testJBIG() throws Exception {
        doTest("jbig");
    }

}
