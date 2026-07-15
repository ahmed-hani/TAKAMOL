package ects.srv.search;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.json.JSONObject;

import ects.cls.bo.search.AdvancedSearchService;
import ects.cls.util.SearchFields;
import ects.cls.util.UserCredtinals;
import ects.cls.vo.advancesearch.AdvancedSearchVO;
import es.cls.core.clsParams;
import es.srv.core.ESServlet;

/**
 * created By @MahmoudAmer(2020-03-18)
 */
public class AdvancedSearchResut extends ESServlet {

	private AdvancedSearchService advancedSearchService;

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		clsParams params = null;

		JSONObject result = new JSONObject();
		try {

			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {

/*				advancedSearchService = new AdvancedSearchService(params.getVector().get(0),
						getAdvancedSearchVOObj(request), getUserCredtinals(request), getSearchFieldsObj(request));
				
*/				result = advancedSearchService.getResult();
				
				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				
				PrintWriter out = response.getWriter();
				out.write(result.toString());
				out.close();

			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
	}

	private AdvancedSearchVO getAdvancedSearchVOObj(HttpServletRequest request) {

		AdvancedSearchVO vo = new AdvancedSearchVO();

		vo.setReferenceNumber(request.getParameter("form[REFERENCE_NUMBER]"));
		vo.setYear(request.getParameter("form[YEAR]") != null ? Long.parseLong(request.getParameter("form[YEAR]")) : 0);
		vo.setLabel(request.getParameter("form[LABEL]"));
		vo.setExternalReference(request.getParameter("form[EXTERNAL_REFERENCE]"));
		vo.setPrivacy(request.getParameter("form[PRIVACY]") != null ? Long.parseLong(request.getParameter("form[PRIVACY]")) : 0);
		vo.setSecrecy(request.getParameter("form[SECRECY]") != null ? Long.parseLong(request.getParameter("form[SECRECY]")) : 0);
		vo.setPriority(request.getParameter("form[PRIORITY]") != null ? Long.parseLong(request.getParameter("form[PRIORITY]")) : 0);
		vo.setImportance(request.getParameter("form[IMPORTANCE]") != null ? Long.parseLong(request.getParameter("form[IMPORTANCE]")) : 0);
		vo.setType(request.getParameter("form[TYPE]"));
		vo.setTransferType(request.getParameter("form[TRANSFER_TYPE]"));
		vo.setAccessAll(request.getParameter("form[ACCESSALL]") != null ? request.getParameter("form[ACCESSALL]") : null);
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
		userCredtinals.setNodeId(request.getParameter("NodeId"));
		userCredtinals.setNodeName(request.getParameter("NodeName"));

		return userCredtinals;

	}

	private SearchFields getSearchFieldsObj(HttpServletRequest request) {

		SearchFields searchFields = new SearchFields();
		searchFields.setAdditionalFilter(request.getParameter("additionalFilter"));
		searchFields.setFromWhere(request.getParameter("fromWhere"));

		return searchFields;
	}
}
