/**
 * 
 */
package es.cls.dms.dbo;

import java.util.HashMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;

/**
 * @author ara
 *
 */
/**
 * @author ara
 *
 */
public class DmsRecordView extends DMSObject {
    
    public DmsRecordView() throws Exception
    {
         super(TABLE.TABLE_NAME);
    }
    
    public DmsRecordView(String Dkey) throws Exception
    {
         super(TABLE.TABLE_NAME , Dkey);
    }
    
    public static class TABLE
    {
         public static final String TABLE_NAME  = "DMS_RECORD_CS";
         public static final String DKEY        = "DKEY";
         public static final String NAME = "NAME";
         public static final String OBJ_DBNAME    = "OBJ_DBNAME";
         public static final String OBJ_TABLENAME  = "OBJ_TABLENAME";
         public static final String OBJ_DKEY  = "OBJ_DKEY";
         public static final String NODE_ID   = "NODE_ID";
         public static final String USERCREAT        = "USERCREAT";
         public static final String DATECREAT        = "DATECREAT";
         public static final String DATEMODIF        = "DATEMODIF";
         public static final String NUMORDER        = "NUMORDER";
        public static final String CHKIN_METADATA        = "CHKIN_METADATA";
         public static final String CHKOUT_METADATA        = "CHKOUT_METADATA";
         public static final String DMS_TYPE        = "DMS_TYPE";
    }
    
    public String getDkey()
    {
         return (String) this.getAttribute(TABLE.DKEY);
    }
    
    public String getName()
    {
         return (String) this.getAttribute(TABLE.NAME);
    }
    
    public String getObjDbName()
    {
         return (String) this.getAttribute(TABLE.OBJ_DBNAME);
    }
    
    public String getObjTableName()
    {
         return (String) this.getAttribute(TABLE.OBJ_TABLENAME);
    } 
    
    public String getObjDkey()
    {
         return (String) this.getAttribute(TABLE.OBJ_DKEY);
    }     
    
    public String getNodeId()
    {
         return (String) this.getAttribute(TABLE.NODE_ID);
    }     
    
    public String getUserCreated()
    {
         return (String) this.getAttribute(TABLE.USERCREAT);
    }     

    public String getDateCreated()
    {
         return (String) this.getAttribute(TABLE.DATECREAT);
    }
    
    public String getDateModif()
    {
         return (String) this.getAttribute(TABLE.DATEMODIF);
    }
    
    public String getNumOrder()
    {
         return (String) this.getAttribute(TABLE.NUMORDER);
    } 
    
    public String getCheckInData()
    {
         return (String) this.getAttribute(TABLE.CHKIN_METADATA);
    }
    
    public String getCheckOutData()
    {
         return (String) this.getAttribute(TABLE.CHKOUT_METADATA);
    }
    //-----
    
    public void setDKEY(String dkey)
    {
         this.setAttribute(TABLE.DKEY , dkey);
    }
    
    public void setName(String name)
    {
         this.setAttribute(TABLE.NAME , name);
    }

    public void setObjDbName(String dbName)
    {
         this.setAttribute(TABLE.OBJ_DBNAME , dbName);
    }
    
    public void setObjTableName(String tableName)
    {
         this.setAttribute(TABLE.OBJ_TABLENAME, tableName);
    }
    
    public void setObjDkey(String objDkey)
    {
         this.setAttribute(TABLE.OBJ_DKEY, objDkey);
    }    
    
    public void setNodeId(String nodeId)
    {
         this.setAttribute(TABLE.NODE_ID, nodeId);
    }
    
    public void setUserCreated(String userCreated)
    {
         this.setAttribute(TABLE.USERCREAT, userCreated);
    }
    
    public void setDateCreated(String dateCreated)
    {
         this.setAttribute(TABLE.DATECREAT, dateCreated);
    }
    
    public void setNumOrder(String numOrder)
    {
         this.setAttribute(TABLE.NUMORDER, numOrder);
    }
    
    public void setCheckInData(String checkInData)
    {
    	this.setAttribute(TABLE.CHKIN_METADATA, checkInData);
    }
    
    public void setCheckOutData(String checkOutData)
    {
         this.setAttribute(TABLE.CHKOUT_METADATA, checkOutData);
    }
    
    public JSONObject getJson() throws Exception
    {
         JSONObject json = new JSONObject();
         
         for (String field : this.getTDesc().getSearchFields())
         {
        	 
              String value = getStringAttribute(field , "");
              
              String strControl = this.getTDesc().getFieldProp(field, "control");
              
              String strNewValue = StringUtils.EMPTY;
              
              if (strControl.startsWith("link"))
              {
                  strNewValue = clsStaticData.getInstance().getKeyValues(this.getTDesc() , field , value , CurrentESSession.getPreferedUserLanguage() , new HashMap<String, String>() ,
                          false , true);
                  System.out.println(strNewValue);
                  json.put(field+"_lbl" , value);
              }
              
              json.put(field , value);
         }
         return json;
    }    
}