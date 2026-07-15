package es.cls.dms.baseclass;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsGridViewsDBObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.DmsViewFieldsDBObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.cls.hds.hdsTools;

public class DmsViewsManager
{
     public class ViewRankTargetObject
     {
          public String Rank;
          public String Target;
          public ViewRankTargetObject(String rank, String target)
          {
               Rank = rank;
               Target = target;
          }
          
          
     }
     public JSONObject getViews(String viewId, String folderId)
     {
          String totalNumberOfRecords = StringUtils.EMPTY;
          JSONObject dataItem = null;

          JSONObject aaDataObject = null;
          String fieldControl = "";
          NodePropertiesDBObject nodeProp = null;
          try
          {
               
               nodeProp = new DMSFolderObjects(DMSService.DBName).getNodeProperties(folderId);
               List<Field> vFieldsWhereNodeId = new ArrayList<>();

               vFieldsWhereNodeId.add(new Field(DmsViewFieldsDBObject.TABLE.VIEW_ID , viewId , Types.VARCHAR));
               ObjectsFactory<DmsViewFieldsDBObject> fieldsObjectFactory = new ObjectsFactory<DmsViewFieldsDBObject>(DmsViewFieldsDBObject.class ,
                         DmsViewFieldsDBObject.getDMSDBName() , DmsViewFieldsDBObject.TABLE.TABLE_NAME);
               
               ObjectList<DmsViewFieldsDBObject> views = fieldsObjectFactory.list(null , vFieldsWhereNodeId,null);
               Map<String, ViewRankTargetObject> allowedFieldNames = new HashMap<String, ViewRankTargetObject>();
               
               for (DmsViewFieldsDBObject view : views)
               {
            	   if(hdsTools.T_HDSDATALST.TableName.equals(view.getTableNameF()))
            	   {
            		   allowedFieldNames.put("HDT" + "_" + view.getField() , new ViewRankTargetObject(view.getRank(),view.getTarget()));   
            	   }
            	   else if( CSDOCS.TABLENAME.equals(view.getTableNameF()))
            	   {
            		   allowedFieldNames.put("DCS" + "_" + view.getField() , new ViewRankTargetObject(view.getRank(),view.getTarget()));
            	   }
            	   else
            	   {
            		   allowedFieldNames.put(view.getField() , new ViewRankTargetObject(view.getRank(),view.getTarget()));
            	   }
                    
               }
               
               aaDataObject = new JSONObject();
               int counter = 1;
               String target ="";
               DmsContentTypeManager dmsContentTypeManagerObject = new DmsContentTypeManager();
               ConcurrentHashMap<String, TableDesc> dmsTableMap = DmsStaticData.getInstance().getDmsTablesMap();
               
               for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject.getNodeContenTypeSelected(folderId))
               {
                    TableDesc tableDesc = dmsTableMap.get(contentType.getTableId());
                    List<EsDbField> minfields = tableDesc.getMinFields();
                    
                    for (EsDbField field : minfields)
                    {
                         fieldControl = tableDesc.getUKField();
                         if (fieldControl.equals(field.getName()))
                         {
                              continue;
                         }
                         
                         dataItem = new JSONObject();
                         if (allowedFieldNames.containsKey(field.getName()))
                         {
                              counter = Integer.valueOf(allowedFieldNames.get(field.getName()).Rank);
                              target = allowedFieldNames.get(field.getName()).Target;
                              
                              dataItem.put("TARGET" ,target);
                              dataItem.put("field_selc" , "true");
                              dataItem.put("RANK" , counter);
                         }
                         else
                         {
                              dataItem.put("field_selc" , "false");
                              dataItem.put("RANK" , -1);
                              
                         }
                         
                         dataItem.put("f_tableName" , tableDesc.getTableName());
                         dataItem.put("f_fieldName" , field.getName());
                         dataItem.put("TABLE_NAME" , clsStaticData.transKeyWord("METADATA" , CurrentESSession.getPreferedUserLanguage()));
                         dataItem.put("FIELD" , clsStaticData.transKeyWord(field.getDesc() , CurrentESSession.getPreferedUserLanguage()));
                         
                         aaDataObject.append("aaData" , dataItem);
                        /* 
                         datailsItem = new JSONObject(dataItem.toString());
                         if (allowedFieldNames.containsKey("D_" + tableDesc.getTableName() + "_" + field.getName()))
                         {
                              counter = Integer.valueOf(allowedFieldNames.get("D_" + tableDesc.getTableName() + "_" + field.getName()));
                              datailsItem.put("field_selc" , "true");
                              datailsItem.put("RANK" , counter);
                         }
                         else
                         {
                              datailsItem.put("field_selc" , "false");
                              datailsItem.put("RANK" , -1);
                         }
                         
                         datailsItem.put("type" , "detail");
                         datailsItem.put("f_tableName" , "D_" + tableDesc.getTableName());
                         datailsItem.put("TABLE_NAME" , clsStaticData.transKeyWord("Details" , CurrentESSession.getPreferedUserLanguage()));
                         aaDataObject.append("aaData" , datailsItem);*/
                         
                    }
                    
               }
               
               TableDesc tableDesc = dmsTableMap.get("HDSDATALST");
               List<EsDbField> minfields = tableDesc.getMinFields();
               
               for (EsDbField field : minfields)
               {
                    fieldControl = tableDesc.getUKField();
                    if (fieldControl.equals(field.getName()))
                    {
                         continue;
                    }
					
                    dataItem = new JSONObject();
                    if (allowedFieldNames.containsKey("HDT" + "_" + field.getName()))
                    {
                         counter = Integer.valueOf(allowedFieldNames.get("HDT" + "_" + field.getName()).Rank);
                         target = allowedFieldNames.get("HDT" + "_" + field.getName()).Target;
                         
                         dataItem.put("TARGET" ,target);
                         dataItem.put("field_selc" , "true");
                         dataItem.put("RANK" , counter);
                    }
                    else
                    {
                         dataItem.put("field_selc" , "false");
                         dataItem.put("RANK" , -1);
                    }
                    dataItem.put("f_tableName" , tableDesc.getTableName());
                    dataItem.put("f_fieldName" , field.getName());
                    dataItem.put("TABLE_NAME" , clsStaticData.transKeyWord("COMMON" , CurrentESSession.getPreferedUserLanguage()));
                    dataItem.put("FIELD" , clsStaticData.transKeyWord(field.getDesc() , CurrentESSession.getPreferedUserLanguage()));
                    
                    counter++;
                    aaDataObject.append("aaData" , dataItem);
                   /* 
                    datailsItem = new JSONObject(dataItem.toString());
                    
                    if (allowedFieldNames.containsKey("D_" + tableDesc.getTableName() + "_" + field.getName()))
                    {
                         counter = Integer.valueOf(allowedFieldNames.get("D_" + tableDesc.getTableName() + "_" + field.getName()));
                         datailsItem.put("field_selc" , "true");
                         datailsItem.put("RANK" , counter);
                    }
                    else
                    {
                         datailsItem.put("field_selc" , "false");
                         datailsItem.put("RANK" , -1);
                    }
                    
                    datailsItem.put("type" , "detail");
                    datailsItem.put("f_tableName" , "D_" + tableDesc.getTableName());
                    datailsItem.put("TABLE_NAME" , clsStaticData.transKeyWord("Details" , CurrentESSession.getPreferedUserLanguage()));
                    aaDataObject.append("aaData" , datailsItem);*/
               }
               
               if (nodeProp.getISADOCUMENT().equals("1"))
               {
                    tableDesc = new TableDesc("dPortal",CSDOCS.TABLENAME);
                    minfields = tableDesc.getMinFields();
                    for (EsDbField field : minfields)
                    {
                         fieldControl = tableDesc.getUKField();
                         if (fieldControl.equals(field.getName()))
                         {
                              continue;
                         }
                         dataItem = new JSONObject();
                         
                         if (allowedFieldNames.containsKey("DCS" + "_" + field.getName()))
                         {
                              counter = Integer.valueOf(allowedFieldNames.get("DCS" + "_" + field.getName()).Rank);
                              target = allowedFieldNames.get("DCS" + "_" + field.getName()).Target;
                              
                              dataItem.put("TARGET" ,target);
                              dataItem.put("field_selc" , "true");
                              dataItem.put("RANK" , counter);
                         }
                         else
                         {
                              dataItem.put("field_selc" , "false");
                              dataItem.put("RANK" , -1);
                         }
                         
                         dataItem.put("f_tableName" , tableDesc.getTableName());
                         dataItem.put("f_fieldName" , field.getName());
                         dataItem.put("TABLE_NAME" , clsStaticData.transKeyWord("COMMON" , CurrentESSession.getPreferedUserLanguage()));
                         dataItem.put("FIELD" , clsStaticData.transKeyWord(field.getDesc() , CurrentESSession.getPreferedUserLanguage()));
                         counter++;
                         aaDataObject.append("aaData" , dataItem);
                        /* datailsItem = new JSONObject(dataItem.toString());
                         if (allowedFieldNames.containsKey("D_" + tableDesc.getTableName() + "_" + field.getName()))
                         {
                              counter = Integer.valueOf(allowedFieldNames.get("D_" + tableDesc.getTableName() + "_" + field.getName()));
                              datailsItem.put("field_selc" , "true");
                              datailsItem.put("RANK" , counter);
                         }
                         else
                         {
                              datailsItem.put("field_selc" , "false");
                              datailsItem.put("RANK" , -1);
                         }
                         
                         datailsItem.put("type" , "detail");
                         datailsItem.put("f_tableName" , "D_" + tableDesc.getTableName());
                         datailsItem.put("TABLE_NAME" , clsStaticData.transKeyWord("Details" , CurrentESSession.getPreferedUserLanguage()));
                         aaDataObject.append("aaData" , datailsItem);*/
                    }

               }
               aaDataObject.put("iTotalRecords" , aaDataObject.getJSONArray("aaData").length());
               aaDataObject.put("iTotalDisplayRecords" , totalNumberOfRecords);
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
          }
          finally
          {
               
          }
          
