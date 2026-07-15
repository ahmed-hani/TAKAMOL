package es.cls.ctsc.MOE.apps.ais.src.es.cls.ais.universalviewer.signature;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet;

import es.cls.core.tools.ESException;

import es.cls.doc.ESDocConstants;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;

import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevisionRights;
import es.cls.doc.ipad.ESDocAPI;
import es.cls.uri.URISolver;

import es.cls.ais.universalviewer.signature.SignatureDBObj;
import java.io.BufferedWriter;
import java.io.File;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import org.apache.commons.lang.StringUtils;

public class SignatureDBStore {
	private final String SIGNCERTIFICATE_TABLE_NAME = "CSSIGN";
	private final String CERTIFICATE_TABLE_NAME = "CSCERTIFICATE";
	private final String ATTACHMENT_DESC_KEYSTORE = "KEY_STORE";
	private final String ATTACHMENT_DESC_SIGNATURE = "SIGNATURE";
	//changed by mahmoud abdelsattar for new IPAD
	public SignatureDBObj getCertificate(String userCode) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		SignatureDBObj obj = new SignatureDBObj();
		
		try {
			db = new DBUtil();
			rs = db.execQuery("select * from " + "CSCERTIFICATE" + " WHERE USERCODE = '" + userCode + "'");
			boolean empty = true;
			while (rs.next()) {
				String recordKey = Integer.toString(rs.getInt("DKEY"));

				obj.setdKey(recordKey);
				obj.setKeyStorePassword(rs.getString("PASSWORD"));

				ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, "CSCERTIFICATE", recordKey,
						"DOCUMENT.READ");
				for (ESDocAPI item : attachments) {
					ESDocRevision rev = item.getLatestRevision();
					String docName = rev.getDocName();
					String ext = docName.substring(docName.lastIndexOf(".") + 1);
					if (ext.equalsIgnoreCase("pfx")) {
						empty = false;
						obj.setKeyStoreURI(item.getLatestRevision().getDocURI());
						break;
					}
				}
			}
			if (empty) {
				return null;
			}
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		System.out.println("keyStorePassword ====>> " + obj.getKeyStorePassword());
		return obj;
	}

	public SignatureDBObj getSignatureById(ESDocRecord record) throws Exception {
		DBUtil db = null;
		ResultSet rsc = null;
		SignatureDBObj obj = new SignatureDBObj();
		try {
			db = new DBUtil();
			rsc = db.execQuery("select * from " + "CSSIGN" + " WHERE DKEY = '" + record.getRecordKey() + "'");
			if (rsc.next()) {
				String recordKey = Integer.toString(rsc.getInt("DKEY"));

				obj.setdKey(recordKey);
				obj.setKeyStorePassword(rsc.getString("KEYSTORE_PASS"));
				obj.setTitle(rsc.getString("TITLE"));
				obj.setShowTitle(Boolean.parseBoolean(rsc.getString("SHOWTITLE")));
				obj.setPin(rsc.getString("PIN"));
				obj.setPath(rsc.getString("PATH"));
				obj.setName(rsc.getString("NAME"));

				obj.setPermanentPath(rsc.getString("PATH"));

				ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, "CSSIGN", recordKey,
						"DOCUMENT.READ");
				for (ESDocAPI item : attachments) {
					ESDocRevision rev = item.getLatestRevision();
					if (rev.getDescription().equals("KEY_STORE")) {
						obj.setKeyStoreURI(URISolver.resolve(item.getLatestRevision().getFileName(3)));
					} else if (rev.getDescription().equals("SIGNATURE")) {
						obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(3)));
					}
				}
			}
		} finally {
			DBUtil.closeRS(rsc);
			DBUtil.close(db);
		}
		return obj;
	}

