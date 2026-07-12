/*
 * Created on 13 janv. 2012
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.io.File;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;

public class ResourceManager {
    
    /**
     * Get File object using the relative file path  
     * @param filePath   Relative file path (relative to the webapp)
     * @param writeMode  If true, the File object is returned even if the file doesn't exist
     * @return The File object
     */
    public static File getFile(String filePath, boolean writeMode) {
        String workspace = clsStaticData.getParamString(clsStaticData.SDPARAM_CORE_ES_WORKSPACE).replace('\\', '/');
        String pathPrefix = workspace.length() > 0 ? workspace : clsStaticData.getContextPath();
        File file = new File(pathPrefix + "/" + filePath);
        if (!file.exists() && pathPrefix.equals(workspace) && !writeMode) {
            file = new File(clsStaticData.getContextPath() + "/" + filePath);
        }
        if (writeMode) {
            File parent = file.getParentFile();
            if (!parent.exists()) {
                parent.mkdirs();
            }
        }
        return file;
    }
    
    /**
     * Get File object for read use
     * @param filePath   Relative file path (relative to the webapp)
     * @return The File object
     */
    public static File getFile(String filePath) {
        return getFile(filePath, false);
    }
    
    /**
     * Get the file full path using the relative file path  
     * @param filePath   Relative file path (relative to the webapp)
     * @param writeMode  If true, the file full path is returned even if the file doesn't exist
     * @return The full path string
     */
    public static String getFullPath(String filePath, boolean writeMode) {
        return getFile(filePath, writeMode).getAbsolutePath();
    }
    
    /**
     * Get the file full path using the relative file path  
     * @param filePath   Relative file path (relative to the webapp)
     * @return The full path string
     */
    public static String getFullPath(String filePath) {
        return getFile(filePath).getAbsolutePath();
    }

    /**
     * Save the content into the CSFORMS table
     * @param filePath      The file path
     * @param fileContent   The file content
     * @param applic        The application code
     */
    public static void saveToDB(String filePath, String fileContent, String applic) {
        filePath = filePath.replaceAll("//", "/");
        DBUtil db = null;
        try {
            db = new DBUtil();
            String table = "CSFORMS";
            List<DBUtil.Field> vFields = new ArrayList<DBUtil.Field>();
            vFields.add(new DBUtil.Field("FORMNAME", filePath));
            String sql = "Select DKEY From " + table + " Where FORMNAME = ?";
            String key = db.getFirstString(table, sql, vFields);
            
            Hashtable<String, Object> ht = new Hashtable<>();
            if (key != null && key.length() > 0) {
                ht.put("#ukvalue#", key);
            }
            ht.put(table + ".FORMNAME", filePath);
            ht.put(table + ".DESCRIPTION", filePath);
            ht.put(table + ".FORMTYPE", filePath.toLowerCase().endsWith(".js") ? "script" : "template");
            ht.put(table + ".CONTENT", fileContent);
            ht.put(table + ".APPLIC", applic);
            db.updateRecord(new HashtableParams(), ht, table);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }
    
    public static String getFromDB(String filePath) {
        filePath = filePath.replaceAll("//", "/");
        String content = null;
        DBUtil db = null;
        try {
            db = new DBUtil();
            List<DBUtil.Field> vFields = new ArrayList<DBUtil.Field>();
            vFields.add(new DBUtil.Field("FORMNAME", filePath));
            String sql = "Select CONTENT From CSFORMS Where FORMNAME = ?";
            content = db.getFirstString("CSFORMS", sql, vFields);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
        return content;
    }
    
    public static void deleteFromDB(String filePath) {
        filePath = filePath.replaceAll("//", "/");
        DBUtil db = null;
        try {
            db = new DBUtil();
            String sql = "Delete From CSFORMS Where FORMNAME = '" + filePath + "'";
            db.execModify(sql);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.close(db);
        }
    }

}
