/*
 * Created on 14 nov. 2004
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.tools.WeakTimedHashtable;
import es.cls.core.tools.WeakTimedHashtable.ValidationCallBack;

/**
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
public class AisCache {

    /**
     * </BR>
     * $Revision: 1.1 $ $Date: 2017/06/21 08:12:04 $
     */

    private Map<String, AISInterface> pictureInCache;

    private int                       delayBeforePurgeMemory;

    private HashMap<String, Long>     browserCache;

    private Vector<String>            vectBrowserCache;

    public AisCache(int delaybeforePurgeMemory, long maxSize) {
        if (maxSize > 0) {
            SizeValidation cacheValidator = new SizeValidation(maxSize);
            pictureInCache = new WeakTimedHashtable<String, AISInterface>(
                    delaybeforePurgeMemory * 1000,
                    cacheValidator);
            cacheValidator.setMapCache(pictureInCache);
        }
        else {
            pictureInCache = new WeakTimedHashtable<String, AISInterface>(
                    delaybeforePurgeMemory * 1000);
        }

        delayBeforePurgeMemory = delaybeforePurgeMemory;
        browserCache = new HashMap<String, Long>();
        vectBrowserCache = new Vector<String>();
    }
    
    public String toString() {
        return "AisCache | " + pictureInCache.toString();
    }

   

    public long getLastModified(String query) {
        long uLastTime = 0;
        int maxElementInCache = new Integer(
                ((ServiceImpl) (clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS))).getParamValue("AisMaxLastModified",
                                                                                                                             "1000")).intValue();

        if (vectBrowserCache.size() > maxElementInCache) {
            browserCache.remove(vectBrowserCache.get(0));
            vectBrowserCache.remove(0);
        }
        Long lastTime;

        lastTime = browserCache.get(query);
        if (lastTime == null) {
            lastTime = new Long(new Date().getTime());
            browserCache.put(query, lastTime);
            vectBrowserCache.add(query);
        }
        uLastTime = lastTime.longValue();
        return uLastTime;
    }

    public void setDelayOfPurge(int delaybeforePurgeMemory) {
        delayBeforePurgeMemory = delaybeforePurgeMemory;
    }

    public int getDelayOfPurge() {
        return delayBeforePurgeMemory;
    }

    public synchronized int storePictureInMemory(String key, AISInterface processor) {
        if (processor == null)
            return -1;
        if (key == null)
            return -1;
        pictureInCache.put(key, (AISInterface) processor.clone());
        return 0;
    }

    public synchronized int purgeAllMemoryCache() {
        int i = 0;
        AISInterface pict = null;
        Iterator<String> e = pictureInCache.keySet().iterator();
        while (e.hasNext()) {
            String k = e.next();
            pict = pictureInCache.get(k);
            if (pict != null) {
                pictureInCache.remove(k);
                pict.dispose();
                pict = null;
                i++;
            }
        }
        browserCache.clear();
        vectBrowserCache.clear();
        System.gc();
        return (i);
    }

    public synchronized AISInterface getPictureFromCache(String key) {
        AISInterface pictureFromCache = null;

        try {
            pictureFromCache = pictureInCache.get(key);
        }
        catch (Exception e) {
            clsStaticData.tra.debug("Can't get picture from cache for key : " + key);
            return null;
        }
        if (pictureFromCache == null) {
            return null;
        }
        clsStaticData.tra.debug("return picture from cache for key : " + key);
        return ((AISInterface) pictureFromCache.clone());
    }

    public void purgeAllCache(String uri) {
        purgeBrowserCache(uri);
        purgeMemoryCache(uri);
    }

    public synchronized void purgeMemoryCache(String uri) {
        AISInterface pict = null;
        Iterator<String> e = pictureInCache.keySet().iterator();
        while (e.hasNext()) {
            String key = e.next();
            clsStaticData.tra.info(key);
            int idx = key.indexOf(uri);
            if (idx == 0) {
                pict = pictureInCache.remove(key);
                if (pict != null) {
                    pict.dispose();
                    pict = null;
                }
            }
        }
    }

    public synchronized void purgeBrowserCache(String uri) {
        for (int i = vectBrowserCache.size() - 1; i >= 0; i--) {
            String query = vectBrowserCache.get(i);
            int idx = query.indexOf("&Location=" + uri);
            if (idx > 0) {
                browserCache.remove(query);
                vectBrowserCache.remove(i);
            }
        }
    }

    public synchronized void purgeBrowserCacheByQuery(String query) {
        int idx = vectBrowserCache.indexOf(query);
        if (idx > 0) {
            browserCache.remove(query);
            vectBrowserCache.remove(idx);
        }
    }

    public synchronized void purgeMemorycache(String key) {

        Date d = new Date();
        long currentTime = d.getTime();
        boolean done = false;

        Integer tmpDelay = new Integer(getDelayOfPurge());

        Iterator<String> e = pictureInCache.keySet().iterator();

        AISInterface pict;

        while ((!done) && e.hasNext()) {

            Object k = e.next();
            pict = pictureInCache.get(k);
            if (pict != null) {
                long mms = currentTime - pict.getDateLoad();
                if (mms > tmpDelay.intValue() * 1000) {
                    if (!k.equals(key)) {
                        clsStaticData.tra.debug("Purging element from cache " + k + " --" + key + "---" + mms + "---" + tmpDelay.intValue() * 1000);
                        pictureInCache.remove(k);
                        pict.dispose();
                        pict = null;
                        done = true;
                    }
                }
            }
        }
    }

    public class SizeValidation implements ValidationCallBack<String, AISInterface> {
        Map<String, AISInterface> mapCache;

        long                      maxWeight;

        public SizeValidation(Map<String, AISInterface> m, long maxweight) {
            mapCache = m;
            maxWeight = maxweight;
        }

        public SizeValidation(long maxweight) {
            mapCache = null;
            maxWeight = maxweight;
        }

        @Override
        public boolean isValid(String key, AISInterface value) {
            long valueWeight = getItemWeight(value);
            boolean ret = false;

            // object bigger than cache.maxWeight are not allowed
            if (valueWeight < maxWeight) {
                ret = true;
            }
            // clsStaticData.tra.debug("SizeValidation.isValid("+key+") ==> "+ ret);
            return ret;
        }

        private long getMapWeight() {
            long lcur = 0;
            if (mapCache != null) {
                for (AISInterface ais : mapCache.values()) {
                    lcur += getItemWeight(ais);
                }
            }
            return lcur;
        }

        private long getItemWeight(AISInterface ais) {
            return (ais != null) ? ais.getWidth() * ais.getHeight() : 0;
        }

        @Override
        public boolean canAdd(String key, AISInterface value, List<String> toClean) {
            boolean ret = isValid(key, value);
            // String debug = "";

            // check global size and return arbitrary list of item.key to remove
            if (ret && (mapCache != null)) {
                List<String> clListKey = new ArrayList<String>();
                long estimWeight = getMapWeight() + getItemWeight(value);

                if (estimWeight > maxWeight) {
                    for (Map.Entry<String, AISInterface> e : mapCache.entrySet()) {
                        AISInterface cur = e.getValue();
                        String lkey = e.getKey();
                        long itemW = getItemWeight(cur);
                        if (estimWeight > maxWeight) {
                            estimWeight -= itemW;
                            clListKey.add(lkey);
                            // debug += lkey + ",";
                        }
                    }

                }
                if (toClean != null) {
                    toClean.addAll(clListKey);
                }
            }

            // clsStaticData.tra.debug("SizeValidation.canAdd("+key+") ==> "+ ret + " and clean : "
            // + debug);
            return ret;
        }

        public void setMapCache(Map<String, AISInterface> mapCache) {
            this.mapCache = mapCache;
        }

        @Override
        public String toString() {
            return this.getClass().getName() + " Weight : " + getMapWeight() + "/" + maxWeight;
        }
    }

    public static void main(String[] args) {
    }
}
