/**
 * 
 */
package es.cls.dms.dbo;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;import org.omg.IOP.TAG_JAVA_CODEBASE;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.hds.hdsTools;
import es.cls.uri.driver.ESPRF;

/**
 * @author ara
 *
 */
public class AuditTrailDbObject extends DMSObject {
    public static class TABLE
    {
         public static final String DKEY                   	= "DKEY";                  // TODO Must be DEFINED FROM TABLE DESC (OFFLINE MAP)
         public static final String TABLE_NAME             	= "DMS_AUDITTRAIL";
         public static final String ACTION_NAME   		   	= "ACTION_NAME";
         public static final String ACTION_DATE 		   	= "ACTION_DATE";
         public static final String ACTION_ROLE     		= "ACTION_ROLE";
         public static final String ACTION_USER   			= "ACTION_USER";
         public static final String CTTYPE_ID        		= "CTTYPE_ID";
         
         public static final String FOLDER_ID            	= "FOLDER_ID";
         public static final String REC_URI            		= "REC_URI";
         public static final String ATT_URI        			= "ATT_URI";
         public static final String ACTOR_ID          		= "ACTOR_ID";
         
         public static final String ACTOR_TYPE              = "ACTOR_TYPE";
         public static final String PERM_ID              	= "PERM_ID";
         public static final String REC_URI2             	= "REC_URI2";
         public static final String ATT_URI2              	= "ATT_URI2";
         public static final String FOLDER_ID2              = "FOLDER_ID2";
         public static final String MODULE                  = "MODULE";
    }
    
    /*
     * public class DEFAULT_VALUES { public static final String DEFAULT_VERSION_MAJ = 0; public static final String DEFAULT_VERSION_MIN = 0; public static final String DEFAULT_CURRENT_VERSION = true; public static final String DEFAULT_FIRST_VERSION ="VERSION_MAJ"; }
     */
    
    public AuditTrailDbObject() throws Exception
    {
         super(TABLE.TABLE_NAME);
    }
    
    public AuditTrailDbObject(String Dkey) throws Exception
    {
         super(TABLE.TABLE_NAME , Dkey);
    }
    public AuditTrailDbObject(String tableName , String Dkey) throws Exception
    {
         super(tableName , Dkey);
       
    }
    
    public String getMODULE()
    {
         return this.getStringAttribute(TABLE.MODULE , "");
    }
    
    public String getACTION_NAME()
    {
    	return this.getStringAttribute(TABLE.ACTION_NAME , "");
    }
    
    public String getACTION_DATE()
    {
         return this.getStringAttribute(TABLE.ACTION_DATE , "");
    }
    
    public String getACTION_ROLE()
    {
         return this.getStringAttribute(TABLE.ACTION_ROLE , "");
    }
    
    public String getACTION_USER()
    {
         return this.getStringAttribute(TABLE.ACTION_USER, "");
    }
    
    public String getCTTYPE_ID()
    {
         return this.getStringAttribute(TABLE.CTTYPE_ID , "");
    }
    
    public String getFOLDER_ID()
    {
         return this.getStringAttribute(TABLE.FOLDER_ID , "");
    }
        
    public String getREC_URI()
    {
         return this.getStringAttribute(TABLE.REC_URI , "");
    }

    public String getATT_URI()
    {
         return this.getStringAttribute(TABLE.ATT_URI , "");
    }
    
    public String getACTOR_ID()
    {
         return this.getStringAttribute(TABLE.ACTOR_ID , "");
    }
    
    public String getACTOR_TYPE()
    {
         return this.getStringAttribute(TABLE.ACTOR_TYPE , "");
    }
    
    public String getPERM_ID()
    {
         return this.getStringAttribute(TABLE.PERM_ID , "");
    }
    
    public String getREC_URI2()
    {
         return this.getStringAttribute(TABLE.REC_URI2 , "");
    }
    
    public String getATT_URI2()
    {
         return this.getStringAttribute(TABLE.ATT_URI2 , "");
    }
    
    public String getFOLDER_ID2()
    {
         return this.getStringAttribute(TABLE.FOLDER_ID2 , "");
    }
    
    public void setMODULE(String MODULE)
    {
         this.setAttribute(TABLE.MODULE, MODULE);
    }
    
    public void setACTION_NAME(String ACTION_NAME)
    {
    	this.setAttribute(TABLE.ACTION_NAME , ACTION_NAME);
    }
    
    public void setACTION_DATE(String ACTION_DATE)
    {
         this.setAttribute(TABLE.ACTION_DATE , ACTION_DATE);
    }
    
    public void setACTION_ROLE(String ACTION_ROLE)
    {
         this.setAttribute(TABLE.ACTION_ROLE , ACTION_ROLE);
    }
    
