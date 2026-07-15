package es.cls.dms.dbo;

import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import es.cls.core.service.ServiceManager;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.session.CurrentESSession;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsTools;

public class Route extends DMSObject
{
     
     public static final class Table
     {
          public static final String TableName       = "DMSROUTE";
          public static final String ViewName        = "V_DMSROUTE";
          public static final String DKEY            = "DKEY";
          public static final String DOC_ID          = "DOC_ID";
          
          public static final String EXPIERY_DATE    = "EXPIERY_DATE";
          public static final String PURPOSE         = "PURPOSE";
          public static final String PURPOSE_NAME    = "PURPOSE_NAME";
          public static final String ROUTE_COMMENTS  = "ROUTE_COMMENTS";
          public static final String ROUTE_FROM      = "ROUTE_FROM";
          public static final String ROUTE_PARENT_ID = "ROUTE_PARENT_ID";
          public static final String ROUTE_TO        = "ROUTE_TO";
          public static final String STATUS          = "STATUS";
          public static final String ROUTE_TRACK     = "ROUTE_TRACK";
          public static final String DESCRIPTION     = "DESCRIPTION";
          public static final String CREATE_DATE     = "CREATE_DATE";
          public static final String CLOSE_DATE     = "CLOSE_DATE";
          public static final String DOC_URI         = "DOC_URI";

     }
     
     public Route() throws Exception
     {
          super(Table.TableName);
     }
     
     public Route(String id) throws Exception
     {
          super(Table.TableName , id);
     }
     
