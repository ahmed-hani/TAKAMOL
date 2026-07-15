package ects.cls.dao;

import java.util.List;

import org.json.JSONObject;

import ects.cls.util.SearchFields;
import ects.cls.util.TableDescInfo;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;


public interface CreateQuery {

	public static final String TAG_RECCOUNT = "RecCount";
	public static final String TAG_INTMAXROWS = "intMaxRows";
	public static final String TAG_QUERY = "query";
	public static final String TAG_CONTROL = "control";
	public static final String TAG_VALUE = "value";
	public static final String TAG_DBDATA  = "dbData";
	final static String INBOX_QUERY = "inbox";
	final static String INBOX_SIGN_QUERY = "inboxSign";
	final static String INBOX_COMPLETE_QUERY = "inboxComplete";
	final static String INBOX_DELAYED_QUERY = "inboxDelayed";
	final static String TOTAL_QUERY = "total";
	final static String TOTAL_ELECTRONIC = "electronic";
	final static String CLOSED_WITH_DELAY_QUERY = "closedWithDelay";

	
	public String fillSearchFields(HashtableParams hsParam , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);

	public String fillOrderType(HashtableParams hsParam);

	public String generateSearchWhereCondition(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);
	
	public String generateHomeSearchWhereCondition(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);
	
	public String generateSearchInDeptsWhereCondition(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);
	
	public String generateGeneralSearchWhereCondition(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);

	public String generateGeneralSearchWhereConditionForLinks(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);

	public String generateSearchWhereConditionForMultipleTransfers(AdvancedSearchVO advancedSearchVO , UserCredtinals userCredtinals);
		
	public JSONObject getSearchResult(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
	
	public JSONObject getHomeSearchResult(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
	
	public JSONObject getSearchInDeptsResult(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
	
	public JSONObject getSubSearchResult(clsParams params, HashtableParams hsParam ,TableDescInfo tableDescInfo , UserCredtinals userCredtinals , Long folderId);
	
	public JSONObject getEnjazDashboardInfo(List<Long> depts , String fromDate , String toDate,Long userKey, String structReceiver , String branchId) throws Exception;

	public JSONObject getSearchResultForMultipleTransfers(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
	
	public JSONObject getGeneralSearchResult(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
	
	public JSONObject getGeneralSearchResultForLinks(clsParams params, HashtableParams hsParam ,AdvancedSearchVO advancedSearchVO , SearchFields searchFields , UserCredtinals userCredtinals , TableDescInfo tableDescInfo);
}
