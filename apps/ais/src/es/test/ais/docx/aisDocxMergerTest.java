package es.test.ais.docx;

import junit.framework.TestCase;
import es.cls.core.clsStaticData;

public class aisDocxMergerTest extends TestCase {
    // files are into junit project
    String pathname = clsStaticData.getContextPath() +"/apps/ais/test/resources/toDocx";
    
    
    public void testMerger() throws Exception {
        /*
        aisDocxMerger merger = new aisDocxMerger(false);
        File dir = new File(pathname);
        File[] ll = dir.listFiles();
        if (ll != null) {
            File dest = File.createTempFile("testDocx", ".docx");
            for(File f : ll) {
                if (f.isFile()) {
                    merger.addUri(f.getCanonicalPath());
                }
            }

            try {
                FileOutputStream out = new FileOutputStream(dest);
                merger.merge(out, null);
                out.flush();
                out.close();

            } catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }

            Document result = new Document(dest.getCanonicalPath());
            int pageCount = result.getPageCount();
            
            assertEquals(16, pageCount);
        }
        */
    }
    
    
}
