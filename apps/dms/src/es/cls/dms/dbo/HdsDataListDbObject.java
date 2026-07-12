package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;

import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsTools;

/**
 * 
 * @author mka
 *
 */
public class HdsDataListDbObject extends DMSObject
{
     
     public HdsDataListDbObject() throws Exception
     {
          super(hdsTools.T_HDSDATALST.TableName);
          // TODO Auto-generated constructor stub
     }
     
     public HdsDataListDbObject(String Dkey) throws Exception
     {
          super(hdsTools.T_HDSDATALST.TableName , Dkey);
          // TODO Auto-generated constructor stub
     }
     
     public String getDkey()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.DKEY);
     }
     
     public String getName()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.NAME);
     }
     
     public String getObjDbname()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.OBJ_DBNAME);
     }
     
     public String getObjTablename()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME);
     }
     
     public String getObjDkey()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY);
     }
     
     public String getNodeId()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.NODE_ID);
     }
     
     public String getUsercreat()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.USERCREAT);
     }
     
     public String getCreatedByDept()
     {
    	 return (String) this.getAttribute(hdsTools.T_HDSDATALST.CREATED_BY_DEPT);
     }
     
     public String getDatecreat()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.DATECREAT);
     }
     
     public String getDatemodif()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.DATEMODIF);
     }
     
     public String getNumorder()
     {
          return (String) this.getAttribute(hdsTools.T_HDSDATALST.NUMORDER);
     }
     
     
     public static HdsDataListDbObject getHdsDataLstByObjectId(String Obj_TableName,String Obj_Id) throws Exception
     {
          ArrayList<Field> vFieldsWhereNodeId = new ArrayList<>();
          vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME , Obj_TableName , Types.VARCHAR));
          vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.OBJ_DKEY , Obj_Id , Types.VARCHAR));
          HdsDataListDbObject hdsDataLst = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class , DMSService.DBName ,
                    hdsTools.T_HDSDATALST.TableName).GetObject(vFieldsWhereNodeId,null);
          
          
          return hdsDataLst;
     }
     
     public static HdsDataListDbObject getHdsDataLstByObjectId(String Obj_TableName,String Obj_Id, DMSModifyFcts modify ) throws Exception
     {
    	 if(modify == null)
    	 {
    		 return getHdsDataLstByObjectId(Obj_TableName,Obj_Id);
    	 }
          ArrayList<Field> vFieldsWhereNodeId = new ArrayList<>();
          vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME , Obj_TableName , Types.VARCHAR));
          vFieldsWhereNodeId.add(new Field(hdsTools.T_HDSDATALST.OBJ_DKEY , Obj_Id , Types.VARCHAR));
          HdsDataListDbObject hdsDataLst = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class , DMSService.DBName ,
                    hdsTools.T_HDSDATALST.TableName).GetObject(vFieldsWhereNodeId,modify);
          
          
          return hdsDataLst;
     }
     
     public static HdsDataListDbObject getObject(String uniqueKey, DMSModifyFcts modify) throws Exception
     {
    	 ArrayList<DBUtil.Field> whereFieldList = new ArrayList<DBUtil.Field>();
    	 whereFieldList.add(new Field(hdsTools.T_HDSDATALST.DKEY, uniqueKey, Types.VARCHAR));
    	 ObjectsFactory<HdsDataListDbObject> factory = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class, DMSService.DBName,  hdsTools.T_HDSDATALST.TableName );
    	 return factory.GetObject(whereFieldList,modify);
     }
}
