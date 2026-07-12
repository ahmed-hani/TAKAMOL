package ects.pdfjs.annotations;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet.Record;
import es.cls.core.session.CurrentESSession;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocConstants;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.doc.ESDocRevisionRights;
import es.cls.uri.URISolver;

public class SignatureDBStore {

    private final String SIGNCERTIFICATE_TABLE_NAME = "CSSIGN";

    private final String CERTIFICATE_TABLE_NAME     = "CSCERTIFICATE";

    private final String ATTACHMENT_DESC_KEYSTORE   = "KEY_STORE";

    private final String ATTACHMENT_DESC_SIGNATURE  = "SIGNATURE";

    public SignatureDBObj getCertificate(String userCode) throws Exception {
        DBUtil db = null;
        ResultSet rs = null;

        SignatureDBObj obj = new SignatureDBObj();
        try {
            db = new DBUtil();
            rs = db.execQuery("select * from " + this.CERTIFICATE_TABLE_NAME + " WHERE USERCODE = '" + userCode + "'");
            boolean empty = true;

            while (rs.next()) {
                String recordKey = Integer.toString(rs.getInt("DKEY"));

                obj.setdKey(recordKey);
                obj.setKeyStorePassword(rs.getString("PASSWORD"));

                ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, this.CERTIFICATE_TABLE_NAME, recordKey, ESDocRevisionRights.RIGHT_VIEW);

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
        }
        finally {
            DBUtil.close(db);
            DBUtil.closeRS(rs);
        }

        return obj;
    }

    public SignatureDBObj getSignatureById(ESDocRecord record) throws Exception {
        DBUtil db = null;
        ResultSet rsc = null;
        SignatureDBObj obj = new SignatureDBObj();

        try {
            db = new DBUtil();
            rsc = db.execQuery("select * from " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE DKEY = '" + record.getRecordKey() + "'");

            if(rsc.next()) {
                String recordKey = Integer.toString(rsc.getInt("DKEY"));

                obj.setdKey(recordKey);
                obj.setKeyStorePassword(rsc.getString("KEYSTORE_PASS"));
                obj.setTitle(rsc.getString("TITLE"));
                obj.setShowTitle(Boolean.parseBoolean(rsc.getString("SHOWTITLE")));
                obj.setPin(rsc.getString("PIN"));
                obj.setPath(rsc.getString("PATH"));
                obj.setName(rsc.getString("NAME"));
                
                //AEM (Setting permanent path)
               /* String[] permanentPathArray = rsc.getString("PATH").split("/");
                String permanentPath = "signatures"  + "/" + permanentPathArray[1] + "/" + permanentPathArray[2];
                obj.setPermanentPath(permanentPath);*/
                obj.setPermanentPath(rsc.getString("PATH"));

                ESDocAPI[] attachments = ESDocAPI.fromRecord(clsStaticData.dPortalDBName, this.SIGNCERTIFICATE_TABLE_NAME, recordKey, ESDocRevisionRights.RIGHT_VIEW);

                for (ESDocAPI item : attachments) {
                    ESDocRevision rev = item.getLatestRevision();
                    if (rev.getDescription().equals(this.ATTACHMENT_DESC_KEYSTORE)) {
                    	obj.setKeyStoreURI(URISolver.resolve(item.getLatestRevision().getFileName(ESDocConstants.FILENAMETYPE_GETDOCS)));
                    }
                    else if (rev.getDescription().equals(this.ATTACHMENT_DESC_SIGNATURE)) {
                    	obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(ESDocConstants.FILENAMETYPE_GETDOCS)));
                    }
                }
            }
        }
        finally {
            DBUtil.close(db);
            DBUtil.closeRS(rsc);
        }

