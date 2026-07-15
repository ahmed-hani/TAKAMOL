package ects.cls.util;

import java.io.Serializable;

import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class UserCredtinals implements Serializable {

	private String searchAll;
	private String branch_id;
	private String userId;
	private String userCode;
	private String privacy;
	private String deptPrivacy;
	private String ctsActiveUser;

	private String depts;
	private String searchDepts;
	private String searchAllPrivate;

	private String nodeId;
	private String nodeName;

	public String getSearchAll() {
		return searchAll;
	}

	public void setSearchAll(String searchAll) {
		this.searchAll = searchAll;
	}

	public String getBranch_id() {
		return branch_id;
	}

	public void setBranch_id(String branch_id) {
		this.branch_id = branch_id;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserCode() {
		return userCode;
	}

	public void setUserCode(String userCode) {
		this.userCode = userCode;
	}

	public String getPrivacy() {
		return privacy;
	}

	public void setPrivacy(String privacy) {
		this.privacy = privacy;
	}

	public String getDeptPrivacy() {
		try {
			return CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(userCode, null);
		} catch (Exception e) {
			return "";
		}
	}

	public String getDepts() {

		return depts;
	}

	public void setDepts(String depts) {
		this.depts = depts;
	}

	public String getSearchAllPrivate() {
		return searchAllPrivate;
	}

	public void setSearchAllPrivate(String searchAllPrivate) {
		this.searchAllPrivate = searchAllPrivate;
	}

	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(String nodeId) {
		this.nodeId = nodeId;
	}

	public String getNodeName() {
		return nodeName;
	}

	public void setNodeName(String nodeName) {
		this.nodeName = nodeName;
	}

	public String getCtsActiveUser() {
		return ctsActiveUser;
	}

	public void setCtsActiveUser(String ctsActiveUser) {
		this.ctsActiveUser = ctsActiveUser;
	}

	public void setDeptPrivacy(String deptPrivacy) {
		this.deptPrivacy = deptPrivacy;
	}

	public String getSearchDepts() {
		return searchDepts;
	}

	public void setSearchDepts(String searchDepts) {
		this.searchDepts = searchDepts;
	}

}
