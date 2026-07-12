package es.cls.web.crawl.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.MapFile;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapred.JobConf;
import org.apache.hadoop.mapred.MapFileOutputFormat;
import org.apache.nutch.crawl.CrawlDatum;
import org.apache.nutch.crawl.CrawlDb;
import org.apache.nutch.crawl.Generator;
import org.apache.nutch.crawl.Injector;
import org.apache.nutch.crawl.LinkDb;
import org.apache.nutch.fetcher.Fetcher;
import org.apache.nutch.parse.ParseData;
import org.apache.nutch.parse.ParseSegment;
import org.apache.nutch.util.HadoopFSUtil;
import org.apache.nutch.util.NutchConfiguration;
import org.apache.nutch.util.NutchJob;

import es.cls.core.clsStaticData;
import es.cls.core.tools.MiscTool;
import es.cls.web.crawl.CrawledURL;
import es.cls.web.crawl.WebCrawler;

@SuppressWarnings("deprecation")
public class NutchWebCrawler implements WebCrawler {
    public static final String   EMPTY_DESTINATION_EXCEPTION = "destination path is not set, or not exists, or is not a directory";

    private static final String   EMPTY_SEEDS_EXCEPTION       = "source URL list is not set";

    public static final String   TOPN_PARAM                  = "topn";

    public static final String   DEPTH_PARAM                 = "depth";

    public static final String   THREADS_PARAM               = "threads";

    public static final String   NAME_PARAM                  = "name";

    // used by urlfilter regexp plugins
    private static final String   URLFILTER_REGEXP_PARAM      = "urlfilter.regex.strings";

    // used by urlfilter prefix plugins
    private static final String   URLFILTER_PREFIX_PARAM      = "urlfilter.prefix.strings";

    protected Map<String, String> config;

    private List<String>          prefixUrl;

    private List<String>          regExpUrl;

    private List<String>          seeds;

    private File                  destination;

    @Override
    public boolean addStartUrl(String url) {
        if (seeds == null) {
            seeds = new ArrayList<String>();
        }
        return seeds.add(url);
    }

    @Override
    public List<String> getStartUrls() {
        return seeds;
    }

    @Override
    public void setStartUrls(List<String> seeds) {
        this.seeds = seeds;
    }

    @Override
    public File getDestination() {
        return destination;
    }

    @Override
    public void setDestination(File destination) {
        this.destination = destination;
    }

    Configuration     conf;

    JobConf           job;

    // Path rootUrlDir;

    public List<String> crawled;

    private int       threads;

    private int       depth;

    private int       topN;
    
    private String id;

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    @Override
    public String getName() {
        return config.get(NAME_PARAM);
    }

    public void setName(String name) {
        config.put(NAME_PARAM, name);
    }

    @Override
    public void setOptions(Map<String, String> configurationMap) {
        config.putAll(configurationMap);
    }

    public String setOption(String key, String value) {
        return config.put(key, value);
    }

    public String getOption(String key) {
        return config.get(key);
    }

    private int getOptionInt(String key, int defval) {
        String val = config.get(key);
        if (val != null) {
            return Integer.parseInt(val);
        }
        return defval;
    }

    public NutchWebCrawler() {
        this("undefined");
    }

    public NutchWebCrawler(String name) {
        conf = NutchConfiguration.create();
        config = new HashMap<String, String>();
        config.put(NAME_PARAM, name);
        crawled = null;
        prefixUrl = NutchWebCrawlerHelper.getPrefixUrlFilter();
        regExpUrl = NutchWebCrawlerHelper.getRegExpUrlFilter();
        seeds = null;
        destination = null;
    }

    public boolean startCrawl(String url, File resultPath) throws Exception {
        return startCrawl(Arrays.asList(url), resultPath);
    }

    @Override
    public boolean startCrawl(List<String> urllist, File resultPath) throws Exception {
        seeds = urllist;
        destination = resultPath;
        return startCrawl();
    }

