package es.cls.web.crawl.impl;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.MapFile;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.io.Writable;
import org.apache.hadoop.mapred.MapFileOutputFormat;
import org.apache.nutch.protocol.Content;

import es.cls.web.crawl.CrawledURL;

public class NutchWebCrawlerAdress implements CrawledURL, Serializable{
    String segment;
    String key;
    transient NutchWebCrawler cr;
    long   date_crawled;
    String title;

    public NutchWebCrawlerAdress(NutchWebCrawler cr, String segment, String key, String title, long dateCrawled) {
        this.segment = segment;
        this.key = key;
        this.cr = cr;
        this.date_crawled = dateCrawled;
        this.title = title;
    }

    public String getSegment() {
        return segment;
    }

    public String getUrl() {
        return key.toString();
    }

    public void setCrawler(NutchWebCrawler cr) {
        this.cr = cr;
    }
    
    private List<Writable> getMapRecords(Configuration conf, Path dir, Text keyname) throws Exception {
        MapFile.Reader[] readers = MapFileOutputFormat.getReaders(FileSystem.get(conf), dir, conf);
        ArrayList<Writable> res = new ArrayList<Writable>();
        Class<?> keyClass = readers[0].getKeyClass();
        Class<?> valueClass = readers[0].getValueClass();
        if (!keyClass.getName().equals("org.apache.hadoop.io.Text"))
          throw new IOException("Incompatible key (" + keyClass.getName() + ")");
        Writable value = (Writable)valueClass.newInstance();
        // we don't know the partitioning schema
        for (int i = 0; i < readers.length; i++) {
          if (readers[i].get(keyname, value) != null)
            res.add(value);
          readers[i].close();
        }
        return res;
    }

    public long getDateCrawled() {
        return date_crawled;
    }

    @Override
    public StringBuffer getContent(StringBuffer sb) throws Exception{
        List<Writable> res = getMapRecords(cr.conf, new Path(segment, Content.DIR_NAME), new Text(key));
        
        if (res != null && res.size() > 0) {
            for (int k = 0; k < res.size(); k++) {
              Writable value = res.get(k); // unwrap
              if (value instanceof Content) {
                  Content cc = (Content) value;
                sb.append(new String(cc.getContent()));
              }
            }
          }
        return sb;

    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getId() {
        return cr.getName() +":" + getUrl();
    }


}

