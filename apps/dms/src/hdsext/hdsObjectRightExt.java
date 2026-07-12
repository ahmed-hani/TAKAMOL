package hdsext;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsParams;
import es.cls.hds.hdsTools;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class hdsObjectRightExt extends hdsObjectRight{
	
	private String _sHdsDBName;
	private boolean _bRightUnion;
	private hdsParams _hdsParamsObj;
	
	public hdsObjectRightExt(String sHdsDBName) {
		super(sHdsDBName);
		_sHdsDBName = sHdsDBName;
		_hdsParamsObj = new hdsParams(_sHdsDBName);
		_bRightUnion = _hdsParamsObj.getIncRight();
	}
	
	public boolean setRights(String sSrvPrfDBName, String sPrfCode, String sObjDKey, long lActorType, String sActorName,
			boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights, 
			String nodeId, String userCreate, String dateCreate) {
		return setRights(sSrvPrfDBName, sPrfCode, sObjDKey, lActorType, sActorName, bRead, bWrite, bMove, bCopy, 
				bDelete, bMngRights, false, false, false, false, nodeId, userCreate, dateCreate);
	}
	 
	public boolean setRights(String sSrvPrfDBName, String sPrfCode, String sObjDKey, long lActorType, String sActorName,
			boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights, 
			boolean bLinkNode, boolean bLinkObject, boolean bRight8, boolean bRight9,
			String nodeId, String userCreate, String dateCreate) {
		boolean bReturn = false;
		long lActor = -1L;
		if (lActorType == 0L) {
			lActor = hdsTools.getUserDkey(sActorName);
		} else if (lActorType == 1L) {
			lActor = hdsTools.getRoleDkey(sActorName);
		}

		if (lActor != -1L) {
			bReturn = this.setRights(sSrvPrfDBName, sPrfCode, sObjDKey, lActorType, lActor, bRead, bWrite, bMove, bCopy,
					bDelete, bMngRights, bLinkNode, bLinkObject, bRight8, bRight9, nodeId, userCreate, dateCreate);
		}

		return bReturn;
	}
	
	private boolean setRights(String sSrvPrfDBName, String sProfileCode, String sObjDKey, long lActorType,
			long lActorId, boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights, 
			boolean bLinkNode, boolean bLinkObject, boolean bRight8, boolean bRight9, 
			String nodeId, String userCreate, String dateCreate) {
		ResultSet rs = null;
		DBUtil dbHds = null;
		boolean bReturn = false;
		boolean bExistRight = false;

		try {
			dbHds = new DBUtil(this._sHdsDBName);
			rs = this.rsRight(dbHds, sSrvPrfDBName, sProfileCode, sObjDKey, lActorType, lActorId, nodeId);
			if (rs != null && rs.next() && rs.getLong(1) > 0L) {
				bExistRight = true;
			}
		} catch (Exception var22) {
			var22.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbHds);
		}

		if (bExistRight) {
			bReturn = this.updRights(sSrvPrfDBName, sProfileCode, sObjDKey, lActorType, lActorId, bRead, bWrite, bMove,
					bCopy, bDelete, bMngRights, bLinkNode, bLinkObject, bRight8, bRight9, nodeId, userCreate, dateCreate);
		} else {
			bReturn = this.insRights(sSrvPrfDBName, sProfileCode, sObjDKey, lActorType, lActorId, bRead, bWrite, bMove,
					bCopy, bDelete, bMngRights, bLinkNode, bLinkObject, bRight8, bRight9,
					nodeId, userCreate, dateCreate);
		}
		return bReturn;
	}
	
	private boolean updRights(String sSrvPrfDBName, String sPrfCode, String sObjDKey, long lActorType, long lActorId,
			boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights,
			boolean bLinkNode, boolean bLinkObject, boolean bRight8, boolean bRight9,
			String nodeId, String userCreate, String dateCreate) {
		DBUtil dbHds = null;
		boolean bReturn = false;
		String sSql = "UPDATE HDSOBJECTRIGHT SET "
				+ "HOR_RIGHT0 = " + (bRead ? "1" : "0") + ", " 
				+ "HOR_RIGHT1 = " + (bWrite ? "1" : "0") + ", " 
				+ "HOR_RIGHT2 = " + (bLinkNode ? "1" : "0") + ", " 
				+ "HOR_RIGHT3 = " + (bLinkObject ? "1" : "0") + ", " 
				+ "HOR_RIGHT4 = " + (bMove ? "1" : "0") + ", " 
				+ "HOR_RIGHT5 = " + (bCopy ? "1" : "0") + ", " 
				+ "HOR_RIGHT6 = " + (bDelete ? "1" : "0") + ", " 
				+ "HOR_RIGHT7 = " + (bMngRights ? "1" : "0") + ", " 
				+ "HOR_RIGHT8 = " + (bRight8 ? "1" : "0") + ", " 
				+ "HOR_RIGHT9 = " + (bRight9 ? "1" : "0") + ", " 
				+ " HOR_NODEID = '"+ nodeId +"'  WHERE " + "HOR_OBJDBNAME" + " = '" + sSrvPrfDBName + "'"
				+ " AND " + "HOR_OBJTABLENAME" + " = '" + sPrfCode + "'" + " AND " + "HOR_OBJDKEY" + " = " + sObjDKey
//				+ " AND " + "HOR_ACTORTYPE" + " = " + lActorType + " AND " + "HOR_ACTORID" + " = " + lActorId;
				+ " AND USERDELET IS NULL AND DATEDELET IS NULL";
		clsStaticData.tra.debug("updRights query : " + sSql);

		try {
			dbHds = new DBUtil(this._sHdsDBName);
			boolean bAutoCommit = this.setAutoCommit(dbHds, false);
			if (dbHds.execModify(sSql) > 0) {
				bReturn = true;
			}

			this.commit(dbHds, true);
			this.setAutoCommit(dbHds, bAutoCommit);
		} catch (Exception var21) {
			var21.printStackTrace();
		} finally {
			DBUtil.close(dbHds);
		}

		return bReturn;
	}

	private boolean insRights(String sSrvPrfCode, String sPrfCode, String sObjDKey, long lActorType, long lActorId,
			boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights,
			String nodeId, String userCreate, String dateCreate) {
		return insRights(sSrvPrfCode, sPrfCode, sObjDKey, lActorType, lActorId, bRead, bWrite, bMove, bCopy, 
				bDelete, bMngRights, false, false, false, false, nodeId, userCreate, dateCreate);
	}
	
	private boolean insRights(String sSrvPrfCode, String sPrfCode, String sObjDKey, long lActorType, long lActorId,
			boolean bRead, boolean bWrite, boolean bMove, boolean bCopy, boolean bDelete, boolean bMngRights, 
			boolean bLinkNode, boolean bLinkObject, boolean bRight8, boolean bRight9,
			String nodeId, String userCreate, String dateCreate) {
		boolean bReturn = false;
		DBUtil dbHds = null;
		String sSql = "INSERT INTO HDSOBJECTRIGHT (HOR_OBJDBNAME, HOR_OBJTABLENAME, HOR_OBJDKEY, HOR_ACTORTYPE, "
				+ "HOR_ACTORID, HOR_RIGHT0, HOR_RIGHT1, HOR_RIGHT2, HOR_RIGHT3, HOR_RIGHT4, HOR_RIGHT5, "
				+ "HOR_RIGHT6, HOR_RIGHT7, HOR_RIGHT8, HOR_RIGHT9, HOR_NODEID, USERCREAT, DATECREAT) VALUES ('"
				+ sSrvPrfCode + "'" + ", '" + sPrfCode + "'" + ", " + sObjDKey + ", " + lActorType + ", " + lActorId
				+ ", " + (bRead ? "1" : "0") + ", " + (bWrite ? "1" : "0") + ", " + (bLinkNode ? "1" : "0") + ", "
				+ (bLinkObject ? "1" : "0") + ", " + (bMove ? "1" : "0") + ", " + (bCopy ? "1" : "0")
				+ ", "+(bDelete ? "1" : "0")+", "+(bMngRights ? "1" : "0")+", "+(bRight8 ? "1" : "0")+""
				+ ", "+(bRight9 ? "1" : "0")+", '"+ nodeId +"', '"+ userCreate +"', '"+ dateCreate +"')";
		clsStaticData.tra.debug("insRights query : " + sSql);

		try {
			dbHds = new DBUtil(this._sHdsDBName);
			boolean bAutoCommit = this.setAutoCommit(dbHds, false);
			if (dbHds.execInsert(sSql) > 0) {
				bReturn = true;
			}

			this.commit(dbHds, true);
			this.setAutoCommit(dbHds, bAutoCommit);
		} catch (Exception var21) {
			var21.printStackTrace();
		} finally {
			DBUtil.close(dbHds);
		}
		return bReturn;
	}

	private boolean setAutoCommit(DBUtil dbHds, boolean bAutoCommit) {
		boolean bReturn = true;
		try {
			bReturn = dbHds.getAutoCommit();
			dbHds.setAutoCommit(bAutoCommit);
		} catch (Exception var5) {
			var5.printStackTrace();
		}
		return bReturn;
	}
	
	private void commit(DBUtil dbHds, boolean bCommit) {
		try {
			if (bCommit) {
				dbHds.commit();
			} else {
				dbHds.rollback();
			}
		} catch (Exception var4) {
			var4.printStackTrace();
		}
	}
	

	public ResultSet rsRight(DBUtil dbHds, String sSrvPrfDBName, String sPrfCode, String sObjDKey, long lActorType,
			long lActorId, String nodeId) {
		String sSql = "SELECT COUNT(HDSOBJECTRIGHT.HOR_DKEY), SUM(HDSOBJECTRIGHT.HOR_RIGHT0),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT1), SUM(HDSOBJECTRIGHT.HOR_RIGHT2), SUM(HDSOBJECTRIGHT.HOR_RIGHT3),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT4), SUM(HDSOBJECTRIGHT.HOR_RIGHT5), SUM(HDSOBJECTRIGHT.HOR_RIGHT6),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT7), SUM(HDSOBJECTRIGHT.HOR_RIGHT8), SUM(HDSOBJECTRIGHT.HOR_RIGHT9)"
				+ " FROM HDSOBJECTRIGHT"
				+ " WHERE HOR_OBJDBNAME = ? AND HOR_OBJTABLENAME = ? AND HOR_OBJDKEY = ?"
				+ " AND HOR_ACTORTYPE = ? AND HOR_ACTORID = ? AND HOR_NODEID = ?"
				+ " AND USERDELET IS NULL AND DATEDELET IS NULL";
		ResultSet rsReturn = null;
		clsStaticData.tra.debug("existRight query : " + sSql);

		try {
			List<Field> lFieldsWhere = new ArrayList();
			lFieldsWhere.add(new Field("HOR_OBJDBNAME", sSrvPrfDBName));
			lFieldsWhere.add(new Field("HOR_OBJTABLENAME", sPrfCode));
			lFieldsWhere.add(new Field("HOR_OBJDKEY", sObjDKey, 2));
			lFieldsWhere.add(new Field("HOR_ACTORTYPE", lActorType, 2));
			lFieldsWhere.add(new Field("HOR_ACTORID", lActorId, 2));
			lFieldsWhere.add(new Field("HOR_NODEID", nodeId));
			rsReturn = dbHds.execQueryPrepareStatement("HOR_OBJDBNAME", sSql, lFieldsWhere);
		} catch (Exception var12) {
			var12.printStackTrace();
		}

		return rsReturn;
	}

	public boolean delRight(String sSrvPrfDBName, String sPrfCode, String sObjDKey,
			String sDateDelete, String sUserDelete, String sNodeId) {
		return this.delRight(sSrvPrfDBName, sPrfCode, sObjDKey, -1L, -1L, sDateDelete, sUserDelete, sNodeId);
	}

	private boolean delRight(String sSrvPrfDBName, String sPrfCode, String sObjDKey, String sActorName,
			long lActorType, String sDateDelete, String sUserDelete, String sNodeId) {
		long lActeur = -1L;
		if (lActorType == 0L) {
			lActeur = hdsTools.getUserDkey(sActorName);
		} else if (lActorType == 1L) {
			lActeur = hdsTools.getRoleDkey(sActorName);
		}
		return this.delRight(sSrvPrfDBName, sPrfCode, sObjDKey, lActeur, lActorType, sDateDelete, sUserDelete, sNodeId);
	}

	private boolean delRight(String sSrvPrfDBName, String sPrfCode, String sObjDKey, long lActorId, long lActorType,
			String sDateDelete, String sUserDelete, String sNodeId) {
		DBUtil dbHds = null;
		boolean bReturn = false;
		String sSql = "UPDATE HDSOBJECTRIGHT SET USERDELET = '" + sUserDelete + "', DATEDELET = '" + sDateDelete + "'"
				+ " WHERE HOR_OBJDBNAME = '" + sSrvPrfDBName + "'"
				+ " AND HOR_OBJTABLENAME" + " = '" + sPrfCode + "'" + " AND " + "HOR_OBJDKEY" + " = " + sObjDKey
				+ " AND HOR_NODEID = '" + sNodeId + "'";
		if (lActorId != -1L && lActorType != -1L) {
			sSql = sSql + " AND HOR_ACTORID = " + lActorId + " AND " + "HOR_ACTORTYPE" + " = " + lActorType;
		}
		clsStaticData.tra.debug("rmRight query : " + sSql);
		try {
			dbHds = new DBUtil(this._sHdsDBName);
			boolean bAutoCommit = this.setAutoCommit(dbHds, false);
			if (dbHds.execModify(sSql) >= 0) {
				bReturn = true;
			}
			this.commit(dbHds, true);
			this.setAutoCommit(dbHds, bAutoCommit);
		} catch (Exception var15) {
			var15.printStackTrace();
		} finally {
			DBUtil.close(dbHds);
		}
		return bReturn;
	}
	
	public boolean[] getRights(String sSrvDBName, String sPrfCode, String sObjDKey, String sUserCode) {
		return this.getRights(sSrvDBName, sPrfCode, sObjDKey, sUserCode, hdsTools.getObjectClauseRight(sUserCode));
	}

	public boolean[] getRights(String sSrvDBName, String sPrfCode, String sObjDKey, String sUserCode,
			String sWhereRight) {
		return this.getRights(sSrvDBName, sPrfCode, sObjDKey, sUserCode, sWhereRight, new Vector());
	}

	public boolean[] getRights(String sSrvDBName, String sPrfCode, String sObjDKey, String sUserCode,
			String sWhereRight, List<Field> lFieldsWhere) {
		boolean[] bTabRights = this.prepRights(this._hdsParamsObj.getDefaultRight(sUserCode));
		ResultSet rs = null;
		DBUtil dbHds = null;
		String sSql = "SELECT COUNT(HDSOBJECTRIGHT.HOR_DKEY), SUM(HDSOBJECTRIGHT.HOR_RIGHT0),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT1), SUM(HDSOBJECTRIGHT.HOR_RIGHT2),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT3), SUM(HDSOBJECTRIGHT.HOR_RIGHT4),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT5), SUM(HDSOBJECTRIGHT.HOR_RIGHT6),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT7), SUM(HDSOBJECTRIGHT.HOR_RIGHT8),"
				+ " SUM(HDSOBJECTRIGHT.HOR_RIGHT9) FROM HDSOBJECTRIGHT"
				+ " WHERE HDSOBJECTRIGHT.HOR_OBJDBNAME = ? AND HDSOBJECTRIGHT.HOR_OBJTABLENAME = ?"
				+ " AND ((HDSOBJECTRIGHT.HOR_OBJDKEY = ?) OR (HDSOBJECTRIGHT.HOR_OBJDKEY = -1))"
				+ " AND HDSOBJECTRIGHT.USERDELET IS NULL AND HDSOBJECTRIGHT.DATEDELET IS NULL ";
//				+ sWhereRight;
		clsStaticData.tra.debug("getRights query : " + sSql);

		try {
			dbHds = new DBUtil(this._sHdsDBName);
			List<Field> newFieldsWhere = null;
			if (ArrayList.class.isAssignableFrom(lFieldsWhere.getClass())) {
				newFieldsWhere = new ArrayList();
			} else {
				newFieldsWhere = new Vector();
			}

			((List) newFieldsWhere).add(new Field("HDSOBJECTRIGHT.HOR_OBJDBNAME", sSrvDBName));
			((List) newFieldsWhere).add(new Field("HDSOBJECTRIGHT.HOR_OBJTABLENAME", sPrfCode));
			((List) newFieldsWhere).add(new Field("HDSOBJECTRIGHT.HOR_OBJDKEY", sObjDKey, 2));
			((List) newFieldsWhere).addAll(lFieldsWhere);
			rs = dbHds.execQueryPrepareStatement("HDSOBJECTRIGHT", sSql, (List) newFieldsWhere);
			if (rs != null && rs.next()) {
				long lCountDkey = rs.getLong(1);
				if (lCountDkey > 0L) {
					if (this._bRightUnion) {
						bTabRights[0] = rs.getLong(2) > 0L;
						bTabRights[1] = rs.getLong(3) > 0L;
						bTabRights[2] = rs.getLong(4) > 0L;
						bTabRights[3] = rs.getLong(5) > 0L;
						bTabRights[4] = rs.getLong(6) > 0L;
						bTabRights[5] = rs.getLong(7) > 0L;
						bTabRights[6] = rs.getLong(8) > 0L;
						bTabRights[7] = rs.getLong(9) > 0L;
					} else {
						bTabRights[0] = rs.getLong(2) == 0L;
						bTabRights[1] = rs.getLong(3) == 0L;
						bTabRights[2] = rs.getLong(4) == 0L;
						bTabRights[3] = rs.getLong(5) == 0L;
						bTabRights[4] = rs.getLong(6) == 0L;
						bTabRights[5] = rs.getLong(7) == 0L;
						bTabRights[6] = rs.getLong(8) == 0L;
						bTabRights[7] = rs.getLong(9) == 0L;
					}
				}else {
					bTabRights[0] = true;
					bTabRights[4] = true;
					bTabRights[5] = true;
				}
			}
		} catch (Exception var17) {
			var17.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbHds);
		}

		if (hdsTools.isHdsAdmin(sUserCode, this._hdsParamsObj)) {
			bTabRights[0] = true;
			bTabRights[4] = true;
			bTabRights[5] = true;
		}

		return bTabRights;
	}
	
	private boolean[] prepRights(boolean bDefaultRight) {
		boolean[] bTabRights = new boolean[]{bDefaultRight, bDefaultRight, bDefaultRight, bDefaultRight, bDefaultRight,
				bDefaultRight, bDefaultRight, bDefaultRight, bDefaultRight, bDefaultRight};
		return bTabRights;
	}
	
	public int getPermissionLevel(String nodeId, String recordPermissionId, String departmentName, String usercode) {
		int permLvl = 1;
		ResultSet rs = null;
		DBUtil dbHds = null;
		String sSql = "SELECT PERM_DKEY"
				+ " FROM V_DMS_OBJECT_PERMISSIONS"
				+ " WHERE HOR_NODEID = ? AND HOR_DKEY = ?"
				+ " AND ((ACTOR_NAME = '" + departmentName + "' AND ACTOR_TYPE = 'ROLE') or (ACTOR_NAME = '" + usercode + "' AND ACTOR_TYPE = 'USER'))";
		try {
			dbHds = new DBUtil(this._sHdsDBName);
			List<Field> newFieldsWhere = new Vector();
			((List) newFieldsWhere).add(new Field("HOR_NODEID", nodeId));
			((List) newFieldsWhere).add(new Field("HOR_DKEY", recordPermissionId));
			rs = dbHds.execQueryPrepareStatement("V_DMS_OBJECT_PERMISSIONS", sSql, (List) newFieldsWhere);
			if (rs != null && rs.next()) {
				permLvl = rs.getInt(1);
			}
		} catch (Exception var17) {
			var17.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbHds);
		}
		return permLvl;
	}
}
