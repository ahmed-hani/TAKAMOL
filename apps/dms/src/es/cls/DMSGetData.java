
package es.cls;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.dms.baseclass.DMSBaseClass;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.ContentTypedDocument;
import es.cls.dms.service.DMSService;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.srv.GetDMSRecords;

public class DMSGetData extends DMSBaseClass
{
     
     String                     userCode        = null;
     String                     language        = CurrentESSession.getPreferedUserLanguage();
     static int                 maxRows         = 500;
     
     public static final String recordSeparator = "%%";
     
     public DMSGetData()
     {
          
     }
     
     public static String getTableXMLData(String strTableName, String whereConditions, clsParams _params, TreeMap<String, String[]> extraParamsDt,
               boolean isMultipleContentType, String FieldList) throws Exception
     {
          return getTableXMLData(DMSService.DBName,strTableName, whereConditions,  _params, extraParamsDt,
                    isMultipleContentType, FieldList) ;
     }
     public static String getTableXMLData(String DBName ,String strTableName, String whereConditions, clsParams _params, TreeMap<String, String[]> extraParamsDt,
               boolean isMultipleContentType, String FieldList) throws Exception
     {
          GetDMSRecords esRec = new GetDMSRecords();
          // HDSUtilities hds ....
          clsParams params = null;
          
          TreeMap<String, String[]> extraParams = new TreeMap<String, String[]>();
          HttpServletRequest wrappedRequest;
          
          // extraParams.put("record", new String[]{recordKey});
          extraParams.put("TableName" , new String[] {
                    strTableName });
          extraParams.put("DBName" , new String[] {DBName});
          extraParams.put("LinkType" , new String[] {
                    "both" });
          
          if (FieldList != null && !StringUtils.isEmpty(FieldList))
          {
               
               extraParams.put("FieldList" , new String[] {
                         FieldList });
               
          }
          // extraParams.put("Count", new String[] { "yes" });
          
          /*
           * datatable handling
           */
          // paging
          HttpServletRequest request = _params.getReqObj();
          if (request.getParameter("start") != null && request.getParameter("length") != null && request.getParameter("start").length() > 0
                    && request.getParameter("length").length() > 0)
          {
               
               String lastRec = Integer.toString((Integer.parseInt(request.getParameter("start").toString()) + 1));
               extraParams.put("LastRec" , new String[] {
                         lastRec });
               maxRows = Integer.parseInt(request.getParameter("length").toString());
               extraParams.put("MaxRows" , new String[] {
                         Integer.toString(maxRows) });
               extraParams.put("Action" , new String[] {
                         "next" });
               
          }
          else
          {
               extraParams.put("maxRows" , new String[] {
                         "10" });
          }
          
          // Handling search for datatable
          if (request.getParameter("search[value]") != null && request.getParameter("search[value]").length() > 0)
          {
               
               String searchValue = request.getParameter("search[value]").toString();
               TableDesc tdesc = new TableDesc(DMSService.DBName , strTableName);
               List<EsDbField> tableMinFields = tdesc.getMinFields();
               
               if (isMultipleContentType)
               {
                    whereConditions += " AND ((";
               }
               else
               {
                    whereConditions += " AND (";
               }
               for (int i = 0; i < tableMinFields.size(); i++)
               {
                    whereConditions += "LOWER(" + tableMinFields.get(i).getName() + ") LIKE '%" + searchValue.toLowerCase() + "%' OR ";
               }
               whereConditions += " )";
               
               StringBuilder sb = new StringBuilder(whereConditions);
               whereConditions = sb.replace(sb.lastIndexOf("OR") , sb.lastIndexOf("OR") + 2 , "").toString();
               
          }
          
          if (whereConditions != "" && whereConditions != null)
          {
               
               if (whereConditions.startsWith(" AND"))
                    whereConditions = whereConditions.replaceFirst("AND" , "");
               
               if (whereConditions.endsWith("AND "))
                    whereConditions = whereConditions.substring(0 , whereConditions.lastIndexOf("AND"));
               extraParams.put("Where" , new String[] {
                         whereConditions });
               
               System.out.println("\n\n\n\n\n"+whereConditions+"\n\n\n\n\n");
          }
          
          /*
           * base Grid addition parameters to include in the request
           */
          if (extraParamsDt != null && extraParamsDt.size() > 0)
          {
               extraParams.putAll(extraParamsDt);
          }
          
          /*
           * TableDesc tdesc = new TableDesc(DMSService.DBName,strTableName); extraParams.put("OrderBy", new String[] { tdesc.getUKField() }); extraParams.put("SortType", new String[] { "DESC" }); //tdesc.clearDesc(); tdesc =null;
           */
          StringBuffer resXml = null;
          
          wrappedRequest = new PrettyFacesWrappedRequest(_params.getReqObj() , extraParams);
          params = new clsParams(wrappedRequest , _params.getRespObj() , wrappedRequest.getServletContext());
          if (params.checkTemplate() && params.initParams() && params.checkParams())
          {
               resXml = new StringBuffer(8192);
               Vector<HashtableParams> vctParams = params.getVector();
               for (int i = 0; i < vctParams.size(); i++)
               {
                    HashtableParams hsParam = vctParams.elementAt(i);
                    esRec.doOneParamBlock(params , wrappedRequest , hsParam , i , resXml);
                    // no need for above code, i should write esRec.doPost(...)
               }
          }
          params.close();
          String resJson = DMSService.deleteXmlHeader(resXml.toString());
          esRec.destroy();
          return resJson;
     }
     
