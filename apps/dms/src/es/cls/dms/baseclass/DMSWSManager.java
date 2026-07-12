package es.cls.dms.baseclass;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Vector;

import org.apache.commons.lang.StringUtils;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.FilteredTableDesc;
import es.cls.dms.coreext.definitions.ViewList;
import es.cls.dms.coreext.definitions.ViewObject;
import es.cls.dms.coreext.definitions.ViewsFactory;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.service.DMSService;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;

public class DMSWSManager {
	
	public org.jdom.Element buildNodes(boolean bGetTBDesc) throws Exception
	{
		Element eltNodes = new Element("NODES");
		Element eltNode = null;
		Element eltNodeId = null;
		Element eltNodeName = null;
		Element eltNodeProfileURI = null;
		Element eltNodeProfileDesc = null;
		Element eltNodeTableName = null;
		Element eltNodeTableDesc = null;
		Element eltNodeFields = null;
		ViewList<ViewObject> viewList = executeQuery();
		
		TableDesc tmpTableDesc = null;
		
		for(ViewObject viewObject: viewList)
		{
			eltNode = new Element("NODE");
			eltNodeId = new Element("NODE_ID");
			eltNodeName = new Element("NODE_NAME");
			eltNodeProfileURI = new Element("PROFILEURI");
			eltNodeProfileDesc = new Element("PROFILEDESC");
			eltNodeTableName = new Element("TABLENAME");
			eltNodeTableDesc = new Element("TABLEDESC");
			
			eltNodeId.setText(viewObject.getStringAttribute(hdsTools.T_HDSNODE.DKEY, StringUtils.EMPTY));
			eltNodeName.setText(viewObject.getStringAttribute(hdsTools.T_HDSNODE.NAME, StringUtils.EMPTY));
			eltNodeProfileDesc.setText(viewObject.getStringAttribute(DmsContentTypeObject.TABLE.DESCRIPTION, StringUtils.EMPTY));
			
			tmpTableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(viewObject.getStringAttribute(DmsContentTypeObject.TABLE.TABLE_ID, StringUtils.EMPTY));
			eltNodeTableName.setText(tmpTableDesc.getTableName());
			eltNodeTableDesc.setText(clsStaticData.transKeyWord(tmpTableDesc.getDescription(), "AR") );
			prfProfileAPI profile = new prfProfileAPI(DMSService.DBName, viewObject.getStringAttribute(DmsContentTypeObject.TABLE.HDSProfile, StringUtils.EMPTY));
			eltNodeProfileURI.setText(profile.toURI().toString());
			if(bGetTBDesc)
			{
				eltNodeFields = new Element("FIELDS");
				TableAPI tableApi = new TableAPI(tmpTableDesc.getDBName(), tmpTableDesc.getTableName());
				Element tmp = ESATools.xmlStringToJDOM(tableApi.getTable().getFields(), false, true, true);
				
				for(Object e : tmp.getChildren("field") )
				{
					if(((Element) e).getChild("insert").getText().equals("checked"))
					{
						eltNodeFields.addContent((Element)(((Element) e).clone()));
					}
				}
				
				
				
				
				
			}
			eltNode.addContent(eltNodeId);
			eltNode.addContent(eltNodeName);
			eltNode.addContent(eltNodeProfileURI);
			eltNode.addContent(eltNodeProfileDesc);
			eltNode.addContent(eltNodeTableName);
			eltNode.addContent(eltNodeTableDesc);
			eltNode.addContent(eltNodeFields);
			eltNodes.addContent(eltNode);
		}
		
		
		
		
		return eltNodes;
	}

	public ViewList<ViewObject> executeQuery() throws DMSException
	{
		return executeQuery("");
	}
	
