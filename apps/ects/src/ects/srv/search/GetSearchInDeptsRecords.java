package ects.srv.search;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.json.JSONObject;

import ects.cls.bo.search.AdvancedSearchService;
import ects.cls.dao.CreateQuery;
import ects.cls.dao.impl.CreateQueryFactory;
import ects.cls.util.Pagination;
import ects.cls.util.SearchFields;
import ects.cls.util.UmmalquraConverter;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.tools.ESException;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;

public class GetSearchInDeptsRecords extends ESServlet {

	private static final String TAG_RECCOUNT = "RecCount";
	private static final String TAG_INTMAXROWS = "intMaxRows";
	private static final String TAG_QUERY = "query";
	private static final SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		HashtableParams ht = new HashtableParams();
		clsParams params = null;

		try {

			params = new clsParams(request, response, getServletContext());

			if (params != null && params.checkTemplate() && params.initParams() && params.checkParams()) {

				HashtableParams hsParam = params.getVector().elementAt(0);

				Pagination.fillPagination(hsParam);

				JSONObject jGlobal = doOneParamBlock(params, request, hsParam);

				processJsonO(jGlobal, response);

			}
		} catch (RuntimeException r) {
			r.printStackTrace();
			Throwable e = r.getCause();
			if (!(e instanceof LicenseSameUserException)) {
				if (e instanceof ESException) {
					showMessage(params, ((ESException) e).getMsgCode(), ((ESException) e).getMsgArgs());
				} else if (e instanceof Exception) {
					showMessage(params, (Exception) e);
				}
			}
		} catch (ESException e) {
			showMessage(params, e.getMsgCode(), e.getMsgArgs());
			clsStaticData.tra.error(e.getMessage(), e);
		} catch (Exception e) {
			showMessage(params, e);
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}

	protected JSONObject doOneParamBlock(clsParams params, HttpServletRequest request, HashtableParams hsParam) throws Exception {

		JSONObject result = new JSONObject();

		String tableType = request.getParameter("TableType");

		boolean isSolrReady =  false;
		
		if(request.getParameter("isSolrReady") != null && request.getParameter("isSolrReady").equalsIgnoreCase("true") && "Parent".equalsIgnoreCase(tableType)){
			isSolrReady = true;
		}
		
		
		AdvancedSearchService advancedSearchService = new AdvancedSearchService(request.getParameter("NodeId"),
				request.getParameter("NodeName"));

		
		CreateQuery createQuery = CreateQueryFactory.getCreateQuery(isSolrReady);

		if ("Parent".equalsIgnoreCase(tableType)) {

			result = createQuery.getSearchInDeptsResult(params , hsParam, getAdvancedSearchVOObj(request), getSearchFieldsObj(request),
					getUserCredtinals(request), advancedSearchService.getTableDescInfo());

		} else if ("Child".equalsIgnoreCase(tableType)) {

			result = createQuery.getSubSearchResult(params , hsParam, advancedSearchService.getTableDescInfo(), getUserCredtinals(request),Long.parseLong(request.getParameter("FolderId")));
		}

		return result;
	}

