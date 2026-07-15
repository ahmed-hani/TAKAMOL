package es.cls.dms.coreext.definitions;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.json.JSONObject;

import com.ibm.icu.text.SimpleDateFormat;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.search.sql.ESASQL.record;
import es.cls.core.search.sql.ESASQL.result;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.coreext.exception.COREException;
import es.cls.dms.coreext.cache.ObjectCacheProvider;
import es.cls.dms.doc.ESDocRecordExt;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocAPIManager;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.face.record.ESARecord;

public class DBObject
{
     private Hashtable<String, Object> _hshFields;
     private Hashtable<String, Object> _hshUpdateFields;
     
     private String                    _id;
     
     private String                    _tableName;
     
     private String                    _dbname;
     
     private TableDesc                 _tdesc;
     
     private String					   _version;
     
     protected DBObject(String esdb, boolean usecache, String version) throws Exception
     {
          ESDB uri = (ESDB) URISolver.resolve(esdb);
          String id = uri.getPart(ESDB.PART_CODE);
          init(uri.getPart(ESDB.PART_TABLENAME) , id , id != null && id.length() > 0 , usecache , uri.getPart(ESDB.PART_DBNAME), version);
     }
     
     public DBObject(String tableName, String id, boolean useCache, String version) throws Exception
     {
          init(tableName , id , true , useCache , null, version);
     }
     
     public DBObject(String dbName, String tableName, String id, boolean useCache, String version) throws Exception
     {
          init(tableName , id , true , useCache , dbName, version);
     }
     
     public DBObject(String tableName, String id, String version) throws Exception
     {
          init(tableName , id , true , false , null, version);
     }
     
     public DBObject(String tableName, String version) throws Exception
     {
          init(tableName , null , false , false , null, version);
     }
     
     private void init(String tableName, String id, boolean load, boolean usecache, String dbname, String version) throws Exception
     {
          
          this._tableName = tableName;
          if(dbname != null && !dbname.isEmpty()){
        	  this._dbname = dbname;
          }else {
        	  this._dbname = "DMS";
          }
//          this._dbname = dbname;
          this._tdesc = new TableDesc(_dbname , _tableName);
          this._id = id;
          this._hshFields = new Hashtable<String, Object>();
          this._hshUpdateFields = new Hashtable<>();
          this._version = "MAJ";
          checkRight(this._dbname , this._tableName , Perm.queryPerm());
          if (load)
          {
               load(usecache);
          }
          if(version != null && !version.isEmpty())
          {
        	  this._version = version;
          }
     }
     
     public void removeAttribute(String key)
     {
          if (_hshFields.containsKey(key))
          {
               _hshFields.remove(key);
          }
          if (_hshUpdateFields.containsKey(key))
          {
               _hshUpdateFields.remove(key);
          }
          
     }
     
     public String getCacheID()
     {
          return getURI();
     }
     
     public String getURI()
     {
          return ESDB.toURI(_tdesc.getDBName() , _tdesc.getDBTable() , getID() == null ? "" : _id);
     }
     
     public String getID()
     {
          return _id;
     }
     
     public String getDBName()
     {
          return _dbname;
     }
     
     public final String getTableName()
     {
          return _tableName;
     }
     
     public TableDesc getTDesc()
     {
          return _tdesc;
     }
     
     public void setID(String id)
     {
          this._id = id;
     }
     
     public void load(boolean usecache) throws Exception
     {
          checkRight(this._dbname , this._tableName , Perm.queryPerm());
          if (_id != null)
          {
               
               if (usecache)
               {
                    DBObject obj = ObjectCacheProvider.getInstance().getObject(getCacheID());
                    if (obj == null)
                    {
                         loadfromdb();
                         ObjectCacheProvider.getInstance().putObject(this);
                    }
                    else
                    {
                         _hshFields = obj.getAttributes();
                    }
               }
               else
               {
                    loadfromdb();
               }
               
          }
     }
     
     public boolean exists()
     {
          return _id != null && _id.length() > 0;
     }
     
