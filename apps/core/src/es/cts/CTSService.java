package es.cts;

import java.util.Arrays;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import es.cls.core.clsStaticData;
import es.cls.core.container.ParamContainer;
import es.cls.core.db.DBUtil;
import es.cls.core.deploy.ExportManager;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;

public class CTSService
  extends ServiceImpl
  implements Service
{
  public static final String PARAM_CTSTEMPLATESPATH = "ctsTemplatesPath";
  public static final String PARAM_CTSSCRIPTSPATH = "ctsScriptsPath";
  public static final String CTSERR_NOPARAMTEMPLATEPATH = "CTSErrNoParamTemplatePath";
  public static final String CTSERR_NOPARAMSCRIPTPATH = "CTSErrNoParamScriptPath";
  public static final String CTSERR_TABLEMISSING = "CTSErrTableMissing";
  
  public static ExecutorService mailExecutor = Executors.newFixedThreadPool(20);
  public static ExecutorService smsExecutor = Executors.newFixedThreadPool(20);
  
  public static CTSService getInstance()
  {
    return (CTSService)clsStaticData._serviceManager.getService("cts");
  }
  
  public static enum CATS
  {
    VIEW,  ADD,  UPDATE,  REMOVE;
    
    private CATS() {}
    
    public String toString()
    {
      return "CATS." + super.toString();
    }
  }
  
  public static enum REFS
  {
    VIEW,  ADD,  UPDATE,  REMOVE,  SHOWCORPUS,  TRAIN,  EVAL;
    
    private REFS() {}
    
    public String toString()
    {
      return "CATS.REFS." + super.toString();
    }
  }
  
  public static enum CATEGORIZE
  {
    CATEGORIZE;
    
    private CATEGORIZE() {}
    
    public String toString()
    {
      return super.toString();
    }
  }
  
  public CTSService()
  {
    super("cts");
    setRightManager(new GenericRightManager(clsStaticData.dPortalDBName, "cts", false));
  }
  
  public boolean isDeployed()
  {
    return true;
  }
  
  public boolean check()
  {
    boolean bOK = false;
    if (checkTables()) {
      bOK = true;
    }
    return bOK;
  }
  
  public boolean checkParams(ServiceImpl.CheckInfo checkinfo)
  {
    boolean bRet = true;
    ParamContainer.Param ppParam = null;
    
    clsStaticData.tra.debug("ES-CTS: Checking parameters ....");
    
    ppParam = getParam("ctsTemplatesPath");
    if (ppParam == null)
    {
      String errmsg = setError("CTSErrNoParamTemplatePath", new Object[0]);
      checkinfo.setParamErrorMsg("ctsTemplatesPath", "CTSErrNoParamTemplatePath", errmsg);
      clsStaticData.tra.error(errmsg);
      bRet = false;
    }
    ppParam = getParam("ctsScriptsPath");
    if (ppParam == null)
    {
      String errmsg = setError("CTSErrNoParamScriptPath", new Object[0]);
      checkinfo.setParamErrorMsg("ctsScriptsPath", "CTSErrNoParamScriptPath", errmsg);
      clsStaticData.tra.error(errmsg);
      bRet = false;
    }
    clsStaticData.tra.debug("ES-CTS: Parameters check " + (bRet ? "done" : "failed"));
    
    return bRet;
  }
  
  public boolean start()
  {
    return true;
  }
  
  public boolean stop()
  {
    return true;
  }
  
  public boolean checkTables()
  {
    boolean bRet = true;
    DBUtil dbSys = null;
    Vector<String> vTables = null;
    boolean bLing = false;
    boolean bCats = false;
    boolean bRefs = false;
    boolean bTemp = false;
    int iTbls = 4;
    
    clsStaticData.tra.debug("ES-CTS: Checking tables ....");
    try
    {
      dbSys = new DBUtil();
      vTables = dbSys.getDBTableList();
      if (vTables != null)
      {
        int iNb = vTables.size();
        for (int i = 0; (i < iNb) && (iTbls > 0); i++)
        {
          String sTbl = (String)vTables.get(i);
          if ((!bLing) && (sTbl.equalsIgnoreCase("CSLINGANALYZER")))
          {
            bLing = true;
            iTbls--;
          }
          if ((!bCats) && (sTbl.equalsIgnoreCase("CSCTSREFTYPE")))
          {
            bCats = true;
            iTbls--;
          }
          if ((!bRefs) && (sTbl.equalsIgnoreCase("CSCTSREF")))
          {
            bRefs = true;
            iTbls--;
          }
          if ((!bTemp) && (sTbl.equalsIgnoreCase("CSCTSCAT")))
          {
            bTemp = true;
            iTbls--;
          }
        }
      }
      if (iTbls > 0)
      {
        String missing_tables = "";
        if (!bLing) {
          missing_tables = missing_tables + " CSLINGANALYZER";
        }
        if (!bCats) {
          missing_tables = missing_tables + " CSCTSREFTYPE";
        }
        if (!bRefs) {
          missing_tables = missing_tables + " CSCTSREF";
        }
        if (!bTemp) {
          missing_tables = missing_tables + " CSCTSCAT";
        }
        String errmsg = setError("CTSErrTableMissing", new Object[] { missing_tables });
        clsStaticData.tra.error(errmsg);
        bRet = false;
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    finally
    {
      DBUtil.close(dbSys);
    }
    clsStaticData.tra.debug("ES-CTS: Tables check " + (bRet ? "done" : "failed"));
    
    return bRet;
  }
  
  public boolean deploy()
  {
    boolean bRet = true;
    

    deployParam("ctsTemplatesPath", "apps/cts/Templates");
    deployParam("ctsScriptsPath", "apps/cts/scripts");
    


    return bRet;
  }
  
  private void deployParam(String sName, String sValue)
  {
    ParamContainer.Param ppParam = null;
    
    ppParam = getParam(sName);
    if (ppParam == null)
    {
      clsStaticData.tra.warn("ES-CTS parameter \"" + sName + "\" missing: using default \"" + sValue + "\" (should be in file \"apps/cts/conf/param.xml\").");
      clsStaticData.setParamString(sName, sValue);
    }
  }
  
  public void setTableListProperties() {}
  
  public void deploySpecifiq(String strDir) {}
  
  public void exportSpecifiq(String strDir, ExportManager.ExportSolParams expSolParams) {}
  
  public List<String> getLoadFormRoots()
  {
    return Arrays.asList(new String[] { "/apps/" + getServiceName() + "/Templates", "/apps/" + getServiceName() + "/scripts" });
  }
}
