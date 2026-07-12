/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.util.ArrayList;
import java.util.List;

import es.cls.core.db.TableDesc;
import es.cls.dms.service.DMSService;
import es.cls.prf.prfProfileAPI;

/**
 * @author ara
 *
 */
public class TestViewObject extends ViewObject
{
     
     private List<FilteredTableDesc> fTableList = new ArrayList<FilteredTableDesc>();
     
     public TestViewObject() throws Exception
     {
          super(DMSService.DBName);
     }
     
     public TestViewObject(String dbName) throws Exception
     {
          super(dbName);
          List<FilteredTableDesc> tableList = new ArrayList<FilteredTableDesc>();
          TableDesc t1 = new TableDesc(dbName , "TEST1");
          prfProfileAPI p1 = new prfProfileAPI("ABD");
          // prfProfileAPI p1 = null;
          tableList.add(new FilteredTableDesc(t1 , p1));
          
          TableDesc t2 = new TableDesc(dbName , "TEST2");
          prfProfileAPI p2 = new prfProfileAPI("ALI");
          // prfProfileAPI p2 = null;
          tableList.add(new FilteredTableDesc(t2 , p2));
          fTableList = tableList;
          // TODO Auto-generated constructor stub
     }
     
     public List<FilteredTableDesc> getfTableList()
     {
          return fTableList;
     }
     
}
