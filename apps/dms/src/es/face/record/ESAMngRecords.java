package es.face.record;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.db.rcd.ESARcd;
import es.cls.core.db.trsf.TransferRecords;
import es.cls.core.tools.ESRightException;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfTools;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESPRF;
import es.face.core.ESATableDesc;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;
import org.jdom.Content;
import org.jdom.Element;

public class ESAMngRecords {
	private static final String TAG_TRANSFERRECORDS = "transferRecords";
	private ESARcd objRcd;

	public ESAMngRecords(String sTableNameURI, String sProfileURI) throws Exception {
		this.objRcd = new ESARcd(sTableNameURI, sProfileURI);
		ESATools.hasRightOnTable(this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName(),
				this.objRcd.getUsercode(), ESATools.Perm.queryPerm(),
				new ESRightException("NoRightOnTable", (Object[]) new String[] { ESATools.Perm.queryPerm().toString(),
						this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName() }));
	}

	public ESAMngRecords(String sTableNameURI) throws Exception {
		this.objRcd = new ESARcd(sTableNameURI, null);
		ESATools.hasRightOnTable(this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName(),
				this.objRcd.getUsercode(), ESATools.Perm.queryPerm(),
				new ESRightException("NoRightOnTable", (Object[]) new String[] { ESATools.Perm.queryPerm().toString(),
						this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName() }));
	}

	public ESPRF[] retrieveProfile() {
		Vector<ESPRF> vectPrfs = prfTools.getProfilesURIs(prfTools.verifyPRFDBName(null), this.objRcd.esdbURI());

		return vectPrfs.toArray(new ESPRF[vectPrfs.size()]);
	}

	public boolean isCheckUnicity() {
		return this.objRcd.isCheckUnicity();
	}

	public void setCheckUnicity(boolean checkUnicity) {
		this.objRcd.setCheckUnicity(checkUnicity);
	}

	public void setProfile(prfProfileAPI objPrf) throws Exception {
		this.objRcd = new ESARcd(this.objRcd.esdbURI().getPart(5), objPrf.toURI(), objPrf, this.objRcd.tdesc());
	}

	
	public ESARecord addRecord(DBUtil dbData , DBUtil dbSys) throws Exception {
		ESARecord objReturn = null;

		ESATools.hasRightOnTable(this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName(),
				this.objRcd.getUsercode(), ESATools.Perm.insertPerm(),
				new ESRightException("NoInsertRightOnTable", (Object[]) new String[] { this.objRcd.tdesc().getDBName(),
						this.objRcd.tdesc().getTableName() }));

		this.objRcd.setCheckAttributes(true);
		String sCode = this.objRcd.insert();//(  dbData ,   dbSys);
		if (sCode != null) {
			try {
				objReturn = new ESARecord(sCode, this.objRcd.esprfURI(), this.objRcd.profile(), this.objRcd.tdesc());
			} catch (Exception e) {
				clsStaticData.tra.error(e.getMessage(), e);
			}
		}
		return objReturn;
	}
	
	
	public ESARecord addRecord() throws Exception {
		ESARecord objReturn = null;

		ESATools.hasRightOnTable(this.objRcd.tdesc().getDBName(), this.objRcd.tdesc().getTableName(),
				this.objRcd.getUsercode(), ESATools.Perm.insertPerm(),
				new ESRightException("NoInsertRightOnTable", (Object[]) new String[] { this.objRcd.tdesc().getDBName(),
						this.objRcd.tdesc().getTableName() }));

		this.objRcd.setCheckAttributes(true);
		String sCode = this.objRcd.insert();
		if (sCode != null) {
			try {
				objReturn = new ESARecord(sCode, this.objRcd.esprfURI(), this.objRcd.profile(), this.objRcd.tdesc());
			} catch (Exception e) {
				clsStaticData.tra.error(e.getMessage(), e);
			}
		}
		return objReturn;
	}

	public Element transferRecords(String sKeys, String sTgtTableNameURI, String sXmlFieldsMapping) {
		return transferRecords(sKeys, sTgtTableNameURI, null, sXmlFieldsMapping);
	}

	public Element transferRecords(String sKeys, String sTgtTableNameURI, String sTgtProfileURI,
			String sXmlFieldsMapping) {
		Element eltReturn = this.objRcd.getRoot();
		HashMap<String, String> hshArgs = new HashMap<>();
		String sSrcProfileURI = "";
		if (this.objRcd.esprfURI() != null) {
			sSrcProfileURI = this.objRcd.esprfURI().toString();
		}
		hshArgs.put("SourceTableNameURI", this.objRcd.esdbURI().toString());
		hshArgs.put("SourceProfileURI", sSrcProfileURI);
		hshArgs.put("Keys", sKeys);
		hshArgs.put("TargetTableNameURI", sTgtTableNameURI);
		hshArgs.put("TargetProfileURI", sTgtProfileURI);
		hshArgs.put("XmlFieldsMapping", sXmlFieldsMapping);
		try {
			ESURI esuriTgtTableNameURI = URISolver.resolve(sTgtTableNameURI);
			if (esuriTgtTableNameURI.getScheme().equals("esdb")) {

				TransferRecords objTrsfRcds = new TransferRecords(this.objRcd.esdbURI().getPart(3),
						this.objRcd.esdbURI().getPart(4), sSrcProfileURI, esuriTgtTableNameURI.getPart(3),
						esuriTgtTableNameURI.getPart(4), sTgtProfileURI, sXmlFieldsMapping);

				eltReturn.addContent((Content) objTrsfRcds.transfer(sKeys.split(","), 100));
				eltReturn.addContent((Content) this.objRcd.formatRes("transferRecords", hshArgs, true, null, ""));
			} else {
				eltReturn.addContent(
						(Content) this.objRcd.formatRes("transferRecords", hshArgs, false, null, "NotTargetESBDURI"));
			}
		} catch (Exception e) {
			clsStaticData.tra.error(e.getMessage(), e);
			eltReturn.addContent((Content) this.objRcd.formatRes("transferRecords", hshArgs, false, e, ""));
		}
		return eltReturn;
	}

	public Element getTableDesc(String sMode) {
		ESATableDesc objTbDesc = new ESATableDesc(this.objRcd.tdesc(), sMode);
		return objTbDesc.toJDOMByGroup();
	}

	public boolean deleteRecord(String[] keys) {
		boolean bReturn = false;
		if (!clsStaticData._SecurityParams.useCheckTables() || ESATools.hasRightOnTable(this.objRcd.tdesc().getDBName(),
				this.objRcd.tdesc().getTableName(), this.objRcd.getUsercode(), ESATools.Perm.deletePerm())) {
			bReturn = this.objRcd.deleteRecord(keys);
		}
		return bReturn;
	}

	public void setAttribute(String sFieldName, String sFieldValue) {
		this.objRcd.setAttribute(sFieldName, sFieldValue);
	}

	public void setAttributes(Map<String, Object> mapField) {
		this.objRcd.setAttributes(mapField);
	}

	public boolean setAttributes(String sXmlData) {
		return this.objRcd.setAttributes(sXmlData);
	}
}

/*
 * Location:
 * C:\Users\Administrator\Desktop\core\!\es\face\record\ESAMngRecords.class Java
 * compiler version: 7 (51.0) JD-Core Version: 1.1.1
 */