package es.cls.dms.dbo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.cls.DMSMail;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.mappings.AlertMe;
import es.cls.dms.dbo.mappings.FolderModifications;
import es.cls.doc.ESDocRevision;

public class FolderModificationDbObject extends DMSObject
{
     
     public FolderModificationDbObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public FolderModificationDbObject(String Id) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Id);
     }
     
     public class TABLE
     {
          public static final String DB_TABLE_NAME  = "DMS_FOLDER_MODIF";
          public static final String UNIQUE_KEY     = "DKEY";
          public static final String NODE_ID        = "NODE_ID";
          public static final String DOCUMENT_ID    = "DOCUMENT_ID";
          public static final String DOCUMENT_TABLE = "DOCUMENT_TABLE";
          public static final String ACTION         = "ACTION";
          public static final String USER_CODE      = "USER_CODE";
          public static final String SENT           = "SENT";
     }
     
     public class AlertOn
     {
          public static final String All    = "-1";
          public static final String Add    = "1";
          public static final String Modify = "2";
          public static final String Delete = "3";
          
     }
     
     @SuppressWarnings("deprecation")
     public static List<FolderModifications> GetModifications(AlertMe userAlert) throws Exception
     {
          String AlertUserCode = userAlert.getUserCode();
          String AlertWhenUser = userAlert.getAlertWhen();
          String AlertOnUser = userAlert.getAlertOn();
          List<FolderModifications> modifications = new ArrayList<FolderModifications>();
          ResultSet rsFolderModfs;
          DBUtil dbConx = null;
          try
          {
               
               dbConx = new DBUtil(getDMSDBName());
               
               /*
                * List<Field> vFieldsRS = new ArrayList<>(); vFieldsRS.add(new Field(TABLE.UNIQUE_KEY)); vFieldsRS.add(new Field(TABLE.NODE_ID)); vFieldsRS.add(new Field(TABLE.ACTION)); vFieldsRS.add(new Field(TABLE.DOCUMENT_ID)); vFieldsRS.add(new Field(TABLE.DOCUMENT_TABLE)); vFieldsRS.add(new Field(TABLE.SENT)); vFieldsRS.add(new Field(TABLE.USER_CODE)); vFieldsRS.add(new Field(ModificationStatusDbObject.TABLE.STATUS));
                * 
                * List<Field> vFieldsWhere = new ArrayList<>(); vFieldsWhere.add(new Field(TABLE.NODE_ID, userAlert.getNodeId(), Types.VARCHAR)); vFieldsWhere.add(new Field(TABLE.STATUS, "false", Types.VARCHAR));
                * 
                * 
                * rsFolderModfs = dbConx.execQueryPrepareStatement(TABLE.DB_TABLE_NAME, "SELECT * FROM DMS_FOLDER_MODIF FM,DMS_MODIFSTATUS MS WHERE MS.MODIF_ID = FM.DKEY AND FM.NODE_ID = ?" , vFieldsWhere);
                */
               
               String modificationQuery = "SELECT * FROM " + FolderModificationDbObject.TABLE.DB_TABLE_NAME + "   WHERE "
                         + FolderModificationDbObject.TABLE.DB_TABLE_NAME + "." + FolderModificationDbObject.TABLE.NODE_ID + " = '"
                         + userAlert.getNodeId() + "' AND " + FolderModificationDbObject.TABLE.DB_TABLE_NAME + "."
                         + FolderModificationDbObject.TABLE.UNIQUE_KEY + " NOT IN (SELECT " + ModificationStatusDbObject.TABLE.MODIF_ID + " FROM "
                         + ModificationStatusDbObject.TABLE.DB_TABLE_NAME + " WHERE " + ModificationStatusDbObject.TABLE.DB_TABLE_NAME + "."
                         + ModificationStatusDbObject.TABLE.USER_CODE + " = '" + userAlert.getUserCode() + "')";
               rsFolderModfs = dbConx.execQuery(modificationQuery);
               
               while (rsFolderModfs.next())
               {
                    modifications.add(intializeFromRS(rsFolderModfs));
               }
               rsFolderModfs.close();
          }
          catch (SQLException | ESException e)
          {
               e.printStackTrace();
          }
          finally
          {
               DBUtil.close(dbConx);
               
          }
          
          // filterModifications
          if (AlertOnUser.equals(AlertMe.AlertOn.All) && AlertWhenUser.equals(AlertMe.AlertWhen.AnyThing))
          {
               return modifications;
          }
          else
          {
               FolderModifications modif;
               switch (AlertWhenUser)
               {
                    case AlertMe.AlertWhen.SomeOneElse:
                         for (int i = 0; i < modifications.size(); i++)
                         {
                              modif = modifications.get(i);
                              if (AlertUserCode.equals(modif.getUserCode()))
                              {
                                   modifications.remove(i);
                              }
                              else
                              {
                                   if (!modif.getAction().equals(AlertOnUser))
                                        modifications.remove(i);
                              }
                         }
                         break;
                    case AlertMe.AlertWhen.SomeOneElseOnCreated:
                         
                         for (int i = 0; i < modifications.size(); i++)
                         {
                              modif = modifications.get(i);
                              if (AlertUserCode.equals(modif.getUserCode()))
                              {
                                   modifications.remove(i);
                              }
                              else
                              {
                                   if (!modif.getAction().equals(AlertOnUser))
                                        modifications.remove(i);
                                   else
                                   {
                                        DBObject documentRecord = new DBObject(modif.getDocumentTable() , modif.getDocumentId());
                                        List<ESDocRevision> revisions = documentRecord.getAttachedFiles()[0].getRevisions();
                                        ESDocRevision firstRevision = revisions.get(revisions.size() - 1);
                                        
                                        if (!firstRevision.getUser().equals(AlertUserCode))
                                        {
                                             modifications.remove(i);
                                        }
                                        
                                   }
                              }
                         }
                         break;
                    case AlertMe.AlertWhen.SomeOneElseOnModified:
                         for (int i = 0; i < modifications.size(); i++)
                         {
                              modif = modifications.get(i);
                              if (AlertUserCode.equals(modif.getUserCode()))
                              {
                                   modifications.remove(i);
                              }
                              else
                              {
                                   if (!modif.getAction().equals(AlertOnUser))
                                        modifications.remove(i);
                                   else
                                   {
                                        DBObject documentRecord = new DBObject(modif.getDocumentTable() , modif.getDocumentId());
                                        List<ESDocRevision> revisions = documentRecord.getAttachedFiles()[0].getRevisions();
                                        ESDocRevision firstRevision = revisions.get(0);
                                        
                                        if (!firstRevision.getUser().equals(AlertUserCode))
                                        {
                                             modifications.remove(i);
                                        }
                                        
                                   }
                              }
                         }
                         break;
                    case AlertMe.AlertWhen.Folder:
                         for (int i = 0; i < modifications.size(); i++)
                         {
                              modif = modifications.get(i);
                              if (AlertUserCode.equals(modif.getUserCode()))
                              {
                                   modifications.remove(i);
                              }
                              else
                              {
                                   if (!modif.getAction().equals(AlertOnUser))
                                        modifications.remove(i);
                              }
                         }
                         
                         break;
               }
               
               return modifications;
          }
          
     }
     
     private static FolderModifications intializeFromRS(ResultSet rsFolderModfs) throws SQLException
     {
          FolderModifications fModifcation = new FolderModifications();
          fModifcation.setAction(rsFolderModfs.getString(TABLE.ACTION));
          fModifcation.setDocumentId(rsFolderModfs.getString(TABLE.DOCUMENT_ID));
          fModifcation.setDocumentTable(rsFolderModfs.getString(TABLE.DOCUMENT_TABLE));
          fModifcation.setNodeId(rsFolderModfs.getString(TABLE.NODE_ID));
          fModifcation.setSent(rsFolderModfs.getString(TABLE.SENT));
          fModifcation.setUniqueKey(rsFolderModfs.getString(TABLE.UNIQUE_KEY));
          fModifcation.setUserCode(rsFolderModfs.getString(TABLE.USER_CODE));
          
          return fModifcation;
     }
     
     public static FolderModifications intializeFromDBobject(FolderModificationDbObject fmDBObject) throws SQLException
     {
          FolderModifications fModifcation = new FolderModifications();
          fModifcation.setAction(fmDBObject.getAction());
          fModifcation.setDocumentId(fmDBObject.getDocumentId());
          fModifcation.setDocumentId(fmDBObject.getDocumentTable());
          fModifcation.setNodeId(fmDBObject.getNodeId());
          fModifcation.setSent(fmDBObject.getSent());
          fModifcation.setUniqueKey(fmDBObject.getUniqueKey());
          fModifcation.setUserCode(fmDBObject.getUserCode());
          
          return fModifcation;
     }
     
     public String getSent()
     {
          return (String) this.getAttribute(TABLE.SENT);
     }
     
     public void setSent(String isSent)
     {
          this.setAttribute(TABLE.SENT , isSent);
          
     }
     
     public String getUserCode()
     {
          return (String) this.getAttribute(TABLE.USER_CODE);
     }
     
     public String getUniqueKey()
     {
          
          return (String) this.getAttribute(TABLE.UNIQUE_KEY);
     }
     
     public String getNodeId()
     {
          
          return (String) this.getAttribute(TABLE.NODE_ID);
     }
     
     public String getDocumentTable()
     {
          
          return (String) this.getAttribute(TABLE.DOCUMENT_TABLE);
     }
     
     public String getDocumentId()
     {
          
          return (String) this.getAttribute(TABLE.DOCUMENT_ID);
     }
     
     public String getAction()
     {
          
          return (String) this.getAttribute(TABLE.ACTION);
     }
     
     public static void createModification(String action, String nodeId, String doumentId, String tableName) throws Exception
     {
          String currUserCode = CurrentESSession.getUserCode();
          FolderModificationDbObject folderMDbObject = new FolderModificationDbObject();
          
          folderMDbObject.setAction(action);
          folderMDbObject.setDocumentId(doumentId);
          folderMDbObject.setDocumentTable(tableName);
          folderMDbObject.setNodeId(nodeId);
          folderMDbObject.setUserCode(currUserCode);
          
          folderMDbObject.save();
          AlertMe alert = AlertMeDbObject.getNodeFrequencey(nodeId , currUserCode);
          if (AlertMe.Frequency.Immediate.equals(alert.getFrequency()))
          {
               FolderModifications fModif = intializeFromDBobject(folderMDbObject);
               UserAPI userApi = new UserAPI(currUserCode);
               List<FolderModifications> modifications = new ArrayList<FolderModifications>();
               modifications.add(fModif);
               DMSMail.sendMailForAlert(modifications , currUserCode , userApi.getUser().getUserEMail() , alert);
          }
          
     }
     
     public void setDocumentId(String doumentId)
     {
          this.setAttribute(TABLE.DOCUMENT_ID , doumentId);
     }
     
     public void setDocumentTable(String doumentTable)
     {
          this.setAttribute(TABLE.DOCUMENT_TABLE , doumentTable);
     }
     
     public void setNodeId(String nodeId)
     {
          this.setAttribute(TABLE.NODE_ID , nodeId);
     }
     
     public void setUserCode(String userCode)
     {
          this.setAttribute(TABLE.USER_CODE , userCode);
     }
     
     public void setAction(String action)
     {
          this.setAttribute(TABLE.ACTION , action);
     }
     
     public static void markSent(List<FolderModifications> modifications, String user) throws Exception
     {
          ModificationStatusDbObject MDbObject = null;
          for (FolderModifications modification : modifications)
          {
               MDbObject = new ModificationStatusDbObject();
               
               MDbObject.setModifID(modification.getUniqueKey());
               MDbObject.setStatus(ModificationStatusDbObject.Status.Sent);
               MDbObject.setUserCode(modification.getUserCode());
               
               MDbObject.save();
          }
          
     }
     
}
