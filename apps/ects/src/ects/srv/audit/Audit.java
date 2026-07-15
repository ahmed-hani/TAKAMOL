package ects.srv.audit;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import es.cls.core.clsParams;

public class Audit implements Serializable {

	private static final SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss");

	private String folderId;
	private String transferId;
	private String userCode;
	private String department;
	private String action;
	private String delegateFor;
	private String ipAddress;
	private String token;
	private String machineName;
	private String macAddress;
	private String comments;
	private String creationDate;

	public Audit(String folderId, String transferId, String userCode, String department, String action,
			String delegateFor, String ipAddress, String token, String machineName, String macAddress,
			String comments) {

		if (folderId == null || folderId.equalsIgnoreCase("0") || folderId.isEmpty())
			folderId = null;

		if (transferId == null || transferId.equalsIgnoreCase("0") || transferId.isEmpty())
			transferId = null;
		comments = comments.replaceAll("\'","");
		this.folderId = folderId;
		this.transferId = transferId;
		this.userCode = userCode;
		this.department = department;
		this.action = action;
		this.delegateFor = delegateFor;
		this.ipAddress = ipAddress;
		this.token = token;
		this.machineName = machineName;
		this.macAddress = macAddress;
		this.comments = comments;
		this.creationDate = formatter.format(new Date());
	}

	public String getQuery() {

		StringBuilder query = new StringBuilder();
		query.append(" INSERT INTO CTS_AUDIT ( FOLDER_ID , TRANSFER_ID , USER_CODE , DEPARTEMENT , ACTION , ACTION_DATE , IP_ADDRESS, ");
		query.append(" MACHINE_NAME , MAC_ADDRESS , DELEGATE_FOR , TOKEN, COMMENTS )VALUES( ");
		query.append(folderId);
		query.append(" , ");
		query.append(transferId);
		query.append(" , '");
		query.append(userCode);
		query.append("' , '");
		query.append(department);
		query.append("' , '");
		query.append(action.toUpperCase());
		query.append("' , ");
		query.append("'"+creationDate+"'");
		query.append(" , '");
		query.append(ipAddress);
		query.append("' , '");
		query.append(machineName);
		query.append("' , '");
		query.append(macAddress);
		query.append("' , '");
		query.append(delegateFor);
		query.append("' , '");
		query.append(token);
		query.append("' , '");
		query.append(comments);
		query.append("' ) ");

		return query.toString();
	}

	public static Audit getAudit(String folderId, String transferId, String methodName, String userCode, String userKey,
			String department, String comment, String ipAddress, String machineName) throws Exception {

		return new Audit(folderId, transferId, userCode, department, methodName, "", ipAddress, userKey, machineName,
				"", comment);
	}

	public static String getComment(clsParams params) {

		Map<String, String> comments = new HashMap<>();

		for (String value : params.getParameterNames()) {

			if (!value.equalsIgnoreCase("C") && !value.equalsIgnoreCase("TransFieldsHT")
					&& !value.equalsIgnoreCase("NbrOfParams") && !value.equalsIgnoreCase("SessionHT")) {

				comments.put(value, params.getParam(value));
			}
		}

		return comments.toString();
	}
}