	private AdvancedSearchVO getAdvancedSearchVOObj(HttpServletRequest request) {

		AdvancedSearchVO vo = new AdvancedSearchVO();

		vo.setReferenceNumber(request.getParameter("form[REFERENCE_NUMBER]"));
		vo.setYear((request.getParameter("form[YEAR]") != null && request.getParameter("form[YEAR]") != "" ) ? Long.parseLong(request.getParameter("form[YEAR]")) : 0);
		vo.setLabel(request.getParameter("form[LABEL]"));
		vo.setExternalReference(request.getParameter("form[EXTERNAL_REFERENCE]"));
		vo.setPrivacy(request.getParameter("form[PRIVACY]") != null ? Long.parseLong(request.getParameter("form[PRIVACY]")) : 0);
		vo.setSecrecy(request.getParameter("form[SECRECY]") != null ? Long.parseLong(request.getParameter("form[SECRECY]")) : 0);
		vo.setPriority(request.getParameter("form[PRIORITY]") != null ? Long.parseLong(request.getParameter("form[PRIORITY]")) : 0);
		vo.setImportance(request.getParameter("form[IMPORTANCE]") != null ? Long.parseLong(request.getParameter("form[IMPORTANCE]")) : 0);
		vo.setDecisionReferenceNumber(request.getParameter("form[DECISION_REFERENCE_NUMBER]"));
		vo.setFromInternal( (request.getParameter("form[TRANSFER_FROM_DEPT]") != null && request.getParameter("form[TRANSFER_FROM_DEPT]") != "") ? Long.parseLong(request.getParameter("form[TRANSFER_FROM_DEPT]")) : 0);
		vo.setToInternal((request.getParameter("form[TRANSFER_TO_DEPT]") != null && request.getParameter("form[TRANSFER_TO_DEPT]") != "") ? Long.parseLong(request.getParameter("form[TRANSFER_TO_DEPT]")) : 0);
		vo.setSource((request.getParameter("form[SOURCE]") != null && request.getParameter("form[SOURCE]") != "") ? Long.parseLong(request.getParameter("form[SOURCE]")) : 0);
		vo.setTarget((request.getParameter("form[TARGET]") != null && request.getParameter("form[TARGET]") != "") ? Long.parseLong(request.getParameter("form[TARGET]")) : 0);
		vo.setType(request.getParameter("form[TYPE]"));
		vo.setTransferType(request.getParameter("form[TRANSFER_TYPE]"));
		vo.setAccessAll(request.getParameter("form[ACCESSALL]") != null ? request.getParameter("form[ACCESSALL]") : null);
		vo.setNationality(request.getParameter("form[NATIONALITY]"));
		vo.setNationalId(request.getParameter("form[NATIONAL_ID]"));
		vo.setPersonNationalId(request.getParameter("form[PERSON_NATIONAL_ID]"));
		vo.setPersonName(request.getParameter("form[PERSON_NAME]"));
		vo.setPersonMobile(request.getParameter("form[PERSON_PHONE_NUMBER]"));
		vo.setMainSubject((request.getParameter("form[MAIN_SUBJECT]") != null && request.getParameter("form[MAIN_SUBJECT]") != "") ? Long.parseLong(request.getParameter("form[MAIN_SUBJECT]")) : 0);
		vo.setCaseNumber(request.getParameter("form[CASE_NUMBER]"));
		vo.setCaseSubject(request.getParameter("form[CASE_SUBJECT]"));
		vo.setCaseDate(request.getParameter("form[CASE_DATE]"));
		
		Date fromDate = null;
		Date toDate = null;

		if (request.getParameter("form[FROMDATE]") != null && request.getParameter("form[FROMDATE]") != "") {

			fromDate = UmmalquraConverter.convertFromHG(request.getParameter("form[FROMDATE]"));
			vo.setFromDate(formatter.format(fromDate));
		}

		if (request.getParameter("form[TODATE]") != null && request.getParameter("form[TODATE]") != "") {

			toDate = UmmalquraConverter.convertFromHG(request.getParameter("form[TODATE]"));
			vo.setToDate(formatter.format(toDate));
		}
		
		return vo;
	}

	private UserCredtinals getUserCredtinals(HttpServletRequest request) {

		HttpSession session = request.getSession();

		UserCredtinals userCredtinals = new UserCredtinals();
		userCredtinals.setSearchAll((String) session.getAttribute("USER_SEARCH_ALL"));
		userCredtinals.setBranch_id((String) session.getAttribute("branch_id"));
		userCredtinals.setUserId((String) session.getAttribute("ctsUserId"));
		userCredtinals.setDepts((String) session.getAttribute("ctsDepartments"));
		userCredtinals.setSearchAllPrivate((String) session.getAttribute("user_SEARCH_ALL_PRIVATE"));
		userCredtinals.setCtsActiveUser((String) session.getAttribute("ctsActiveUser"));
		userCredtinals.setNodeId(request.getParameter("NodeId"));
		userCredtinals.setNodeName(request.getParameter("NodeName"));

		return userCredtinals;

	}

	private SearchFields getSearchFieldsObj(HttpServletRequest request) {

		SearchFields searchFields = new SearchFields();
		searchFields.setAdditionalFilter(request.getParameter("additionalFilter"));
		return searchFields;
	}


	protected void processJsonO(JSONObject objJson, HttpServletResponse response) throws IOException {
		processString(objJson.toString(), "application/json", "UTF-8", response);
	}

	protected void processString(String text, String contentType, String encoding, HttpServletResponse response)
			throws IOException {
		if (contentType == null || contentType.length() == 0) {
			contentType = "Text/plain";
		}
		if (encoding == null || encoding.length() == 0) {
			encoding = clsStaticData.getDefaultEncoding();

		}
		response.setContentType(contentType);

		response.setCharacterEncoding(encoding);
		PrintWriter out = response.getWriter();
		out.write(text);
		out.close();
	}

}
