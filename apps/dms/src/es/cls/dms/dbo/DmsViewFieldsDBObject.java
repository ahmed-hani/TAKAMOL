package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import es.cls.core.db.DBUtil.Field;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;

public class DmsViewFieldsDBObject extends DMSObject
{
     
     public static class TABLE
     {
          public static final String TABLE_NAME = "DMS_VIEW_FIELDS";
          
          public static final String DKEY       = "DKEY";
          public static final String RANK       = "RANK";
          public static final String VIEW_ID    = "VIEW_ID";
          public static final String FIELD      = "FIELD";
          public static final String TABLENAME  = "TABLE_NAME";
          public static final String TARGET  = "TARGET";
          
     }
     
     public static class TARGETS {
          public static final String  DETAIL = "0";
          public static final String  GRID = "1";
          public static final String  BOTH = "2";
       
     }
     public String getTarget()
     {
          return (String) this.getAttribute(TABLE.TARGET);
     }
     
     public void setTarget(String value)
     {
          this.setAttribute(TABLE.TARGET , value);
     }
     public String getViewId()
     {
          return (String) this.getAttribute(TABLE.VIEW_ID);
     }
     
     public void setViewId(String value)
     {
          this.setAttribute(TABLE.VIEW_ID , value);
     }
     
     public String getField()
     {
          return (String) this.getAttribute(TABLE.FIELD);
     }
     
     public void setField(String value)
     {
          this.setAttribute(TABLE.FIELD , value);
     }
     
     public String getTableNameF()
     {
          return (String) this.getAttribute(TABLE.TABLENAME);
     }
     
     public void setTableNameF(String value)
     {
          this.setAttribute(TABLE.TABLENAME , value);
     }
     
     public String getRank()
     {
          return (String) this.getAttribute(TABLE.RANK);
     }
     
     public void setRank(String value)
     {
          this.setAttribute(TABLE.RANK , value);
     }
     
     public DmsViewFieldsDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsViewFieldsDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static ObjectList<DmsViewFieldsDBObject> getNodeViews(String viewId) throws DMSException
     {
          
          List<Field> vFieldsWhere;
          
          ObjectsFactory<DmsViewFieldsDBObject> viewFieldsFactory = null;
          
          try
          {
        	  if(!(null != viewId && !viewId.isEmpty()))
        	  {
        		  viewId = DmsGridViewsDBObject.getDefaultView().getID(); 
        	  }
               vFieldsWhere = new ArrayList<Field>();
               vFieldsWhere.add(new Field(DmsViewFieldsDBObject.TABLE.VIEW_ID , viewId , Types.VARCHAR));
               
               viewFieldsFactory = new ObjectsFactory<DmsViewFieldsDBObject>(DmsViewFieldsDBObject.class , getDMSDBName() , TABLE.TABLE_NAME);
               
               Comparator<DmsViewFieldsDBObject> rankcomparator = new Comparator<DmsViewFieldsDBObject>()
               {
                    
                    public int compare(DmsViewFieldsDBObject field1, DmsViewFieldsDBObject field2)
                    {
                         
                         Integer rank1 = Integer.valueOf(field1.getRank());
                         Integer rank2 = Integer.valueOf(field2.getRank());
                         
                         return rank1 - rank2;
                         
                    }
                    
               };
                ObjectList<DmsViewFieldsDBObject> retValObject = viewFieldsFactory.list(null , vFieldsWhere,null);
                
                Collections.sort(retValObject,rankcomparator);
                
                return retValObject;
               
               
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.FIELD_ERROR , e);
          }
          
     }
     
}
