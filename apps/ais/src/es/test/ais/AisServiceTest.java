
package es.test.ais;

import java.io.File;

import junit.framework.Assert;
import junit.framework.TestCase;
import es.cls.ais.AISInterface;
import es.cls.ais.AisCache;
import es.cls.ais.AisService;
import es.cls.ais.aisJai;
import es.cls.core.clsStaticData;
import es.cls.core.fs.FileListFilter;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceManager;

public class AisServiceTest extends TestCase {
    
    public void testImpl () {
        AisService aisService;
        
        aisService = new AisService ();
        
        Assert.assertNotNull(aisService);
        Assert.assertTrue(aisService.check ());        
        Assert.assertTrue(aisService.isRightDefined("DOCUMENT.ISREF"));
    }
    
    
    /**
     * test memory-friendly cache hability
     */
    public void testStressCache() {
        int NB_ITER = 1000;
        long UN_MO = 1024*1024;
        long freeM = Runtime.getRuntime().freeMemory();
        long totalM = Runtime.getRuntime().totalMemory();
        long maxM = Runtime.getRuntime().maxMemory();

        AisService service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        Service saeservice = clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_SAE);
        AisCache cache = service.getAisCache();
        aisJai jai = new aisJai();
        String pathName = clsStaticData.getResource(saeservice.getWorkDir()) + "/autotest/VersementSourceloaderDirDatas/SAE_DIRECTORY/" ;

        File[] files = new File(pathName).listFiles(new FileListFilter("*.jpg", false));
        for (int i = 0; i < NB_ITER; i++) {
            String key = "key"+ i;
            jai.loadFromFile(files[i%files.length].getPath(), 1);
            int larg = jai.getWidth();
            AISInterface jaiR = jai.resize(larg+(1*i));
            
            jai.dispose();
            cache.storePictureInMemory(key, jaiR);
            System.out.println(" cacheInfos [" + cache.toString() + "]  " 
                      + i +"/" + NB_ITER + " largeur : " + jaiR.getWidth());
        }
        
        long freeM2 = Runtime.getRuntime().freeMemory();
        long maxM2 = Runtime.getRuntime().maxMemory();
        long totalM2 = Runtime.getRuntime().totalMemory();
        
        System.out.println(  "Memory usage : free  : " + freeM2/UN_MO  + "Mo  (" + (freeM2-freeM)/UN_MO   + ")");
        System.out.println(  "               max   : " + maxM2/UN_MO   + "Mo  (" + (maxM2-maxM)/UN_MO     + ")");
        System.out.println(  "               total : " + totalM2/UN_MO + "Mo  (" + (totalM2-totalM)/UN_MO + ")");
        
    }
    
}