//	public List<SignatureDBObj> getUserSignatures(String userCode) throws Exception {
//		DBUtil db = null;
//		ResultSet rc = null;
//		List<SignatureDBObj> signatures = new ArrayList();
//		String prePath = "";
//		try {
//			db = new DBUtil();
//			rc = db.execQuery("select * from " + "CSSIGN" + " WHERE USERCODE = '" + userCode + "'order by dkey asc");
//			while (rc.next()) {
//				String recordKey = Integer.toString(rc.getInt("DKEY"));
//
//				SignatureDBObj obj = new SignatureDBObj();
//				obj.setdKey(recordKey);
//				obj.setTitle(rc.getString("TITLE"));
//				obj.setShowTitle(Boolean.parseBoolean(rc.getString("SHOWTITLE")));
//				obj.setName(rc.getString("NAME"));
//				obj.setPath(rc.getString("PATH"));
//				obj.setPin(rc.getString("PIN"));
//				if (rc.getString("PATH").contains("temp")) {
//					prePath = "";
//					prePath = "signatures/" + rc.getString("PATH").split("temp")[1];
//				}
//				obj.setPermanentPath(rc.getString("PATH"));
//
//				ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, "CSSIGN", recordKey,
//						"DOCUMENT.READ");
//				if (attachments.length >= 1) {
//					for (ESDocAPI item : attachments) {
//						ESDocRevision rev = item.getLatestRevision();
//						if (rev.getDescription().equals("SIGNATURE")) {
//							obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(3)));
//							break;
//						}
//					}
//					signatures.add(obj);
//				}
//			}
//		} finally {
//			DBUtil.closeRS(rc);
//			DBUtil.close(db);
//		}
//		return signatures;
//	}
	
	// new modify
	public List<SignatureDBObj> getUserSignatures(String userCode) throws Exception {
		DBUtil db = null;
		ResultSet rc = null;
		List<SignatureDBObj> signatures = new ArrayList<SignatureDBObj>();
		String prePath="";
		PreparedStatement prests = null;
		try {
			db = new DBUtil("dPortal");
			String str = "select * from " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE UPPER(USERCODE) = UPPER('" + userCode + "')  order by dkey asc";
			prests = db.getConnection().prepareStatement(str);
			//prests.setString(1, userCode);
			rc = prests.executeQuery();
			while (rc.next()) {
				String recordKey = Integer.toString(rc.getInt("DKEY"));

				SignatureDBObj obj = new SignatureDBObj();
				obj.setdKey(recordKey);
				obj.setTitle(rc.getString("TITLE"));
				obj.setShowTitle(Boolean.parseBoolean(rc.getString("SHOWTITLE")));
				obj.setName(rc.getString("NAME"));
				obj.setPath(rc.getString("PATH"));
				obj.setPin(rc.getString("PIN"));
				obj.setKeyStorePassword(rc.getString("KEYSTORE_PASS"));
				//AEM (Setting permanent path)
				//D:/webServer/tomcat7/temp/01247b8638efbe524d57d3623cd2a3138210daf1f43420d20739151de734d9a0/sign1.png
				if(rc.getString("PATH").contains("temp"))
				{
					prePath="";
					prePath="signatures"+rc.getString("PATH").split("temp")[1];

				}


				/*String[] permanentPathArray = rc.getString("PATH").split("/");
                String permanentPath = "signatures/" + permanentPathArray[1] + "/" + permanentPathArray[2];
                obj.setPermanentPath(permanentPath);*/
				obj.setPermanentPath(rc.getString("PATH"));

				ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, this.SIGNCERTIFICATE_TABLE_NAME, recordKey, ESDocRevisionRights.RIGHT_VIEW);
				if (attachments.length >= 1) {
					// TODO: check if there is a better way to know which
					// attachment is it
					for (ESDocAPI item : attachments) {
						ESDocRevision rev = item.getLatestRevision();
						if (rev.getDescription().equals(this.ATTACHMENT_DESC_SIGNATURE)) {
							obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(ESDocConstants.FILENAMETYPE_GETDOCS)));
							signatures.add(obj);
							break;
						}
					}

				}

			}
		} finally {
			DBUtil.closeRS(rc);
			DBUtil.close(db);
		}

		return signatures;
	}

	public void addSignature(String userCode, String keyStorePassword, String title, boolean showTitle, String pin,
			File signatureImage, File keyStoreFile, String name, String path,String type) throws Exception {
		Hashtable<String, Object> fields = new Hashtable();

		String[] pathArr = path.split("temp");
		String signPath = "signatures/" + pathArr[0];
		fields.put("PATH", signPath);
		fields.put("USERCODE", userCode.toLowerCase());
		fields.put("KEYSTORE_PASS", keyStorePassword == null ? "123456":keyStorePassword);
		fields.put("TITLE", title);
		fields.put("SHOWTITLE", Boolean.valueOf(showTitle));
		fields.put("PIN", pin);
		fields.put("NAME", name);
		fields.put("SIGN_TYPE", type);
		RecordSet.Record r = new RecordSet.Record(clsStaticData.dPortalDBName, "CSSIGN", null, null, null, fields);
		r.save();
		
		//create on server and CSDOCS table
		ESDocParams signatureAttach = new ESDocParams(signatureImage);
		signatureAttach.setDescription("SIGNATURE");
//        esdb:///dPortal/CSSIGN/44
		// ESDocParams keyStoreAttach = new ESDocParams(keyStoreFile);
		// keyStoreAttach.setDescription("KEY_STORE");
		
		ESDocRecord rec = new ESDocRecord(r.getURI());
		rec.attachDoc(signatureAttach);
		// rec.attachDoc(keyStoreAttach);
	}

	public void deleteSignature(String signatureId) throws SQLException, Exception {
	
		if ((signatureId != null) && (signatureId.length() > 0) && !signatureId.isEmpty() && !signatureId.equalsIgnoreCase("")) {
			String uri = ESDocAPI.getFirstDocURI("dPortal", "CSSIGN", signatureId, "");
			ESDocAPI doc = new ESDocAPI(uri);
			doc.delete(true);
			DBUtil db = null;
			try {
				db = new DBUtil(clsStaticData.dPortalDBName);
				String sqlQuery = "DELETE FROM " + "CSSIGN" + " WHERE DKEY = '" + doc.getRecord().getRecordKey() + "'";
				db.execModify(sqlQuery);
			} finally {
				DBUtil.close(db);
			}
		} else {
			throw new Exception("Invalid Document.");
		}
	}

	public void addCertificate(String certificatePwd, String userCode, File keyStoreFile) throws Exception {
		Hashtable<String, Object> fields = new Hashtable();
		fields.put("USERCODE", userCode);
		fields.put("PASSWORD", certificatePwd);

		RecordSet.Record r = new RecordSet.Record(clsStaticData.dPortalDBName, "CSCERTIFICATE", null, null, null,
				fields);
		r.save();

		ESDocParams keyStoreAttach = new ESDocParams(keyStoreFile);
		keyStoreAttach.setDescription("KEY_STORE");

		ESDocRecord rec = new ESDocRecord(r.getURI());
		rec.attachDoc(keyStoreAttach);
	}

	public void deleteGridSignature(String dkey) throws SQLException, Exception {
		if ((dkey != null) && (dkey.length() > 0)) {
			DBUtil db = null;
			try {
				db = new DBUtil(clsStaticData.dPortalDBName);
				String sqlQuery = "DELETE FROM " + "CSSIGN" + " WHERE DKEY = '" + dkey + "'";
				db.execModify(sqlQuery);
			} finally {
				DBUtil.close(db);
			}
		} else {
			throw new Exception("Invalid Document.");
		}
	}

	public void modifySignature(String dkey, String name) throws SQLException, Exception {
		DBUtil db = null;
		try {
			db = new DBUtil(clsStaticData.dPortalDBName);
			String sqlQuery = "UPDATE " + "CSSIGN" + " SET NAME='" + name + "' WHERE DKEY = '" + dkey + "'";
			db.execModify(sqlQuery);
		} finally {
			DBUtil.close(db);
		}
	}
	
	public void updateSignature(String dkey,String userCode, String keyStorePassword, String title, boolean showTitle, String pin,
			File signatureImage, File keyStoreFile, String name, String path ) throws Exception{
		DBUtil db = null;
		PreparedStatement prests = null;
		try {
			db = new DBUtil(clsStaticData.dPortalDBName);
			
			String sqlQuery = "UPDATE " + "CSSIGN" + " SET NAME= ? , pin = ? , path = ? WHERE DKEY = ?";
			prests = db.getConnection().prepareStatement(sqlQuery);
			prests.setString(1, name);
			prests.setString(2, pin);
			prests.setString(3, path);
			prests.setString(4, dkey);
			prests.executeUpdate();
		} finally {
			DBUtil.closePrepareStatement(prests);
			DBUtil.close(db);
		}
		
		ESDocRecord  docRec = new ESDocRecord("dPortal","CSSIGN",dkey);

		ESDocParams signatureAttach = new ESDocParams(signatureImage);
		signatureAttach.setDescription("SIGNATURE");
		ESDocRecord rec = new ESDocRecord(docRec.getUri());
		rec.attachDoc(signatureAttach);
		
		
	}
	//changed by mahmoud abdelsattar for new IPAD
	public SignatureDBStore createCertification(String userCode, String ketStorePassword) throws Exception{

		String filename = StringUtils.EMPTY;

		String firstName = "";
		String lastName = "";
		String orgUnit = "";
		String org = "";
		String city = "";
		String state = "";
		String twoLetter = "";
		String password = "";
		String validity = "";

		File certificateFile = null;

		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Calendar c = Calendar.getInstance();
		c.add(Calendar.YEAR, 1);
		Date endValidity = c.getTime();

		Calendar c1 = Calendar.getInstance();
		Calendar c2 = Calendar.getInstance();

		c1.setTime(endValidity);
		c2.setTime(new Date());

		int newYear = c1.get(Calendar.YEAR) - c2.get(Calendar.YEAR);
		c1.add(Calendar.DAY_OF_YEAR, -1 * c2.get(Calendar.DAY_OF_YEAR));

		int validityInt = newYear * 365 + c1.get(Calendar.DAY_OF_YEAR);

		String pfxPath = clsStaticData.getServiceParamValue("viewerc", "pfxDirectoryPath", "/");
		
		filename = userCode + ".pfx";

		File workingDirectory = new File("");
		SignatureDBStore store = new SignatureDBStore();
		try {
			pfxPath = workingDirectory.getAbsolutePath() + pfxPath;
			// Check exsisting key store file
			certificateFile = new File(pfxPath + filename);
			if ((certificateFile.exists() && certificateFile.isFile()) || store.getCertificate(userCode) != null) {
				throw new ESException("Certificate already exists", null);
			} else {
				ProcessBuilder builder = new ProcessBuilder("keytool", "-genkeypair", "-alias",
						"my_certificate" + (new Date()).getTime(), "-keystore", certificateFile.getAbsolutePath(),
						"-storepass", ketStorePassword, "-validity", validityInt + "", "-keyalg", "RSA", "-keysize",
						"2048", "-storetype", "pkcs12");
				builder.redirectErrorStream(true);
				Process p = builder.start();

				// Open a stream to write the answers to the questions asked
				// from the tool
				BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
				writer.write(firstName + lastName + "\n");
				writer.write(orgUnit + "\n");
				writer.write(org + "\n");
				writer.write(city + "\n");
				writer.write(state + "\n");
				writer.write(twoLetter + "\n");
				writer.write("yes \n");
				writer.close();
				Thread.sleep(1500);
				if (p.waitFor() != 0) {
					throw new ESException("Error in the process", null);
				}

				store = new SignatureDBStore();
				store.addCertificate(password, userCode, certificateFile);
				return store;
			}
		} catch (Exception ex) {

			throw new ESException(ex.getMessage(), ex.getStackTrace());
		}

	}
}