    public void setACTION_USER(String ACTION_USER)
    {
         this.setAttribute(TABLE.ACTION_USER , ACTION_USER);
    }
    
    public void setCTTYPE_ID(String CTTYPE_ID)
    {
         this.setAttribute(TABLE.CTTYPE_ID , CTTYPE_ID);
    }    
    
    public void setFOLDER_ID(String FOLDER_ID)
    {
         this.setAttribute(TABLE.FOLDER_ID , FOLDER_ID);
    }
        
    public void setREC_URI(String REC_URI)
    {
         this.setAttribute(TABLE.REC_URI , REC_URI);
    }

    public void setATT_URI(String ATT_URI)
    {
         this.setAttribute(TABLE.ATT_URI , ATT_URI);
    }
    
    public void setACTOR_ID(String ACTOR_ID)
    {
         this.setAttribute(TABLE.ACTOR_ID , ACTOR_ID);
    }
    
    public void setACTOR_TYPE(String ACTOR_TYPE)
    {
         this.setAttribute(TABLE.ACTOR_TYPE , ACTOR_TYPE);
    }
    
    public void setPERM_ID(String PERM_ID)
    {
         this.setAttribute(TABLE.PERM_ID , PERM_ID);
    }
    
    public void setREC_URI2(String REC_URI2)
    {
         this.setAttribute(TABLE.REC_URI2 , REC_URI2);
    }
    
    public void setATT_URI2(String ATT_URI2)
    {
         this.setAttribute(TABLE.ATT_URI2 , ATT_URI2);
    }
    
    public void setFOLDER_ID2(String FOLDER_ID2)
    {
         this.setAttribute(TABLE.FOLDER_ID2 , FOLDER_ID2);
    }
    
	public static void saveFolderTrail(String actionName, String folderId, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}
    
	public static void savePermissionTrail(String actionName, String folderId, String actionType, String actionId, String permId, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setACTOR_TYPE(actionType);
			auditTrailDbObject.setACTOR_ID(actionId);
			auditTrailDbObject.setPERM_ID(permId);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}

	public static void saveContentTypeTrail(String actionName, String folderId, String contentTypeId, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setCTTYPE_ID(contentTypeId);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}
    	
	public static void saveRecordActionsTrail(String actionName, String folderId, String recordUri, String attachUri, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setREC_URI(recordUri);
			auditTrailDbObject.setATT_URI(attachUri);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}
	
	public static void saveViewerActionsTrail(String actionName, String folderId, String recordUri, String attachUri, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setREC_URI(recordUri);
			auditTrailDbObject.setATT_URI(attachUri);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}
	
	public static void saveWebServiceTrail(String actionName, String folderId, String recordUri, String attachUri, DMSModifyFcts modify, String module) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setREC_URI(recordUri);
			auditTrailDbObject.setATT_URI(attachUri);
			auditTrailDbObject.setMODULE(module);
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}

	public static void transferTrail(String actionName, String folderId, String recordUri, String attachUri, String newFolderId, String newRecordURI, String newAttachURI, DMSModifyFcts modify) {
		try {
			AuditTrailDbObject auditTrailDbObject = new AuditTrailDbObject();
			auditTrailDbObject.setACTION_NAME(actionName);
			auditTrailDbObject.setFOLDER_ID(folderId);
			auditTrailDbObject.setREC_URI(recordUri);
			auditTrailDbObject.setATT_URI(attachUri);
			auditTrailDbObject.setFOLDER_ID2(newFolderId);
			auditTrailDbObject.setREC_URI2(newRecordURI);
			auditTrailDbObject.setATT_URI2(newAttachURI	);
			
			if (modify != null)
				auditTrailDbObject.save(modify);
			else
				auditTrailDbObject.save();
		} catch (Exception ex) {
			clsStaticData.tra.error(ex.getMessage(), ex);
		}
	}	
	
	public static String getProfileUri(String hdsdatalstId, DMSModifyFcts modify)
	{
		DBObject tmp;
		String profileUri = StringUtils.EMPTY;
		try {
			if(modify!= null)
			{
			tmp = HdsDataListDbObject.getObject(HdsDataListDbObject.getDMSDBName(), hdsTools.T_HDSDATALST.TableName, hdsdatalstId, modify);
			
			}
			else
			{
			tmp = new HdsDataListDbObject(hdsdatalstId);
			}
			
			if (tmp.exists()) {
				profileUri = getProfileUri(tmp.getDBName(), tmp.getTableName(), tmp.getID());
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}		
		return profileUri;
	}
	
	public static String getProfileUri(String dbName, String profileCode, String code)
	{
		return ESPRF.toURI(dbName, profileCode, code);
	}	
}