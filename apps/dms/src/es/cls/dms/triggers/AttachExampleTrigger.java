package es.cls.dms.triggers;

import java.util.concurrent.ConcurrentHashMap;

import es.cls.core.db.trigger.ITriggerDocument;
import es.cls.core.db.trigger.TriggerCommonDocument;
import es.cls.dms.baseclass.DmsRuleManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsRuleDBObject;
import es.cls.dms.utils.DmsDocumentUtils;
import es.cls.doc.ESDocRevision;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;

public class AttachExampleTrigger extends TriggerCommonDocument implements ITriggerDocument
{
     ConcurrentHashMap<String, DmsContentTypeObject> dmsProfileContent;
     
     public AttachExampleTrigger(String strDBName, String strTableName, String strRecordKey, ESDocRevision docRevision)
     {
          super(strDBName , strTableName , strRecordKey , docRevision);
          
          try
          {
               dmsProfileContent = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap();
          }
          catch (Exception e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
          }
     }
     
     public void handleUpdate()
     {
          System.out.print("UPDATE Document : ---------------");
          
     }
     
     public void handleInsert()
     {
          String nodeId;
          ESDocRevision esDoc = null;
          DmsRuleManager dmsRuleManager;
          try
          {
               dmsRuleManager = new DmsRuleManager();
               //SOCPRO ---> SOCSEC
               if ((getPrf().profile().getProfileCode()).equals("SOCPRO"))
               {
                    
                    prfProfileHDSAPI hdsProfileApi = new prfProfileHDSAPI("hds" , "SOCSEC");
                    
                    ObjectList<DmsRuleDBObject> rules = dmsRuleManager.getRulesOfDataType(hdsProfileApi.profileService().getId());
                    
                    String nodeName ;
                    String[] nodeNameDist ;
                    for(DmsRuleDBObject rule : rules)
                    {
                        
                         nodeName = (String) rule.getAttribute(hdsTools.T_HDSRULESOBJ.NODENAME);
                         
                         nodeNameDist = nodeName.split("]");
                         
                         if(nodeNameDist[1].startsWith("node:"))
                         {
                              esDoc = this.getDocRevision();
                              nodeId = (String) rule.getAttribute(hdsTools.T_HDSRULESOBJ.NODEDEST);
                              DmsDocumentUtils.DmsfiyRecord(getTableName() , getRecordKey() , esDoc.getFile() , nodeId , dmsProfileContent.get("SOCSEC").getID());
                         }
                    }
                    
                   
               }
          }
          catch (Exception e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
          }
     }
     
}