    public boolean startCrawl() throws Exception {
        //String name = config.get(NAME_PARAM);

        conf.set("parser.html.impl", "tagsoup");
        conf.set("plugin.folders", clsStaticData.getContextPath() + "/apps/esci/conf/nutch/plugins");
//        Path fis = new Path(
//                clsStaticData.getContextPath() + "/apps/esci/conf/nutch/eversuite",
//                "eversuite-conf.xml");
//        conf.addResource(fis);

        //by-pass regex-urlfilter.txt
        conf.set(URLFILTER_REGEXP_PARAM, MiscTool.join(regExpUrl.iterator(), "\n").toString());
        //by-pass prefix-urlfilter.txt
        conf.set(URLFILTER_PREFIX_PARAM, MiscTool.join(prefixUrl.iterator(), "\n").toString());
        

        job = new NutchJob(conf);

        if ((destination == null) || (!destination.exists()) || (!destination.isDirectory())) {
            throw new Exception(EMPTY_DESTINATION_EXCEPTION);
        }
        if ((seeds == null) || seeds.isEmpty()) {
            throw new Exception(EMPTY_SEEDS_EXCEPTION);
        }

        File f = File.createTempFile("urllist", null);
        f.delete();
        f.mkdirs();
        
        FileSystem fs;
        Path crawlDb;
        Path linkDb;
        Path segments;
        Generator generator;
        Fetcher fetcher;
        ParseSegment parseSegment;
        CrawlDb crawlDbTool;
        LinkDb linkDbTool;
        try {
            Path rootUrlDir = new Path(f.getCanonicalPath());
            MiscTool.setFileContent(rootUrlDir + Path.SEPARATOR + "seeds.txt", seeds, false);

            threads = getOptionInt(THREADS_PARAM, 10);
            depth = getOptionInt(DEPTH_PARAM, 3);
            topN = getOptionInt(TOPN_PARAM, 10);

            fs = FileSystem.get(job);
            Path dir = new Path(destination.getCanonicalPath());

            crawlDb = new Path(dir + "/crawldb");
            linkDb = new Path(dir + "/linkdb");
            segments = new Path(dir + "/segments");
            Injector injector = new Injector(conf);
            generator = new Generator(conf);
            fetcher = new Fetcher(conf);
            parseSegment = new ParseSegment(conf);
            crawlDbTool = new CrawlDb(conf);
            linkDbTool = new LinkDb(conf);

            // initialize crawlDb
            injector.inject(crawlDb, rootUrlDir);
        }
        finally {
            // cleanup temp directory
            MiscTool.deleteDir(f);
        }

        int i;
        for (i = 0; i < depth; i++) {
            // generate new segment
            Path[] segs = generator.generate(crawlDb,
                                             segments,
                                             -1,
                                             topN,
                                             System.currentTimeMillis());
            if (segs == null) {
                // LOG.info("Stopping at depth=" + i + " - no more URLs to fetch.");
                break;
            }
            // fetch it
            fetcher.fetch(segs[0], threads, org.apache.nutch.fetcher.Fetcher.isParsing(conf));
            //fetcher.fetch(segs[0], threads);  // for nutch 1.4 version
            if (!Fetcher.isParsing(job)) {
                parseSegment.parse(segs[0]); // parse it, if needed
            }
            crawlDbTool.update(crawlDb, segs, true, true); // update crawldb
        }
        if (i > 0) {
            linkDbTool.invert(linkDb, segments, true, true, false); // invert links

            // index, dedup & merge
            FileStatus[] fstats = fs.listStatus(segments, HadoopFSUtil.getPassDirectoriesFilter(fs));
            crawled = getPaths(fstats);
        }

//        storeCrawled(true);
        linkDbTool.close();
        parseSegment.close();
        return (crawled != null) ? (crawled.size() > 0) : false;
    }

