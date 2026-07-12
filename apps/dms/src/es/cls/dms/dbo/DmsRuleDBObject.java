package es.cls.dms.dbo;

import es.cls.hds.hdsTools;

public class DmsRuleDBObject extends DMSObject
{
     
     
     public DmsRuleDBObject() throws Exception {
          super(hdsTools.T_HDSRULESOBJ.TableName);
      }

      public DmsRuleDBObject(String Dkey) throws Exception {
          super(hdsTools.T_HDSRULESOBJ.TableName, Dkey);
      }

      
     
}
