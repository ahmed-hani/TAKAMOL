package ects.cls.util;

import es.cls.core.HashtableParams;

/**
 * 
 * @author Mahmoud-Amer(2020-03-21)
 *
 */
public class Pagination {

	public static void fillPagination(HashtableParams hsParam) throws Exception {

		Integer pageNumber = 0;
		Integer leng =  Integer.parseInt((String) hsParam.get("length" , 0));
		String start = (String) hsParam.get("start" , "0");

		if (null != leng) {
			leng = Integer.valueOf(leng);
		}

		hsParam.put("MaxRows", leng);

		if (hsParam.get("totalDataTableRecords") != null && hsParam.get("totalDataTableRecords").toString() != null
				&& hsParam.get("totalDataTableRecords").toString().length() > 0) {

		} else {
			hsParam.put("Count", "yes");
		}

		if (null != start) {
			pageNumber = (Integer.valueOf(start) / leng) + 1;
			hsParam.put("Action", "next");
			hsParam.put("LastRec", (Integer.valueOf(start)) + 1);
		}
	}

}
