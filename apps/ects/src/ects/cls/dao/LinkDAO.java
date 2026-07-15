package ects.cls.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.vo.correspondence.LinkVO;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.FolderLinkView;

public class LinkDAO {
	DBUtil dbInitial = null;

	public LinkDAO(DBUtil dbutil) {
		dbInitial = dbutil;
	}

	public boolean createLinks(List<LinkVO> links) throws Exception {
		boolean result = false;
		PreparedStatement pre = null;
		PreparedStatement pupd = null;
		try {
			HashMap<String, Object> hash = links.get(0).getValues();
			String query = prepareQuery(hash);
			pre = dbInitial.getConnection().prepareStatement(query);
			for (int i = 0; i < links.size(); i++) {
				LinkVO linkVO = links.get(i);
				HashMap<String, Object> hashValues = linkVO.getValues();
				int a = 1;
				for (Entry<String, Object> entry : hashValues.entrySet()) {
					JSONObject obj = (JSONObject) entry.getValue();
					if (String.class.equals(obj.get("TYPE"))) {
						if (obj.get("VALUE").toString().length() > 0) {
							pre.setString(a, (String) obj.get("VALUE"));
						} else {
							pre.setNull(a, java.sql.Types.VARCHAR);
						}
					} else if (int.class.equals(obj.get("TYPE"))) {
						pre.setInt(a, (int) obj.get("VALUE"));
					} else if (Date.class.equals(obj.get("TYPE"))) {
						pre.setDate(a, (Date) obj.get("VALUE"));
					}
					a++;
				}
				if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
					pre.setString(a, CurrentESSession.getAttributeString(
							"delegate_for", null));
				}
				pre.addBatch();
			}
			pre.executeBatch();

			result = true;
		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closePrepareStatement(pre);
			DBUtil.closePrepareStatement(pupd);
		}
		return result;
	}

	public int createOneLink(LinkVO link) throws Exception {
		int result = 0;
		PreparedStatement pre = null;
		PreparedStatement pupd = null;
		ResultSet res = null;
		try {
			HashMap<String, Object> hash = link.getValues();
			String query = prepareQuery(hash);
			String generatedColumns[] = { "DKEY" };
			pre = dbInitial.getConnection().prepareStatement(query, generatedColumns);
			HashMap<String, Object> hashValues = link.getValues();
			int a = 1;
			for (Entry<String, Object> entry : hashValues.entrySet()) {
				JSONObject obj = (JSONObject) entry.getValue();
				if (String.class.equals(obj.get("TYPE"))) {
					if (obj.get("VALUE").toString().length() > 0) {
						pre.setString(a, (String) obj.get("VALUE"));
					} else {
						pre.setNull(a, java.sql.Types.VARCHAR);
					}
				} else if (int.class.equals(obj.get("TYPE"))) {
					pre.setInt(a, (int) obj.get("VALUE"));
				} else if (Date.class.equals(obj.get("TYPE"))) {
					pre.setDate(a, (Date) obj.get("VALUE"));
				}
				a++;
			}
			if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
				pre.setString(a, CurrentESSession.getAttributeString(
						"delegate_for", null));
			}
			pre.addBatch();

			pre.execute();
			res = pre.getGeneratedKeys();
			if (res.next()) {
				result = res.getInt(1);
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closePrepareStatement(pre);
			DBUtil.closePrepareStatement(pupd);
		}
		return result;
	}

	private String prepareQuery(HashMap<String, Object> hash) throws Exception {
		StringBuffer sb = new StringBuffer();
		StringBuffer vl = new StringBuffer();
		sb.append("INSERT INTO CTS_FOLDER_LINK ( ");
		vl.append("VALUES ( ");
		int j = 0;
		for (Entry<String, Object> entry : hash.entrySet()) {
			if (j == 0) {
				sb.append(entry.getKey());
				vl.append("?");
			} else {
				sb.append(", " + entry.getKey());
				vl.append(", " + "?");
			}
			j++;
		}

		if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
			sb.append(", DELEGATE_FOR");
			vl.append(", " + "?");
		}

		sb.append(" ) ");
		vl.append(" )");

		return sb.toString() + vl.toString();
	}

	private String prepareUpdateQuery(HashMap<String, Object> hash) throws Exception {
		StringBuffer sb = new StringBuffer();
		sb.append("update CTS_FOLDER_LINK SET ");
		int a = 0;
		for (Entry<String, Object> entry : hash.entrySet()) {
			if (a == 0) {
				sb.append(entry.getKey()).append(" =  ?");
			} else {
				sb.append(", ").append(entry.getKey()).append(" =  ?");
			}
			a++;
		}
		sb.append(" where DKEY = ? ");

		return sb.toString();
	}

	public boolean getLinkDetails(HashMap<String, Object> cls, int linkId) throws Exception {
		ResultSet rs = null;
		try {
			StringBuffer sb = new StringBuffer();
			sb.append("SELECT * ");
			sb.append(" FROM CTS_FOLDER_LINK WHERE DKEY = " + linkId);
			rs = dbInitial.execQuery(sb.toString());
			ResultSetMetaData rsMetaData = rs.getMetaData();
			int numberOfColumns = rsMetaData.getColumnCount();
			if (rs.next()) {
				for (int k = 1; k <= numberOfColumns; k++) {
					String fieldName = rsMetaData.getColumnName(k);
					cls.put(fieldName, rs.getString(fieldName));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closeRS(rs);
		}
		return true;
	}

	public boolean updateOneLink(LinkVO cls, int linkId) throws Exception {
		boolean result = false;
		PreparedStatement pre = null;
		try {
			HashMap<String, Object> hash = cls.getValues();
			String query = prepareUpdateQuery(hash);
			pre = dbInitial.getConnection().prepareStatement(query);

			HashMap<String, Object> hashValues = cls.getValues();
			int a = 1;
			for (Entry<String, Object> entry : hashValues.entrySet()) {
				JSONObject obj = (JSONObject) entry.getValue();
				if (String.class.equals(obj.get("TYPE"))) {
					if (obj.get("VALUE").toString().length() > 0) {
						pre.setString(a, (String) obj.get("VALUE"));
					} else {
						pre.setNull(a, java.sql.Types.VARCHAR);
					}
				} else if (int.class.equals(obj.get("TYPE"))) {
					pre.setInt(a, (int) obj.get("VALUE"));
				} else if (Date.class.equals(obj.get("TYPE"))) {
					pre.setDate(a, (Date) obj.get("VALUE"));
				}
				a++;
			}
			pre.setInt(a, linkId);
			result = pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closePrepareStatement(pre);
		}
		return result;
	}
	
	public boolean deleteLinkByFolderId(int folderId) throws Exception
	{
		boolean result = false;
		Statement st = null;
		try
		{
			st = dbInitial.getConnection().createStatement();
			st.addBatch("DELETE FROM CTS_FOLDER_LINK WHERE FOLDER_ID = " + folderId);
			int[] results = st.executeBatch(); 
			result = true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		    throw new Exception();
		}
		finally
		{
			DBUtil.closeStatement(st);
		}
		return result;
	}

}