     public static JSONObject geNodeContentTypeMinHeaders(long contentTable) throws Exception
     {
          TableDesc tabledesc = new TableDesc(String.valueOf(contentTable));
          
          JSONObject joHeader = new JSONObject();
          JSONObject joTmp = null;
          // JSONObject json = XML.toJSONObject(table.getTable().getFields());
          List<EsDbField> tableMinFields = tabledesc.getMinFields();
          
          joTmp = new JSONObject();
          joTmp.put("Name" ,
                    "\u003ca class=\u0027GridPreviewIcon\u0027 id=\u0027ToggleFilter\u0027\u003e\u003ci title=\u0027Expand/Collapse\u0027 class=\"fa fa-lg FilterIcon GridIconLeft\"\u003e\u003c/i\u003e\u003c/a\u003e");
          
          joTmp.put("Value" , "Icon");
          
          joTmp.put("Type" , "Icon");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          joTmp.put("Name" , "");
          
          joTmp.put("Value" , "Preview");
          
          joTmp.put("Type" , "Preview");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          
          for (int i = 0; i < tableMinFields.size(); i++)
          {
               
               joTmp = new JSONObject();
               
               joTmp.put("Name" , clsStaticData.transKeyWord(tableMinFields.get(i).getName() , CurrentESSession.getPreferedUserLanguage()));
               joTmp.put("Value" , tableMinFields.get(i).getName());
               joTmp.put("Type" , tableMinFields.get(i).getDesc());
               joTmp.put("is" , "aHead");
               joTmp.put("Hidden" , false);
               
               joHeader.append("ColumnsHeader" , joTmp);
               
          }
          
          return joHeader;
     }
     
