/*
 * Created on 8 juil. 2011
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.admin;

import java.util.Hashtable;
import java.util.Map;
import java.util.Properties;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.sis.FTFactory;
import es.cls.sis.FTPar;
import es.cls.sis.SisService;

public class IndexManager {
    
    public void addIndex(String coreName) throws Exception {
        String indexName = coreName;
        String path = "core:" + coreName;
        addIndex(indexName, path);
    }
    
    public void addIndex(String indexName, String path) throws Exception {
        SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS);
        FTPar ftPar = serv.getFTFactory().getFTPar();
        if (ftPar.getIndexPath(indexName).length() > 0) {
            throw new Exception("Index [" + indexName + "] already exists");
        }
        
        DBUtil db = null;
        try {
            db = new DBUtil();
            Hashtable<String, Object> fields = new Hashtable<String, Object>();
            HashtableParams params = new HashtableParams();
            fields.put("CSFTPAR.FP_INDEX_NAME", indexName);
            fields.put("CSFTPAR.FP_INDEX_PATH", path);
            fields.put("CSFTPAR.FP_DATAFLOW", "Type=lem\nCase=lower");
            fields.put("CSFTPAR.FP_ANALYZER", "es.cls.sis.analysis.ESmlAnalyzer");
            db.updateRecord(params, fields, "CSFTPAR");
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
            ftPar.load(true);
        }
    }
    
    public void removeIndex(String coreName) throws Exception {
        DataSource ds = new DataSource();
        ds.removeCoreSources(coreName);
        
        FTFactory fact = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
        fact.getFTPar().delete(coreName);
        fact.reload();
    }
    
    /*
    public void saveProperties(String coreName, Properties props) throws Exception {
        SisService sisServ = (SisService) clsStaticData.getService(serviceList.strSis);
        FTFactory ft = sisServ.getFTFactory();
        FTPar par = ft.getFTPar();
        String indexName = par.getIndexNameByPath("core:" + coreName);
        DBUtil db = null;
        try {
            db = new DBUtil();
            String sql = "Update CSFTPAR set FP_DATAFLOW = '" + getProperties(props) + "' Where FP_INDEX_NAME = '" + indexName + "'";
            db.executeUpdate(sql);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
            SisService serv = (SisService) clsStaticData._serviceManager.getService(serviceList.strSis);
            serv.getFTFactory().getFTPar().load(true);
        }
    }
    */
    
    public void saveFTParEntry(String coreName, Properties props, String periodType, String searchPeriods, String relIndexes) throws Exception {
        FTPar ftPar = ((SisService) clsStaticData.getService(serviceList.STR_SIS)).getFTFactory().getFTPar();
        String indexName = ftPar.getIndexNameByPath("core:" + coreName);
        DBUtil db = null;
        try {
            db = new DBUtil();
            String key = ftPar.getFieldValue(indexName, "FP_DKEY");
            Hashtable<String, Object> ht = new Hashtable<>();
            ht.put("#ukvalue#", key);
            ht.put("CSFTPAR.FP_DATAFLOW", getProperties(props));
            ht.put("CSFTPAR.FP_PERIOD", periodType);
            ht.put("CSFTPAR.FP_SEARCH_PERIODS", searchPeriods);
            ht.put("CSFTPAR.FP_INDEX_LIST", relIndexes);
            db.updateRecord(new HashtableParams(), ht, "CSFTPAR");
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
            ftPar.load(true);
        }

    }
    
    private String getProperties(Properties props) {
        StringBuffer sbf = new StringBuffer(64);
        for (Map.Entry<Object, Object> entry : props.entrySet()) {
            if (sbf.length() > 0) {
                sbf.append("\n");
            }
            sbf.append(entry.getKey() + "=" + entry.getValue());
        }
        return sbf.toString();
    }
    
}
