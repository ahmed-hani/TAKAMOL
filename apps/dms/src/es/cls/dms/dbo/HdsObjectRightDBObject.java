package es.cls.dms.dbo;

import es.cls.hds.hdsTools;

public class HdsObjectRightDBObject extends DMSObject
{
     public HdsObjectRightDBObject() throws Exception
     {
          super(hdsTools.T_HDSOBJECTRIGHT.TableName);
     }
     
     public HdsObjectRightDBObject(String Dkey) throws Exception
     {
          super(hdsTools.T_HDSOBJECTRIGHT.TableName , Dkey);
     }
     

     
}
