package es.cls.dms.coreext.definitions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.search.sql.ESASQL.record;
import es.cls.core.search.sql.ESASQL.result;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.dms.dbo.AlertMeDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.prf.prfProfileAPI;

public class ObjectsFactory<T extends DBObject>
{
     private Class<T> mClass;
     private String   _tableName;
     private String   _dbname;
     private String   _prfCode;
     
     public ObjectsFactory(Class<T> cls, String dbname, String tableName)
     {
         this(cls, dbname, tableName, null);
     }
     
     public ObjectsFactory(Class<T> cls, String dbname, String tableName , String prfCode)
     {
          mClass = cls;
          _tableName = tableName;
          _dbname = dbname;
          _prfCode = prfCode;
     }
     
     public ObjectList<T> listAll(DMSModifyFcts modify) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          TableDesc tDesc = new TableDesc(this._dbname , this._tableName );
          if(_prfCode != null && !_prfCode.isEmpty())
          {
        	  return list("select "+_tableName+".* from " + _tableName + " JOIN PRF"+_prfCode+" T2 ON "+_tableName+"."+tDesc.getUKField() + " = "+"T2.DPRCDID", modify);
          }
          else
          {
        	  return list("select * from " + _tableName, modify);  
          }
          
     }
     
     public ObjectList<T> listWhere(String where, DMSModifyFcts modify) throws Exception
     {
         TableDesc tDesc = new TableDesc(this._dbname , this._tableName );
         if(_prfCode != null && !_prfCode.isEmpty())
         {
       	  return list("select "+_tableName+".* from " + _tableName + " JOIN PRF"+_prfCode+" T2 ON "+_tableName+"."+tDesc.getUKField() + " = "+"T2.DPRCDID"+ " where " + where, modify);
         }
         else
         {
       	  return list("select * from " + _tableName+ " where " + where, modify);  
         }
     }
     
     public ObjectList<T> list(String sSQLQuery, DMSModifyFcts modify) throws Exception
     {
    	 int count = getCount(sSQLQuery, modify);
    	 TableDesc tdesc = new TableDesc(_dbname, _tableName);
    	 int maxRowsPerPage = tdesc.getQueryMaxRows(); 
    	 ObjectList<T> result = new ObjectList<>();
         for (int i = 1; i<= ((count / maxRowsPerPage)+1); i++)
         {
        	 result.addAll(listPage(sSQLQuery, i, modify));
         }
         
         return result;
     }         
     
     public ObjectList<T> listPage(String sSQLQuery, int page, DMSModifyFcts modify) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          ObjectList<T> result = new ObjectList<>();
          ESASQLext objSearch = new ESASQLext();
          TableDesc tdesc = new TableDesc(_dbname , _tableName);
          prfProfileAPI prf = null;
          
          if(null != _prfCode &&! _prfCode.isEmpty())
          {
        	  prf = new prfProfileAPI(_prfCode);
          }
          ArrayList<FilteredTableDesc> filteredTableList = new ArrayList<FilteredTableDesc>();
          filteredTableList.add(new FilteredTableDesc(tdesc , prf) );
          List<DBUtil.Field> lstWhere = new ArrayList<DBUtil.Field>();
          ESASQLext.result res = objSearch.sqlView(filteredTableList, sSQLQuery , page , -1 , true, 0, modify);
          for (ESASQLext.record r : res.records())
          {
        	  T obj = null;
        	  if(mClass.equals(DBObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,String.class,boolean.class).newInstance(_dbname,_tableName,null,false,null);  
        	  }
        	  else if(mClass.equals(DMSObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,boolean.class).newInstance(_tableName,null,false,null);  
        	  }        	  
        	  else 
        	  {
        		  obj = mClass.newInstance();
        	  }

               
               obj.setID(r.ukValue());
               for (int i = 0; i < r.fields().size(); i++)
               {
            	   ESASQLext.field f = r.fields().get(i);
                    obj.setDBAttribute(f.fieldName() , f.fieldSQLValue());
               }
               result.add(obj);
               
          }
          
          return result;
          
     }     
     
     public ObjectList<T> listByStatment(String statement, List<DBUtil.Field> lstWhere, DMSModifyFcts modify) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          ObjectList<T> result = new ObjectList<>();
          ESASQLext objSearch = new ESASQLext();
          TableDesc tdesc = new TableDesc(_dbname , _tableName);
          
          prfProfileAPI prf = null;
          
          if(null != _prfCode && !_prfCode.isEmpty())
          {
        	  prf = new prfProfileAPI(_prfCode);
          }          
          List<String> lstWhereStr = new ArrayList<String>();
          if(lstWhere != null && !lstWhere.isEmpty())
          {
        	  for(Field field : lstWhere)
        	  {
        		  lstWhereStr.add(field.getName());
        	  }
          }
          ESASQLext.result res = null;
          List<FilteredTableDesc> filteredTableDescList = new ArrayList<FilteredTableDesc>();
          
          if(null != prf)
          {
        	  filteredTableDescList.add(new FilteredTableDesc( tdesc, prf));
        	  res = objSearch.SQLView(filteredTableDescList, statement, lstWhere, modify);  
          }
          else
          {
        	  filteredTableDescList.add(new FilteredTableDesc( tdesc, null));
        	  res = objSearch.SQLView(filteredTableDescList,statement,lstWhere, modify);
          }
          
          
          for (ESASQLext.record r : res.records())
          {
        	  T obj = null;
        	  if(mClass.equals(DBObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,String.class,boolean.class).newInstance(_dbname,_tableName,null,false,null);  
        	  }
        	  else if(mClass.equals(DMSObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,boolean.class).newInstance(_tableName,null,false,null);  
        	  }        	  
        	  else 
        	  {
        		  obj = mClass.newInstance();
        	  }

        	  
               obj.setID(r.ukValue());
               for (int i = 0; i < r.fields().size(); i++)
               {
            	   	ESASQLext.field f = r.fields().get(i);
                    obj.setDBAttribute(f.fieldName() , f.fieldSQLValue());
               }
               result.add(obj);
               
          }
          
          return result;
          
     }
     
     public ObjectList<T> list(List<DBUtil.Field> fields, List<DBUtil.Field> lstWhere, DMSModifyFcts modify) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          ObjectList<T> result = new ObjectList<>();
          ESASearchext objSearch = new ESASearchext();
          TableDesc tdesc = new TableDesc(_dbname , _tableName);
          
          prfProfileAPI prf = null;
          
          if(null != _prfCode && !_prfCode.isEmpty())
          {
        	  prf = new prfProfileAPI(_prfCode);
          }          
          List<String> lstWhereStr = new ArrayList<String>();
          if(lstWhere != null && !lstWhere.isEmpty())
          {
        	  for(Field field : lstWhere)
        	  {
        		  lstWhereStr.add(field.getName());
        	  }
          }
          
          List<String> fieldsStr = new ArrayList<String>();
          if(fields != null && !fields.isEmpty())
          {
        	  for(Field field : fields)
        	  {
        		  fieldsStr.add(field.getName());
        	  }
          }
          result res = null;
          if(null != prf)
          {
        	  res = objSearch.SQL(tdesc , fields , lstWhere, modify);  
          }
          else
          {
        	  
        	  res = objSearch.SQL(prf, tdesc , fields , lstWhere, modify);
          }
          
          
          //result res = objSearch.SQL(tdesc , fields , lstWhere);
          for (record r : res.records())
          {
        	  T obj = null;
        	  if(mClass.equals(DBObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,String.class,boolean.class,String.class).newInstance(_dbname,_tableName,null,false,null);  
        	  }
        	  else if(mClass.equals(DMSObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,boolean.class).newInstance(_tableName,null,false,null);  
        	  }        	  
        	  else 
        	  {
        		  obj = mClass.newInstance();
        	  }
        	  
               
               obj.setID(r.ukValue());
               for (int i = 0; i < r.fields().size(); i++)
               {
                    field f = r.fields().get(i);
                    obj.setDBAttribute(f.fieldName() , f.fieldSQLValue());
               }
               result.add(obj);
               
          }
          
          return result;
          
     }
     
     public T GetObject(List<DBUtil.Field> lstWhere ,DMSModifyFcts modify) throws Exception
     {
         return GetObject(new TableDesc(_dbname , _tableName) , lstWhere , true, modify);  
     }
     
     public T GetObject(TableDesc tdesc, List<DBUtil.Field> lstWhere, boolean returnEmptyInstanceifNotFound, DMSModifyFcts modify) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          T obj = null;
          List<DBUtil.Field> fields = new ArrayList<DBUtil.Field>();
          for (String field : tdesc.getAllFieldsCollection())
          {
               fields.add(new DBUtil.Field(field));
          }
          ObjectList<T> res = list(fields , lstWhere, modify);
          if (res.size() > 0)
          {
               obj = res.get(0);
          }
          if (returnEmptyInstanceifNotFound && obj == null)
          {
        	  if(mClass.equals(DBObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,String.class,boolean.class).newInstance(_dbname,_tableName,null,false,null);  
        	  }        	  
        	  else if(mClass.equals(DMSObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,boolean.class).newInstance(_tableName,null,false,null);  
        	  }             	  
        	  else 
        	  {
        		  obj = mClass.newInstance();
        	  }
          }
          return obj;
     }
     
     public int getCount(String sSQLQuery)  throws Exception
     {
    	 DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
         ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
         DMSModifyFcts modify = new DMSModifyFcts(arrerr);
         try
         {
        	 return getCount(sSQLQuery, modify);
              
         }
         catch (Exception e)
         {
              modify.rollBackDBUtilPool();
              throw e;
         }
         finally
         {
              modify.closeDBUtilPool();
         }
    	 
    	 
     }
     
     public int getCount(String sSQLQuery, DMSModifyFcts modify)  throws Exception
     {
    	 DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
    	 DBUtil dbutil = null;
    	 String countQuery =  "Select count(1) FROM (" + sSQLQuery+" ) A"; 
    	 if(modify != null)
    	 {
    		 return SqlTool.selectOneInteger(modify.getFromDBUtilPool(_dbname), countQuery);    		 
    	 }
    	 else
    	 {
    		 dbutil = new DBUtil(_dbname);
    		 int count =SqlTool.selectOneInteger(dbutil , countQuery);
    		 dbutil.close();
    		 return count;
    		 
    	 }
    	 
     }
     
     public T GetObject(String sSQLQuery) throws Exception
     {
          return GetObject(sSQLQuery , true);
     }
     
     public T GetObject(String sSQLQuery, boolean returnEmptyInstanceifNotFound) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , Perm.queryPerm());
          T obj = null;
          ObjectList<T> res = list(sSQLQuery, null);
          if (res.size() > 0)
          {
               obj = res.get(0);
          }
          if (returnEmptyInstanceifNotFound && obj == null)
          {
        	  if(mClass.equals(DBObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,String.class,boolean.class).newInstance(_dbname,_tableName,null,false,null);  
        	  }
        	  else if(mClass.equals(DMSObject.class))
        	  {
        		  obj = mClass.getDeclaredConstructor(String.class,String.class,boolean.class).newInstance(_tableName,null,false,null);  
        	  }        	  
        	  else 
        	  {
        		  obj = mClass.newInstance();
        	  }

               
              
          }
          return obj;
     }
     
     public void saveList(ObjectList<T> dbObjectList, Perm permLevel) throws Exception
     {
          
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               saveList(modify , dbObjectList , permLevel);
               modify.commitDBUtilPool();
               long lEnd = System.currentTimeMillis();
               modify.doJobOnCommit(lEnd - lBegin);
               
          }
          catch (Exception e)
          {
               modify.rollBackDBUtilPool();
               throw e;
          }
          finally
          {
               modify.closeDBUtilPool();
          }
     }
     
     public void saveList(DMSModifyFcts modify, ObjectList<T> dbObjectList, Perm permLevel) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , permLevel);
          Hashtable<String, Object> htmetadata = null;
          Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
          Map<String, List<String>> recordMap = new HashMap<String, List<String>>();
          int i = 0;
          for (DBObject obj : dbObjectList)
          {
               htmetadata = null;
               htmetadata = obj.getMetadataFromHT();
               vRecord.add(htmetadata);
               
          }
          List<String> recordKeyList = new ArrayList<String>();
          try
          {
               recordMap = modify.modifyBatch(null , null , _dbname , _tableName , true , null , vRecord , false);
               
               if (recordMap.containsKey("1"))
               {
                    recordKeyList = recordMap.get("1");
                    if ((recordKeyList.size() > 0) && !recordKeyList.get(0).isEmpty())
                    {
                         for (DBObject obj : dbObjectList)
                         {
                              obj.initUpdate();
                              obj.setAttribute(obj.getTDesc().getUKField() , recordKeyList.get(i));
                              i++;
                         }
                    }
                    
               }
               
          }
          catch (Exception e)
          {
               throw e;
               
          }
     }
     
     
     public void saveList(DMSModifyFcts modify, ObjectList<T> dbObjectList, Perm permLevel, prfProfileAPI prfProfileAPI ) throws Exception
     {
          DBObject.checkRight(this._dbname , this._tableName , permLevel);
          Hashtable<String, Object> htmetadata = null;
          Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
          Map<String, List<String>> recordMap = new HashMap<String, List<String>>();
          int i = 0;
          for (DBObject obj : dbObjectList)
          {
               htmetadata = null;
               htmetadata = obj.getMetadataFromHT();
               vRecord.add(htmetadata);
               
          }
          List<String> recordKeyList = new ArrayList<String>();
          try
          {
               recordMap = modify.modifyBatch(prfProfileAPI , null , _dbname , _tableName , true , null , vRecord , false);
               
               if (recordMap.containsKey("1"))
               {
                    recordKeyList = recordMap.get("1");
                    if ((recordKeyList.size() > 0) && !recordKeyList.get(0).isEmpty())
                    {
                         for (DBObject obj : dbObjectList)
                         {
                              obj.initUpdate();
                              obj.setAttribute(obj.getTDesc().getUKField() , recordKeyList.get(i));
                              i++;
                         }
                    }
                    
               }
               
          }
          catch (Exception e)
          {
               throw e;
               
          }
     }
     
     public void deleteBatch(ObjectList<T> dbObjectList) throws Exception
     {
          
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          List<String> keyList = new ArrayList<String>();
          try
          {
               for (DBObject obj : dbObjectList)
               {
                    keyList.add(obj.getID());
               }
               deleteBatch(modify , MiscTool.collectionToString(keyList , ","));
               
               // modify.deleteRecords(null, null, getDBName(), getTableName(),
               // getID());
               modify.commitDBUtilPool();
               
               long lEnd = System.currentTimeMillis();
               modify.doJobOnCommit(lEnd - lBegin);
          }
          catch (Exception e)
          {
               modify.rollBackDBUtilPool();
               throw e;
          }
          finally
          {
               modify.closeDBUtilPool();
          }
     }
     
     public void deleteBatch(DMSModifyFcts modify,  ObjectList<T> dbObjectList) throws Exception
     {
          
          long lBegin = System.currentTimeMillis();
          List<String> keyList = new ArrayList<String>();
          try
          {
               for (DBObject obj : dbObjectList)
               {
                    keyList.add(obj.getID());
               }
               deleteBatch(modify , MiscTool.collectionToString(keyList , ","));
               
               // modify.deleteRecords(null, null, getDBName(), getTableName(),
               // getID());
          }
          catch (Exception e)
          {
              e.printStackTrace();
              throw e;
          }
     }
     
     public void deleteBatch(DMSModifyFcts modify, String keys) throws Exception
     {
          try
          {
               DBObject.checkRight(this._dbname , this._tableName , Perm.deletePerm());
               modify.deleteRecords(null , null , _dbname , _tableName , keys);
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw e;
          }
     }
     
     public void simpleDeleteBatch(List<Field> fields) throws Exception
     {
          
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               simpleDeleteBatch(modify , fields);
               
               modify.commitDBUtilPool();
               
               long lEnd = System.currentTimeMillis();
               modify.doJobOnCommit(lEnd - lBegin);
          }
          catch (Exception e)
          {
               modify.rollBackDBUtilPool();
               throw e;
          }
          finally
          {
               modify.closeDBUtilPool();
          }
     }
     
     public void simpleDeleteBatch(DMSModifyFcts modify, List<Field> fields) throws Exception
     {
          try
          {
               DBObject.checkRight(this._dbname , this._tableName , Perm.deletePerm());
               modify.deleteSimpleRecords(_dbname , _tableName , fields);
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw e;
          }
     }
     
     public static void main(String[] args) throws Exception
     {
          ESSession newSession = CurrentESSession.create(ESSession.RUNAS_LOADONSTARTUP , ESSession.RUNMODE_BACKGROUND , null);
          CurrentESSession.set(newSession);
          clsStaticData.getInstance("params.xml" , true);
          clsStaticData.getInstance().loadParamsXML();
          CurrentESSession.loadUserInfo("ajd");
          AlertMeDbObject to = new AlertMeDbObject("9");
          to.delete();
     }
     
}
