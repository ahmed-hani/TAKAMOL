package ects.cls.util;

import java.io.Serializable;

public class SearchFields implements Serializable {

	private String additionalFilter;
	private String fromWhere;

	public String getAdditionalFilter() {
		return additionalFilter;
	}

	public void setAdditionalFilter(String additionalFilter) {
		this.additionalFilter = additionalFilter;
	}

	public String getFromWhere() {
		return fromWhere;
	}

	public void setFromWhere(String fromWhere) {
		this.fromWhere = fromWhere;
	}

}
