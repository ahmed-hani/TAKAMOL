
package es.cls.sis;

import java.io.File;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.apache.commons.io.FileUtils;

import es.cls.core.ClsReturn;
import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.Service.Status;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.sis.FsDirPath;
import es.esci.ESCIService;
import es.gwt.shared.IncIndexError;
import es.gwt.shared.IncIndexTasks;
import es.nlp.NlpService;

/**
 * <br/>
 * $Revision: 1.43.2.1 $
 * <br/>
 * $Date: 2016/04/08 15:00:55 $
 */

public class IncIndexManager extends Thread {

    public class Table {
        private String                    dbName;

        private String                    tbName;

        private Hashtable<String, String> records;

        private int                       nb;

        public Table(String dbN, String tbN, int nb) {
            setDbName(dbN);
            setTbName(tbN);
            setNb(nb);
            records = new Hashtable<String, String>();
        }

        public Table(String dbN, String tbN) {
            setDbName(dbN);
            setTbName(tbN);
            records = new Hashtable<String, String>();
        }

        public String getDbName() {
            return dbName;
        }

        public void setDbName(String dbName) {
            this.dbName = dbName;
        }

        public String getTbName() {
            return tbName;
        }

        public void setTbName(String tbName) {
            this.tbName = tbName;
        }

        public String toString() {
            return getDbName() + "." + getTbName() + ":[" + getNb() + " records]";
        }

        public int getNb() {
            return nb;
        }

        public void setNb(int nb) {
            this.nb = nb;
        }

        public String toXml() {
            String str = "<Table dbName=\"" + getDbName() + "\" tbName=\"" + getTbName() + "\" nbRecords=\"" + getNb() + "\">\n";
            if (records.size() > 0) {
                Iterator<Map.Entry<String, String>> it = records.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<String, String> me = it.next();
                    str += "\t<Record Id=\"" + me.getKey() + "\" Op=\"" + me.getValue() + "\"></Record>\n";
                }
            }
            str += "</Table>";
            return str;
        }