    private List<String> getPaths(FileStatus[] fstats) throws Exception {
        Path[] t = HadoopFSUtil.getPaths(fstats);
        List<String> t2 = new ArrayList<String>();
        if (t != null) {
            for (Path p : t) {
                t2.add(p.toString());
            }
        }
        
       return  t2;
    }
    
    
    
    private Iterator<String> getSegments() throws Exception {
        if ((crawled == null) || crawled.isEmpty()) {
            crawled = Collections.emptyList();
            job = new NutchJob(conf);

            if ((destination == null) || (!destination.exists()) || (!destination.isDirectory())) {
                throw new Exception(EMPTY_DESTINATION_EXCEPTION);
            }

            Path dir = new Path(destination.getCanonicalPath());
            Path segments = new Path(dir + "/segments");
            FileSystem fs = FileSystem.get(job);
            FileStatus[] fstats = fs.listStatus(segments, HadoopFSUtil.getPassDirectoriesFilter(fs));
            crawled = getPaths(fstats);

        }
        return crawled.iterator();
    }

    private Iterator<CrawledURL> getAdresses(String segment) throws Exception {
        // Path dir = new Path( config.get("Path"));
        // Path segments = new Path(dir + "/segments");
        if ((crawled == null) || crawled.isEmpty()) {
            return new ArrayList<CrawledURL>().iterator();
        }
        if (segment == null) {
            return new ArrayList<CrawledURL>().iterator();
        }

        Map<String, CrawledURL> pages = getFilesSuccessfullyCrawled(new Path(segment));

        return pages.values().iterator();
    }
    private  Map<String, CrawledURL> getFilesSuccessfullyCrawled(Path segment) throws Exception {
        HashMap<String, Long> hDateCrawled = new HashMap<String, Long>();
        Map<String, CrawledURL> hRet = new LinkedHashMap<String, CrawledURL>();
        FileSystem fs =  FileSystem.get(conf);
        //        SequenceFile.Reader[] readers = SequenceFileOutputFormat.getReaders(conf, new Path(segment, CrawlDatum.GENERATE_DIR_NAME));
        Text key = new Text();

        Path fetchDir = new Path(segment, CrawlDatum.FETCH_DIR_NAME);
        if (fs.exists(fetchDir) && fs.getFileStatus(fetchDir).isDir()) {
            CrawlDatum value = new CrawlDatum();
            MapFile.Reader[] mreaders = MapFileOutputFormat.getReaders(fs, fetchDir, conf);
            for (int i = 0; i < mreaders.length; i++) {
                while (mreaders[i].next(key, value)) {
                    hDateCrawled.put(key.toString() , value.getFetchTime());
                }
                mreaders[i].close();
            }
        }
        Path parseDir = new Path(segment, ParseData.DIR_NAME);
        if (fs.exists(fetchDir) && fs.getFileStatus(fetchDir).isDir()) {
            ParseData value = new ParseData();
            MapFile.Reader[] mreaders = MapFileOutputFormat.getReaders(fs, parseDir, conf);
            for (int i = 0; i < mreaders.length; i++) {
                while (mreaders[i].next(key, value)) {
                    if (!value.getStatus().isSuccess())  {
                        hDateCrawled.remove(key.toString());
                    }
                    else {
                        String skey = key.toString();
                        long l = 0l;
                        if (hDateCrawled.containsKey(skey)) {
                            l = hDateCrawled.get(skey).longValue();
                        }
                        hRet.put(skey , new NutchWebCrawlerAdress(this, segment.toString(), skey, value.getTitle(), l));
                    }
                }
                mreaders[i].close();
            }
        }
        
        return hRet;
    }

    public void dumpUrls() throws Exception {
        Iterator<String> segs = getSegments();
        while (segs.hasNext()) {
            String path = segs.next();
            Iterator<CrawledURL> pages = getAdresses(path);
            while (pages.hasNext()) {
                CrawledURL adress = pages.next();
                System.out.println(adress.getUrl());
            }
        }
    }