     private void loadfromdb() throws Exception
     {
          ESARecord esarec = new ESARecord(getURI());
          result res = esarec.getResult(true);
          if (res.records().size() > 0)
          {
               record r = res.records().firstElement();
               
               for (int i = 0; i < r.fields().size(); i++)
               {
                    field f = r.fields().get(i);
                    setDBAttribute(f.fieldName() , f.fieldSQLValue());
               }
          }
          else
          {
               throw new COREException(COREException.ERR_ObjectNotFound , new String[] { _tableName, _id });
          }
     }
     
     protected void setDBAttribute(String fieldName, Object value)
     {
          if (value == null)
          {
               value = "";
          }
          _hshFields.put(fieldName , value);
          
     }
     
     public void setAttributes(Hashtable<String, Object> attrs)
     {
          this._hshFields.putAll(attrs);
          this._hshUpdateFields.putAll(attrs);
     }
     
     public void setAttribute(String fieldName, Object value)
     {
          if (value == null)
          {
               value = "";
          }
          _hshFields.put(fieldName , value);
          _hshUpdateFields.put(fieldName , value);
     }
     
     public void save() throws Exception
     {
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               save(modify);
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
     
     public void save(prfProfileAPI prfApi, String sContext) throws Exception
     {
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               save(modify , prfApi , sContext);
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
     
     public void save(DMSModifyFcts modify, prfProfileAPI prfApi, String sContext) throws Exception
     {
          Hashtable<String, Object> htmetadata = null;
          String result[];
          if (null == getID())
          {
               checkRight(this._dbname , this._tableName , Perm.insertPerm());
          }
          else
          {
               checkRight(this._dbname , this._tableName , Perm.updatePerm());
          }
          htmetadata = getMetadataFromHT();
          
          Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
          vRecord.add(htmetadata);
          
          String recordkey = null;
          try
          {
        	  if("no".equalsIgnoreCase(getTDesc().getVersionCtrl()) )
        	  {
        		  result = modify.modifyOneTable(prfApi , sContext , getDBName() , getTableName() , true , null , vRecord,null);  
        	  }
        	  else
        	  {
        		  result = modify.modifyOneTable(prfApi , sContext , getDBName() , getTableName() , true , null , vRecord,_version);
        	  }
               
               if (result[0].equals("0"))
                    throw new DMSException(DMS_ERROR.DBSAVE_ERROR);
               recordkey = result[1];
               
               _id = recordkey;
               _hshUpdateFields.clear();
               _hshFields.put(_tdesc.getUKField() , _id);
          }
          catch (Exception e)
          {
               throw e;
          }
     }
     
     public void save(DMSModifyFcts modify) throws Exception
     {
          Hashtable<String, Object> htmetadata = null;
          String result[];
          if (null == getID())
          {
               checkRight(this._dbname , this._tableName , Perm.insertPerm());
          }
          else
          {
               checkRight(this._dbname , this._tableName , Perm.updatePerm());
          }
          htmetadata = getMetadataFromHT();
          
          Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
          vRecord.add(htmetadata);
          
          String recordkey = null;
          try
          {
               result = modify.modifyOneTable(null , null , getDBName() , getTableName() , true , null , vRecord,_version);
               if (result[0].equals("0"))
                    throw new DMSException(DMS_ERROR.DBSAVE_ERROR);
               recordkey = result[1];
               
               _id = recordkey;
               _id = recordkey;
               _hshUpdateFields.clear();
               _hshFields.put(_tdesc.getUKField() , _id);
          }
          catch (Exception e)
          {
               throw e;
          }
     }
     
     /**
      * 
      * @return htDestFields
      * @throws Exception
      */
     protected Hashtable<String, Object> getMetadataFromHT() throws Exception
     {
          Hashtable<String, Object> htDestFields = new Hashtable<String, Object>();
          List<String> lstFields = _tdesc.getAllFieldsCollection();
          for (int i = 0; i < lstFields.size(); i++)
          {
               String name = lstFields.get(i);
               if (_hshUpdateFields.containsKey(name))
               {
                    Object value = _hshUpdateFields.get(name);
                    htDestFields.put(getTableName() + "." + name , value);
               }
          }
          if (getID() != null)
          {
               htDestFields.put("#ukvalue#" , getID());
          }
          return htDestFields;
     }
     
     public Hashtable<String, Object> getAttributes()
     {
          return _hshFields;
     }
     
     public String getStringAttribute(String name, String defaultValue)
     {
          String ret = defaultValue;
          Object val = _hshFields.get(name);
          if (val != null && val.toString().length() > 0)
          {
               ret = val.toString();
          }
          return ret;
     }
     
     public long getLongAttribute(String name, long defaultValue)
     {
          long ret = Long.parseLong(getStringAttribute(name , String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public Boolean getBooleanAttribute(String name, String defaultValue)
     {
          String val = getStringAttribute(name , String.valueOf(defaultValue));
          Boolean ret = ((val == "1") ? true : false);
          // Boolean ret = Boolean.parseBoolean(getStringAttribute(name,
          // String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public int getIntAttribute(String name, int defaultValue)
     {
          int ret = Integer.parseInt(getStringAttribute(name , String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public Object getAttribute(String name)
     {
          return _hshFields.get(name);
     }
     
     public Element toJdom() throws Exception
     {
          Element eltAttributes = new Element(_tdesc.getTableName());
          
          if (_hshFields.size() > 0)
          {
               Iterator<String> attNames = _hshFields.keySet().iterator();
               
               while (attNames.hasNext())
               {
                    String attName = attNames.next();
                    Object attValue = _hshFields.get(attName);
                    
                    Element eltAttribute = new Element(attName);
                    eltAttribute.setAttribute("name" , attName);
                    String attLab = clsStaticData.transKeyWord(_tdesc.getFieldProp(attName , "desc") , CurrentESSession.getPreferedUserLanguage());
                    eltAttribute.setAttribute("label" , attLab);
                    if (attValue == null)
                    {
                         attValue = "";
                    }
                    eltAttribute.addContent(attValue.toString().replaceAll("'" , "&apos"));
                    eltAttributes.addContent(eltAttribute);
               }
          }
          return eltAttributes;
     }
     
     public void delete() throws Exception
     {
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               delete(modify);
               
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
     
     public void delete(prfProfileAPI prfApi, String sContext) throws Exception
     {
          long lBegin = System.currentTimeMillis();
          ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          DMSModifyFcts modify = new DMSModifyFcts(arrerr);
          try
          {
               delete(modify , prfApi , sContext);
               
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
     
     public void delete(DMSModifyFcts modify, prfProfileAPI prfApi, String sContext) throws Exception
     {
          try
          {
               checkRight(this._dbname , this._tableName , Perm.deletePerm());
               modify.deleteRecords(prfApi , sContext , getDBName() , getTableName() , getID());
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw e;
          }
     }
     
     public void delete(DMSModifyFcts modify) throws Exception
     {
          try
          {
               checkRight(this._dbname , this._tableName , Perm.deletePerm());
               modify.deleteRecords(null , null , getDBName() , getTableName() , getID());
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw e;
          }
     }
     
     public void update(Hashtable<String, Object> hshFields) throws Exception
     {
          _hshFields.putAll(hshFields);
          save();
     }
     
     public void update(Hashtable<String, Object> hshFields, DMSModifyFcts modify) throws Exception
     {
          _hshFields.putAll(hshFields);
          save(modify);
     }
     
     public ESDocAPI[] getAttachedFiles() throws Exception
     {
          ESDocAPIManager manager = new ESDocAPIManager(getDBName() , getTableName());
          
          ESDocRecordAPI record = new ESDocRecordAPI(new ESDocRecord(getDBName() , getTableName() , getID(),false));
          
          return manager.list(record , ESDocAPI.RIGHT_VIEW , StringUtils.EMPTY).toArray(new ESDocAPI[0]);
     }
     
     public ESDocAPI[] getAttachedFiles(DMSModifyFcts modify) throws Exception
     {
    	 DBUtil dbdata = null;
    	 DBUtil dbsys = null;
    	 if(modify != null)
    	 {
    		 dbdata = modify.getFromDBUtilPool(getDBName());
    		 dbdata.setAutoCommit(false);
    		 dbsys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
    		 dbsys.setAutoCommit(false);
    	 }
    	 
          ESDocAPIManager manager = new ESDocAPIManager(getDBName() , getTableName());
          
          ESDocRecordExt record = new ESDocRecordExt(getDBName() , getTableName() , getID(),false,dbsys, dbdata);
          
          return manager.list(record , ESDocAPI.RIGHT_VIEW , StringUtils.EMPTY).toArray(new ESDocAPI[0]);
     }
     
     public void deleteAttachedFiles() throws Exception
     {
          ESDocAPIManager manager = new ESDocAPIManager(getDBName() , getTableName());
          ESDocRecordAPI record = new ESDocRecordAPI(new ESDocRecord(getDBName() , getTableName() , getID(),false));
          ESDocAPI[] docs = manager.list(record , ESDocAPI.RIGHT_DELETE , StringUtils.EMPTY).toArray(new ESDocAPI[0]);
          for (ESDocAPI d : docs)
          {
               d.delete(true);
          }
     }
     
     public void deleteAttachedFiles(DMSModifyFcts modify) throws Exception
     {
    	 DBUtil dbdata = null;
    	 DBUtil dbsys = null;
    	 if(modify != null)
    	 {
    		 dbdata = modify.getFromDBUtilPool(getDBName());
    		 dbsys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
    		 dbdata.setAutoCommit(false);
    	 }
          ESDocAPIManager manager = new ESDocAPIManager(getDBName() , getTableName());
          ESDocRecordExt record = new ESDocRecordExt(getDBName() , getTableName() , getID(),false,dbsys, dbdata);
          ESDocAPI[] docs = manager.list(record , ESDocAPI.RIGHT_DELETE , StringUtils.EMPTY).toArray(new ESDocAPI[0]);
          for (ESDocAPI d : docs)
          {
               d.delete(true);
          }
     }
     
     public String attach(ESDocParams docParam) throws Exception
     {
          ESDocRecord esdocRecord = new ESDocRecord(getDBName() , getTableName() , getID());
          
          String uri = esdocRecord.attachDocAndGetURI(docParam);
          
          return uri;
     }
     
     public ESDoc[] attachDocs(Vector<ESDocParams> vDocParams) throws Exception
     {
          ESDocRecord esdocRecord = new ESDocRecord(getDBName() , getTableName() , getID());
          ESDoc[] docApis = esdocRecord.attachDocs(vDocParams);
          return docApis;
     }
     
     public ESDocAPI attach(ESDocParams docParam, DMSModifyFcts modify) throws Exception
     {
    	 //TODO close dbutil
    	 DBUtil dbdata = null;
    	 DBUtil dbsys = null;
    	 if(modify != null)
    	 {
    		 dbdata = modify.getFromDBUtilPool(getDBName());
    		 dbsys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
    		 dbdata.setAutoCommit(false);
    		 dbsys.setAutoCommit(false);
    	 }
    	 ESDocRecordExt esdocRecord = new ESDocRecordExt(getDBName() , getTableName() , getID(), false, dbsys, dbdata);
          
    	 
          
          return esdocRecord.attachDocAPI(docParam);
     }
     public ESDocAPI attachWithoutModify(ESDocParams docParam) throws Exception
     {
    	 ESDocRecordAPI esdocRecord = new ESDocRecordAPI(new ESDocRecord(getDBName() , getTableName() , getID(),false));
    	 
    	 
    	 return esdocRecord.attachDocAPI(docParam);
     }
     
     public ESDoc[] attachDocs(Vector<ESDocParams> vDocParams, DMSModifyFcts modify) throws Exception
     {
    	 DBUtil dbdata = null;
    	 DBUtil dbsys = null;
    	 if(modify != null)
    	 {
    		 dbdata = modify.getFromDBUtilPool(getDBName());
    		 dbsys = modify.getFromDBUtilPool(DMSService.DBdPortalName);
    		 dbdata.setAutoCommit(false);
    		 dbsys.setAutoCommit(false);
    	 }
    	 ESDocRecordExt esdocRecord = new ESDocRecordExt(getDBName() , getTableName() , getID(), false,dbsys, dbdata);
          ESDoc[] docApis = esdocRecord.attachDocs(vDocParams);
          return docApis;
     }
     
     public JSONObject getJson() throws Exception
     {
          JSONObject json = new JSONObject();
          
          for (String field : _tdesc.getFields().keySet())
          {
               String value = getStringAttribute(field , "");
               json.put(field , value);
          }
          return json;
     }
     
     protected void initUpdate() throws Exception
     {
          
          this._hshUpdateFields.clear();
          
     }
     
     public static void checkRight(String sDBName, String sTableName, Perm objPerm) throws ESException
     {
          ESATools.hasRightOnTable(sDBName , sTableName , CurrentESSession.getUserCode() , objPerm , new ESRightException("NoRightError" ,
                    new String[] { sDBName, sTableName, objPerm.toString() }));
     }
     public static DBObject getObject(String dbName, String tableName, String uniqueKey, DMSModifyFcts modify) throws Exception
     {
    	 TableDesc tdesc = new TableDesc(dbName, tableName);
    	 ArrayList<DBUtil.Field> whereFieldList = new ArrayList<DBUtil.Field>();
    	 whereFieldList.add(new Field(tdesc.getUKField(), uniqueKey, Types.VARCHAR));
    	 ObjectsFactory<DBObject> factory = new ObjectsFactory<DBObject>(DBObject.class, dbName,  tableName);
    	 return factory.GetObject(whereFieldList,modify);
     }
     
     public String getFullSearchString() throws Exception
     {
          String fullValue = StringUtils.EMPTY;
          
          for (String field : this.getTDesc().getSearchFields())
          {
         	 
               String value = getStringAttribute(field , "");
               
               String strControl = this.getTDesc().getFieldProp(field, "control");
               
               String strNewValue = StringUtils.EMPTY;
               
               if (strControl.startsWith("link"))
               {
            	   value = getAttribute(field)+"";
                   strNewValue = clsStaticData.getInstance().getKeyValues(this.getTDesc() , field , value , CurrentESSession.getPreferedUserLanguage() , new HashMap<String, String>() ,
                           false , true);
                   fullValue += strNewValue + "~~";
               }
               
               else if (strControl.startsWith("list"))
               {
                   strNewValue = clsStaticData.transKeyWord(clsStaticData.getCodedListValues(this.getTDesc() , field , value) ,CurrentESSession.getPreferedUserLanguage());
                   fullValue += strNewValue + "~~";
               }
               else if(strControl.toLowerCase().contains("hijridate"))
               {
              		 try
              		 {
                  		 String visibleFormat = this.getTDesc().getControlItem(field, "visibleFormat");
              		 	 if(visibleFormat != null && "dd/mm/yyyy".equalsIgnoreCase(visibleFormat))
              		 		visibleFormat = "yyyy/MM/dd";
                  		 String internalFormat = this.getTDesc().getControlItem(field, "internalFormat");
                  		 if( !(visibleFormat != null && !visibleFormat.isEmpty()))
                  		 {
                  			 visibleFormat = "yyyyMMdd";
                  		 }
                  		 if( !(internalFormat != null && !internalFormat.isEmpty()))
                  		 {
                  			 internalFormat = visibleFormat;
                  		 }
                  		 String defaultInternalFormat = "yyyyMMdd";
                  		 
                  		 
                  		 
                  		 if(visibleFormat != null && !visibleFormat.isEmpty())
                  		 {
                  			
                  			 strNewValue = formatVisibleHijri(getHijriDateValue(value, internalFormat), visibleFormat);
                  		 }                        			 
              		 }
              		 catch(Exception e)
              		 {
              			 e.printStackTrace();
              			 clsStaticData.tra.error(e.getMessage());
              			strNewValue = value;	 
              		 }

              		 value = strNewValue;	 
              		fullValue += strNewValue + "~~";
              	 
               }                
               else if(strControl.contains("date") && !strControl.toLowerCase().contains("hijri") )
               {
              		 try
              		 {
              			 String newVisibleFormat = StringUtils.EMPTY;
                  		 String visibleFormat = this.getTDesc().getControlItem(field, "VisibleFormat");
              		 	 if(visibleFormat != null && "dd/mm/yyyy".equalsIgnoreCase(visibleFormat))
              		 		newVisibleFormat = "yyyy/MM/dd";
              		 		 
                  		 String internalFormat = this.getTDesc().getControlItem(field, "InternalFormat");
                  		 String defaultInternalFormat = "yyyyMMdd";
                  		 SimpleDateFormat internalDateFormat = null;
                  		 SimpleDateFormat visibleDateFormat = null;
                  		SimpleDateFormat newVisibleDateFormat = null;
                  		 java.util.Date realDateValue = null;  
                  		 if(visibleFormat != null && !visibleFormat.isEmpty())
                  		 {
                  			 visibleDateFormat = new SimpleDateFormat(visibleFormat);
                  			 newVisibleDateFormat = new SimpleDateFormat(newVisibleFormat);
                  			 if(internalFormat != null && !internalFormat.isEmpty())
                  			 {
                  				 internalDateFormat = new SimpleDateFormat(internalFormat); 
                  			 }
                  			 else
                  			 {
                  				 internalDateFormat = new SimpleDateFormat(defaultInternalFormat);
                  			 }
                  			 if(null == value || value.isEmpty())
                  			 {
                  				strNewValue = value;
                  			 }
                  			 else
                  			 {
                      			 realDateValue = visibleDateFormat.parse(value);
                      			 strNewValue = 	 newVisibleDateFormat.format(realDateValue);                  				 
                  			 }
                  		 }                        			 
              		 }
              		 catch(Exception e)
              		 {
              			 e.printStackTrace();
              			 clsStaticData.tra.error(e.getMessage());
              			  strNewValue = value;	 
              		 }

              		 value = strNewValue;	 
              		fullValue += strNewValue + "~~";
              		 
              	 
               }               
               else
               {
            	   fullValue += value + "~~";   
               }
               
               
          }
          
          if(fullValue.length() > 1)
          {
        	  fullValue = fullValue.substring(0,fullValue.length()-2);  
          }
          
          return fullValue;
     }        
     
     public JSONObject getFullSearchJson() throws Exception
     {
          JSONObject json = new JSONObject();
          
          for (String field : this.getTDesc().getSearchFields())
          {
         	 
               String value = getStringAttribute(field , "");

               json.put(field , value);
          }
          return json;
     }

     private String[] getHijriDateValue(String strValue, String format)
     {
    	 int firstDayIndex = 0;
    	 int lastDayIndex = 0;
    	 
    	 int firstMonthIndex = 0;
    	 int lastMonthIndex = 0;
    	 
    	 int firstYearIndex = 0;
    	 int lastYearIndex = 0;
    	 
    	 String day = StringUtils.EMPTY;
    	 String month = StringUtils.EMPTY;
    	 String year = StringUtils.EMPTY;
    	 
    	 firstDayIndex = format.indexOf("d");
    	 firstMonthIndex = format.indexOf("M");
    	 firstYearIndex = format.indexOf("y");
    	 
    	 
    	 lastDayIndex = format.lastIndexOf("d");
    	 lastMonthIndex = format.lastIndexOf("M");
    	 lastYearIndex = format.lastIndexOf("y");
    	 
    	 day = strValue.substring(firstDayIndex,lastDayIndex+1);
    	 month = strValue.substring(firstMonthIndex,lastMonthIndex+1);
    	 year = strValue.substring(firstYearIndex,lastYearIndex+1);
    	 
    	 String[] dateValues = {day, month,year};
    	 
    	 return dateValues;
     }
     
     private String formatVisibleHijri(String[] dateValue, String visibleFormat)
     {
    	 int firstDayIndex = 0;
    	 int lastDayIndex = 0;
    	 
    	 int firstMonthIndex = 0;
    	 int lastMonthIndex = 0;
    	 
    	 int firstYearIndex = 0;
    	 int lastYearIndex = 0;
    	 
    	 String day = dateValue[0];
    	 String month = dateValue[1];
    	 String year = dateValue[2];
    	 
    	 firstDayIndex = visibleFormat.indexOf("d");
    	 firstMonthIndex = visibleFormat.indexOf("M");
    	 firstYearIndex = visibleFormat.indexOf("y");
    	 
    	 
    	 lastDayIndex = visibleFormat.lastIndexOf("d");
    	 lastMonthIndex = visibleFormat.lastIndexOf("M");
    	 lastYearIndex = visibleFormat.lastIndexOf("y");

    	 String dayFormat = visibleFormat.substring(firstDayIndex, lastDayIndex+1);
    	 String monthFormat = visibleFormat.substring(firstMonthIndex, lastMonthIndex+1);
    	 String yearFormat = visibleFormat.substring(firstYearIndex, lastYearIndex+1);
    	 String temp1 = visibleFormat.replace(dayFormat, day);
    	 String temp2 = temp1.replace(monthFormat, month);
    	 String temp3 = temp2.replace(yearFormat, year);
    	 
    	 return temp3;
     }
}