        public void addRecord(String recordKey, String opCode) {
            records.put(recordKey, opCode);
            setNb(records.size());
        }
    }

    public class IncIndexInfo {

        private static final String LastIncIndexActionFileName = "LastIncIndexAction";
        private String              indexName;
        private IncIndex            incIndexThread;
        private long                time;
        private boolean             suspended;
        private int                 interval1;
        private List<String>        optimTimes;
        private List<FsDirPath>     dirPaths;
        private String              indexPath;

        public String getIndexPath() {
            return indexPath;
        }

        public List<FsDirPath> getDirPaths() {
            return dirPaths;
        }

        public void setDirPaths(List<FsDirPath> dirPaths) {
            this.dirPaths = dirPaths;
        }

        public IncIndexInfo(
                            String strIndexName,
                            String realIndexPath,
                            IncIndex incIndexThread,
                            int interval,
                            long time,
                            List<String> optimTimes,
                            List<FsDirPath> dirPaths,
                            boolean suspended) {
            super();
            setIndexName(strIndexName);
            setIndexPath(realIndexPath);
            setIncIndexThread(incIndexThread);
            setTime(time);
            setInterval(interval);
            setOptimTimes(optimTimes);
            setSuspended(suspended);
            setDirPaths(dirPaths);
        }

        private void setIndexPath(String realIndexPath) {
            this.indexPath = realIndexPath;
        }

        private void setOptimTimes(List<String> optimTimes) {
            this.optimTimes = optimTimes;
        }

        public IncIndexInfo(
                            String strIndexName,
                            String realIndexPath,
                            IncIndex incIndexThread,
                            int interval,
                            long time,
                            List<String> optimTimes,
                            List<FsDirPath> dirPaths) {
            this(strIndexName, realIndexPath, incIndexThread, interval, time, optimTimes, dirPaths, false);
        }

        public IncIndex getIncIndexThread() {
            return incIndexThread;
        }

        public void setIncIndexThread(IncIndex incIndexThread) {
            this.incIndexThread = incIndexThread;
        }

        public String getIndexName() {
            return indexName;
        }

        public void setIndexName(String indexName) {
            this.indexName = indexName;
        }

        public long getTime() {
            return time;
        }

        public void setTime(long time) {
            this.time = time;
        }

        public boolean isSuspended() {
            return suspended;
        }

        public void setSuspended(boolean suspended) {
            this.suspended = suspended;
        }

        public void suspend() {
            setSuspended(true);
            clsStaticData.tra.info("Incremental indexation suspended for " + getIndexName());
            IncIndex incThread = getIncIndexThread();
            if (incThread != null && incThread.isAlive()) {
                incThread.ask2Stop();
                clsStaticData.tra.info("Incremental indexation job is being stopped");
                while (incThread != null && incThread.isAlive()) {
                    try {
                        clsStaticData.tra.debug("Waiting for indexation Thread to die : " + incThread.toString());
                        sleep(100);
                    }
                    catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                clsStaticData.tra.debug("Inc Indexation Thread : " + incThread.toString() + " has died");
            }
            else if (incThread != null && !incThread.isAlive()) {
                clsStaticData.tra.info("Incremental indexation job was already stopped for " + getIndexName());
            }
        }

        public String toString() {
            return getIndexName() + " [" + getIndexPath() + "] - State: " + (suspended ? " suspended" : " unsuspended") + " - Delay: " + getInterval() + " - OptimTimes: " + getOptimTimes() + " - Thread: " + (incIndexThread == null ? "null thread" : incIndexThread.toString());
        }

        public void unSuspend() {
            if (isSuspended()) {
                // next incindexation run if active will re-launch the corresponding thread if there
                // are tasks to perform
                setSuspended(false);
                setTime(new Date().getTime());
                clsStaticData.tra.info("Inc Indexation job for index " + indexName + " is not suspended anymore");
            }
        }

        public int getInterval() {
            return interval1;
        }

        public void setInterval(int interval) {
            this.interval1 = interval;
        }

        public List<String> getOptimTimes() {
            return optimTimes;
        }

        public void refreshStatus(String thisWebappId, int delay) {
            String iPath = getIndexPath();
            if (iPath != null) {
                File d = new File(iPath);
                if (d.exists()) {
                    File f = new File(getIndexPath() + "/" + LastIncIndexActionFileName);
                    if (f.exists()) {
                        try {
                            String activeWebapp = FileUtils.readFileToString(f);
                            Date mod = new Date(f.lastModified());
                            long now = new Date().getTime();
                            Date dat = new Date(now - delay);

                            if (!thisWebappId.equals(activeWebapp) && mod.after(dat)) {
                                if (!isSuspended()) {
                                    clsStaticData.tra.info("IncIndex webapp id: " + thisWebappId + " suspends " + indexName);
                                    suspend();
                                }
                            }
                            else if (!thisWebappId.equals(activeWebapp) && mod.before(dat)) {
                                FileUtils.writeStringToFile(f, thisWebappId);
                                clsStaticData.tra.info("IncIndex | " + thisWebappId + " takes the lead over " + indexName);
                                if (isSuspended()) {
                                    clsStaticData.tra.info(" unsuspending " + indexName);
                                    unSuspend();
                                }
                            }
                            else {
                                try {
                                    FileUtils.writeStringToFile(f, thisWebappId);
                                }
                                catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    else {
                        try {
                            FileUtils.writeStringToFile(f, thisWebappId);
                            clsStaticData.tra.info("IncIndex | " + thisWebappId + " takes the lead over " + indexName);
                            if (isSuspended()) {
                                clsStaticData.tra.info(" unsuspending " + indexName);
                                unSuspend();
                            }
                        }
                        catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
            /* else {
                clsStaticData.tra.error(this.toString() + " has a null index path");
            } */
        }

        public boolean isLocked(SisService serv) {
            boolean isLocked = false;
            try {
                FTIndex ftIndex = serv.getFTFactory().getIndex(indexName);
                if (ftIndex instanceof FTPhysIndex) {
                    FTPhysIndex fti = (FTPhysIndex) ftIndex;
                    isLocked = fti.isWriteLocked();
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
            return isLocked;
        }
    }

    public static final String             INCINDEXOPTABLE    = "CSINDEXSRC";
    private static final int               Factor2MilliSec    = 1000;
    public static final String             RecordCreDateField = "OLDCONTENT";
    public static final String             StatusField        = "NEWCONTENT";
    public static final String             ErrorStatusValue   = "Error";
    private int                            numberOfCycles;
    private int                            interval;

    // Variables accessed from multiple threads must be volatile,
    // to avoid each threads to have its own copy of the variable in memory
    volatile private boolean               indexingIsStopped;
    volatile boolean                       done;

    public Hashtable<String, IncIndexInfo> indexesInfo;

    public Hashtable<String, IncIndexInfo> getIndexesInfo() {
        return indexesInfo;
    }

    private Set<String> refIndexes;

    private String      webappId;

    private int         sliceSize;

    public static enum Operation {
        Insertion("I"),
        Modification("M"),
        Deletion("D");

        private String code;

        Operation(String code) {
            this.code = code;
        }

        public String getCode() {
            return this.code;
        }
    }

    public IncIndexManager(String webappId, int interval, int failOverCycles, Set<String> indexes, int sliceSize) {
        super(clsStaticData.threadGroup, "IncIndexManager");
        indexingIsStopped = true;
        done = false;
        this.webappId = webappId;
        this.numberOfCycles = failOverCycles;
        this.sliceSize = sliceSize;
        setInterval(interval);
        setManagedIndexes(indexes);
        loadAllIndexesInfo();
    }

    private void setManagedIndexes(Set<String> indexes) {
        refIndexes = indexes;
    }

    /**
     * restarts all incremental indexation jobs that were previously suspended
     */
    public void reStartIndexing() {
        done = false;
        indexingIsStopped = false;

        if (!isAlive()) {
            start();
        }

        clsStaticData.tra.info(toString());
    }

    public void unSuspendAll() {
        clsStaticData.tra.debug("Inspecting each inc index info");
        Iterator<Map.Entry<String, IncIndexInfo>> it = indexesInfo.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, IncIndexInfo> me = it.next();
            IncIndexInfo indexInfo = me.getValue();
            indexInfo.unSuspend();
        }
    }

    /**
     * stops incremental indexation job for an index
     *
     * @param indexName
     */
    public void suspend(String indexName) {
        IncIndexInfo incInfo = getSisIncIndexInfo(indexName);
        if (incInfo != null) {
            incInfo.suspend();
        }
    }

    /**
     * restarts a suspended incremental indexation job for an index
     *
     * @param indexName
     */
    public void unSuspend(String indexName) {
        IncIndexInfo incInfo = getSisIncIndexInfo(indexName);
        if (incInfo != null)
            incInfo.unSuspend();
    }

    /**
     * Main processing method for the IncIndexManager object
     */
    public void run() {
        try {
            ESSession ess = CurrentESSession.create(ESSession.RUNAS_BATCH, ESSession.RUNMODE_BACKGROUND, null);
            CurrentESSession.set(ess);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }

        wait4NlpService();
        wait4EsciService();

        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);

        clsStaticData.tra.debug("IncIndexManager looping until stopped/killed");

        while (!done) {

            if (!indexingIsStopped) {
                // re-check index by index if *this webapp* was the last one performing the last
                // incIndex action(s) OR if the last incIndex action(s) were done a too long time
                // ago
                // for each of those indexes, if it's *its* turn to act (possible failover) this
                // index
                // will be unsuspended else it will remain suspended

                Iterator<IncIndexInfo> it = indexesInfo.values().iterator();
                while (it.hasNext()) {
                    IncIndexInfo iii = it.next();
                    iii.refreshStatus(this.webappId, getInterval() * Factor2MilliSec * numberOfCycles);
                }

                checkOptimTimes(serv);

                Set<String> indexes2treat = new HashSet<String>();

                // check whether it's time to INC-index filesystems for each index
                Hashtable<String, List<FsDirPath>> fspaths4index = new Hashtable<String, List<FsDirPath>>();

                Iterator<IncIndexInfo> iterfs = indexesInfo.values().iterator();

                while (iterfs.hasNext()) {
                    IncIndexInfo iii = iterfs.next();

                    if (!iii.isSuspended()) { // iii must be unsuspended

                        List<FsDirPath> all = iii.getDirPaths();

                        List<FsDirPath> some = new ArrayList<FsDirPath>();

                        for (FsDirPath fsDirPath : all) {
                            long delay = fsDirPath.getIncIndexDelay() * Factor2MilliSec;
                            Date now = new Date();
                            Date next = new Date(fsDirPath.getLastIncIndexation() + delay + getInterval());
                            if (now.after(next)) {
                                some.add(fsDirPath);
                            }
                        }

                        if (some.size() > 0) {
                            clsStaticData.tra.debug("IncIndexManager: reindexation tasks found for indexName " + iii.getIndexName() + " - filesystem paths " + some);
                            if (iii.getIncIndexThread() == null || !iii.getIncIndexThread().isAlive()) {
                                fspaths4index.put(iii.getIndexName(), some);
                            }
                        }
                    }
                }
                indexes2treat.addAll(fspaths4index.keySet());

                // check whether there are tables records to inc-index
                Hashtable<String, List<Table>> tables4index = new Hashtable<String, List<Table>>();
                int nbRecords = countRecords();
                if (nbRecords > 0) {
                    List<Table> tables = getTables2IncIndex();
                    clsStaticData.tra.debug("IncIndexManager: " + nbRecords + " reindexation tasks found for tables " + tables);
                    tables4index = getManagedIndexes4Tables(tables);

                    indexes2treat.addAll(tables4index.keySet());
                }

                // performs inc indexation of filesystem docs and/or tables records if any

                if (!indexes2treat.isEmpty()) {
                    Iterator<String> iter = indexes2treat.iterator();
                    while (iter.hasNext()) {
                        String indexName = iter.next();
                        if (!getSisIncIndexInfo(indexName).isSuspended())
                            if (serv.indRunOn(indexName)) {
                                clsStaticData.tra.debug("A complete indexation is currently running on index " + indexName);
                            }
                            else {
                                launchIncIndexThread(indexName, tables4index.get(indexName), fspaths4index.get(indexName));
                            }
                    }
                }

            }

            // dereference non-alive/non-indexing threads
            Iterator<Map.Entry<String, IncIndexInfo>> it = indexesInfo.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, IncIndexInfo> me = it.next();
                IncIndexInfo indexInfo = me.getValue();
                IncIndex th = indexInfo.getIncIndexThread();
                if (th != null && !th.isAlive()) {
                    clsStaticData.tra.debug("Dereferencing non alive Thread " + th.getId());
                    indexInfo.setIncIndexThread(null);
                    /*
                    if (indexInfo.isLocked(serv)) {
                        clsStaticData.tra.error("Oops> Thread " + th.getId() + " : a write.lock remains on " + indexInfo.indexName + "[" + indexInfo.getIndexPath() + "]");
                    }
                    */
                }
            }

            try {
                sleep(getInterval() * Factor2MilliSec);
            }
            catch (InterruptedException e) {
                // the Thread was asked to stop while sleeping
                destroy();
            }

        }

        CurrentESSession.dispose();
        clsStaticData.tra.debug("IncIndexManager dying");
    }

    private void wait4NlpService() {
        boolean nlpServStarted = false;
        while (!nlpServStarted) {
            NlpService nlpServ = (NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP);
            int s = nlpServ.getStatus().getCode();
            if (s == Status.ACTIVE_STARTED)
                nlpServStarted = true;
            else if (s == Status.ERROR) {
                clsStaticData.tra.debug("Inc Index Manager won't wait for Nlp service which seems to be in error status.");
                break;
            }
            else if (!nlpServ.getParamBoolValue("nlpStartService", false)) {
                clsStaticData.tra.debug("Inc Index Manager won't wait for Nlp service which is not supposed to be started.");
                break;
            }
            else
                try {
                    clsStaticData.tra.debug("Inc Index Manager waiting for Nlp service..");
                    sleep(10000);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
        }
    }

    private void wait4EsciService() {
        boolean esciServStarted = false;
        while (!esciServStarted) {
            ESCIService esciServ = (ESCIService) clsStaticData._serviceManager.getService(serviceList.STR_ESCI);
            int s = esciServ.getStatus().getCode();
            if (s == Status.ACTIVE_STARTED)
                esciServStarted = true;
            else if (s == Status.ERROR) {
                clsStaticData.tra.debug("Inc Index Manager won't wait for ESCI service which seems to be in error status.");
                break;
            }
            else if (!esciServ.getParamBoolValue("esciStartService", false)) {
                clsStaticData.tra.debug("Inc Index Manager won't wait for ESCI service which is not supposed to be started.");
                break;
            }
            else
                try {
                    clsStaticData.tra.debug("Inc Index Manager waiting for ESCI service..");
                    sleep(10000);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
        }
    }

    private void checkOptimTimes(SisService serv) {
        // check whether it's time to optimize some indexes and launch index
        // optimisation threads if needed
        Iterator<IncIndexInfo> iter = indexesInfo.values().iterator();
        while (iter.hasNext()) {
            IncIndexInfo iii = iter.next();
            if (!iii.isSuspended() && !iii.getOptimTimes().isEmpty()) {
                Calendar cal = Calendar.getInstance();
                Calendar cal2 = (Calendar) cal.clone();
                cal2.add(Calendar.MILLISECOND, (getInterval() * Factor2MilliSec));
                Calendar tc = (Calendar) cal.clone();
                Iterator<String> i2 = iii.getOptimTimes().iterator();
                while (i2.hasNext()) {
                    String t = i2.next();
                    t = t.trim();
                    if (t.equalsIgnoreCase("none"))
                        break;
                    else if (t.matches("^[0-9]+:[0-9]+$")) {
                        String[] foo = t.split(":");
                        int h = new Integer(foo[0]).intValue();
                        int m = new Integer(foo[1]).intValue();
                        tc.set(Calendar.HOUR_OF_DAY, h);
                        tc.set(Calendar.MINUTE, m);
                        tc.set(Calendar.SECOND, 0);
                        if (tc.after(cal) && tc.before(cal2)) {
                            clsStaticData.tra.info("Reached time [" + cal.getTime() + " > " + tc.getTime() + " > " + cal2.getTime() + "] to optimize index '" + iii.getIndexName() + "'");
                            if (serv.indRunOn(iii.getIndexName())) {
                                clsStaticData.tra.debug("A complete indexation is currently running on index " + iii.getIndexName());
                            }
                            else {
                                boolean wasSuspended;
                                if (iii.isSuspended()) {
                                    wasSuspended = true;
                                }
                                else {
                                    wasSuspended = false;
                                    // suspend (possibly) running
                                    // incremental
                                    // indexation thread
                                    iii.suspend();
                                }

                                // let's optimize the index now
                                // the IncIndexOptim thread will be
                                // responsible
                                // for "unsuspending" this index in the end
                                // of
                                // the optim process
                                IncIndexOptim iio = new IncIndexOptim(iii, wasSuspended);
                                iio.start();
                            }
                            break;
                        }

                    }
                    else {
                        clsStaticData.tra.error("Bad optimisation time format: " + t);
                    }
                }
            }

        }
    }

    public void destroy() {
        stopIndexing();
        done = true;
    }

    public void suspendAll() {
        Iterator<Map.Entry<String, IncIndexInfo>> it = indexesInfo.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, IncIndexInfo> me = it.next();
            IncIndexInfo indexInfo = me.getValue();
            indexInfo.suspend();
        }
    }

    public String toString() {

        String str = super.toString() + " - Done: " + done + " - isIndexgStopped: " + indexingIsStopped + " - alive : " + isAlive() + "\n";
        Enumeration<IncIndexInfo> en = indexesInfo.elements();
        while (en.hasMoreElements()) {
            IncIndexInfo indexInfo = en.nextElement();
            str += "\t" + indexInfo.toString() + "\n";
        }
        return str;

    }

    public void cancel() {
        destroy();
    }

    private void launchIncIndexThread(String indexName, List<Table> itables, List<FsDirPath> fsPathsToIndex) {
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        try {
            IncIndexInfo indexInfo = getSisIncIndexInfo(indexName);
            long now = new Date().getTime();
            if (indexInfo.isSuspended()) {
                clsStaticData.tra.debug("Inc indexation of " + indexInfo.getIndexName() + " is/remains suspended");
            }
            else if (indexInfo.getTime() <= now) {
                FTIndex fti = serv.getFTFactory().getIndex(indexName);
                if (fti != null) {
                    // in case of reload some values may have changed, in particular the 'interval'
                    // (or 'delay') for inc indexation
                    int interv = fti.getIncDelay();
                    indexInfo.setInterval(interv > 0 ? interv : getInterval());
                    // checks whether the thread is active or not
                    IncIndex incThread = indexInfo.getIncIndexThread();
                    if (incThread != null && incThread.isAlive())
                        clsStaticData.tra.debug("Thread " + incThread.getId() + " for inc indexation of " + indexInfo.getIndexName() + " is already indexing");
                    else {

                        boolean optimize = (indexInfo.getOptimTimes().isEmpty() ? true : false);
                        incThread = new IncIndex(fti, itables, fsPathsToIndex, optimize, sliceSize);

                        clsStaticData.tra.debug("Thread " + incThread.getId() + " for inc indexation of " + indexInfo.getIndexName() + " is created");
                        indexInfo.setIncIndexThread(incThread);
                        try {
                            incThread.start();
                        }
                        catch (IllegalThreadStateException itse) {
                            clsStaticData.tra.debug("Thread " + incThread.getId() + " was in a strange state, not (re)startable");
                            clsStaticData.tra.debug(incThread.toString());
                        }
                        indexInfo.setTime(now + (indexInfo.getInterval() * Factor2MilliSec));
                    }
                }
                else {
                    clsStaticData.tra.info("No index definition found in index definitions table for index " + indexInfo.getIndexName());
                    clsStaticData.tra.info("No indexation job performed for index " + indexInfo.getIndexName());
                }
            }
            else {
                clsStaticData.tra.debug("Inc indexation of " + indexInfo.getIndexName() + " still needs sleep for " + (indexInfo.getTime() - now) + " milliseconds");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    public IncIndexInfo getSisIncIndexInfo(String indexName) {
        return getSisIncIndexInfo(indexName, null);
    }

    public IncIndexInfo getSisIncIndexInfo(String indexName, Vector<ClsReturn> vClsReturn) {
        IncIndexInfo indexInfo = null;
        if (indexesInfo.containsKey(indexName)) {
            indexInfo = indexesInfo.get(indexName);
        }
        else {
            FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
            try {
                FTIndex fti = factory.getIndex(indexName);
                if (fti != null) {
                    if (isaManagedIndex(indexName)) {
                        indexInfo = new IncIndexInfo(
                                indexName,
                                fti.getRealPath(),
                                null,
                                interval,
                                new Date().getTime(),
                                fti.getOptimTimes(),
                                fti.getFsDirPath());
                        indexesInfo.put(indexInfo.getIndexName(), indexInfo);
                    }
                    else {
                        String sMsg = "Index \"" + indexName + "\" isn't managed here";
                        clsStaticData.tra.info(sMsg);
                        if (vClsReturn != null) {
                            vClsReturn.add(new ClsReturn(ClsReturn.ERR_MESSAGE, sMsg));
                        }
                    }
                }
                else {
                    String sMsg = "No such index \"" + indexName + "\"";
                    clsStaticData.tra.info(sMsg);
                    if (vClsReturn != null) {
                        vClsReturn.add(new ClsReturn(ClsReturn.ERR_MESSAGE, sMsg));
                    }
                }
            }
            catch (Exception e) {
                if (!indexName.equals(FTPhysIndex.UNDEFINED_INDEX_NAME)) {
                    String sMsg = "No such index \"" + indexName + "\"";
                    clsStaticData.tra.info(sMsg);
                    if (vClsReturn != null) {
                        vClsReturn.add(new ClsReturn(ClsReturn.ERR_MESSAGE, sMsg));
                    }
                }
            }
        }
        return indexInfo;
    }

    private Hashtable<String, List<Table>> getManagedIndexes4Tables(List<Table> tables) {

        Hashtable<String, List<Table>> indexes = new Hashtable<String, List<Table>>(5);

        FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
        Iterator<Table> i = tables.iterator();
        while (i.hasNext()) {
            Table tb = i.next();
            try {
                FTIndex fti = factory.getIndex(tb.getDbName(), tb.getTbName());
                String indexName = fti.getName();
                if (isaManagedIndex(indexName)) {
                    if (indexes.containsKey(indexName)) {
                        indexes.get(indexName).add(tb);
                    }
                    else {
                        List<Table> dbtbs = new ArrayList<Table>(5);
                        dbtbs.add(tb);
                        indexes.put(indexName, dbtbs);
                    }
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error("IncIndexManager :: No index declaration for table: " + tb.toString(), e);
            }
        }

        return indexes;
    }

    private Hashtable<String, List<Table>> getIndexes4Tables(List<Table> tables) {
        Hashtable<String, List<Table>> indexes = new Hashtable<String, List<Table>>(5);
        FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
        Iterator<Table> i = tables.iterator();
        while (i.hasNext()) {
            Table tb = i.next();
            try {
                FTIndex fti = factory.getIndex(tb.getDbName(), tb.getTbName());
                String indexName = fti.getName();
                if (indexes.containsKey(indexName)) {
                    indexes.get(indexName).add(tb);
                }
                else {
                    List<Table> dbtbs = new ArrayList<Table>(5);
                    dbtbs.add(tb);
                    indexes.put(indexName, dbtbs);
                }
            }
            catch (Exception e) {
                if (indexes.containsKey(FTPhysIndex.UNDEFINED_INDEX_NAME)) {
                    indexes.get(FTPhysIndex.UNDEFINED_INDEX_NAME).add(tb);
                }
                else {
                    List<Table> dbtbs = new ArrayList<Table>(5);
                    dbtbs.add(tb);
                    indexes.put(FTPhysIndex.UNDEFINED_INDEX_NAME, dbtbs);
                }
            }
        }
        return indexes;
    }

    private List<Table> getTables2IncIndex() {
        List<Table> tbNames = new ArrayList<Table>(10);
        DBUtil dbSys = null;
        try {
            dbSys = new DBUtil();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        if (dbSys != null) {
            String strSql = "Select count(0), DBNAME, TABLENAME from " + INCINDEXOPTABLE + " where (" + StatusField + " is null OR " + StatusField + " != ? ) group by DBNAME, TABLENAME";
            List<DBUtil.Field> lFieldWhere = new ArrayList<DBUtil.Field>();
            ResultSet rs = null;
            try {
                lFieldWhere.add(new DBUtil.Field(StatusField, ErrorStatusValue));
                rs = dbSys.execQueryPrepareStatement(INCINDEXOPTABLE, strSql, lFieldWhere);
                while (rs != null && rs.next()) {
                    int nb = rs.getInt(1);
                    String dbName = rs.getString("DBNAME");
                    String tbName = rs.getString("TABLENAME");
                    tbNames.add(new IncIndexManager.Table(dbName, tbName, nb));
                }
            }
            catch (Exception e1) {
                es.cls.core.clsStaticData.tra.error(e1.getMessage(), e1);
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbSys);
            }
        }
        return tbNames;
    }

    /*
     * private List getTablesRecords2IncIndex() { List tbNames = new
     * ArrayList(10); DBUtil dbSys = null; try { dbSys = new DBUtil(); } catch
     * (SQLException e) { e.printStackTrace(); } catch (Exception e) {
     * e.printStackTrace(); } if (dbSys != null) { String strSql = "Select
     * RECORDKEY, OPCODE, DBNAME, TABLENAME from " + INCINDEXOPTABLE + " order
     * by DBNAME, TABLENAME"; ResultSet rs = null; try { String currDbName = "",
     * currTableName = ""; Table dbTb = null; rs = dbSys.execQuery(strSql);
     * while (rs != null && rs.next()) { String dbName = rs.getString("DBNAME");
     * String tbName = rs.getString("TABLENAME"); if (!dbName.equals(currDbName)
     * && !tbName.equals(currTableName)) { dbTb = new Table(dbName, tbName);
     * tbNames.add(dbTb); currDbName = dbName; currTableName = tbName; } String
     * recordKey = rs.getString("RECORDKEY"); String opCode =
     * rs.getString("OPCODE"); if (dbTb != null) dbTb.addRecord(recordKey,
     * opCode); } } catch (Exception e1) { es.cls.core.clsStaticData.tra.error(e1); } finally {
     * DBUtil.closeRS(rs); DBUtil.close(dbSys); } } return tbNames; }
     */

    private int countRecords() {
        int nbrecords = 0;
        DBUtil dbSys = null;
        ResultSet rs = null;
        List<DBUtil.Field> vFieldWhere = new Vector<DBUtil.Field>();
        try {
            dbSys = new DBUtil();
            String strSql = "SELECT  COUNT(*)FROM " + INCINDEXOPTABLE + " ";
//            vFieldWhere.add(new DBUtil.Field(IncIndexManager.StatusField, IncIndexManager.ErrorStatusValue));
            rs = dbSys.execQueryPrepareStatement(INCINDEXOPTABLE, strSql, vFieldWhere);
            if (rs != null && rs.next()) {
                nbrecords = rs.getInt(1);
            }
        }
        catch (Exception e1) {
            clsStaticData.tra.error(e1.getMessage(), e1);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }
        return nbrecords;
    }

    public void stopIndexing() {
        indexingIsStopped = true;
        Iterator<Map.Entry<String, IncIndexInfo>> it = indexesInfo.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, IncIndexInfo> me = it.next();
            IncIndexInfo indexInfo = me.getValue();
            IncIndex th = indexInfo.getIncIndexThread();
            if (th != null) {
                clsStaticData.tra.debug("Stopping alive/working thread " + th.toString() + "...");
                th.ask2Stop();
                while (th.isAlive()) {
                    clsStaticData.tra.debug("Waiting for alive/working thread " + th.toString() + " to stop...");
                    try {
                        sleep(100);
                    }
                    catch (InterruptedException e) {
                        clsStaticData.tra.error(e.getMessage(), e);
                    }
                }
                clsStaticData.tra.debug(th.toString() + " thread stopped");
            }
        }
        clsStaticData.tra.info(toString());
    }

    public boolean isIndexing() {
        return !indexingIsStopped;
    }

    public int getInterval() {
        return interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public void loadAllIndexesInfo() {
        String some = ((refIndexes != null && !refIndexes.isEmpty()) ? refIndexes.toString() : "all");

        clsStaticData.tra.info("Loading " + some + " indexes definitions into Inc Indexation Manager (IncIndexManager)");

        List<FTPhysIndex> indexes = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory().getPhysIndexes();
        indexesInfo = new Hashtable<String, IncIndexInfo>(indexes.size());
        Iterator<FTPhysIndex> it = indexes.iterator();

        while (it.hasNext()) {
            FTPhysIndex index = it.next();
            String indexName = index.getName();
            if (isaManagedIndex(indexName)) {
                int incIndexDelay = index.getIncDelay();
                if (incIndexDelay <= 0)
                    incIndexDelay = getInterval();
                List<String> optimTimes = index.getOptimTimes();
                String path = index.getRealPath();
                if (path != null) {
                    indexesInfo.put(index.getName(),
                                    new IncIndexInfo(index.getName(), path, null, incIndexDelay, new Date().getTime(), optimTimes, index.getFsDirPath()));
                    clsStaticData.tra.info("Indexation definition for index " + index.getName() + " loaded");
                }
                else
                    clsStaticData.tra.info("Index \"" + index.getName() + "\" has a null indexPath by now");
            }
            else {
                clsStaticData.tra.info("Index \"" + index.getName() + "\" isn't managed here");
            }
        }
    }

    public void addIndexToManage(String indexName) {

        FTIndex index = null;
        try {
            index = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory().getIndex(indexName);
            if (!indexesInfo.containsKey(indexName)) {
                int incIndexDelay = index.getIncDelay();
                if (incIndexDelay <= 0)
                    incIndexDelay = getInterval();
                List<String> optimTimes = index.getOptimTimes();
                indexesInfo.put(indexName,
                                new IncIndexInfo(indexName, index.getRealPath(), null, incIndexDelay, new Date().getTime(), optimTimes, index.getFsDirPath()));
            }
            if (!refIndexes.isEmpty())
                refIndexes.add(indexName);
            ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).addManagedIndex(indexName);
            clsStaticData.tra.info("(IncIndexManager) Indexation definition for new index " + index.getName() + " added/loaded");
        }
        catch (Exception e) {
            clsStaticData.tra.info("No such index " + index.getName() + " defined");
        }
    }

    public void deleteIndexToManage(String indexName) {

        try {
            if (indexesInfo.containsKey(indexName)) {
                IncIndexInfo indexInfo = getSisIncIndexInfo(indexName);
                indexInfo.suspend();
                indexesInfo.remove(indexName);
            }
            refIndexes.remove(indexName);
            ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).deleteManagedIndex(indexName);
            clsStaticData.tra.info("(IncIndexManager) Indexation definition for index " + indexName + " deleted");
        }
        catch (Exception e) {
            clsStaticData.tra.info("No such index " + indexName + " defined");
        }
    }

    public boolean isaManagedIndex(String name) {
        boolean value = false;
        if (refIndexes == null || refIndexes.isEmpty()) {
            value = true;
        }
        else {
            value = refIndexes.contains(name);
        }
        return value;
    }

    public Vector<ClsReturn> unlockErrors() {
        Vector<ClsReturn> vClsReturn = new Vector<ClsReturn>();
        int nb = 0;
        DBUtil dbSys = null;
        try {
            dbSys = new DBUtil();
            String strQ = "update " + IncIndexManager.INCINDEXOPTABLE + " set " + IncIndexManager.StatusField + " = 'TryAgain' WHERE " + IncIndexManager.StatusField + "  = '" + IncIndexManager.ErrorStatusValue + "'";
            nb = dbSys.execModify(strQ);
            vClsReturn.add(new ClsReturn(
                    ClsReturn.INFO_MESSAGE,
                    new clsMessage().getMessageParam(nb + " [ErrorStatus] records has been unlocked and will be treated in the next IncIndex operations",
                                                     null)));
        }
        catch (SQLException e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        finally {
            DBUtil.close(dbSys);
        }
        return vClsReturn;
    }

    public Vector<ClsReturn> unlockErrors(String indexName) {

        suspend(indexName);

        Vector<ClsReturn> vClsReturn = new Vector<ClsReturn>();
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        List<TableDesc> lt = null;
        try {
            lt = serv.getFTFactory().getIndex(indexName).getTableList();
        }
        catch (Exception e1) {
            es.cls.core.clsStaticData.tra.error(e1.getMessage(), e1);
        }
        if (lt != null && !lt.isEmpty()) {

            int nb = 0;
            DBUtil dbSys = null;
            try {
                dbSys = new DBUtil();
                String strQ = "update " + IncIndexManager.INCINDEXOPTABLE + " set " + IncIndexManager.StatusField + " = 'TryAgain' WHERE " + IncIndexManager.StatusField + "  = '" + IncIndexManager.ErrorStatusValue + "'";
                String wh = "";
                for (TableDesc td : lt) {
                    if (!wh.equals(""))
                        wh += " OR ";
                    wh += "(DBNAME='" + td.getDBName() + "' AND TABLENAME='" + td.getTableName() + "')";
                }
                strQ += " AND (" + wh + ")";
                nb = dbSys.execModify(strQ);
                vClsReturn.add(new ClsReturn(
                        ClsReturn.INFO_MESSAGE,
                        new clsMessage().getMessageParam(nb + " [ErrorStatus] records has been unlocked and will be treated in the next IncIndex operations",
                                                         null)));
                clsStaticData.tra.info(nb + " [ErrorStatus] records has been unlocked and will be treated in the next IncIndex operations");
            }
            catch (SQLException e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
            finally {
                DBUtil.close(dbSys);
            }
        }

        unSuspend(indexName);

        return vClsReturn;
    }

    public ArrayList<IncIndexError> getIncIndexErrorsAsList() {
        ArrayList<IncIndexError> errs = new ArrayList<IncIndexError>();
        DBUtil dbSys = null;
        ResultSet rs = null;
        List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
        try {
            dbSys = new DBUtil();
            String strSql = "SELECT DBNAME, TABLENAME, RECORDKEY, CREDATE, OPCODE FROM " + IncIndexManager.INCINDEXOPTABLE + " WHERE OPCODE in ('M', 'I', 'D') AND " + IncIndexManager.StatusField + " = ?";
            strSql += " ORDER BY DBNAME, TABLENAME, RECORDKEY, CREDATE";
            vFieldsWhere.add(new DBUtil.Field(IncIndexManager.StatusField, IncIndexManager.ErrorStatusValue));
            rs = dbSys.execQueryPrepareStatement(IncIndexManager.INCINDEXOPTABLE, strSql, vFieldsWhere);
            while (rs != null && rs.next()) {
                errs.add(new IncIndexError(
                        dbSys.getFieldValue(rs, "DBNAME"),
                        dbSys.getFieldValue(rs, "TABLENAME"),
                        dbSys.getFieldValue(rs, "RECORDKEY"),
                        dbSys.getFieldValue(rs, "CREDATE"),
                        dbSys.getFieldValue(rs, "OPCODE")));
            }
        }
        catch (SQLException e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbSys);
        }
        return errs;
    }

    public ArrayList<IncIndexError> getIncIndexErrorsAsList(String indexName) {
        ArrayList<IncIndexError> errs = new ArrayList<IncIndexError>();
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        try {
            List<TableDesc> lt = serv.getFTFactory().getIndex(indexName).getTableList();
            if (lt != null && !lt.isEmpty()) {
                DBUtil dbSys = null;
                ResultSet rs = null;
                List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
                try {
                    dbSys = new DBUtil();
                    vFieldsWhere.add(new DBUtil.Field(IncIndexManager.StatusField, IncIndexManager.ErrorStatusValue));
                    String strSql = "SELECT DBNAME, TABLENAME, RECORDKEY, CREDATE, OPCODE FROM " + IncIndexManager.INCINDEXOPTABLE + " WHERE OPCODE in ('M', 'I', 'D') AND " + IncIndexManager.StatusField + " = ?";
                    String wh = "";
                    for (TableDesc td : lt) {
                        if (!wh.equals(""))
                            wh += " OR ";
                        wh += "(DBNAME= ? AND TABLENAME= ? )";
                        vFieldsWhere.add(new DBUtil.Field("DBNAME", td.getDBName()));
                        vFieldsWhere.add(new DBUtil.Field("TABLENAME", td.getTableName()));
                    }
                    strSql += " AND (" + wh + ")";
                    strSql += " ORDER BY DBNAME, TABLENAME, RECORDKEY, CREDATE";
                    rs = dbSys.execQueryPrepareStatement(IncIndexManager.INCINDEXOPTABLE, strSql, vFieldsWhere);
                    while (rs != null && rs.next()) {
                        errs.add(new IncIndexError(
                                dbSys.getFieldValue(rs, "DBNAME"),
                                dbSys.getFieldValue(rs, "TABLENAME"),
                                dbSys.getFieldValue(rs, "RECORDKEY"),
                                dbSys.getFieldValue(rs, "CREDATE"),
                                dbSys.getFieldValue(rs, "OPCODE")));
                    }
                }
                catch (SQLException e) {
                    clsStaticData.tra.error(e.getMessage(), e);
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(), e);
                }
                finally {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbSys);
                }
            }
        }
        catch (Exception e1) {
            clsStaticData.tra.error(e1.getMessage(), e1);
        }

        return errs;
    }

    public int getIncIndexTasksCount(String indexName) {
        int nb = 0;
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        try {
            List<TableDesc> lt = serv.getFTFactory().getIndex(indexName).getTableList();
            if (lt != null && !lt.isEmpty()) {
                DBUtil dbSys = null;
                ResultSet rs = null;
                List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
                try {
                    dbSys = new DBUtil();
                    String strSql = "SELECT count(dkey) as NBTASKS FROM " + IncIndexManager.INCINDEXOPTABLE + " WHERE OPCODE in ('M', 'I', 'D') ";
//                    vFieldsWhere.add(new DBUtil.Field(IncIndexManager.StatusField, IncIndexManager.ErrorStatusValue));
                    String wh = "";
                    for (TableDesc td : lt) {
                        if (!wh.equals(""))
                            wh += " OR ";
                        wh += "(DBNAME= ? AND TABLENAME= ?)";
                        vFieldsWhere.add(new DBUtil.Field("DBNAME", td.getDBName()));
                        vFieldsWhere.add(new DBUtil.Field("TABLENAME", td.getTableName()));
                    }
                    strSql += " AND (" + wh + ")";
                    rs = dbSys.execQueryPrepareStatement(IncIndexManager.INCINDEXOPTABLE, strSql, vFieldsWhere);

                    if (rs != null) {
                        rs.next();
                        nb = rs.getInt("NBTASKS");
                    }
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                finally {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbSys);
                }
            }
        }
        catch (Exception e1) {
            es.cls.core.clsStaticData.tra.error(e1.getMessage(), e1);
        }
        return nb;
    }

    public ArrayList<IncIndexTasks> getIncIndexTasks(String indexName) {
        ArrayList<IncIndexTasks> l = new ArrayList<IncIndexTasks>();
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        try {
            List<TableDesc> lt = serv.getFTFactory().getIndex(indexName).getTableList();
            if (lt != null && !lt.isEmpty()) {
                DBUtil dbSys = null;
                ResultSet rs = null;
                List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
                try {
                    dbSys = new DBUtil();
                    String strSql = "SELECT count(RECORDKEY) as NBTASKS, DBNAME, TABLENAME  FROM " + IncIndexManager.INCINDEXOPTABLE + " WHERE OPCODE in ('M', 'I', 'D') ";
                    vFieldsWhere.add(new DBUtil.Field(IncIndexManager.StatusField, IncIndexManager.ErrorStatusValue));
                    String wh = "";
                    for (TableDesc td : lt) {
                        if (!wh.equals(""))
                            wh += " OR ";
                        wh += "(DBNAME= ? AND TABLENAME= ?)";
                        vFieldsWhere.add(new DBUtil.Field("DBNAME", td.getDBName()));
                        vFieldsWhere.add(new DBUtil.Field("TABLENAME", td.getTableName()));
                    }
                    strSql += " AND (" + wh + ")";
                    strSql += " GROUP BY DBNAME, TABLENAME";
                    rs = dbSys.execQueryPrepareStatement(IncIndexManager.INCINDEXOPTABLE, strSql, vFieldsWhere);

                    while (rs.next()) {
                        l.add(new IncIndexTasks(rs.getString("DBNAME"), rs.getString("TABLENAME"), rs.getInt("NBTASKS")));
                    }
                }
                catch (SQLException e) {
                    e.printStackTrace();
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                finally {
                    DBUtil.closeRS(rs);
                    DBUtil.close(dbSys);
                }
            }
        }
        catch (Exception e1) {
            es.cls.core.clsStaticData.tra.error(e1.getMessage(), e1);
        }
        return l;
    }

    public String getIncIndexTasks() {
        StringBuffer sbf = new StringBuffer();
        sbf.append(clsStaticData.getDefaultXmlHeader());

        if (this.isAlive() && this.isIndexing()) {
            sbf.append("<IncIndexation status=\"active\">\n");
        }
        else {
            sbf.append("<IncIndexation status=\"inactive\">\n");
        }
        Hashtable<String, List<Table>> indexesWithTasks = getIndexes4Tables(getTables2IncIndex());

        Iterator<Map.Entry<String, IncIndexInfo>> it = indexesInfo.entrySet().iterator();
        // let's first show the indexes managed by this IncIndexManager and
        // not having any incindex tasks
        while (it.hasNext()) {
            Map.Entry<String, IncIndexInfo> me = it.next();
            String iName = me.getKey();
            if (!indexesWithTasks.containsKey(iName)) {
                IncIndexInfo iii = me.getValue();
                sbf.append("<Index name=\"");
                sbf.append(iName);
                sbf.append("\"");
                sbf.append(" managed=\"true\"");
                if (iii.isSuspended()) {
                    sbf.append(" suspended=\"true\"");
                }
                else {
                    sbf.append(" suspended=\"false\"");
                }

                sbf.append(">\n");
                sbf.append("</Index>\n");
            }
        }
        Iterator<Map.Entry<String, List<Table>>> it2 = indexesWithTasks.entrySet().iterator();
        // let's show the indexes (managed or not here) having incindex tasks
        while (it2.hasNext()) {
            Map.Entry<String, List<Table>> me = it2.next();
            String indexName = me.getKey();
            sbf.append("<Index name=\"");
            sbf.append(indexName);
            sbf.append("\"");
            sbf.append(" managed=\"");
            IncIndexInfo iii = getSisIncIndexInfo(indexName);
            if (iii == null) {
                sbf.append("false\"");
            }
            else {
                sbf.append("true\"");
                if (iii.isSuspended()) {
                    sbf.append(" suspended=\"true\"");
                }
                else {
                    sbf.append(" suspended=\"false\"");
                }
            }
            sbf.append(">\n");
            Iterator<Table> itTbs = me.getValue().iterator();
            while (itTbs.hasNext()) {
                Table tb = itTbs.next();
                sbf.append(tb.toXml());
                sbf.append("\n");
            }
            sbf.append("</Index>\n");
        }
        sbf.append("</IncIndexation>\n");
        return sbf.toString();
    }
}
