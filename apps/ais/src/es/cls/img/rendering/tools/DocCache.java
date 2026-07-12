package es.cls.img.rendering.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Date;
import java.util.Enumeration;
import java.util.concurrent.ConcurrentHashMap;

import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.img.tools.file.FileTool;


/**
 *  Handling of AIS universal viewer docs cache, pathnames, deletion, scheduler
 */
public class DocCache {
    /**
     * Variables necessary for EverSuite version management
     */
    


    /** Rendered Document file name */
    public final static String DOCUMENT_INFO = "document.info";
    /** Sub path added to the root path */
    public final static String CACHE_SUBPATH = "/";
    /** Minimum seconds a document remains in the AIS cache */
    public final static String PARAM_CACHELIFETIME = "AisViewerCacheLifeTime";
    
    /** 2 object types can be cached: thumbnail and rendered Document */
    public enum Flavor {
        Uviewer,
        thumbnail
    }
    
    static private ConcurrentHashMap<String, DocCache> s_CacheMap = new ConcurrentHashMap<>();
    
    static public DocCache getInstance( String default_path ) throws IOException {
        return getInstance( (File)null, default_path );
    }
    
    static public DocCache getInstance( String path, String default_path ) throws IOException {
        return getInstance( (path == null) ? null : new File( path ), default_path );
    }
    
    static public DocCache getInstance( File root, String default_path ) throws IOException {
        DocCache cache = null;
        
        if (root == null) {
            root = new File( default_path ); 
        }
        String canon = root.getCanonicalPath();
        
        cache = s_CacheMap.get( canon );
        if (cache == null) {
            synchronized (s_CacheMap) {
                
                cache = s_CacheMap.get( canon );
                if (cache == null) {
                    cache = new DocCache( root, canon );
                    s_CacheMap.put( canon, cache );
                }
            }
        }
        
        return cache;
    }
    
    static public boolean deleteDocumentFromCache( String del_ref ) {
        boolean result = true;
        
        for (Enumeration<DocCache> enum_dc = s_CacheMap.elements(); enum_dc.hasMoreElements(); ) {
            DocCache doc_cache = enum_dc.nextElement();
            
            File cache_base_dir = doc_cache.getCachePath();
            File del_ref_dir = new File( cache_base_dir, del_ref );
            if (del_ref_dir.exists()) {
                
                FileTool.deleteDir( del_ref_dir );
                result = (! del_ref_dir.exists());
                break;
            }
        }
        
        return result;
    }
    
    
    
    
    
    
    
    
    /** Instance root for cache */
    File    _Root;
    /** The canonical root path, remembered to avoid cost */
    String  _RootCanonicalPath;
    
    
    /** Constructor only for the scheduler which calls purgeCache */
    public DocCache() {
        _Root = null;
        _RootCanonicalPath = null;
    }
    
    private DocCache( File root, String canon ) {
        _Root = root;
        _RootCanonicalPath = canon;
    }

    
    public File getCachePath() {
        StringBuilder sb = new StringBuilder( _RootCanonicalPath );
        sb.append( CACHE_SUBPATH );
        return new File( sb.toString() );
    }
    
    public File getCacheDocumentBasePath( String ref ) {
        StringBuilder sb = new StringBuilder( _RootCanonicalPath );
        sb.append( CACHE_SUBPATH ).append( ref );
        return new File( sb.toString() );
    }

    public File getCacheDocumentPath( String ref, Flavor flavor ) {
        StringBuilder sb = new StringBuilder( _RootCanonicalPath );
        sb.append( CACHE_SUBPATH ).append( ref );
        return new File( sb.toString(), flavor.name() );
    }

    public File getCacheInfoFile( String ref ) {
        File basepath = getCacheDocumentPath( ref, Flavor.Uviewer );
        return new File( basepath, DOCUMENT_INFO );
    }

    public boolean deleteCacheDocument( String ref ) {
        boolean result = true;
        
        File basepath = getCacheDocumentBasePath( ref );
        if (basepath.exists()) {
            result = may_delete_cache( ref );
            if (result == true) {
                result = delete_cache( ref );
            }
        }

        return result;
    }
    
    public void setAccessTime( String ref ) {
        
        File info_file = getCacheInfoFile( ref );
        if (info_file.exists()) {
            FileTime filetime = FileTime.fromMillis( new Date().getTime() );
            try {
                Files.setAttribute( info_file.toPath(), "lastAccessTime", filetime );
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
}
    
    private boolean may_delete_cache( String ref ) {
        boolean result = false;

        // In case the document is being build into the cache, do not delete
        File info_file = getCacheInfoFile( ref );
        if (info_file.exists()) {
            try {
                ServiceImpl aisservice = (ServiceImpl) clsStaticData._serviceManager.getService( ServiceManager.serviceList.STR_AIS );
                long lifetime = 1000 * aisservice.getParamIntValue( PARAM_CACHELIFETIME, 1800 );
                
                Path info = info_file.toPath();
                long accesstime = Files.readAttributes( info, BasicFileAttributes.class ).lastAccessTime().toMillis();
                
                long actualtime = new Date().getTime();
                result = (actualtime - accesstime >= lifetime);
            }
            catch (IOException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
        
        return result;
    }
    
    private boolean delete_cache( String ref ) {

        File f = getCacheDocumentBasePath( ref );
        FileTool.deleteDir( f );
        
        return f.exists();
    }
    
    
    //===========================================================================================
    //      Scheduler
    
    public void purgeCache( @SuppressWarnings("unused") String[] args ) {
        
        for (Enumeration<DocCache> enum_dc = s_CacheMap.elements(); enum_dc.hasMoreElements(); ) {
            DocCache doc_cache = enum_dc.nextElement();
            
            File cache_base_dir = doc_cache.getCachePath();
            File[] list = cache_base_dir.listFiles();
            if (list != null) {
                for (int i = 0; i < list.length; i++) {
                    
                    File dir_ref = list[i];
                    String ref = dir_ref.getName();
                    
                    if (doc_cache.may_delete_cache( ref )) {
                        doc_cache.delete_cache( ref );
                    }
                }
            }
        }
    }
}
