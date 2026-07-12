/**
 * 
 */
package es.cls.dms.dbo;

/**
 * @author ara
 *
 */
public class DmsDocumentView extends DMSObject {
    
    public DmsDocumentView() throws Exception
    {
         super(TABLE.TABLE_NAME);
    }
    
    public DmsDocumentView(String Dkey) throws Exception
    {
         super(TABLE.TABLE_NAME , Dkey);
    }
    
    public static class TABLE
    {
         public static final String TABLE_NAME  = "DMS_ATTACHMENT_CS";
         public static final String DKEY        = "DKEY";
         public static final String FILE_NAME        = "FILE_NAME";
         public static final String NAME = "NAME";
         public static final String OBJ_DBNAME    = "OBJ_DBNAME";
         public static final String OBJ_TABLENAME  = "OBJ_TABLENAME";
         public static final String OBJ_DKEY  = "OBJ_DKEY";
         public static final String NODE_ID   = "NODE_ID";
         public static final String USERCREAT        = "USERCREAT";
         public static final String DATECREAT        = "DATECREAT";
         public static final String DATEMODIF        = "DATEMODIF";
         public static final String NUMORDER        = "NUMORDER";
         public static final String CONTENT_TYPE_TABLEID        = "CONTENT_TYPE_TABLEID";
         public static final String CONTENT_TYPE_RECORDKEY        = "CONTENT_TYPE_RECORDKEY";
         public static final String ATTACHMENT_TABLEID        = "ATTACHMENT_TABLEID";
         public static final String ATTACHMENT_RECORDKEY        = "ATTACHMENT_RECORDKEY";
         public static final String HDS_DATALST_KEY        = "HDS_DATALST_KEY";
         public static final String VERSION_MAJ        = "VERSION_MAJ";
         public static final String VERSION_MIN        = "VERSION_MIN";
         public static final String CURRENT_VERSION        = "CURRENT_VERSION";
         public static final String FIRST_VERSION        = "FIRST_VERSION";
         public static final String LOCKED_BY        = "LOCKED_BY";
         public static final String CHKIN_METADATA        = "CHKIN_METADATA";
         public static final String CHKOUT_METADATA        = "CHKOUT_METADATA";
         public static final String MODIFIED_BY        = "MODIFIED_BY";
    }
    
    public String getDkey()
    {
         return (String) this.getAttribute(TABLE.DKEY);
    }
    
    public String getFileName()
    {
         return (String) this.getAttribute(TABLE.FILE_NAME);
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
    
    public String getContentTypeTableId()
    {
         return (String) this.getAttribute(TABLE.CONTENT_TYPE_TABLEID);
    }    
    
    public String getContentTypeRecordKey()
    {
         return (String) this.getAttribute(TABLE.CONTENT_TYPE_RECORDKEY);
    }  
    
    public String getAttachmentTableId()
    {
         return (String) this.getAttribute(TABLE.ATTACHMENT_TABLEID);
    }    
    
    public String getAttachmentRecordKey()
    {
         return (String) this.getAttribute(TABLE.ATTACHMENT_RECORDKEY);
    }     
    
    public String getHdsDatalstKey()
    {
         return (String) this.getAttribute(TABLE.HDS_DATALST_KEY);
    }  
    
    public String getVersionMaj()
    {
         return (String) this.getAttribute(TABLE.VERSION_MAJ);
    }   
    
    public String getVersionMin()
    {
         return (String) this.getAttribute(TABLE.VERSION_MIN);
    }     
    
    public String getCurrentVersion()
    {
         return (String) this.getAttribute(TABLE.CURRENT_VERSION);
    }
    
    public String getFirstVersion()
    {
         return (String) this.getAttribute(TABLE.FIRST_VERSION);
    }
    
    public String getLockedBy()
    {
         return (String) this.getAttribute(TABLE.LOCKED_BY);
    }    
    
    public String getCheckInData()
    {
         return (String) this.getAttribute(TABLE.CHKIN_METADATA);
    }
    
    public String getCheckOutData()
    {
         return (String) this.getAttribute(TABLE.CHKOUT_METADATA);
    }
    
    public String getModifiedBy()
    {
         return (String) this.getAttribute(TABLE.MODIFIED_BY);
    }    
    //-----
    
    public void setDKEY(String dkey)
    {
         this.setAttribute(TABLE.DKEY , dkey);
    }
    
    public void setFileName(String fileName)
    {
         this.setAttribute(TABLE.FILE_NAME , fileName);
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
    
    public void setContentTypeTableId(String contentTypeTableId)
    {
         this.setAttribute(TABLE.CONTENT_TYPE_TABLEID, contentTypeTableId);
    }
    
    public void setContentTypeRecordKey(String contentTypeRecordKey)
    {
         this.setAttribute(TABLE.CONTENT_TYPE_RECORDKEY, contentTypeRecordKey);
    }    
    
    public void getAttachmentTableId(String attachmentTableId)
    {
         this.setAttribute(TABLE.ATTACHMENT_TABLEID, attachmentTableId);
    }    
    
    public void setAttachmentRecordKey(String attachmentRecordKey)
    {
         this.setAttribute(TABLE.ATTACHMENT_RECORDKEY, attachmentRecordKey);
    }  
    
    public void setHdsDatalstKey(String hdsDatalstKey)
    {
         this.setAttribute(TABLE.HDS_DATALST_KEY, hdsDatalstKey);
    }
    
    public void setVersionMaj(String versionMaj)
    {
         this.setAttribute(TABLE.VERSION_MAJ, versionMaj);
    }
    
    public void setCurrentVersion(String currentVersion)
    {
         this.setAttribute(TABLE.CURRENT_VERSION, currentVersion);
    }   
    
    public void setFirstVersion(String firstVersion)
    {
         this.setAttribute(TABLE.FIRST_VERSION, firstVersion);
    }      
    
    public void setLockedBy(String lockedBy)
    {
         this.setAttribute(TABLE.LOCKED_BY, lockedBy);
    }
    
    public void setCheckInData(String checkInData)
    {
    	this.setAttribute(TABLE.CHKIN_METADATA, checkInData);
    }
    
    public void setCheckOutData(String checkOutData)
    {
         this.setAttribute(TABLE.CHKOUT_METADATA, checkOutData);
    }
    
    public void setModifiedBy(String modifiedBy)
    {
         this.setAttribute(TABLE.MODIFIED_BY, modifiedBy);
    }        
}
