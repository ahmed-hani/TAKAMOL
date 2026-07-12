package es.cls.pool;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.jdom.Document;
import org.jdom.input.SAXBuilder;

import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.fs.VFile;
import es.cls.core.fs.clsFileSystem;
import es.cls.core.service.ServiceImpl;
import es.cls.core.session.CurrentESSession;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.UniqueId;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.uri.Cleaner;
import es.cls.uri.ESURIException;
import es.cls.uri.IDeletable;
import es.cls.uri.driver.HTTP;
import es.srv.core.stdservlet.GetPart;

public class TmpFile
  implements IDeletable
{
  public static final String TMPSUBDIRNAME = "tmp";
  public static final String TMPDIR_PARAMNAME = "TmpDir";
  public static final int TMPTOKEN_COUNT = 5;
  private static String s_TmpDirPath = null;
  private static String s_TmpDirURL = null;
  private static String s_XMLParam = "";
  private static long s_LastReadTime = 0L;
  private static final Object s_SyncFileCreation = new Object();
  private static ConcurrentLinkedQueue<String> s_ForbiddenResources = new ConcurrentLinkedQueue();
  private File file;
  private boolean isDir;
  private String baseName;
  private String eXt;
  private String uRL;
  private boolean mayDelete;
  private ESToken tokenToDelete;
  protected String callStack;
  
  protected TmpFile()
  {
    this.file = null;
    this.isDir = false;
    this.baseName = null;
    this.eXt = null;
    this.uRL = null;
    this.mayDelete = true;
    if (clsStaticData.log4jDebugLevel <= 10000)
    {
      StringWriter sw = new StringWriter();
      new Throwable().printStackTrace(new PrintWriter(sw));
      this.callStack = sw.toString();
    }
    else
    {
      this.callStack = "";
    }
  }
  
  public static void doNotUseResource(String res)
  {
    if (new File(res).isFile()) {
      throw new RuntimeException("Resource must be a directory");
    }
    if ((res != null) && (res.length() > 0))
    {
      String res2 = res.replace('\\', '/');
      if (!res2.endsWith("/")) {
        res2 = res2 + "/";
      }
      s_ForbiddenResources.add(res2);
    }
  }
  
  private static boolean startsWithForbidden(String path)
  {
    boolean result = false;
    
    String path2 = path.replace('\\', '/');
    for (String res : s_ForbiddenResources) {
      if (path2.startsWith(res))
      {
        result = true;
        break;
      }
    }
    return result;
  }
  
  public boolean exists()
  {
    return this.file == null ? false : this.file.exists();
  }
  
  public boolean delete()
  {
    boolean result = false;
    if (this.file != null)
    {
      if (this.mayDelete == true)
      {
        if (clsStaticData._SecurityParams.mayWriteFSTmp())
        {
          if (this.isDir) {
            recurseDeleteFile(this.file);
          }
          result = Cleaner.delete(this.file);
        }
      }
      else {
        clsStaticData.tra.debug("TmpFile delete - MayDelete=false - May not delete " + this.file.toString());
      }
      this.file = null;
    }
    if (this.tokenToDelete != null)
    {
      this.tokenToDelete.delete();
      this.tokenToDelete = null;
    }
    this.baseName = null;
    this.eXt = null;
    this.uRL = null;
    
    return result;
  }
  
  private void recurseDeleteFile(File dir)
  {
    File[] fileslist = dir.listFiles();
    for (int i = 0; i < fileslist.length; i++)
    {
      File file = fileslist[i];
      if (file.isDirectory())
      {
        recurseDeleteFile(file);
        file.delete();
      }
      else
      {
        file.delete();
      }
    }
  }
  
  public String create(String prefix, String ext, boolean create)
    throws Exception
  {
    return create(prefix, ext, create, false);
  }
  
  public String create(String prefix, String ext, boolean create, boolean asdir)
    throws Exception
  {
    if (!clsStaticData._SecurityParams.mayWriteFSTmp()) {
      throw new Exception("Cannot create temp file, see security param 'Sec_MayWriteFS'");
    }
    String tempdirname = getTempDirPath();
    

    File fileRoot = new File(tempdirname);
    if ((!fileRoot.exists()) && 
      (!fileRoot.mkdir())) {
      ESURIException.logThrow(3, "TmpFile", "URI016", new Object[] { tempdirname }, null);
    }
    return create(prefix, ext, create, asdir, fileRoot);
  }
  
  public String create(String prefix, String ext, boolean create, boolean asdir, String creator)
		  throws Exception
  {
	  if (!clsStaticData._SecurityParams.mayWriteFSTmp()) {
		  throw new Exception("Cannot create temp file, see security param 'Sec_MayWriteFS'");
	  }
	  String tempdirname = getTempDirPath();
	  
	  
	  File fileRoot = new File(tempdirname);
	  if ((!fileRoot.exists()) && 
			  (!fileRoot.mkdir())) {
		  ESURIException.logThrow(3, "TmpFile", "URI016", new Object[] { tempdirname }, null);
	  }
	  return create(prefix, ext, create, asdir, fileRoot, creator);
  }
  
  public String create(String prefix, String ext, boolean create, boolean asdir, File dir) throws Exception
  {
	  return create(prefix, ext, create, asdir, dir, null);
  }
  
  public String create(String prefix, String ext, boolean create, boolean asdir, File dir, String creator)
    throws Exception
  {
    if (ext == null) {
      ext = "";
    }
    if ((ext.length() > 0) && (!ext.startsWith("."))) {
      ext = '.' + ext;
    }
    String prefixname = prefix;
    if (prefixname.length() < 3) {
      prefixname = prefixname + "___".substring(prefixname.length());
    }
    synchronized (s_SyncFileCreation)
    {
      File tmp;
      do
      {
        tmp = getFilename(prefixname, ext, dir);
      } while (tmp.exists());
      this.baseName = tmp.getName();
      int pos;
      if ((pos = this.baseName.lastIndexOf('.')) != -1) {
        this.baseName = this.baseName.substring(0, pos);
      }
      this.eXt = ext;
      if (create) {
        if (asdir)
        {
          if (!tmp.mkdirs()) {
            ESURIException.logThrow(3, "TmpFile", "URI016", new Object[] { tmp.getPath() }, null);
          }
        }
        else
        {
        	if (!tmp.createNewFile()) {
        		ESURIException.logThrow(3, "TmpFile", "URI015", new Object[] { "TmpFile.create", tmp.getPath(), "Verify if file exists" }, null);
        	}
        	else
        	{
        		String creatorTmp = !CurrentCTSPreferences.getCtsUser().equalsIgnoreCase("guest") ? CurrentCTSPreferences.getCtsUser() : creator;
        		if(creatorTmp != null && !creatorTmp.equalsIgnoreCase("guest"))
        		{
        			
        			//MBA
//        			Record record = new Record("CTS", "TMP_FILE_CREATOR");
//            		
//            		Hashtable<String, Object> meta = new Hashtable<String, Object>();
//            		meta.put("FILE_NAME", tmp.getName());
//            		meta.put("CREATOR", CurrentCTSPreferences.getCtsUser());
//            		
//            		record.addRecord(meta, new UpdateLinksAndFT());
//            		record.execute(new UpdateLinksAndFT());
        		}
        	}
        }
      }
      this.file = tmp;
      this.isDir = asdir;
      this.mayDelete = true;
    }
    return this.baseName + this.eXt;
  }
  
  private File getFilename(String prefix, String ext, File dir)
  {
    String id = UniqueId.getDigest(prefix);
    return new File(dir, id + ext);
  }
  
  public boolean attach()
    throws Exception
  {
    boolean attached = false;
    
    String tempdirpath = getTempDirPath();
    File fileRoot = new File(tempdirpath);
    

    String[] list = fileRoot.list();
    for (int i = 0; i < list.length; i++)
    {
      String truncFilename = list[i];
      int extpos;
      if ((extpos = truncFilename.lastIndexOf('.')) != -1) {
        truncFilename = truncFilename.substring(0, extpos);
      }
      if (truncFilename.equalsIgnoreCase(this.baseName))
      {
        delete();
        
        this.file = new File(fileRoot, list[i]);
        this.isDir = this.file.isDirectory();
        this.baseName = truncFilename;
        this.eXt = (extpos != -1 ? list[i].substring(extpos) : "");
        
        attached = true;
        break;
      }
    }
    return attached;
  }
  
  public boolean attach(String filenameUri)
    throws Exception
  {
    return attach(filenameUri, false);
  }
  
  public boolean attach(String filenameuri, boolean maydelete)
    throws Exception
  {
    this.mayDelete = maydelete;
    
    String upper = filenameuri.toUpperCase();
    if ((upper.startsWith("HTTP://")) || (upper.startsWith("HTTPS://"))) {
      return prvAttachHttpFile(filenameuri);
    }
    return prvAttachLocalFile(filenameuri);
  }
  
  private boolean prvAttachHttpFile(String httpfilename)
    throws Exception
  {
    boolean attached = false;
    String upperHttpfilename = httpfilename.toUpperCase();
    
    HTTP.URLSplitter us = new HTTP.URLSplitter(httpfilename);
    String basename = us.getBaseName();
    String ext = us.getExtName();
    



    delete();
    if ((!basename.equals("GetPart")) || (ext.length() != 0))
    {
      if (!startsWithForbidden(httpfilename))
      {
        String dirurl = getTempDirURL().toUpperCase();
        if (upperHttpfilename.startsWith(dirurl + '/'))
        {
          String endpart = prvStripHttp(httpfilename, dirurl);
          this.baseName = basename;
          this.eXt = ext;
          this.file = new File(getTempDirPath(), endpart);
          attached = true;
        }
        else
        {
          dirurl = clsStaticData.getDocPrefixURL().toUpperCase();
          if (upperHttpfilename.startsWith(dirurl + '/'))
          {
            String endpart = prvStripHttp(httpfilename, dirurl);
            this.baseName = basename;
            this.eXt = ext;
            this.file = new File(clsStaticData.getDocPrefixPath(), endpart);
            attached = true;
          }
          else
          {
            dirurl = CoreService.getInstance().getParamValue("core-contexturl", "").toUpperCase();
            if (dirurl.endsWith("/")) {
              dirurl = dirurl.substring(0, dirurl.length() - 1);
            }
            if (upperHttpfilename.startsWith(dirurl + '/'))
            {
              String endpart = prvStripHttp(httpfilename, dirurl);
              this.baseName = basename;
              this.eXt = ext;
              this.file = new File(clsStaticData.getParamString("core-contextpath"), endpart);
              attached = true;
            }
          }
        }
      }
    }
    else
    {
      String returnname = us.getParam("ReturnName");
      if ((returnname != null) && (returnname.length() > 0))
      {
        basename = returnname;
        ext = "";
        int pos;
        if ((pos = basename.lastIndexOf('.')) != -1)
        {
          ext = basename.substring(pos);
          basename = basename.substring(0, pos);
        }
      }
    }
    if (!attached)
    {
      create(basename, ext, true);
      
      VFile sourceUrl = new VFile(httpfilename);
      VFile destFile = new VFile(getFileObject());
      InputStream in = sourceUrl.getInputStream();Throwable localThrowable3 = null;
      try
      {
        OutputStream out = destFile.getOutputStream();Throwable localThrowable4 = null;
        try
        {
          VFile.copy(in, out, null, -1L);
        }
        catch (Throwable localThrowable1)
        {
          localThrowable4 = localThrowable1;throw localThrowable1;
        }
        finally {}
      }
      catch (Throwable localThrowable2)
      {
        localThrowable3 = localThrowable2;throw localThrowable2;
      }
      finally
      {
        if (in != null) {
          if (localThrowable3 != null) {
            try
            {
              in.close();
            }
            catch (Throwable x2)
            {
              localThrowable3.addSuppressed(x2);
            }
          } else {
            in.close();
          }
        }
      }
      this.mayDelete = true;
      attached = true;
    }
    if (this.file != null) {
      this.isDir = this.file.isDirectory();
    }
    return attached;
  }
  
  private String prvStripHttp(String url, String dirurl)
  {
    HTTP.URLSplitter us = new HTTP.URLSplitter(url);
    us.removeParams();
    us.removeFragment();
    url = us.toString();
    
    String result = url.substring(dirurl.length() + 1);
    
    return result;
  }
  
  private boolean prvAttachLocalFile(String localfilename)
    throws Exception
  {
    boolean attached = false;
    

    File sourcefile = new File(localfilename);
    String sourcecaname = sourcefile.getCanonicalPath();
    String basename = sourcefile.getName();
    String ext = "";
    int extpos;
    if ((extpos = basename.lastIndexOf('.')) != -1)
    {
      ext = basename.substring(extpos);
      basename = basename.substring(0, extpos);
    }
    delete();
    if (!startsWithForbidden(sourcecaname))
    {
      File dirfile = new File(getTempDirPath());
      String dirpath = dirfile.getCanonicalPath();
      if ((sourcecaname.startsWith(dirpath + '\\')) || (sourcecaname.startsWith(dirpath + '/')))
      {
        this.baseName = basename;
        this.eXt = ext;
        this.file = sourcefile;
        attached = true;
      }
      else
      {
        dirfile = new File(clsStaticData.getDocPrefixPath());
        dirpath = dirfile.getCanonicalPath();
        if ((sourcecaname.startsWith(dirpath + '\\')) || (sourcecaname.startsWith(dirpath + '/')))
        {
          this.baseName = basename;
          this.eXt = ext;
          this.file = sourcefile;
          attached = true;
        }
        else
        {
          dirfile = new File(clsStaticData.getParamString("core-contextpath"));
          dirpath = dirfile.getCanonicalPath();
          if ((sourcecaname.startsWith(dirpath + '\\')) || (sourcecaname.startsWith(dirpath + '/')))
          {
            this.baseName = basename;
            this.eXt = ext;
            this.file = sourcefile;
            attached = true;
          }
        }
      }
    }
    if (!attached)
    {
      create(basename, ext, true);
      if (clsFileSystem.copyFile(sourcecaname, getFileObject().getCanonicalPath()))
      {
        this.mayDelete = true;
        attached = true;
      }
    }
    if (this.file != null) {
      this.isDir = this.file.isDirectory();
    }
    return attached;
  }
  
  public String getURL()
  {
    return getURL(null);
  }
  
  public String getURL(ESToken token)
  {
    String url = "";
    try
    {
      ESToken token2use = null;
      boolean tokencreated = false;
      if (this.uRL != null)
      {
        url = this.uRL;
        
        token2use = this.tokenToDelete;
      }
      else if (this.isDir == true)
      {
        url = getTempDirURL() + "/" + this.baseName + this.eXt;
      }
      else
      {
        String rooturl = CoreService.getInstance().getParamValue("core-contexturl", "");
        if (!rooturl.endsWith("/")) {
          rooturl = rooturl + "/";
        }
        boolean isprivate = !CurrentESSession.isGuestUser();
        url = rooturl + GetPart.getTempUrl(new File(getPathName()), isprivate);
        if (token != null)
        {
          token2use = token;
        }
        else if (this.tokenToDelete != null)
        {
          token2use = this.tokenToDelete;
        }
        else
        {
          String tokenuser = CoreService.getInstance().getParamValue("WebAppTokenUser", null);
          if ((tokenuser != null) && (tokenuser.length() > 0)) {
            try
            {
              Calendar time = Calendar.getInstance();
              time.add(10, 1);
              token2use = new ESToken(tokenuser, time.getTimeInMillis(), 5, true, "Creator: " + getClass().getName());
              this.tokenToDelete = token2use;
              tokencreated = true;
            }
            catch (Exception e)
            {
              clsStaticData.tra.error(e.getMessage(), e);
            }
          }
        }
        if (token2use != null)
        {
          HTTP.URLSplitter us = new HTTP.URLSplitter(url);
          us.addToken(token2use);
          url = us.toString();
        }
        this.uRL = url;
      }
      if ((token2use != null) && (!tokencreated)) {
        token2use.setCount(5);
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    return url;
  }
  
  public String getBaseName()
  {
    return this.baseName + this.eXt;
  }
  
  public String getPathName()
  {
    String path = "";
    if (this.file == null)
    {
      try
      {
        path = getTempDirPath();
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
      path = path + File.separatorChar + this.baseName + this.eXt;
    }
    else
    {
      path = this.file.getAbsolutePath();
    }
    return path;
  }
  
  public File getFileObject()
  {
    return this.file;
  }
  
  public static TmpFile createNew(String prefix, String ext, boolean create)
    throws Exception
  {
    return createNew(prefix, ext, create, false);
  }
  
  public static TmpFile createNew(String prefix, String ext, boolean create, String creator)
		  throws Exception
  {
	  return createNew(prefix, ext, create, false, creator);
  }
  
  public static TmpFile createNew(String prefix, String ext, boolean create, boolean asdir, String creator)
    throws Exception
  {
    TmpFile obj = null;
    if ((obj = (TmpFile)ESPool.borrowObject(0)) != null) {
      obj.create(prefix, ext, create, asdir, creator);
    }
    return obj;
  }
  
  public static TmpFile createNew(String prefix, String ext, boolean create, boolean asdir)
		  throws Exception
  {
	  TmpFile obj = null;
	  if ((obj = (TmpFile)ESPool.borrowObject(0)) != null) {
		  obj.create(prefix, ext, create, asdir);
	  }
	  return obj;
  }
  
  public static TmpFile createNew(String prefix, String ext, boolean create, boolean asdir, File dir)
    throws Exception
  {
    TmpFile obj = null;
    if ((obj = (TmpFile)ESPool.borrowObject(0)) != null) {
      obj.create(prefix, ext, create, asdir, dir);
    }
    return obj;
  }
  
  public static TmpFile createWith(String localfilename)
    throws Exception
  {
    TmpFile obj = null;
    if ((obj = (TmpFile)ESPool.borrowObject(0)) != null) {
      obj.attach(localfilename);
    }
    return obj;
  }
  
  public static void dispose(Object obj)
    throws Exception
  {
    ESPool.returnObject(0, obj);
  }
  
  private static void setDirFromParam()
  {
    Date date = new Date();
    if (date.getTime() - s_LastReadTime > 30000L)
    {
      s_LastReadTime = date.getTime();
      
      CoreService coreservice = (CoreService)clsStaticData._serviceManager.getService("core");
      String xmlstr = coreservice.getParamValue("TmpDir", "");
      if ((xmlstr.length() > 0) && (!xmlstr.equalsIgnoreCase(s_XMLParam)))
      {
        s_XMLParam = xmlstr;
        if (!xmlstr.startsWith("<?xml version")) {
          xmlstr = "<?xml version=\"1.0\"?>" + xmlstr;
        }
        Document doc = null;
        try
        {
          SAXBuilder builder = new SAXBuilder();
          StringReader reader = new StringReader(xmlstr);
          doc = builder.build(reader);
        }
        catch (Exception e)
        {
          clsStaticData.tra.error(e.getMessage(), e);
        }
        s_TmpDirPath = doc.getRootElement().getChildTextTrim("TmpDirPath");
        if ((s_TmpDirPath.equals("./")) || (s_TmpDirPath.equals(".\\"))) {
          s_TmpDirPath = "";
        } else if ((s_TmpDirPath.endsWith("/")) || (s_TmpDirPath.endsWith("\\"))) {
          s_TmpDirPath = s_TmpDirPath.substring(0, s_TmpDirPath.length() - 1);
        }
        s_TmpDirURL = doc.getRootElement().getChildTextTrim("TmpDirURL");
        if (s_TmpDirURL.endsWith("/")) {
          s_TmpDirURL = s_TmpDirURL.substring(0, s_TmpDirURL.length() - 1);
        }
      }
    }
  }
  
  public static String getTempDirPath()
    throws Exception
  {
    setDirFromParam();
    
    String dirname = s_TmpDirPath;
    if ((dirname == null) || (dirname.length() == 0))
    {
      dirname = clsStaticData.getParamString("core-contextpath", "");
      if (dirname.length() == 0) {
        throw new Exception("The EverSuite parameter core-contextpath is not initialized");
      }
      dirname = dirname + File.separatorChar + "tmp";
    }
    File file = new File(dirname);
    dirname = file.getCanonicalPath();
    
    return dirname;
  }
  
  public static String getTempDirURL()
    throws Exception
  {
    setDirFromParam();
    
    String urlname = s_TmpDirURL;
    if ((urlname == null) || (urlname.length() == 0))
    {
      urlname = ((ServiceImpl)clsStaticData._serviceManager.getService("core")).getParamValue("core-contexturl", "");
      if (urlname.length() == 0) {
        throw new Exception("The EverSuite parameter core-contexturl is not initialized");
      }
      urlname = urlname + "/" + "tmp";
    }
    return urlname;
  }
  
  protected static void cleanupTempDir()
  {
    String dirname = "";
    try
    {
      if (clsStaticData._SecurityParams.mayWriteFSTmp())
      {
        dirname = getTempDirPath();
        File rootdir = new File(dirname);
        if (rootdir.exists()) {
          recurseCleanupDir(rootdir, new Date().getTime(), 1800000L);
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.warn("*** Could not clear the tmp directory '" + dirname + "' : " + e.getMessage(), null);
    }
  }
  
  private static synchronized void recurseCleanupDir(File dir, long actualtime, long lifetime)
    throws Exception
  {
    File[] fileslist = dir.listFiles();
    for (int i = 0; i < fileslist.length; i++)
    {
      File file = fileslist[i];
      if (file.isDirectory()) {
        recurseCleanupDir(file, actualtime, lifetime);
      }
      long filetime = file.lastModified();
      if (actualtime - filetime >= lifetime) {
        file.delete();
      }
    }
  }

}
