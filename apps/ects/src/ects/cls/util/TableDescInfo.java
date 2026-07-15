package ects.cls.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import es.cls.constants.CtsStaticData;
import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.session.CurrentESSession;

public class TableDescInfo implements Serializable {

	private String nodeId;
	private String nodeName;
	private String orderBy;
	private String dbName;
	private String tableName;
	private TableDesc tableDesc;

	public TableDescInfo(String nodeId, String nodeName) throws Exception {
		this.nodeId = nodeId;
		this.nodeName = nodeName;

		if (nodeId != null && !nodeId.equals("")) {

			dbName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
			tableName = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
			orderBy = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_ORDER_BY);

		} else if (nodeName != null && !nodeName.equals("")) {

			dbName = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
			tableName = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
			orderBy = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
					.get(CtsStaticData.CTS_MENU_CONFIG.MENU_ORDER_BY);
		}

		this.tableName = tableName;
		this.dbName = dbName;
		this.orderBy = orderBy;

		this.tableDesc = new TableDesc(dbName, tableName);
	}

	private JSONObject fillColumnInfo(EsDbField field) {

		try {

			JSONObject obj = new JSONObject();

			String control = tableDesc.getFieldProp(field.getName(), "control", "");
			String Show = tableDesc.getFieldProp(field.getName(), "Show");
			if (!control.contains("dt:hide")) {
				obj.put("Name", field.getName());
				obj.put("Description",
						clsStaticData.transKeyWord(field.getDesc(), CurrentESSession.getPreferedUserLanguage()));
				obj.put("control", control);
				obj.put("width", tableDesc.getFieldProp(field.getName(), "size"));
				obj.put("type", tableDesc.getFieldProp(field.getName(), "type"));
				return obj;
			}

			return null;

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public List<JSONObject> getColumsDesc() throws Exception {

		try {

			List<JSONObject> list = new ArrayList<JSONObject>();

			tableDesc.getMinFields().forEach(field -> {

				JSONObject obj = fillColumnInfo(field);

				if (obj != null)
					list.add(obj);
			});

			return list;
		} catch (Exception e) {
			e.printStackTrace();
			throw e;
		}
	}

	public TableDesc getTableDesc() {
		return tableDesc;
	}

	public String getNodeId() {
		return nodeId;
	}

	public String getNodeName() {
		return nodeName;
	}

	public String getOrderBy() {
		return orderBy;
	}

	public String getDbName() {
		return dbName;
	}

	public String getTableName() {
		return tableName;
	}

}
