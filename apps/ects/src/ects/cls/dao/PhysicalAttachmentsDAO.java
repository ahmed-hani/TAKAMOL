package ects.cls.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.json.JSONObject;

import ects.cls.vo.correspondence.PhysicalAttachmentVO;
import es.cls.core.db.DBUtil;

public class PhysicalAttachmentsDAO {
	DBUtil dbInitial = null;

	public PhysicalAttachmentsDAO(DBUtil dbutil) {
		dbInitial = dbutil;
	}

	public boolean createPhysicalAttachments(List<PhysicalAttachmentVO> attachments) throws Exception {
		boolean result = false;
		PreparedStatement pre = null;
		PreparedStatement pupd = null;
		try {
			HashMap<String, Object> hash = attachments.get(0).getValues();
			String query = prepareQuery(hash);
			pre = dbInitial.getConnection().prepareStatement(query);
			for (int i = 0; i < attachments.size(); i++) {
				PhysicalAttachmentVO physicalAttachmentVO = attachments.get(i);
				HashMap<String, Object> hashValues = physicalAttachmentVO.getValues();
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

	public int createOneAttachment(PhysicalAttachmentVO physicalAttachmentVO) throws Exception {
		int result = 0;
		PreparedStatement pre = null;
		PreparedStatement pupd = null;
		ResultSet res = null;
		try {
			HashMap<String, Object> hash = physicalAttachmentVO.getValues();
			String query = prepareQuery(hash);
			String generatedColumns[] = { "DKEY" };
			pre = dbInitial.getConnection().prepareStatement(query, generatedColumns);
			HashMap<String, Object> hashValues = physicalAttachmentVO.getValues();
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
		sb.append("INSERT INTO CTS_NONARCHIVEDATTACHMENTS ( ");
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

		sb.append(" ) ");
		vl.append(" )");

		return sb.toString() + vl.toString();
	}

	private String prepareUpdateQuery(HashMap<String, Object> hash) throws Exception {
		StringBuffer sb = new StringBuffer();
		sb.append("update CTS_NONARCHIVEDATTACHMENTS SET ");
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

	public boolean getPhysicalAttachment(HashMap<String, Object> cls, int attId) throws Exception {
		ResultSet rs = null;
		try {
			StringBuffer sb = new StringBuffer();
			sb.append("SELECT * ");
			sb.append(" FROM CTS_NONARCHIVEDATTACHMENTS WHERE DKEY = " + attId);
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

	public boolean updateOnePhysicalAttachment(PhysicalAttachmentVO cls, int attId) throws Exception {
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
			pre.setInt(a, attId);
			result = pre.execute();
		} catch (Exception e) {
			e.printStackTrace();
			throw new Exception();
		} finally {
			DBUtil.closePrepareStatement(pre);
		}
		return result;
	}
	
	public boolean deletePhysicalAttachmentByFolderId(int folderId) throws Exception
	{
		boolean result = false;
		Statement st = null;
		try
		{
			st = dbInitial.getConnection().createStatement();
			st.addBatch("DELETE FROM CTS_NONARCHIVEDATTACHMENTS WHERE folder_id = " + folderId);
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
