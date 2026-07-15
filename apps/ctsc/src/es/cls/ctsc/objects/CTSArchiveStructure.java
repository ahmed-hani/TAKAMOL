package es.cls.ctsc.objects;

import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.preference.CurrentCTSPreferences;


public class CTSArchiveStructure extends ACTSDBObject
{

/*	private boolean _loaded;
	private List<CTSArchiveStructure> _lstStruct;
	*/
	public static final class Table {
		public static final String TableName = "CTS_ARCH_STRUCT";
		public static final String DKEY = "DKEY";
		public static final String STRUCTURE_NAME = "STRUCTURE_NAME";
		public static final String STRUCTURE_DESCRIPTION = "STRUCTURE_DESCRIPTION";
		public static final String STRUCTURE_ORDER = "STRUCTURE_ORDER";
		public static final String STRUCTURE_TYPE = "STRUCTURE_TYPE";
		public static final String PARENT_DKEY = "PARENT_DKEY";
		public static final String PARENT_NAME = "PARENT_NAME";
		public static final String CREATED_BY = "CREATED_BY";
		public static final String CREATED_DATE = "CREATED_DATE";
		public static final String DEPARTMENT_KEY = "DEPARTMENT_KEY";
	}
	
	
	public CTSArchiveStructure() throws Exception {
		super(Table.TableName);
//		this._loaded = false;
//		this._lstStruct = new ArrayList<CTSArchiveStructure>();
	}
	
	public CTSArchiveStructure(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public static List<CTSArchiveStructure> getFilingPlan() throws Exception
	{
		CTSObjectsFactory<CTSArchiveStructure> factory = new CTSObjectsFactory<>(CTSArchiveStructure.class, CTSArchiveStructure.Table.TableName);
		String sql = "SELECT * FROM " + CTSArchiveStructure.Table.TableName +" WHERE DEPARTMENT_KEY = '"+ CurrentCTSPreferences.getUserDepartement()+"'"
				    +" order by "+Table.STRUCTURE_ORDER+" asc ";
		return factory.list(sql);
	}
	  
	public void addFilingPlan(String name, String desription, String parent, String order, String type) throws Exception
	{
//		String nameNew1 = new String(name.getBytes("ISO-8859-1"), "UTF-8");/* Charset.forName("UTF-8").encode(name);*/
//		String nameNew = URLDecoder.decode(nameNew1, "UTF-8");
		String 	 preference     =  null;
		preference= CurrentCTSPreferences.getUserDepartement();
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, name);
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_DESCRIPTION, desription);
		if(!parent.equalsIgnoreCase("0"))
			setAttribute(CTSArchiveStructure.Table.PARENT_DKEY, parent);
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_ORDER, order);
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_TYPE, type);
		setAttribute(CTSArchiveStructure.Table.CREATED_BY, CurrentESSession.getUserCode());
		setAttribute(CTSArchiveStructure.Table.DEPARTMENT_KEY, preference);
		save();
	}
	

	public void editFilingPlan(String name, String desription, String order) throws Exception
	{
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, name);
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_DESCRIPTION, desription);
		setAttribute(CTSArchiveStructure.Table.STRUCTURE_ORDER, order);
		save();
	}
	
/*	private void loadStruct() throws Exception {
		if (!_loaded) {
			CTSObjectsFactory<CTSArchiveStructure> factory = new CTSObjectsFactory<>(CTSArchiveStructure.class, CTSArchiveStructure.Table.TableName);
			String sql = "SELECT * FROM " + Table.TableName 
					    +" order by "+Table.STRUCTURE_ORDER+" asc ";
			
			_lstStruct = factory.list(sql);
			this._loaded = true;
			
			}
		}

	public Element getJDOMStructure() throws Exception {
		loadStruct();
		Element eltReturn = getChildStructFromParent(null, null);
		return eltReturn;

	}

	private Element getChildStructFromParent(Element eltReturn, CTSArchiveStructure parentStruct) throws Exception {
		String parent 		= "";
		String parentId 	= "";
		Element eltParent 	= null;
		if (eltReturn != null) 
		{
			parent = parentStruct.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, "");
			parentId = parentStruct.getStringAttribute(CTSArchiveStructure.Table.DKEY, "");
		} 
		else 
		{
			eltReturn = new Element("NODES");
		}
		for (CTSArchiveStructure struc : _lstStruct) 
		{
			// if
			// (parent.equalsIgnoreCase(struc.getStringAttribute(CTSArchiveStructure.Table.PARENT_NAME, "")))
			if (parentId.equalsIgnoreCase(struc.getStringAttribute(CTSArchiveStructure.Table.PARENT_DKEY, ""))) 
			{
				eltParent = struc.toJdom();
				eltReturn.addContent(eltParent);
				eltParent = getChildStructFromParent(eltParent, struc);
			}
		}
		return eltReturn;
	}

	
	
	@Override
	public Element toJdom() throws Exception {
		Element eltStruc = new Element("NODE");
		String structName=getStringAttribute(Table.STRUCTURE_NAME, "");
		eltStruc.setAttribute("NAME",structName );
		
		eltStruc.setAttribute("LABEL",clsStaticData.transKeyWord(structName, CurrentESSession.getPreferedUserLanguage()));
		eltStruc.setAttribute("PARENT_NAME", getStringAttribute(Table.PARENT_NAME, ""));
		eltStruc.setAttribute("PARENT_DKEY", getStringAttribute(Table.PARENT_DKEY, ""));
		eltStruc.setAttribute("ORDER", getStringAttribute(Table.STRUCTURE_ORDER, ""));
		eltStruc.setAttribute("DESCRIPTION", getStringAttribute(Table.STRUCTURE_DESCRIPTION, ""));
		eltStruc.setAttribute("SEARCH", clsStaticData.transKeyWord(structName, CurrentESSession.getPreferedUserLanguage()).toLowerCase());
		eltStruc.setAttribute("DKEY", getStringAttribute(Table.DKEY, ""));
		eltStruc.setAttribute("TYPE", getStringAttribute(Table.STRUCTURE_TYPE, ""));
		return eltStruc;
	}*/
	
	
}