    @Override
    public void setRegExpUrlFilter(List<String> regexplist) {
        this.regExpUrl = regexplist;
    }

    @Override
    public List<String> getRegExpUrlFilter() {
        return regExpUrl;
    }

    public void setPrefixFilter(List<String> prefixlist) {
        this.prefixUrl = prefixlist;
    }

    public List<String> getPrefixFilter() {
        return prefixUrl;
    }

    @Override
    public Map<String,CrawledURL> getCrawledUrls() throws Exception {
        Map<String,CrawledURL> ret = new LinkedHashMap<String, CrawledURL>();
        Iterator<String> it = getSegments();
        while (it.hasNext()) {
            String segment = it.next();
            Iterator<CrawledURL> it2 =  getAdresses(segment);
            while (it2.hasNext()) {
                CrawledURL cur = it2.next();
                ret.put(cur.getUrl(), cur);
            }
        }
        return ret;
    }

    @Override
    public boolean clearDatas() throws Exception {
        if ((destination == null) || (destination.exists()) && !destination.isDirectory()) {
            throw new Exception(EMPTY_DESTINATION_EXCEPTION);
        }

        File[] list = destination.listFiles();
        if (list != null) {
            for ( int i = 0; i < list.length; i++) {
                if(list[i].isDirectory()) { 
                    MiscTool.deleteDir(list[i]);
                }
            } 
        }
        
        return true;
    }



    public static void main(String[] args) throws Exception {

        List<String> prefix = NutchWebCrawlerHelper.getPrefixUrlFilter();

        System.out.println("liste les prefix authorises : http,https...------");
        System.out.println(prefix);

        List<String> regexpurl = NutchWebCrawlerHelper.getRegExpUrlFilter();
        System.out.println("liste les expression régulières pour filtrer les url à suivre -----");
        System.out.println("+expr : retenir les adresses qui matchent l'expression ---");
        System.out.println("-expr : rejeter les adresses qui matchent l'expression ---");
        System.out.println("les adresse qui ne matchent aucune expression de la liste sont rejetés ---");
        
        System.out.println(regexpurl);

        System.out.println("Start crawl 'apache'--------------------");
        //donner un nom(1) a la tache, utilisation future
        WebCrawler n = new NutchWebCrawler("Apache");
        //ajouter à la liste par défaut une regexp(2) qui rejettera les liens sur un au site
        n.getRegExpUrlFilter().add("+^http://([a-z0-9]*\\.)*apache.org/");

        //on démarre sur l'url(3) http://www.apache.org/index.html
        //et on met le résultat(4) dans c:/tmp/dch
        n.startCrawl("http://www.apache.org/index.html", new File("c:/tmp/dch"));
        
        // on liste les pages crawlées
        Map<String, CrawledURL> pages = n.getCrawledUrls();
        for(CrawledURL page : pages.values()) {
            System.out.println(page.getUrl());
            // CrawledURL permet aussi de retrouver le contenu
        }
        System.out.println("PAGES count : " + pages.size());

        // similaire
        //le répertoire de destination est c:/tmp/dch2
        WebCrawler m = new NutchWebCrawler();
        HashMap<String, String> configurationMap = new HashMap<String, String>();
        configurationMap.put(NAME_PARAM, "Ever");
        m.setOptions(configurationMap);
        m.getRegExpUrlFilter().add("+^http://([a-z0-9]*\\.)*ever-team.com/");
        m.addStartUrl("http://www.ever-team.com/");
        m.setDestination(new File("c:/tmp/dch2"));

        m.startCrawl();

        //les données récupérées sont persistantes
        //un autre webcrawler paramétré avec le même 
        //de destination permet de retrouver les pages crawlées
        WebCrawler l = new NutchWebCrawler();
        l.setDestination(new File("c:/tmp/dch2"));

        pages = l.getCrawledUrls();
        for(CrawledURL page : pages.values()) {
            System.out.println(page.getUrl());
        }
        System.out.println("PAGES count : " + pages.size());
    }
    
}
