/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.util.List;

import es.cls.core.db.DBUtil;

public class ViewsFactory<T extends ViewObject>
{
     private Class<T> mClass;
     private String   _dbname;
     
     public ViewsFactory(Class<T> cls, String dbname)
     {
          mClass = cls;
          _dbname = dbname;
          
     }
     
     public ViewList<T> list(String statement, List<FilteredTableDesc> fTableList, List<DBUtil.Field> lstWhere, DMSModifyFcts modify ) throws Exception
     {
          
          ViewList<T> result = new ViewList<T>();
          ESASQLext objSearch = new ESASQLext();
          ESASQLext.result res = objSearch.SQLView(fTableList , statement , lstWhere, modify);
          for (ESASQLext.record r : res.records())
          {
               T obj = mClass.newInstance();
               
               for (int i = 0; i < r.fields().size(); i++)
               {
                    ESASQLext.field f = r.fields().get(i);
                    obj.setDBAttribute(f.fieldName() , f.fieldSQLValue());
               }
               result.add(obj);
               
          }
          
          return result;
          
     }
     
}
