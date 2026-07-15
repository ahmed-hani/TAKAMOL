package es.cls.dms.dbo;

import es.cls.hds.hdsTools;

public class HdsNodeRightDBObject extends DMSObject
{
     public HdsNodeRightDBObject() throws Exception
     {
          super(hdsTools.T_HDSNODERIGHT.TableName);
     }
     
     public HdsNodeRightDBObject(String Dkey) throws Exception
     {
          super(hdsTools.T_HDSNODERIGHT.TableName , Dkey);
     }
     

     
}