          return aaDataObject;
     }
     
     public void saveFields(String viewId, String viewName, String nodeId, List<String> fields, String mode, boolean makeDefault) throws Exception
     {
          try
          {
               List<Field> vFieldsWhereNodeId = new ArrayList<>();
               
               if (mode.equals("add"))
               {
                    
                    DmsGridViewsDBObject gridView = new DmsGridViewsDBObject();
                    
                    gridView.setForGrid("");
                    gridView.setNodeId(nodeId);
                    gridView.setViewName(viewName);
                    gridView.setUserCode(CurrentESSession.getUserCode());
                    if (makeDefault)
                    {
                         
                         DmsGridViewsDBObject defaultView = DmsGridViewsDBObject.getDefaultViewByNode(nodeId , CurrentESSession.getUserCode());
                         if (null != defaultView)
                         {
                              defaultView.setIsDeafult("false");
                              
                              defaultView.save();
                              
                         }
                         
                         gridView.setIsDeafult("true");
                         //gridView.save();
                    }
                    gridView.save();
                    viewId = gridView.getID();
                    
               }
               else if (mode.equals("modify"))
               {
                    DmsGridViewsDBObject gridView = new DmsGridViewsDBObject(viewId);
                    
                    DmsGridViewsDBObject absoulteDefaultView = DmsGridViewsDBObject.getDefaultView();
                    
                    if (null != absoulteDefaultView && !absoulteDefaultView.getID().equals(gridView.getID()) ){
                    	if(gridView.getUserCode().equals(CurrentESSession.getUserCode()) /*&& gridView.getNodeId().equals(nodeId)*/) {
                    		DmsGridViewsDBObject defaultView = DmsGridViewsDBObject.getDefaultViewByNode(nodeId , CurrentESSession.getUserCode());
                    		if (makeDefault && null != defaultView){
	                              defaultView.setIsDeafult("false");
	                              defaultView.save();
	                              gridView.setIsDeafult("true");
	                         }else if(!makeDefault){
	                        	 gridView.setIsDeafult("false");
	                         }else{
	                        	 gridView.setIsDeafult("true");
	                         }
	                         gridView.save();
                    	}else {
                            throw new DMSException(DMS_ERROR.CANT_MODIFY_VIEW , new IllegalArgumentException());
                    	}
                    }
                    else if (null != absoulteDefaultView)
                    {
                         throw new DMSException(DMS_ERROR.CANT_MODIFY_DEFAULT , new IllegalArgumentException());
                    }
                    
                    /*if (!makeDefault)
                    {
                         gridView.setIsDeafult("false");
                    }*/
                    gridView.setViewName(viewName);
                    gridView.save();
                    
               }
               
               vFieldsWhereNodeId.add(new Field(DmsViewFieldsDBObject.TABLE.VIEW_ID , viewId , Types.VARCHAR));
               ObjectsFactory<DmsViewFieldsDBObject> fieldsObjectFactory = new ObjectsFactory<DmsViewFieldsDBObject>(DmsViewFieldsDBObject.class ,
                         DmsViewFieldsDBObject.getDMSDBName() , DmsViewFieldsDBObject.TABLE.TABLE_NAME);
               
               fieldsObjectFactory.deleteBatch(fieldsObjectFactory.list(null , vFieldsWhereNodeId,null));
               
               ObjectList<DmsViewFieldsDBObject> newItems = new ObjectList<DmsViewFieldsDBObject>();
               DmsViewFieldsDBObject aNewFieldObject = null;
               String[] fieldSplit;
               for (String field : fields)
               {
                    
                    if (field.contains("^"))
                    {
                         fieldSplit = field.split("\\^");
                         
                         aNewFieldObject = new DmsViewFieldsDBObject();
                         aNewFieldObject.setField(fieldSplit[1]);
                         aNewFieldObject.setViewId(viewId);
                         aNewFieldObject.setRank(fieldSplit[2]);
                         aNewFieldObject.setTableNameF(fieldSplit[0]);
                         aNewFieldObject.setTarget(fieldSplit[3]);
                         
                         newItems.add(aNewFieldObject);
                    }
                    else
                    {
                         throw new DMSException(DMS_ERROR.VIEW_FIELDS_ERROR);
                    }
                    
               }
               
               fieldsObjectFactory.saveList(newItems , Perm.insertPerm());
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
               throw e;
               
          }
          
     }
     
     public void deleteView(String viewId) throws DMSException
     {
          
          List<Field> vFieldsWhereNodeId = null;
          ObjectsFactory<DmsViewFieldsDBObject> fieldsObjectFactory = null;
          try
          {
               DmsGridViewsDBObject gridView = new DmsGridViewsDBObject(viewId);
               vFieldsWhereNodeId = new ArrayList<>();
			if (gridView.getIsDeafult().equalsIgnoreCase("true")
					&& (gridView.getForGrid() == null || gridView.getForGrid().isEmpty())
					&& (gridView.getUserCode() == null || gridView.getUserCode().isEmpty()))
               {
                    throw new DMSException(DMS_ERROR.CANT_MODIFY_DEFAULT);
               }
               vFieldsWhereNodeId.add(new Field(DmsViewFieldsDBObject.TABLE.VIEW_ID , viewId , Types.VARCHAR));
               fieldsObjectFactory = new ObjectsFactory<DmsViewFieldsDBObject>(DmsViewFieldsDBObject.class , DmsViewFieldsDBObject.getDMSDBName() ,
                         DmsViewFieldsDBObject.TABLE.TABLE_NAME);
               
               fieldsObjectFactory.deleteBatch(fieldsObjectFactory.list(null , vFieldsWhereNodeId,null));
               gridView.delete();
               
          }
          catch (DMSException e)
          {
               // TODO Auto-generated catch block
               throw e;
          }
          catch (Exception e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
               throw new DMSException(DMS_ERROR.VIEW_FIELDS_ERROR , e);
          }
          
     }
     
}