     public ObjectList<Route> getRoute_InBoxList(String routeChoice, String userCode, Map<String, String> orderMap) throws Exception
     {
          
          /*
           * select * from DMSROUTE where ROUTE_TO=admin and STATUS= routeChoice and STATUS!= 'CLOSED'
           */
          ConcurrentHashMap<String, TableDesc> dmsTablesMap = DmsStaticData.getInstance().getDmsTablesMap();
          ObjectList<Route> routeList = null;
          DBUtil dbData = null;
          DBUtil dbDataPortal = null;
          try
          {
        	   dbData = new DBUtil("DMS");
        	   dbDataPortal = new DBUtil();
        	    
        	   String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "");
        	   TableDesc tDesc = new TableDesc("DMS",Route.Table.ViewName);
               List<Field> vFieldsWhereDocumentId = new ArrayList<>();
               vFieldsWhereDocumentId.add(new Field(Route.Table.ROUTE_TO , userCode , Types.NVARCHAR));
               // vFieldsWhereDocumentId.add(new Field(Route.Table.STATUS, routeChoice , Types.NVARCHAR));
               String language = CurrentESSession.getAttributeString("language1", "");
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
//               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA ,Route.Table.TableName , DmsQueries.STAR));
               queryBuffer.append("V_DMSROUTE.NODE_ID, V_DMSROUTE.CODE, V_DMSROUTE.PERMISSION, V_DMSROUTE.DKEY, V_DMSROUTE.DOC_ID, V_DMSROUTE.TABLE_NAME, V_DMSROUTE.DOC_URI");
               queryBuffer.append(",(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_FROM  COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_FROM ");
    		   queryBuffer.append(",(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_TO COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_TO");
    		   queryBuffer.append(",V_DMSROUTE.EXPIERY_DATE, REPLACE(V_DMSROUTE.ROUTE_COMMENTS,'<br/>Reply<br/>','<br/>"+clsStaticData.transKeyWord("Reply", language)+"<br/>') ROUTE_COMMENTS,V_DMSROUTE.ROUTE_PARENT_ID ,V_DMSROUTE.PURPOSE");
    		   queryBuffer.append(",V_DMSROUTE.STATUS ,(select name_"+language+" from DMS_ROUTE_PURPOSE where dkey = V_DMSROUTE.PURPOSE ) PURPOSE_NAME");
    		   queryBuffer.append(",V_DMSROUTE.ROUTE_TRACK ,V_DMSROUTE.DESCRIPTION ,V_DMSROUTE.TABLENAME ,V_DMSROUTE.CNTNTID ,V_DMSROUTE.USERCREAT");
    		   queryBuffer.append(",V_DMSROUTE.DATECREAT ,V_DMSROUTE.DATEMODIF ");
               
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(Route.Table.ViewName);
               // INNER JOIN HDSDATALST ON DMSROUTE.DOC_ID = HDSDATALST.DKEY
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(hdsTools.T_HDSDATALST.TableName);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.DOC_ID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.DKEY));
               //
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.ROUTE_TO));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.STATUS));
               queryBuffer.append(DmsQueries.IN_EXPRESSION);
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               queryBuffer.append(routeChoice);
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.STATUS));
               queryBuffer.append(DmsQueries.NOT_EQUAL_EXPRESSION);
               queryBuffer.append("'CLOSED'");
               
               TableDesc routeTable = dmsTablesMap.get(Table.ViewName);
               
               List<String> routeTableFields = routeTable.getAllFieldsCollection();
               
               for (Map.Entry<String, String> entry : orderMap.entrySet())
               {
                    
                    if (routeTableFields.contains(entry.getKey()) || routeTableFields.equals("RouteOn"))
                    {
                         
                         queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
                         queryBuffer.append(entry.getKey() + " ");
                         queryBuffer.append(entry.getValue() + " ");
                         
                    }
                    
                    // do something with key and/or tab
               }
               if(tDesc.getIdentFieldsWithSortOrder().length() > 0)
               {
            	   queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
            	   queryBuffer.append(tDesc.getIdentFieldsWithSortOrder());            	   
               }
               
               routeList = new ObjectsFactory<Route>(Route.class , DMSService.DBName , Route.Table.ViewName).listByStatment(queryBuffer.toString() ,
                         vFieldsWhereDocumentId, null);
               return routeList;
          }
          catch (Exception e)
          {
        	  e.printStackTrace();
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          finally {
        	  DBUtil.close(dbData);
        	  DBUtil.close(dbDataPortal);
          }
          
     }
     
     public ObjectList<Route> getRoute_OutBoxList(String routeChoice, String userCode, Map<String, String> orderMap) throws DMSException
     {
          
          /*
           * select * from DMSROUTE where ROUTE_TO=admin and STATUS IN ();routeChoice
           */
         DBUtil dbData = null;
         DBUtil dbDataPortal = null;
          ObjectList<Route> routeList = null;
          try
          {
       	   	   String dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "");
       	       dbData = new DBUtil("DMS");
       	       dbDataPortal = new DBUtil();
       	       TableDesc tDesc = new TableDesc("DMS",Route.Table.ViewName);
               ConcurrentHashMap<String, TableDesc> dmsTablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               String language = CurrentESSession.getAttributeString("language1", "");
               List<Field> vFieldsWhereDocumentId = new ArrayList<>();
               vFieldsWhereDocumentId.add(new Field(Route.Table.ROUTE_FROM , userCode , Types.NVARCHAR));
               // vFieldsWhereDocumentId.add(new Field(Route.Table.STATUS, routeChoice , Types.NVARCHAR));
               
               StringBuffer queryBuffer = new StringBuffer();
               
               queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
//               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA ,Route.Table.TableName , DmsQueries.STAR));
               queryBuffer.append("V_DMSROUTE.NODE_ID, V_DMSROUTE.CODE, V_DMSROUTE.PERMISSION, V_DMSROUTE.DKEY, V_DMSROUTE.DOC_ID, V_DMSROUTE.TABLE_NAME, V_DMSROUTE.DOC_URI");
               queryBuffer.append(",(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_FROM COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_FROM ");
    		   queryBuffer.append(",(select UV.USERNAME"+language+" from "+dPortalSchema+"..CSUSERVIEW UV where V_DMSROUTE.ROUTE_TO COLLATE Latin1_General_CI_AS = UV.USERCODE COLLATE Latin1_General_CI_AS) ROUTE_TO");
    		   queryBuffer.append(",V_DMSROUTE.EXPIERY_DATE, REPLACE(V_DMSROUTE.ROUTE_COMMENTS,'<br/>Reply<br/>','<br/>"+clsStaticData.transKeyWord("Reply", language)+"<br/>') ROUTE_COMMENTS ,V_DMSROUTE.ROUTE_PARENT_ID ,V_DMSROUTE.PURPOSE");
    		   queryBuffer.append(",V_DMSROUTE.STATUS ,(select name_"+language+" from DMS_ROUTE_PURPOSE where dkey = V_DMSROUTE.PURPOSE ) PURPOSE_NAME");
    		   queryBuffer.append(",V_DMSROUTE.ROUTE_TRACK ,V_DMSROUTE.DESCRIPTION ,V_DMSROUTE.TABLENAME ,V_DMSROUTE.CNTNTID ,V_DMSROUTE.USERCREAT");
    		   queryBuffer.append(",V_DMSROUTE.DATECREAT ,V_DMSROUTE.DATEMODIF ");
               
               queryBuffer.append(DmsQueries.FROM_EXPRESSION);
               queryBuffer.append(Route.Table.ViewName);
               
               // INNER JOIN HDSDATALST ON DMSROUTE.DOC_ID = HDSDATALST.DKEY
               queryBuffer.append(DmsQueries.INNER_JOIN);
               queryBuffer.append(hdsTools.T_HDSDATALST.TableName);
               queryBuffer.append(DmsQueries.ON_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.DOC_ID));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.DKEY));
               //
               queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.ROUTE_FROM));
               queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
               queryBuffer.append(DmsQueries.AND_EXPRESSION);
               queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , Route.Table.ViewName , Route.Table.STATUS));
               queryBuffer.append(DmsQueries.IN_EXPRESSION);
               queryBuffer.append(DmsQueries.OPENING_BRACKET);
               queryBuffer.append(routeChoice);
               queryBuffer.append(DmsQueries.CLOSING_BRACKET);
               
               TableDesc routeTable = dmsTablesMap.get(Table.ViewName);
               
               List<String> routeTableFields = routeTable.getAllFieldsCollection();
               
               for (Map.Entry<String, String> entry : orderMap.entrySet())
               {
                    
                    if (routeTableFields.contains(entry.getKey()) || entry.getKey().equals("RouteOn"))
                    {
                         
                         queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
                         if (entry.getKey().equals("RouteOn"))
                              
                              queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA , hdsTools.T_HDSDATALST.TableName , hdsTools.T_HDSDATALST.NAME) + " ");
                         else
                              queryBuffer.append(entry.getKey() + " ");
                         queryBuffer.append(entry.getValue() + " ");
                         
                    }
                    
                    // do something with key and/or tab
               }
               if(tDesc.getIdentFieldsWithSortOrder().length() > 0)
               {
            	   queryBuffer.append(DmsQueries.ORDER_EXPRESSION);
            	   queryBuffer.append(tDesc.getIdentFieldsWithSortOrder());            	   
               }
               
               routeList = new ObjectsFactory<Route>(Route.class , DMSService.DBName , Route.Table.TableName).listByStatment(queryBuffer.toString() ,
                         vFieldsWhereDocumentId, null);
               return routeList;
          }
          catch (Exception e)
          {
               throw new DMSException(DMS_ERROR.ERROR , e);
          }
          finally {
        	  DBUtil.close(dbData);
        	  DBUtil.close(dbDataPortal);
          }
          
     }
     
}
