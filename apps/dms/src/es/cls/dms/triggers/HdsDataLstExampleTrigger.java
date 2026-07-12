package es.cls.dms.triggers;

import es.cls.core.db.trigger.ITrigger;
import es.cls.core.db.trigger.TriggerCommon;

public class HdsDataLstExampleTrigger extends TriggerCommon implements ITrigger
{
     
     public HdsDataLstExampleTrigger(String strDBName, String strTableName, String strRecordKey)
     {
          super(strDBName , strTableName , strRecordKey);
          
     
          
     }
     
     @Override
     public void handleInsert() throws Exception
     {
        System.out.println("AbcDefGhiJ");
     }
}