     public static String getLastNodeAdd(String nodeId)
     {
          String childId = StringUtils.EMPTY;
          try
          {
               
               childId = SqlTool.selectOneString(DMSService.DBName , "SELECT MAX(DKEY) FROM HDSNODE WHERE FATHER_ID=" + nodeId);
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          return childId;
     }
     
     public static String getFieldType(TableDesc tdesc, String fieldName)
     {
          
          String retVal = "Text";
          
          String controlSet = tdesc.getFieldProp(fieldName , "control");
          
          if (controlSet != null && controlSet != "")
          {
               if (controlSet.contains("link"))
               {
                    // link_autocompleter:DBName=dPortal;TableName=CSUSER;SrcFields=FIRSTNAME;DestFields=NAME_lbl;ReturnField=DKEY;
                    if (controlSet.startsWith("link_autocompleter"))
                    {
                         // TODO
                         retVal = "choice";
                    }
                    else
                    {
                         retVal = "choice";
                    }
               }
               else
                    retVal = controlSet;
          }
          else
               retVal = tdesc.getFieldProp(fieldName , "formType");
          
          if (retVal.startsWith("hijridate:"))
          {
               retVal = "HijriDate";
          }
          else if (retVal.contains("date"))
          {
               retVal = "DateTime";
          }
          else
          {
               if (retVal.contains("ES_TextBox"))
                    retVal = "Text";
          }
          
          return retVal;
     }
     
     public static JSONObject getStaticTableHeaders() throws Exception
     {
          
          JSONObject joHeader = new JSONObject();
          
          JSONObject joTmp = new JSONObject();
          
          joTmp.put("Name" ,
                    "\u003ca class=\u0027GridPreviewIcon\u0027 id=\u0027ToggleFilter\u0027\u003e\u003ci title=\u0027Expand/Collapse\u0027 class=\"fa fa-lg FilterIcon GridIconLeft\"\u003e\u003c/i\u003e\u003c/a\u003e");
          
          joTmp.put("Value" , "Icon");
          
          joTmp.put("Type" , "Icon");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          joTmp.put("Name" , "");
          
          joTmp.put("Value" , "Preview");
          
          joTmp.put("Type" , "Preview");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          joTmp.put("Name" , clsStaticData.transKeyWord("Name" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "LinkFilename");
          
          joTmp.put("Type" , "Computed");
          
          joTmp.put("Hidden" , false);
          
          // // joHeader.append("ColumnsHeader", joTmp);
          // joTmp = new JSONObject();
          // joTmp.put("Name", "Name");
          //
          // joTmp.put("Value", "FileLeafRef");
          //
          // joTmp.put("Type", "File");
          //
          // joTmp.put("Hidden", false);y
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          joTmp.put("Name" , clsStaticData.transKeyWord("Modified" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Modified");
          
          joTmp.put("Type" , "DateTime");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          joTmp.put("Name" , clsStaticData.transKeyWord("Modified_By" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Editor");
          
          joTmp.put("Type" , "Computed");
          
          joTmp.put("Hidden" , false);
          
          // joHeader.append("ColumnsHeader", joTmp);
          // joTmp = new JSONObject();
          //
          // joTmp.put("Name", "Name");
          //
          // joTmp.put("Value", "LinkFilenameNoMenu");
          //
          // joTmp.put("Type", "Computed");
          //
          // joTmp.put("Hidden", false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          joTmp = new JSONObject();
          
          joTmp.put("Name" , clsStaticData.transKeyWord("Created" , CurrentESSession.getPreferedUserLanguage()));
          
          joTmp.put("Value" , "Created");
          
          joTmp.put("Type" , "DateTime");
          
          joTmp.put("Hidden" , false);
          
          joHeader.append("ColumnsHeader" , joTmp);
          
          return joHeader;
     }
     
     public String getConvnstionName(String DocName, String nodeId, String contentTypeTableName, DBObject object) throws Exception
     {
          
          /*
           * Naming Convention 1- check if NC is defined for the specific node and contentType
           */
          String resultFileName = StringUtils.EMPTY;
          String[] records = SqlTool.selectOneRecordToStringArray(DMSService.DBName ,
                    "SELECT NAMING_CONVENTION, OPERATOR FROM DMSNODE_NAMECONV WHERE NODEID=" + String.valueOf(nodeId) + " AND CTTYPETBLNAME ='"
                              + contentTypeTableName + "'" ,
                    2);
          if (records != null)
          {
               String namingConvention = records[0];
               String operator = records[1];
               String[] namesToEvaluate = namingConvention.split(operator);
               if (namesToEvaluate != null)
               {
                    Vector<String> keywords = SqlTool.selectFirstColumnToVector(DMSService.DBName , "SELECT KEYWORD FROM DMSKEY_NAMECONV");
                    for (String field : namesToEvaluate)
                    {
                         // if filed is a keyword (date, version, filename .. )
                         if (keywords.contains(field))
                         {
                              switch (field.toUpperCase()) {
                                   case "DATE":
                                        Date date = new Date();
                                        String modifiedDate = new SimpleDateFormat("yyyy-MM-dd").format(date);
                                        resultFileName += modifiedDate;
                                        resultFileName += operator;
                                        break;
                                   case "FILENAME":
                                        resultFileName += FilenameUtils.getBaseName(DocName);
                                        resultFileName += operator;
                                        break;
                                   default:
                                        break;
                              }
                         }
                         else
                         {
                              if (object.getAttribute(field.toUpperCase()) != null && object.getAttribute(field.toUpperCase()).toString() != null)
                              {
                                   resultFileName += object.getAttribute(field.toUpperCase()).toString();
                                   resultFileName += operator;
                              }
                         }
                    }
                    // remove last operator
                    resultFileName = resultFileName.substring(0 , resultFileName.length() - 1);
                    
                    // add the file extension
                    resultFileName += "." + FilenameUtils.getExtension(DocName);
                    return resultFileName;
               }
               else
               {
                    return DocName;
               }
               
          }
          else
          {
               return DocName;
          }
          
     }
               
     /**
      * @return the maxRows
      */
     public static int getMaxRows()
     {
          return maxRows;
     }
     
     /**
      * @param maxRows
      *             the maxRows to set
      */
     public static void setMaxRows(int maxRows)
     {
          DMSGetData.maxRows = maxRows;
     }
          
}