	public ViewList<ViewObject> executeQuery(String nodeIds) throws DMSException
	{
		ViewsFactory<ViewObject> viewFactory = new ViewsFactory<ViewObject>(ViewObject.class, DMSService.DBName);
		ViewList<ViewObject> viewList = new ViewList<ViewObject>();
        ArrayList<FilteredTableDesc> filteredList = new ArrayList<FilteredTableDesc>();
        ArrayList<es.cls.core.db.DBUtil.Field> vFieldsWhere = new ArrayList<es.cls.core.db.DBUtil.Field>();
		//SqlTool.selectToVectorOfVectors(arg0, arg1, arg2);
        ArrayList<String> rolesList = new ArrayList<String>();
        String query = StringUtils.EMPTY;
        String roles = StringUtils.EMPTY;
        String roleFilter = StringUtils.EMPTY;
        try {
        	
        	String userId = CurrentESSession.getAttributeString("dkey", "");
        	rolesList = getRoleIdList(userId);
        	
        	if(rolesList != null && !rolesList.isEmpty() )
        	{
        		roleFilter = DmsQueries.OR_EXPRESSION;
        		roleFilter += DmsQueries.OPENING_BRACKET;
        		roleFilter += MessageFormat.format("{0} IN ({1})", MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT.ACTORID), MiscTool.collectionToString(rolesList, DmsQueries.COMMA));
        		roleFilter += DmsQueries.AND_EXPRESSION;
        		roleFilter += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT.ACTORTYPE), "'1'");
        		roleFilter += DmsQueries.CLOSING_BRACKET;
        	}
        	
			filteredList.add(new FilteredTableDesc(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSNODE.TableName), null));
			filteredList.add(new FilteredTableDesc(DmsStaticData.getInstance().getDmsTablesMap().get(hdsTools.T_HDSNODERIGHT.TableName), null));
			filteredList.add(new FilteredTableDesc(DmsStaticData.getInstance().getDmsTablesMap().get(DmsContentTypeObject.TABLE.TABLE_NAME), null));
			filteredList.add(new FilteredTableDesc(DmsStaticData.getInstance().getDmsTablesMap().get(DmsNodeContentTypeDbObject.TABLE.TABLE_NAME), null));
			filteredList.add(new FilteredTableDesc(DmsStaticData.getInstance().getDmsTablesMap().get(NodePropertiesDBObject.TABLE.TABLE_NAME), null));
			
			query = DmsQueries.SELECT_EXPRESSION+" distinct ";
			query += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,hdsTools.T_HDSNODE.TableName ,hdsTools.T_HDSNODE.DKEY);
			query += DmsQueries.COMMA;
			query += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,hdsTools.T_HDSNODE.TableName ,hdsTools.T_HDSNODE.NAME);
			query += DmsQueries.COMMA;
			query += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,DmsContentTypeObject.TABLE.TABLE_NAME ,DmsContentTypeObject.TABLE.DESCRIPTION);
			query += DmsQueries.COMMA;
			query += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,DmsContentTypeObject.TABLE.TABLE_NAME ,DmsContentTypeObject.TABLE.TABLE_ID);
			query += DmsQueries.COMMA;
			query += MessageFormat.format(DmsQueries.SIMPLE_CRITERIA,DmsContentTypeObject.TABLE.TABLE_NAME ,DmsContentTypeObject.TABLE.HDSProfile);			
			query += DmsQueries.FROM_EXPRESSION;
			query += hdsTools.T_HDSNODE.TableName;
			query += DmsQueries.COMMA;
			query += hdsTools.T_HDSNODERIGHT.TableName;
			query += DmsQueries.COMMA;
			query += DmsContentTypeObject.TABLE.TABLE_NAME;
			query += DmsQueries.COMMA;
			query += DmsNodeContentTypeDbObject.TABLE.TABLE_NAME;
			query += DmsQueries.COMMA;
			query += NodePropertiesDBObject.TABLE.TABLE_NAME;
			query += DmsQueries.WHERE_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODE.TableName, hdsTools.T_HDSNODE.DKEY), MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT.NODEID));
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT._0_READ), "'1'");
			query += DmsQueries.AND_EXPRESSION;
			query += DmsQueries.OPENING_BRACKET;
			query += DmsQueries.OPENING_BRACKET;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT.ACTORID), userId);
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODERIGHT.TableName, hdsTools.T_HDSNODERIGHT.ACTORTYPE), "'0'");
			query += DmsQueries.CLOSING_BRACKET;
			query +=roleFilter;
			query += DmsQueries.CLOSING_BRACKET;
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME, DmsNodeContentTypeDbObject.TABLE.NODEID), MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODE.TableName, hdsTools.T_HDSNODE.DKEY));
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, NodePropertiesDBObject.TABLE.TABLE_NAME, NodePropertiesDBObject.TABLE.NODEID), MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, hdsTools.T_HDSNODE.TableName, hdsTools.T_HDSNODE.DKEY));
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, NodePropertiesDBObject.TABLE.TABLE_NAME, NodePropertiesDBObject.TABLE.ISCONTENT), "1");
			query += DmsQueries.AND_EXPRESSION;
			query += MessageFormat.format(DmsQueries.EQUAL_CRITERIA, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsContentTypeObject.TABLE.TABLE_NAME, DmsContentTypeObject.TABLE.DKEY), MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsNodeContentTypeDbObject.TABLE.TABLE_NAME, DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID));
//			query += DmsQueries.AND_EXPRESSION;
//			query += MessageFormat.format(DmsQueries.IN_EXPRESSION, MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, DmsContentTypeObject.TABLE.TABLE_NAME, DmsContentTypeObject.TABLE.TYPE), "'R', 'F'");
			query += "AND DMS_CTTYPE2.TYPE IN ('R')";
			if(!nodeIds.isEmpty()) {
				query += "AND HDSNODE.DKEY IN ("+nodeIds+")";
			}

			System.out.println(nodeIds);
			System.out.println(query);
			viewList = viewFactory.list(query, filteredList, vFieldsWhere, null);
			System.out.println("viewList ----------------------------- " + viewList.size());
			return viewList;
		} catch (Exception e) {
			throw new DMSException(e.getMessage());
		}
	}
	
	private ArrayList<String> getRoleIdList(String userId) throws DMSException
	{
		ArrayList<String> roleIdList = new ArrayList<String>();
		Vector<RoleAPI> roleAPIVector = new Vector<RoleAPI>();
		try {
			UserAPI userApi = new UserAPI(new Long(userId).longValue());
			roleAPIVector = userApi.getRoles();
			for(RoleAPI roleAPI : roleAPIVector)
			{
				roleIdList.add(new Long( roleAPI.getRole().getRoleID()).toString());
			}
		} catch (NumberFormatException e) {
			// TODO Auto-generated catch block
			throw new DMSException(e.getMessage());
		} catch (ESException e) {
			// TODO Auto-generated catch block
			throw new DMSException(e.getMessage());
		}
		return roleIdList;
	}
}
