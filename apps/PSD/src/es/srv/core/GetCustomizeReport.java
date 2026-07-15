package es.srv.core;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;

/**
 * Servlet implementation class GetCustomizeReport
 */
public class GetCustomizeReport extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	// public GetCustomizeReport() {
	// super();
	// // TODO Auto-generated constructor stub
	// }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub

		PrintWriter out = response.getWriter();
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		JSONObject jsonOb = null;
		JSONArray jsonArray = null;
		try {
			jsonOb = new JSONObject();
			jsonArray = new JSONArray();

			jsonOb.put("Name", "«·„Ã·” «·»·œÌ ·√„«‰… „œÌ‰… «·—Ì«÷");
			jsonOb.put("ClosedCount", "123");
			jsonOb.put("OpenCount", "45");
			jsonOb.put("DueCount", "11");

			jsonArray.put(jsonOb);

			jsonOb.put("Name", "«·„Ã·” «·»·œÌ ·√„«‰… «·„‰ÿﬁ… «·‘—ﬁÌ…");
			jsonOb.put("ClosedCount", "211");
			jsonOb.put("OpenCount", "21");
			jsonOb.put("DueCount", "13");

			jsonArray.put(jsonOb);

		} catch (Exception e) {
			clsStaticData.tra.error(e);
		}
		out.print(jsonArray);
		out.flush();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
