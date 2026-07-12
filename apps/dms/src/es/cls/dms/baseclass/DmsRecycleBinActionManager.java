package es.cls.dms.baseclass;

import java.sql.Types;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSGetData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.TableAPI;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsQueries;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.HdsTrVwExt;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.AuditTrailDbObject;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsFavoriteObject;
import es.cls.dms.dbo.DmsMetaSearchDbObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.dbo.DmsRecycleBinAction;
import es.cls.dms.dbo.DmsRecycleBinView;
import es.cls.dms.dbo.DmsRuleDBObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.dbo.HdsNodeObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.dbo.Route;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsNodeRight;
import es.cls.hds.hdsObjectRight;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;
import es.cls.sis.IncIndexManager;
import hdsext.hdsNodeRightExt;

/**
 * 
 * @author mka
 *
 */
public class DmsRecycleBinActionManager {

	public static class ITEM_TYPE {
		static final String DOCUMENT = "0";
		static final String RECORD = "3";
		static final String FOLDER = "1";
		static final String CABINET = "2";

	}

	/**
	 * Used to restore a node or object
	 * 
	 * @param recycleBinNodeID
	 * @param ListDKEY
	 * @return
	 * @throws Exception
	 */
	public Boolean restoreObjectNode(String recycleBinNodeID, List<String> ListDKEY) throws Exception {
		String DBName, currentUser, nodeName, prfCode, objectDkey;
		DmsRecycleBinAction RowRecycleBin = null;
		boolean validate = false;

		DBUtil dbUtil = null;
		hdsNodeRightExt nodeRight = null;

		hdsObjectRight objectRight = null;

		HdsTrVw hdsTreeView = null;
		DBObject nodeObject = null;
		long nodeId, nodeIdTo, nodeIdFrom;
		DBObject objectList = null;
		UpdateLinksAndFT mOmaj = null;
		DBUtil dbUtil1 = null;
		try {

			DBName = DMSService.DBName;

			DBName = DMSService.DBName;
			dbUtil = new DBUtil(DBName);
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			objectRight = new hdsObjectRight(DBName);
			mOmaj = new UpdateLinksAndFT();
			dbUtil1 = new DBUtil();
			currentUser = CurrentESSession.getUserCode();

			hdsTreeView = new HdsTrVw(currentUser, DBName);

			for (int i = 0; i < ListDKEY.size(); i++) {

				RowRecycleBin = new DmsRecycleBinAction(ListDKEY.get(i));
				// nodeTo = dmsRecycleBinAction.getNodeTo();

				nodeId = Long.valueOf(RowRecycleBin.getNodeid());
				nodeIdTo = Long.valueOf(RowRecycleBin.getNodeFrom());
				nodeIdFrom = Long.valueOf(recycleBinNodeID);

				if ("1".equals(RowRecycleBin.getNodetype()) || "2".equals(RowRecycleBin.getNodetype())) {
					// if (nodeRight.getRights(Long.valueOf(recycleBinNodeID ),
					// CurrentESSession.getUserCode())[hdsNodeRight.infoRightsNode._cstNumMove])
					// {
					nodeObject = new DBObject(DBName, HdsNodeObject.TABLE.TABLE_NAME, String.valueOf(nodeId), false,
							null);
					nodeName = (String) nodeObject.getAttribute(HdsNodeObject.TABLE.NAME_NODE);

					if (getNodeNames(nodeIdTo, nodeName))
						throw new DMSException(DMS_ERROR.NameIsDuplicate, nodeName);
					if (nodeInRecycleBin(nodeIdTo))
						throw new DMSException(DMS_ERROR.RESTORE_CAB_FOLDER);
					hdsTreeView.moveNode(nodeId, nodeIdTo);
					RowRecycleBin.delete();
					AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.restoredeleteditems.toString(),
							String.valueOf(nodeId), null);
					// }
				} else {
					/*
					 * long objectId = Long.valueOf("104"); long nodeIdTo = Long.valueOf("38"); long
					 * nodeIdFrom= Long.valueOf("45");
					 */
					if (nodeInRecycleBin(nodeIdTo))
						throw new DMSException(DMS_ERROR.RESTORE_CAB_FILE);
					objectList = new DMSObject(hdsTools.T_HDSDATALST.TableName, RowRecycleBin.getNodeid());
					prfCode = objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();
					objectDkey = objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY).toString();

					DmsDocumentManagerExt dcmMgr = new DmsDocumentManagerExt();
					if (objectRight.getArrayRights(DBName, prfCode, objectDkey/* RowRecycleBin.getNodeid() */ ,
							false)[hdsObjectRight.infoRightsObject._cstNumMove]) {
						if ("0".equals(RowRecycleBin.getNodetype()))
							dcmMgr.testContainsDocuemntWithSameName(String.valueOf(nodeIdTo), objectList.getID());

						hdsTreeView.moveObject(nodeIdFrom, nodeIdTo, nodeId, -1);
						mOmaj.addTIJob("DMS", "DMS_RECORD_CS", new Long(nodeId).toString(),
								IncIndexManager.Operation.Modification);
						mOmaj.doTIJob(dbUtil1);

						RowRecycleBin.delete();
					}
					AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.restoredeleteditems.toString(),
							String.valueOf(nodeIdTo),
							AuditTrailDbObject.getProfileUri(
									objectList.getAttribute(hdsTools.T_HDSDATALST.OBJ_DBNAME).toString(), prfCode,
									objectDkey),
							null, null);

				}

			}

			validate = true;

		} catch (DMSException dmsExp) {
			throw dmsExp;
		} catch (Exception e) {
			validate = false;
			clsStaticData.tra.error("TRANSLATED :ERROR IN Recycle Bin Restore");
			throw new DMSException(DMS_ERROR.RBRestoreERROR);
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();
			if (null != nodeRight) {
				nodeRight.close();
			}
			if (null != dbUtil1)
				dbUtil1.close();
			if (null != dbUtil)
				dbUtil.close();
		}
		return validate;
	}

	/**
	 * Determines if a node is in recycle bin
	 * 
	 * @param node
	 * @return
	 * @throws Exception
	 */
	private boolean nodeInRecycleBin(long node) throws Exception {
		hdsNode hdsNodeObj = null;
		DBUtil dbUtil = null;
		long fatherId = 0;
		String recyceBinNode = StringUtils.EMPTY;
		try {

			dbUtil = new DBUtil(DMSService.DBName);
			recyceBinNode = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME,
					ParameterNames.RECYCLE_BIN_FOLDER, "1");
			hdsNodeObj = new hdsNode(node, dbUtil, dbUtil, CurrentESSession.getUserCode());
			fatherId = hdsNodeObj.get().getAttr().FatherID();

			return fatherId == Long.valueOf(recyceBinNode);

		} catch (Exception e) {
			throw e;
		} finally {
			DBUtil.close(dbUtil);
			hdsNode.closeNodeCnx(hdsNodeObj);
		}

	}

	/**
	 * Check if file name already exists when restoring
	 * 
	 * @param nodeIdTo
	 * @param nodeName
	 * @return
	 * @throws DMSException
	 */
	private boolean getNodeNames(long nodeIdTo, String nodeName) throws DMSException {

		String DBName = DMSService.DBName;
		ObjectList<HdsNodeObject> objectList = null;

		try {

			List<Field> vFieldsWhereNodeId = new ArrayList<>();
			vFieldsWhereNodeId.add(new Field(HdsNodeObject.TABLE.FATHER_ID, nodeIdTo, Types.NVARCHAR));
			vFieldsWhereNodeId.add(new Field(HdsNodeObject.TABLE.NAME_NODE, nodeName, Types.NVARCHAR));

			StringBuffer queryBuffer = new StringBuffer();

			queryBuffer.append(DmsQueries.SELECT_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, HdsNodeObject.TABLE.TABLE_NAME,
					HdsNodeObject.TABLE.NAME_NODE));

			queryBuffer.append(DmsQueries.FROM_EXPRESSION);
			queryBuffer.append(HdsNodeObject.TABLE.TABLE_NAME);

			queryBuffer.append(DmsQueries.WHERE_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, HdsNodeObject.TABLE.TABLE_NAME,
					HdsNodeObject.TABLE.FATHER_ID));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);
			queryBuffer.append(DmsQueries.AND_EXPRESSION);
			queryBuffer.append(MessageFormat.format(DmsQueries.SIMPLE_CRITERIA, HdsNodeObject.TABLE.TABLE_NAME,
					HdsNodeObject.TABLE.NAME_NODE));
			queryBuffer.append(DmsQueries.EQUAL_EXPRESSION_VALUE);

			ObjectsFactory<HdsNodeObject> objectFactory = new ObjectsFactory<HdsNodeObject>(HdsNodeObject.class, DBName,
					HdsNodeObject.TABLE.TABLE_NAME);

			objectList = objectFactory.listByStatment(queryBuffer.toString(), vFieldsWhereNodeId, null);

			if (objectList.size() > 0) {
				return true;
			} else
				return false;
		} catch (Exception e) {
			// TODO Auto-generated catch block

			e.printStackTrace();
			throw new DMSException(DMS_ERROR.COPY_ERROR, e);
		}

	}

	/**
	 * Permanently Delete List of objects/nodes from recycle bin
	 * 
	 * @param recycleBinRecordKeys
	 * @return
	 * @throws Exception
	 */
	public boolean deleteItems(List<String> recycleBinRecordKeys) throws Exception {

		DmsRecycleBinAction recycleBinRecord = null;

		HdsTrVwExt hdsTreeView = null;

		String itemId = StringUtils.EMPTY;
		String currentUser, DBName;

		DBUtil dbUtil = null;
		DBUtil dbUtildPortal = null;
		hdsNodeRightExt nodeRight = null;
		hdsObjectRight objectRight = null;

		ArrayList<ArrayList<String>> arrerr = null;
		DMSModifyFcts modify = null;
		long lBegin;
		boolean validate = false;
		UpdateLinksAndFT nmoj = new UpdateLinksAndFT();
		try {
			DBName = DMSService.DBName;

			lBegin = System.currentTimeMillis();
			arrerr = new ArrayList<ArrayList<String>>();
			modify = new DMSModifyFcts(arrerr);
			dbUtil = modify.getFromDBUtilPool(DBName);
			dbUtildPortal = new DBUtil();
			nodeRight = new hdsNodeRightExt(dbUtil, null);
			objectRight = new hdsObjectRight(DBName);

			currentUser = CurrentESSession.getUserCode();
			hdsTreeView = new HdsTrVwExt(currentUser, DBName);

			for (String recycleBinRecordKey : recycleBinRecordKeys) {
				// temp later fixed ajd

				// modify.commitDBUtilPool();

				recycleBinRecord = new DmsRecycleBinAction(recycleBinRecordKey);
				itemId = recycleBinRecord.getNodeid();
				if ("1".equals(recycleBinRecord.getNodetype()) || "2".equals(recycleBinRecord.getNodetype())) {

					permaDeleteFolder(nodeRight, hdsTreeView, itemId, modify);
					AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.permadeleteitems.toString(), itemId, modify);
				} else if ("0".equals(recycleBinRecord.getNodetype()) || "3".equals(recycleBinRecord.getNodetype())) {
					String recordURI = AuditTrailDbObject.getProfileUri(itemId, modify);
					SqlTool.execute("dPortal", "DELETE from CSDOCS where TABLENAME in("
							+ "select TABLENAME from CSTABLES where dkey in(select TABLE_ID from TAKAMOL_DMS..DMS_CTTYPE2 where CT_NAME in(select OBJ_TABLENAME from TAKAMOL_DMS..HDSDATALST where dkey ="
							+ itemId + "))"
							+ ") and RECORDKEY in(select OBJ_DKEY from TAKAMOL_DMS..HDSDATALST where dkey =" + itemId
							+ ")");

					permaDeleteItem(objectRight, hdsTreeView, itemId, recycleBinRecord.getNodeTo(),
							recycleBinRecord.getNodeFrom(), modify);
					AuditTrailDbObject.saveRecordActionsTrail(DMSAuditTrailEnum.permadeleteitems.toString(),
							recycleBinRecord.getNodeFrom(), recordURI, null, modify);
					nmoj.addTIJob("DMS", "DMS_RECORD_CS", itemId, IncIndexManager.Operation.Deletion);
				}
				// modify.commitDBUtilPool();
				recycleBinRecord.delete(modify);
			}

			modify.commitDBUtilPool();
			long lEnd = System.currentTimeMillis();
			nmoj.doTIJob(dbUtildPortal);
			modify.doJobOnCommit(lEnd - lBegin);

			validate = true;

		} catch (Exception e) {
			validate = false;
			clsStaticData.tra.error("TRANSLATED :ERROR IN Recycle Bin Restore");
			modify.rollBackDBUtilPool();
			throw new DMSException(DMS_ERROR.RBRestoreERROR);
		} finally {
			if (hdsTreeView != null)
				hdsTreeView.close();

			modify.close();

			if (null != nodeRight) {
				nodeRight.close();
			}
			if (null != dbUtil)
				dbUtil.close();
			if (null != dbUtildPortal)
				dbUtildPortal.close();
		}
		return validate;

	}

	/**
	 * Permanently delete one object from Recycle bin
	 * 
	 * @param objectRight
	 * @param hdsTreeView
	 * @param itemId
	 * @param recycleBinId
	 * @param oldNodeId
	 * @param modify
	 * @throws Exception
	 */
	private void permaDeleteItem(hdsObjectRight objectRight, HdsTrVwExt hdsTreeView, String itemId, String recycleBinId,
			String oldNodeId, DMSModifyFcts modify) throws Exception {

		String profileID = StringUtils.EMPTY;
		String profileName = StringUtils.EMPTY;
		prfProfileAPI profileApi = null;
		String recProfileID = StringUtils.EMPTY;
		String recProfileName = StringUtils.EMPTY;
		prfProfileAPI recProfileApi = null;
		HdsDataListDbObject hdsDataLstObject = HdsDataListDbObject.getObject(itemId, modify);
		String prfCode = StringUtils.EMPTY;
		String objectDkey = StringUtils.EMPTY;
		if (hdsDataLstObject.exists()) {
			prfCode = hdsDataLstObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();
			objectDkey = hdsDataLstObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY).toString();
			if (objectRight.getArrayRights(DMSService.DBName, prfCode, objectDkey,
					false)[hdsObjectRight.infoRightsObject._cstNumDelete]) {

				profileID = hdsDataLstObject.getObjDkey();
				profileName = hdsDataLstObject.getObjTablename();
				profileApi = new prfProfileAPI(DMSService.DBName, profileName);
				NodePropertiesDBObject nodeProject = new DMSFolderObjects(DMSService.DBName)
						.getNodeProperties(oldNodeId);
				if ("1".equals(nodeProject.getISADOCUMENT())
						&& (new DmsVersionManager().deleteAllDocRevisionsFromNode(itemId, modify)) == 1) {

				}
				if (hdsTreeView.detachObject(Long.valueOf(recycleBinId), Long.valueOf(itemId), "", "",
						modify) == hdsTools.infoReturn._lOk) {
					if (true) {

						ObjectsFactory<DmsMetaSearchDbObject> metaFactory = new ObjectsFactory<DmsMetaSearchDbObject>(
								DmsMetaSearchDbObject.class, DmsMetaSearchDbObject.getDMSDBName(),
								DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME);
						List<DBUtil.Field> metaWhereField = new ArrayList<DBUtil.Field>();
						metaWhereField.add(
								new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY, itemId, java.sql.Types.INTEGER));
						ObjectList<DmsMetaSearchDbObject> metaList = metaFactory.listByStatment(
								"SELECT * FROM " + DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME + " WHERE HDSLST_DKEY = ?",
								metaWhereField, modify);
						metaFactory.deleteBatch(modify, metaList);

						if ("1".equals(nodeProject.getISADOCUMENT())) {
							recProfileID = profileID;
							recProfileName = profileName;
							recProfileApi = profileApi;
							// profileName
							ArrayList<Field> recWhereCond = new ArrayList<Field>();
							ObjectsFactory<DBObject> recordsFact = new ObjectsFactory<DBObject>(DBObject.class,
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getDBName(),
									DmsStaticData
											.getInstance().getDmsTablesMap().get(DmsStaticData.getInstance()
													.getDmsContentTypeProfileCodeMap().get(recProfileName).getTableId())
											.getTableName());
							recWhereCond.add(new Field(
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getUKField(),
									recProfileID, Types.VARCHAR));
							DBObject dmsRecord = recordsFact.GetObject(recWhereCond, modify);
							dmsRecord.delete(modify, recProfileApi, ServiceManager.serviceList.STR_HDS);

						} else {
							recProfileID = profileID;
							recProfileName = profileName;
							recProfileApi = profileApi;
							// profileName
							ArrayList<Field> recWhereCond = new ArrayList<Field>();
							// samir getTableName
							ObjectsFactory<DBObject> recordsFact = new ObjectsFactory<DBObject>(DBObject.class,
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getDBName(),
									DmsStaticData
											.getInstance().getDmsTablesMap().get(DmsStaticData.getInstance()
													.getDmsContentTypeProfileCodeMap().get(recProfileName).getTableId())
											.getDBTable());
							recWhereCond.add(new Field(
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getUKField(),
									recProfileID, Types.VARCHAR));
							DBObject dmsRecord = recordsFact.GetObject(recWhereCond, modify);
							dmsRecord.delete(modify, recProfileApi, ServiceManager.serviceList.STR_HDS);
						}

						// Delete All Route Links found on HDSDATALST items
						ArrayList<Field> routeWhereCond = new ArrayList<>();
						ObjectsFactory<Route> routeObjectsFact = new ObjectsFactory<Route>(Route.class,
								DMSService.DBName, Route.Table.TableName);

						routeWhereCond.add(new Field(Route.Table.DOC_ID, itemId, Types.VARCHAR));

						ObjectList<Route> routeObjects = routeObjectsFact.list(null, routeWhereCond, null);
						routeObjectsFact.deleteBatch(modify, routeObjects);

						// Delete All Favorite Links found on HDSDATALST items
						ArrayList<Field> favWhereCond = new ArrayList<>();
						ObjectsFactory<DmsFavoriteObject> favObjectsFact = new ObjectsFactory<DmsFavoriteObject>(
								DmsFavoriteObject.class, DMSService.DBName, DmsFavoriteObject.TABLE.TABLE_NAME);

						favWhereCond.add(new Field(DmsFavoriteObject.TABLE.HDSDATALST_ID, itemId, Types.VARCHAR));

						ObjectList<DmsFavoriteObject> favObjects = favObjectsFact.list(null, favWhereCond, null);
						favObjectsFact.deleteBatch(modify, favObjects);

					}

				}
			} else {
				throw new DMSException(DMS_ERROR.DELETE_ERROR,
						DMSException.CreateErrorMessage("Action Type Not Defined"));
			}
		}

	}

	/**
	 * Permanently delete one object from Recycle bin
	 * 
	 * @param objectRight
	 * @param hdsTreeView
	 * @param itemId
	 * @param recycleBinId
	 * @param oldNodeId
	 * @param modify
	 * @throws Exception
	 */
	public void permaDeleteSubObject(hdsObjectRight objectRight, HdsTrVw hdsTreeView, String itemId,
			String recycleBinId, DMSModifyFcts modify) throws Exception {
		String profileID = StringUtils.EMPTY;
		String profileName = StringUtils.EMPTY;
		prfProfileAPI profileApi = null;
		String recProfileID = StringUtils.EMPTY;
		String recProfileName = StringUtils.EMPTY;
		prfProfileAPI recProfileApi = null;
		HdsDataListDbObject hdsDataLstObject = HdsDataListDbObject.getObject(itemId, modify);
		String prfCode = StringUtils.EMPTY;
		String objectDkey = StringUtils.EMPTY;
		if (hdsDataLstObject.exists()) {
			prfCode = hdsDataLstObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME).toString();
			objectDkey = hdsDataLstObject.getAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY).toString();
			if (objectRight.getArrayRights(DMSService.DBName, prfCode, objectDkey,
					false)[hdsObjectRight.infoRightsObject._cstNumDelete]) {

				profileID = hdsDataLstObject.getObjDkey();
				profileName = hdsDataLstObject.getObjTablename();
				profileApi = new prfProfileAPI(DMSService.DBName, profileName);
				NodePropertiesDBObject nodeProject = new DMSFolderObjects(DMSService.DBName)
						.getNodeProperties(recycleBinId);
				if ("1".equals(nodeProject.getISADOCUMENT())
						&& (new DmsVersionManager().deleteAllDocRevisionsFromNode(itemId, modify)) == 1) {

				}
				if (hdsTreeView.detachObject(Long.valueOf(recycleBinId), Long.valueOf(itemId), "", "",
						modify) == hdsTools.infoReturn._lOk) {
					if (true) {
						TableDesc tableDmsContenType;
						DBObject dmsdocRecord;
						TableDesc tableDmsAttachmnt;
						DBObject dmsAttachmntRecord;
						if ("1".equals(nodeProject.getISADOCUMENT())) {
							recProfileID = profileID;
							recProfileName = profileName;
							recProfileApi = profileApi;

							ArrayList<Field> recWhereCond = new ArrayList<Field>();
							ObjectsFactory<DBObject> recordsFact = new ObjectsFactory<DBObject>(DBObject.class,
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getDBName(),
									DmsStaticData
											.getInstance().getDmsTablesMap().get(DmsStaticData.getInstance()
													.getDmsContentTypeProfileCodeMap().get(recProfileName).getTableId())
											.getTableName());
							recWhereCond.add(new Field(
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getUKField(),
									recProfileID, Types.VARCHAR));
							DBObject dmsRecord = recordsFact.GetObject(recWhereCond, modify);
							dmsRecord.delete(modify, recProfileApi, ServiceManager.serviceList.STR_HDS);

						} else {
							recProfileID = profileID;
							recProfileName = profileName;
							recProfileApi = profileApi;

							ArrayList<Field> recWhereCond = new ArrayList<Field>();
							// samir DmsStaticData.getInstance().getDmsTablesMap().get("3406").getDBTable()
							ObjectsFactory<DBObject> recordsFact = new ObjectsFactory<DBObject>(DBObject.class,
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getDBName(),
									DmsStaticData
											.getInstance().getDmsTablesMap().get(DmsStaticData.getInstance()
													.getDmsContentTypeProfileCodeMap().get(recProfileName).getTableId())
											.getDBTable());
							recWhereCond.add(new Field(
									DmsStaticData.getInstance().getDmsTablesMap()
											.get(DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap()
													.get(recProfileName).getTableId())
											.getUKField(),
									recProfileID, Types.VARCHAR));
							DBObject dmsRecord = recordsFact.GetObject(recWhereCond, modify);
							dmsRecord.delete(modify, recProfileApi, ServiceManager.serviceList.STR_HDS);

						}

						// Delete All Route Links found on HDSDATALST items
						ArrayList<Field> routeWhereCond = new ArrayList<>();
						ObjectsFactory<Route> routeObjectsFact = new ObjectsFactory<Route>(Route.class,
								DMSService.DBName, Route.Table.TableName);

						routeWhereCond.add(new Field(Route.Table.DOC_ID, itemId, Types.VARCHAR));

						ObjectList<Route> routeObjects = routeObjectsFact.list(null, routeWhereCond, null);
						routeObjectsFact.deleteBatch(modify, routeObjects);

						// Delete All Favorite Links found on HDSDATALST items
						ArrayList<Field> favWhereCond = new ArrayList<>();
						ObjectsFactory<DmsFavoriteObject> favObjectsFact = new ObjectsFactory<DmsFavoriteObject>(
								DmsFavoriteObject.class, DMSService.DBName, DmsFavoriteObject.TABLE.TABLE_NAME);

						favWhereCond.add(new Field(DmsFavoriteObject.TABLE.HDSDATALST_ID, itemId, Types.VARCHAR));

						ObjectList<DmsFavoriteObject> favObjects = favObjectsFact.list(null, favWhereCond, null);
						favObjectsFact.deleteBatch(modify, favObjects);
					}

				}
			} else {
				throw new DMSException(DMS_ERROR.DELETE_ERROR,
						DMSException.CreateErrorMessage("Action Type Not Defined"));
			}
		}

	}

	// after this delete RecycleBinNode

	/**
	 * Permanently delete one folder from Recycle bin
	 * 
	 * @param nodeRight
	 * @param hdsTreeView
	 * @param itemId
	 * @param modify
	 * @throws Exception
	 */
	private void permaDeleteFolder(hdsNodeRightExt nodeRight, HdsTrVwExt hdsTreeView, String itemId,
			DMSModifyFcts modify) throws Exception {
		List<String> keyList = new ArrayList<String>();
		List<Long> objectList = new ArrayList<Long>();
		List<Long> subfolderList = new ArrayList<Long>();
		List<Field> fieldList = new ArrayList<DBUtil.Field>();
		if (nodeRight.getArrayRights(itemId, false)[hdsNodeRight.infoRightsNode._cstNumDelete]) {
			// Delete automatic absolute filing rules related to the folder
			ObjectList<DmsRuleDBObject> ruleList = new ObjectList<DmsRuleDBObject>();

			subfolderList = new DMSFolderObjects(DMSService.DBName).getRecursiveFolderList(new Long(itemId),
					hdsTreeView, modify);
			ruleList.addAll(new DmsRuleManager().getRulesOfFolderList(subfolderList));
			if (ruleList != null && !ruleList.isEmpty()) {
				for (DBObject obj : ruleList) {
					keyList.add(obj.getID());
				}
				new ObjectsFactory<DmsRuleDBObject>(DmsRuleDBObject.class, DMSService.DBName, "HDSRULESOBJ")
						.deleteBatch(modify, MiscTool.collectionToString(keyList, ","));
			}

			subfolderList.add(new Long(itemId));
			for (Long folderId : subfolderList) {
				// TODO
				fieldList = new ArrayList<DBUtil.Field>();
				fieldList.add(new Field(hdsTools.T_HDSDATALST.NODE_ID, folderId, Types.VARCHAR));
				ObjectsFactory<HdsDataListDbObject> dataLstFactory = new ObjectsFactory<HdsDataListDbObject>(
						HdsDataListDbObject.class, HdsDataListDbObject.getDMSDBName(), hdsTools.T_HDSDATALST.TableName);
				for (HdsDataListDbObject tmp : dataLstFactory.list(null, fieldList, modify)) {
					permaDeleteSubObject(new hdsObjectRight(HdsDataListDbObject.getDMSDBName()), hdsTreeView,
							tmp.getID(), folderId.toString(), modify);
				}
			}
			for (Long folderId : subfolderList) {
				// TODO

				if (hdsTreeView.deleteFolder(folderId, modify) == hdsTools.infoReturn._lOk) {
					// Delete All Favorite Links found on HDSDATALST items in this node

					ArrayList<Field> favWhereCond = new ArrayList<>();
					ObjectsFactory<DmsFavoriteObject> favObjectsFact = new ObjectsFactory<DmsFavoriteObject>(
							DmsFavoriteObject.class, DMSService.DBName, DmsFavoriteObject.TABLE.TABLE_NAME);

					favWhereCond.add(new Field(DmsFavoriteObject.TABLE.NODE_ID, itemId, Types.VARCHAR));

					ObjectList<DmsFavoriteObject> favObjects = favObjectsFact.list(null, favWhereCond, null);
					keyList.clear();
					for (DBObject obj : favObjects) {
						keyList.add(obj.getID());
					}

					// favObjectsFact.deleteBatch(favObjects);
					favObjectsFact.deleteBatch(modify, MiscTool.collectionToString(keyList, ","));

					// Delete All savedQueries for search for this node

					ArrayList<Field> savedQueriesWhereCond = new ArrayList<>();
					ObjectsFactory<DmsFavoriteObject> savedQueriesObjectsFact = new ObjectsFactory<DmsFavoriteObject>(
							DmsFavoriteObject.class, DMSService.DBName, DmsFavoriteObject.TABLE.TABLE_NAME);

					savedQueriesWhereCond.add(new Field(DmsFavoriteObject.TABLE.NODE_ID, itemId, Types.VARCHAR));

					ObjectList<DmsFavoriteObject> savedQueriesObjects = savedQueriesObjectsFact.list(null,
							savedQueriesWhereCond, null);
					keyList.clear();
					for (DBObject obj : savedQueriesObjects) {
						keyList.add(obj.getID());
					}
					savedQueriesObjectsFact.deleteBatch(modify, MiscTool.collectionToString(keyList, ","));
					// savedQueriesObjectsFact.deleteBatch(savedQueriesObjects);

					// Delete All Node Content types connected for this node

					ArrayList<Field> nodeCttypeWhereCond = new ArrayList<>();
					ObjectsFactory<DmsNodeContentTypeDbObject> nodeCttypeObjectsFact = new ObjectsFactory<DmsNodeContentTypeDbObject>(
							DmsNodeContentTypeDbObject.class, DMSService.DBName,
							DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);

					nodeCttypeWhereCond.add(new Field(DmsNodeContentTypeDbObject.TABLE.NODEID, itemId, Types.VARCHAR));

					ObjectList<DmsNodeContentTypeDbObject> nodeCttypeObjects = nodeCttypeObjectsFact.list(null,
							nodeCttypeWhereCond, modify);
					keyList.clear();
					for (DBObject obj : nodeCttypeObjects) {
						keyList.add(obj.getID());
					}
					// nodeCttypeObjectsFact.deleteBatch(nodeCttypeObjects);
					nodeCttypeObjectsFact.deleteBatch(modify, MiscTool.collectionToString(keyList, ","));

					// Delete Node Properties for this node

					ArrayList<Field> nodePropertiesWhereCond = new ArrayList<>();
					ObjectsFactory<NodePropertiesDBObject> nodePropertiesObjectsFact = new ObjectsFactory<NodePropertiesDBObject>(
							NodePropertiesDBObject.class, DMSService.DBName, NodePropertiesDBObject.TABLE.TABLE_NAME);

					nodePropertiesWhereCond.add(new Field(NodePropertiesDBObject.TABLE.NODEID, itemId, Types.VARCHAR));

					ObjectList<NodePropertiesDBObject> nodePropertiesObjects = nodePropertiesObjectsFact.list(null,
							nodePropertiesWhereCond, null);
					keyList.clear();
					for (DBObject obj : nodeCttypeObjects) {
						keyList.add(obj.getID());
					}
					// nodePropertiesObjectsFact.deleteBatch(nodePropertiesObjects);
					nodePropertiesObjectsFact.deleteBatch(modify, MiscTool.collectionToString(keyList, ","));

				}
			}

		}

	}

	/**
	 * Delete all folders and objects in recycle bin
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean deleteAllItems() throws Exception {

		ArrayList<Field> recycleBinWhereCond = new ArrayList<>();
		ObjectsFactory<DmsRecycleBinView> recycleObjectsFact = new ObjectsFactory<DmsRecycleBinView>(
				DmsRecycleBinView.class, DMSService.DBName, DmsRecycleBinView.TABLE.TABLE_NAME);

		recycleBinWhereCond
				.add(new Field(DmsRecycleBinAction.TABLE.USERCODE, CurrentESSession.getUserCode(), Types.VARCHAR));

		ObjectList<DmsRecycleBinView> recycleBinObjects = recycleObjectsFact.list(null, recycleBinWhereCond, null);

		List<String> toDeleteItems = new ArrayList<String>();

		for (DmsRecycleBinView dmsRecyc : recycleBinObjects) {

			toDeleteItems.add(dmsRecyc.getID());
		}
		AuditTrailDbObject.saveFolderTrail(DMSAuditTrailEnum.permadeleteallitems.toString(), null, null);
		return deleteItems(toDeleteItems);
	}

	/**
	 * Fill Recycle Bin datatable
	 * 
	 * @param filterConditions
	 * @param params
	 * @return
	 * @throws Exception
	 */
	public JSONObject getRecycleBinData(String filterConditions, clsParams params) throws Exception {
		// String tableName= DmsRecycleBinAction.TABLE.TABLE_NAME;
		String tableName = "V_DMS_RECYCLEBIN_VIEW";
		int totalNumberOfRecords = 0;
		int nbRecords = 0;

		JSONObject finalRet = new JSONObject();
		JSONObject retObject = new JSONObject();

		TableAPI tbApi = new TableAPI(DMSService.DBName, tableName);
		JSONObject tableHeads = DMSGetData.geNodeContentTypeMinHeaders(tbApi.getTable().getTableID());
		JSONArray headers = tableHeads.getJSONArray("ColumnsHeader");

		int column = Integer.valueOf(params.getParam("order[0][column]"));
		String orderBycolumnName = params.getParam("columns[" + column + "][data]");
		String dir = params.getParam("order[0][dir]");

		TreeMap<String, String[]> extraParams = null;
		if (column >= 2) {

			extraParams = new TreeMap<String, String[]>();

			extraParams.put("OrderBy", new String[] { orderBycolumnName });
			extraParams.put("SortType", new String[] { dir });

		}
		if (!CurrentESSession.getUserCode().equals("admin"))
			filterConditions += " USERCODE ='" + CurrentESSession.getUserCode() + "'";

		String resJson = DMSGetData.getTableXMLData(tableName, filterConditions, params, extraParams, false, null);

		JSONObject xmlJson = XML.toJSONObject(resJson.trim());

		String currtotalNumberOfRecords = xmlJson.getJSONObject(tableName).get("RecordCount").toString();
		totalNumberOfRecords = Integer.valueOf(totalNumberOfRecords) + Integer.valueOf(currtotalNumberOfRecords);

		nbRecords = Integer.valueOf(xmlJson.getJSONObject(tableName).get("NumberOfRecords").toString());

		JSONArray records = new JSONArray();
		if (nbRecords != 0) {
			if (nbRecords > 1)
				records = xmlJson.getJSONObject(tableName).getJSONArray("record");
			else {

				records.put(xmlJson.getJSONObject(tableName).getJSONObject("record"));
			}
		}

		if (nbRecords > 0) {
			for (int recordNb = 0; recordNb < records.length(); recordNb++) {

				JSONObject header = null;
				String value = "";
				boolean hidden;

				retObject = new JSONObject();
				for (int i = 0; i < headers.length(); i++) {
					header = headers.getJSONObject(i);
					value = header.getString("Value");
					hidden = Boolean.valueOf(header.getString("Hidden"));
					if (header.has("is") && !hidden) {
						if (records.getJSONObject(recordNb).getJSONObject(value).has("content")) {

							retObject.put(value,
									records.getJSONObject(recordNb).getJSONObject(value).getString("content"));
						}
					}

				}
				finalRet.append("aaData", retObject);
			}

		}

		if (nbRecords == 0) {
			finalRet.put("aaData", new JSONObject());
			finalRet.put("iTotalRecords", nbRecords);
			finalRet.put("iTotalDisplayRecords", totalNumberOfRecords);
		}

		finalRet.put("iTotalRecords", nbRecords);
		finalRet.put("iTotalDisplayRecords", totalNumberOfRecords);

		return finalRet;
	}

}