        return obj;
    }

	public List<SignatureDBObj> getUserSignatures(String userCode) throws Exception {
		DBUtil db = null;
		ResultSet rc = null;
		List<SignatureDBObj> signatures = new ArrayList<SignatureDBObj>();
		String prePath="";
		
//		if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
//			userCode = CurrentESSession.getAttributeString("delegate_for", null);
//		}
		try {
			db = new DBUtil();
			rc = db.execQuery("select * from " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE UPPER(USERCODE) = UPPER('" + userCode + "') order by dkey asc");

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
				obj.setSignType(rc.getString("SIGN_TYPE"));
                
                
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
				//if (attachments.length >= 2) {
					// TODO: check if there is a better way to know which
					// attachment is it
					for (ESDocAPI item : attachments) {
						ESDocRevision rev = item.getLatestRevision();
						if (rev.getDescription().equals(this.ATTACHMENT_DESC_SIGNATURE)) {
							obj.setImageURI(URISolver.resolve(item.getLatestRevision().getFileName(ESDocConstants.FILENAMETYPE_GETDOCS)));
							break;
						}
					}
					signatures.add(obj);
				}

			//}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rc);
		}

		return signatures;
	}

	public void addSignature(String userCode, String keyStorePassword, String title, boolean showTitle, String pin, File signatureImage, File keyStoreFile,String name,String path,String type) throws Exception {

        Hashtable<String, Object> fields = new Hashtable<String, Object>();
/*        System.out.println("=======================");
        System.out.println(path);
        System.out.println("=======================");
        String pathArr[] = path.split("Temp");
        
        if(pathArr.length < 2)
        {
        	pathArr = path.split("temp");
        }
*/
        //String signPath = "signatures/"+pathArr[1];
        String signPath = path.substring(clsStaticData.getContextPath().length()+1);

        //fields.put("PATH", path);
        fields.put("PATH", signPath);
        fields.put("USERCODE", userCode);
        fields.put("KEYSTORE_PASS", keyStorePassword);
        fields.put("TITLE", title);
        fields.put("SHOWTITLE", showTitle);
        fields.put("PIN", pin);
        fields.put("NAME", name);
        fields.put("SIGN_TYPE", type);

        Record r = new Record(clsStaticData.dPortalDBName, this.SIGNCERTIFICATE_TABLE_NAME, null, null, null, fields);
        r.save();

        // attach signature
        ESDocParams signatureAttach = new ESDocParams(signatureImage);
        signatureAttach.setDescription(this.ATTACHMENT_DESC_SIGNATURE);

        ESDocParams keyStoreAttach = new ESDocParams(keyStoreFile);
        keyStoreAttach.setDescription(this.ATTACHMENT_DESC_KEYSTORE);

        ESDocRecord rec = new ESDocRecord(r.getURI());
        rec.attachDoc(signatureAttach);
        rec.attachDoc(keyStoreAttach);
    }

    public void deleteSignature(String signature) throws SQLException, Exception {
        if(signature != null && signature.length() > 0) {
            ESDocAPI doc = new ESDocAPI(signature); 
            doc.delete(true);
            DBUtil db = null;
            try {
                db = new DBUtil(clsStaticData.dPortalDBName);
                String sqlQuery = "DELETE FROM " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE DKEY = '" + doc.getRecord().getRecordKey() + "'";
                db.execModify(sqlQuery);
            } finally {
                DBUtil.close(db);
            }
        } else {
            throw new Exception("Invalid Document.");
        }
    }

    public void addCertificate(String certificatePwd, String userCode, File keyStoreFile) throws Exception {

        Hashtable<String, Object> fields = new Hashtable<String, Object>();
        fields.put("USERCODE", userCode);
        fields.put("PASSWORD", certificatePwd);

        Record r = new Record(clsStaticData.dPortalDBName, this.CERTIFICATE_TABLE_NAME, null, null, null, fields);
        r.save();

        ESDocParams keyStoreAttach = new ESDocParams(keyStoreFile);
        keyStoreAttach.setDescription(this.ATTACHMENT_DESC_KEYSTORE);

        ESDocRecord rec = new ESDocRecord(r.getURI());
        rec.attachDoc(keyStoreAttach);
    }

	public void deleteGridSignature(String dkey) throws SQLException, Exception {
		if(dkey != null && dkey.length() > 0) {
            DBUtil db = null;
            try {
                db = new DBUtil(clsStaticData.dPortalDBName);
                String sqlQuery = "DELETE FROM " + this.SIGNCERTIFICATE_TABLE_NAME + " WHERE DKEY = '" +dkey+ "'";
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
            String sqlQuery = "UPDATE " +this.SIGNCERTIFICATE_TABLE_NAME+ " SET NAME='"+name+"' WHERE DKEY = '" +dkey+ "'";
            db.execModify(sqlQuery);
        } finally {
            DBUtil.close(db);
        }
    }
}
