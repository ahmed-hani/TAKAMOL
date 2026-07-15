package ects.cls.bo.search;

import java.util.List;

import org.json.JSONObject;

import ects.cls.dao.CreateQuery;
import ects.cls.util.SearchFields;
import ects.cls.util.TableDescInfo;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import es.cls.core.HashtableParams;


public class AdvancedSearchService {

	private HashtableParams hsParam;
	private AdvancedSearchVO advancedSearchVO;
	private UserCredtinals userCredtinals;
	private TableDescInfo tableDescInfo;
	private SearchFields searchFields;
	private CreateQuery createQuery;
	private JSONObject result;

	public AdvancedSearchService(String nodeId, String nodeName) throws Exception {

		this.tableDescInfo = new TableDescInfo(nodeId, nodeName);
		result = new JSONObject();
	}

	public JSONObject getColumnsDef() throws Exception {
		
		List<JSONObject> columnsDef = tableDescInfo.getColumsDesc();
		result.put("ColumnsDef", columnsDef);
		return result;
	}

	public JSONObject getResult() throws Exception {

		return result;
	}

	public TableDescInfo getTableDescInfo() {
		return tableDescInfo;
	}
	
}
