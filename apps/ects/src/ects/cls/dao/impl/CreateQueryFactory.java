package ects.cls.dao.impl;

import ects.cls.dao.CreateQuery;


public class CreateQueryFactory {

	public static CreateQuery getCreateQuery(boolean isSolrReady) {

		try {

			if (isSolrReady)
				return new CreateSolrQuery();
			else
				return new CreateSqlQuery();
		
		} catch (Exception e) {
		
			e.printStackTrace();
			return new CreateSqlQuery();
		}
	}
}
