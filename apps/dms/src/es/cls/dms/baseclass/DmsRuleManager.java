package es.cls.dms.baseclass;

import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.commons.lang.StringUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.service.ServiceImpl;
import es.cls.core.tools.MiscTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DmsRuleDBObject;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsTools;

public class DmsRuleManager
{
	private static final ServiceImpl dmsService = (ServiceImpl) clsStaticData._serviceManager.getService(DMSService.DMS_SERVICE_NAME);
     /**
     * Get rules corresponding to a profiles
     * @param dataType
     * @return
     * @throws Exception
     */
    public ObjectList<DmsRuleDBObject> getRulesOfDataType(long dataType) throws Exception
     {
          
          ArrayList<Field> rulesWhereCond = new ArrayList<>();
          ObjectsFactory<DmsRuleDBObject> rulesObjectsFact = new ObjectsFactory<DmsRuleDBObject>(DmsRuleDBObject.class , DMSService.DBName ,
                    hdsTools.T_HDSRULESOBJ.TableName);
          
          rulesWhereCond.add(new Field(hdsTools.T_HDSRULESOBJ.DATATYPE , dataType , Types.VARCHAR));
          
          return rulesObjectsFact.list(null , rulesWhereCond,null);
          
     }
    
	public ObjectList<DmsRuleDBObject> getRulesOfFolderList(List<Long> folderList) throws Exception {
		if (null == folderList || folderList.isEmpty()) {
			return null;
		}
		java.util.ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
		java.util.ArrayList<String> parameterList = new ArrayList<String>();
		for (Long id : folderList) {
			parameterList.add(DmsQueries.QUESTION_MARK);
			fieldList.add(new DBUtil.Field("HRO_NODEDEST", id, Types.INTEGER));
		}

		ObjectsFactory<DmsRuleDBObject> factory = new ObjectsFactory<DmsRuleDBObject>(DmsRuleDBObject.class,
				DMSService.DBName, "HDSRULESOBJ");

		return factory.listByStatment(MessageFormat.format("SELECT * FROM HDSRULESOBJ WHERE HRO_NODEDEST IN ({0})",
				MiscTool.collectionToString(parameterList, DmsQueries.COMMA)), fieldList, null);
	}
     
     public Set<String> getUsedFolderObjectFieldsFromRules(ObjectList<DmsRuleDBObject> rules)
     {
          HashSet<String> returnFields = new HashSet<String>();
          
          String ruleNodeNamePath;
          String ruleObjNamePath;
          String[] ruleObjNamePathSplit;
          String[] ruleNodeNamePathSplit;
          String[] folderPaths;
          String[] filePaths = null;
          String ruleSeprator;
          for (DmsRuleDBObject rule : rules)
          {
               ruleSeprator = (String) rule.getAttribute(hdsTools.T_HDSRULESOBJ.SEPPATH);
               ruleNodeNamePath = (String) rule.getAttribute(hdsTools.T_HDSRULESOBJ.NODENAME);
               ruleNodeNamePathSplit = ruleNodeNamePath.split("]");
               
//               folderPaths = ruleNodeNamePathSplit[1].split(StringEscapeUtils.escapeJava(ruleSeprator));
               folderPaths = ruleNodeNamePathSplit[0].split(StringEscapeUtils.escapeJava(ruleSeprator));
               
               for (String folderPath : folderPaths)
               {
                    if (folderPath.startsWith("${") && folderPath.endsWith("}"))
                    {
                         returnFields.add(folderPath.substring(2 , folderPath.length() - 1));
                         
                    }
               }
               
               ruleObjNamePath = (String) rule.getAttribute(hdsTools.T_HDSRULESOBJ.PATH);
               ruleObjNamePathSplit = ruleObjNamePath.split("]");
               if(ruleObjNamePathSplit.length > 1)
               {
            	   filePaths = StringUtils.substringsBetween(ruleObjNamePathSplit[1] , "${" , "}");
                   for (String filePath : filePaths)
                   {
                        returnFields.add(filePath);
                        
                   }
               }
               
               

          }
          
          return returnFields;
          
     }
         
}
