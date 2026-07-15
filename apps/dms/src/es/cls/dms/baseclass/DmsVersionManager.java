package es.cls.dms.baseclass;


import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import es.cls.DMSGetData;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRevision;

public class DmsVersionManager
{
     
    /**
    *  restore version 
    * @param fileId
    * @param revId
    * @return
    * @throws Exception
    */
   public long restoreDocRevisionFromNode(String fileId, String revId) throws Exception
    {
         List<ESDocRevision> revisions = null;
         
         long validate = 0;
         String  version;
         
         try
         {
              
              revisions = null;
                            
              revisions = new DmsContentTypeManager().getDocRevisionList(fileId , "ALL", null);

              
              for (ESDocRevision revision: revisions)
              {
                   
                   version = revision.getId();
                   if (version.equalsIgnoreCase(revId))
                   {
                        
                   }
                   
              }
              validate = 1;
         }
         catch (Exception e)
         {
              validate = 0;
              throw new DMSException(DMS_ERROR.DELETE_ERROR , e);
         }
         
         return validate;
    }
    
   /**
   * delete single node revision from node 
   * @param recId
   * @param revId
   * @param connectorContentTypeDKEY
   * @return
   * @throws Exception
   */
  public long deleteDocRevisionFromNode(String recId, String revId, String connectorContentTypeDKEY) throws Exception
   {
        ArrayList<ArrayList<String>> arrerr = null;
        DMSModifyFcts modify = null;
        long lBegin , validate;
        String version;
        
        List<ESDocRevision> revisions = null;
        try
        {
             
             validate = 0;
             lBegin = System.currentTimeMillis();
             arrerr = new ArrayList<ArrayList<String>>();
             modify = new DMSModifyFcts(arrerr);
                          
             revisions = new DmsContentTypeManager().getDocRevisionList(recId , "ALL", modify);
             
             for (int i = 0; i < revisions.size(); i++)
             {
                  version = revisions.get(i).getId();
                  
                  // if (docApi.getRight(ESDocRevisionRights.RIGHT_DELETE))
                  if (version.equalsIgnoreCase(revId))
                  {
                       revisions.get(i).delete(true); // mka(67564)                       
                  }
                  
             }
             modify.commitDBUtilPool();
             long lEnd = System.currentTimeMillis();
             modify.doJobOnCommit(lEnd - lBegin);
             validate = 1;
             
        }
        catch (Exception e)
        {
             validate = 0;
             modify.rollBackDBUtilPool();
             throw new DMSException(DMS_ERROR.DELETE_ERROR , e);
        }
        finally
        {
             modify.close();
        }
        return validate;
   }   
  
  /**
  * delete minor revisions from node 
  * @param recId
  * @param userCode
  * @return
  * @throws Exception
  */
 public int deleteMinorDocRevisionsFromNode(String recId, String userCode) throws Exception
  {
       int validate = -1;
       
       List<ESDocRevision> revisions = null;
       
       
       try
       {
            
            validate = 0;
                        
            revisions = new DmsContentTypeManager().getDocRevisionList(recId , "MIN", null);
            if (revisions.size() > 0)
            {
                 
                 for (ESDocRevision revision : revisions)
                 {
                      if (!revision.isLatest())
                      {
                           revision.delete(true);
                      }
                 }
                 
                 validate = 1;
            }
            
       }
       catch (Exception e)
       {
            validate = 0;
            throw new DMSException(DMS_ERROR.DELETE_ERROR , e);
       }
       
       return validate;
  }
 
 /**
 * View Version properties 
 * @param recId
 * @param versionId
 * @return
 * @throws Exception
 */
public JSONObject getViewVersionProperties(String recId, String versionId) throws Exception
 {
      JSONObject jo = new JSONObject();
      
      String tblName = recId.split(DMSGetData.recordSeparator)[0];
      recId = recId.split(DMSGetData.recordSeparator)[1];
      
      String uri = ManagerUtils.getFirstDocURI(DMSService.DBName , tblName , recId , StringUtils.EMPTY);
      
      ESDocAPI esDoc = new ESDocAPI(uri);
      Vector<ESDocRevision> revisions3 = (Vector<ESDocRevision>) esDoc.getRevisions();
      
      for (int i = 0; i < revisions3.size(); i++)
      {
           String version = esDoc.getRevisions().get(i).getId();
           if (version.equalsIgnoreCase(versionId))
           {
                if (revisions3.get(i).isLatest() == false)
                {
                     jo.put("d" , "2");
                }
                else if (revisions3.get(i).isLatest() == true)
                {
                     jo.put("d" , "0");
                }
                else
                     jo.put("d" , "1");
                break;
           }
      }
      return jo;
 }
 
 /**
 * Delete all document revisions 
 * @param recId
 * @return
 * @throws Exception
 */
public int deleteAllDocRevisionsFromNode(String recId ,DMSModifyFcts modify) throws Exception
 {
      ArrayList<ArrayList<String>> arrerr = null;
      
      int validate = -1;
      boolean autoCommit = false;
      
      List<ESDocRevision> revisions = null;
      try
      {
           
           validate = 0;
           
           long lBegin = System.currentTimeMillis();
           arrerr = new ArrayList<ArrayList<String>>();
           if(modify == null)
           {
        	   autoCommit = true;
        	   modify = new DMSModifyFcts(arrerr);
           }
        	   
           revisions = new DmsContentTypeManager().getDocRevisionList(recId , "MAJ", modify);
           if (revisions.size() > 0)
           {
                
                for (ESDocRevision revision : revisions)
                {
                	
                     if (!revision.isLatest())
                     {
                          if(autoCommit)
                          {
                        	  revision.delete(true); // mka(67564)  
                          }                          
                     }
                }
                if(autoCommit)
                {
                    modify.commitDBUtilPool();
                    long lEnd = System.currentTimeMillis();
                    modify.doJobOnCommit(lEnd - lBegin);                	
                }

                validate = 1;
           }
      }
      catch (Exception e)
      {
           validate = 0;
     	  if(autoCommit)
          {
     		 modify.rollBackDBUtilPool();  
          }
           throw new DMSException(DMS_ERROR.DELETE_ERROR , e);
      }
      finally
      {
    	  if(autoCommit)
          {
              modify.close();    		  
          }

      }
      
      return validate;
 }
    
}
