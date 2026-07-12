/**
 * 
 */
package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.commons.lang.StringUtils;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.utils.CheckAllUtils;

/**
 * @author ara
 *
 */
public class CheckAllCategoriesDbObject extends DMSObject {

    public static class TABLE {
        public static final String TABLE_NAME = "DMS_CATCHECKALL";

        public static final String DKEY = "DKEY";
        public static final String ACTOR_DKEY = "ACTOR_DKEY";
        public static final String ACTOR_TYPE = "ACTOR_TYPE";
        public static final String DOCTYPE_ID = "DOCTYPE_ID";
        public static final String CHECKALL = "CHECKALL";

    }
    
    public CheckAllCategoriesDbObject() throws Exception {
        super(TABLE.TABLE_NAME);
    }

    public CheckAllCategoriesDbObject(String Dkey) throws Exception {
        super(TABLE.TABLE_NAME, Dkey);
    }
    
    public String getActorKey()
    {
    	return (String) getAttribute(TABLE.ACTOR_DKEY);
    }
    
    public void setActorKey(String actorKey) {
        this.setAttribute(TABLE.ACTOR_DKEY, actorKey);
    }    
    
    public String getActorType()
    {
    	return (String) getAttribute(TABLE.ACTOR_TYPE);
    }
    
    public void setActorType(String actorType) {
        this.setAttribute(TABLE.ACTOR_TYPE, actorType);
    }      
    
    public String getDocTypeId()
    {
    	return (String) getAttribute(TABLE.DOCTYPE_ID);
    }
    
    public void setDocTypeId(String doctypeId) {
        this.setAttribute(TABLE.DOCTYPE_ID, doctypeId);
    }      
    
    public String getCheckAll()
    {
    	return (String) getAttribute(TABLE.CHECKALL);
    }
    
    public void setCheckAll(String checkAll) {
        this.setAttribute(TABLE.CHECKALL, checkAll);
    }     
    
    public static CheckAllCategoriesDbObject getCheckAllCategory(String tableName, String actorId, String actorType) throws DMSException
    {
    	CheckAllCategoriesDbObject checkAllCategoriesDbObject = null;
         try
         {
        	 checkAllCategoriesDbObject = new CheckAllCategoriesDbObject();
              ObjectsFactory<CheckAllCategoriesDbObject> objectFactory = new ObjectsFactory<CheckAllCategoriesDbObject>(CheckAllCategoriesDbObject.class ,
                        getDMSDBName() , TABLE.TABLE_NAME);
              
              
              
              List<DBUtil.Field> lstWhere = new ArrayList<DBUtil.Field>();
              lstWhere.add(new DBUtil.Field(TABLE.DOCTYPE_ID,tableName,Types.NUMERIC));
              lstWhere.add(new DBUtil.Field(TABLE.ACTOR_DKEY,actorId,Types.NUMERIC));
              lstWhere.add(new DBUtil.Field(TABLE.ACTOR_TYPE,actorType,Types.NUMERIC));
              checkAllCategoriesDbObject = objectFactory.GetObject(lstWhere, null);
              
         }
         
         catch (Exception e)
         {
              clsStaticData.tra.error(e.getMessage());
              throw new DMSException(e.getMessage() , e.getStackTrace());
         }
         
         return checkAllCategoriesDbObject;
    }
    
    public static HashMap<String, CheckAllUtils> getAllCategoriesForUser() throws ESException, DMSException
    {
    	ArrayList<CheckAllUtils> checkAllUtilsList = new ArrayList<CheckAllUtils>();
    	HashMap<String, CheckAllUtils> checkAllUtilsMap = new HashMap<String, CheckAllUtils>();
        try
        {
        	
        	String currentUser = CurrentESSession.getUserCode();
        	String userId = StringUtils.EMPTY;
        	UserAPI userApi = new UserAPI(currentUser);
        	userId = new Long( userApi.getUser().getUserID()).toString();
        	String roleString = StringUtils.EMPTY;
        	
//			List<CtsPreferencesObject> preferencesList = CTSCDao.getCtsPreferncesByUserCode(CurrentESSession.getUserCode());
//			for(CtsPreferencesObject p : preferencesList){
//				roleString = p.getDefaultDepartment();
//			}
        	roleString = CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId","1");
        	
            ObjectsFactory<CheckAllCategoriesDbObject> objectFactory = new ObjectsFactory<CheckAllCategoriesDbObject>(CheckAllCategoriesDbObject.class ,
                    getDMSDBName() , TABLE.TABLE_NAME);
            ObjectList<CheckAllCategoriesDbObject> objectList = new ObjectList<CheckAllCategoriesDbObject>();
            
            String query = "Select * FROM {0} WHERE ({1} = {2} AND {3} = {4}) OR ({5} AND {6} = {7})";
            query = java.text.MessageFormat.format(query, TABLE.TABLE_NAME, TABLE.ACTOR_TYPE, "0", TABLE.ACTOR_DKEY, userId, (null == roleString || roleString.isEmpty())?("1=1"):(TABLE.ACTOR_DKEY +" IN ("+roleString+") " ) ,TABLE.ACTOR_TYPE, "1");
            objectList = objectFactory.list(query, null);
        	if(null != objectList)
        	{
                for(CheckAllCategoriesDbObject object: objectList)
                {
                	String tableName = DmsStaticData.getInstance().getDmsTablesMap().get(object.getDocTypeId()).getTableName();
                	CheckAllUtils checkAllUtil = new CheckAllUtils();
                	checkAllUtil.setCheckAll(object.getCheckAll());
                	checkAllUtil.setTableName(tableName);
                	if(!checkAllUtilsMap.containsKey(tableName))
                	{
                		checkAllUtilsMap.put(tableName, checkAllUtil);
                	}
                	else if(!"1".equals(checkAllUtilsMap.get(tableName).getCheckAll()) && "1".equals(checkAllUtil.getCheckAll()))
                	{
                		checkAllUtilsMap.get(tableName).setCheckAll(checkAllUtil.getCheckAll());
                	}
/*                	CheckAllUtils tmp = new CheckAllUtils();
                	tmp.setCheckAll(object.getCheckAll());
                	tmp.setTableName(tableName);
                	checkAllUtilsList.add(tmp);*/
                }        		
        	}

        }
        
        catch (Exception e)
        {
             clsStaticData.tra.error(e.getMessage());
             throw new DMSException(e.getMessage() , e.getStackTrace());
        }
    	return checkAllUtilsMap;
    }
}
