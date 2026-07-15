/**
 * 
 */
package es.cls.dms.baseclass;

import java.io.File;

import java.io.StringReader;

import java.nio.file.Files;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;

import org.apache.http.entity.FileEntity;

import org.apache.http.impl.client.HttpClients;

import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;

import com.google.common.collect.Lists;

import com.sun.star.lang.IllegalArgumentException;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.session.ESSessionHttp;
import es.cls.core.system.ITC;
import es.cls.core.tools.ESException;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.uri.ESURI;
import es.cls.uri.driver.GETDOCS;

/**
 * @author ara
 *
 */
public class OCRThread extends ITC.Task {

	private ESSession threadSession;

	private Timestamp dateStarted;
	private Timestamp dateEnded;

	public   String URI = "";
	public   String id = "";
	public   String hdsKey = "";
	

	private static OCRThread ocrRunningThread = null;

	public OCRThread() {
		super();
	}

	public OCRThread(ESDocAPI docAPI, String hdsKey) throws IllegalArgumentException {
		try {
			this.URI = docAPI.getURI();
			this.id = docAPI.getId();
			this.hdsKey  = hdsKey;
			initOCRThread();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	// ------------------------------------------
	// Static Methods

	/**
	 * @return The current Cleaning thread
	 */
	static public OCRThread currentJobThread() {
		return ocrRunningThread;
	}

	/**
	 * Reset the _runningThread(_runningThread=null).
	 */
	static public void reset() {

		if (ocrRunningThread != null) {

			ocrRunningThread.cancel();
			ocrRunningThread = null;
		}

	}

	private void initOCRThread() {
		ESSession essession = null;
		String usercode = StringUtils.EMPTY;
		try {
			essession = CurrentESSession.get();
			// Do not use an HTTPSession because it can be invalidated while a job is
			// waiting

			if (null != essession) {
				usercode = essession.getUserCode();
			}
			if (essession instanceof ESSessionHttp) {
				essession = null;
			}
		} catch (ESException e) {
			// Normal if no ESSession
		}

		try {

			if (!usercode.equals(CurrentESSession.getUserCode()) || essession == null) {
				essession = CurrentESSession.createAndLoadUser(ESSession.RUNAS_BATCH, ESSession.RUNMODE_BACKGROUND,
						null, usercode);
			}
		} catch (Exception e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
		}
		threadSession = essession;

		dateStarted = new Timestamp(System.currentTimeMillis());
		dateEnded = null;
	}

	/**
	 * @return The Date Started
	 */
	public Timestamp getDateStarted() {
		return dateStarted;
	}

	/**
	 * @return The End date
	 */
	public Timestamp getDateEnded() {
		return dateEnded;
	}

	/**
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Thread#run()
	 */
	public void run() {/*
		ocrRunningThread = this;
		DBUtil dbUtil = null;
		PreparedStatement newOcrStmt = null;
		PreparedStatement csIndexStmt = null;

		try {
			CurrentESSession.set(threadSession);

			ESURI uri = new GETDOCS(URI);
			String OcrURL = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME, "OCR_URL", "");
			if (StringUtils.isNotBlank(OcrURL)) {
				HttpPost post = new HttpPost(OcrURL);

				post.setHeader("Content-Type", "application/json");

				File file = uri.getFileObject();
				FileEntity fileEntity = new FileEntity(file, Files.probeContentType(file.toPath()));

				post.setEntity(fileEntity);

				Header header = new BasicHeader(HttpHeaders.CONTENT_TYPE, "application/json");
				List<Header> headers = Lists.newArrayList(header);

				HttpClient httpClient = HttpClients.custom().setDefaultHeaders(headers).build();

				HttpResponse response = httpClient.execute(post);

				HttpEntity result = response.getEntity();
				String fileContent1 = EntityUtils.toString(result);
				String fileContent = unescape(fileContent1);

				dbUtil = new DBUtil(clsStaticData.dPortalDBName);

				newOcrStmt = dbUtil.getConnection().prepareStatement("UPDATE CSDOCS SET OCR_TEXT = ? WHERE DKEY  = ?");
				newOcrStmt.setCharacterStream(1, new StringReader(fileContent), fileContent.length());
				newOcrStmt.setString(2, this.id);

				newOcrStmt.execute();
				
				if (StringUtils.isNotBlank(hdsKey)) {
				csIndexStmt = dbUtil.getConnection().prepareStatement("INSERT\r\n" + 
						"  INTO CSINDEXSRC\r\n" + 
						"    (\r\n" + 
						"      DBNAME,\r\n" + 
						"      TABLENAME,\r\n" + 
						"      RECORDKEY,\r\n" + 
						"      CREDATE,\r\n" + 
						"      CREUSER,\r\n" + 
						"      OLDCONTENT,\r\n" + 
						"      NEWCONTENT,\r\n" + 
						"      OPCODE\r\n" + 
						"    )\r\n" + 
						"    VALUES\r\n" + 
						"    (\r\n" + 
						"      'DMS' ,\r\n" + 
						"      'DMS_RECORD_CS' ,\r\n" + 
						"      ? ,\r\n" + 
						"      SYSDATE ,\r\n" + 
						"      '',\r\n" + 
						"      NULL ,\r\n" + 
						"      '' ,\r\n" + 
						"      'M'\r\n" + 
						"    )");
				
				csIndexStmt.setString(1, hdsKey);
				csIndexStmt.execute();
				}
			}
		} catch (Exception t) {

			String errmsg = "Error received [" + t.getClass().getName() + "], " + t.getMessage();
			clsStaticData.tra.error(errmsg, t);

		} finally {
			DBUtil.closePrepareStatement(newOcrStmt);
			DBUtil.close(dbUtil);
			try {
				// Put the job into the Ended queue
				dateEnded = new Timestamp(System.currentTimeMillis());

			} catch (Exception e) {
				clsStaticData.tra.error("", e);
			}

			// Detach the ESSession from the current thread. Do not pass the _ThreadSession
			// as argument to avoid threads mismatch.
			CurrentESSession.dispose();

		}

	*/}

	public static String unescape(String input) {
		StringBuilder builder = new StringBuilder();

		int i = 0;
		while (i < input.length()) {
			char delimiter = input.charAt(i);
			i++; // consume letter or backslash

			if (delimiter == '\\' && i < input.length()) {

				// consume first after backslash
				char ch = input.charAt(i);
				i++;

				if (ch == '\\' || ch == '/' || ch == '"' || ch == '\'') {
					builder.append(ch);
				} else if (ch == 'n')
					builder.append('\n');
				else if (ch == 'r')
					builder.append('\r');
				else if (ch == 't')
					builder.append('\t');
				else if (ch == 'b')
					builder.append('\b');
				else if (ch == 'f')
					builder.append('\f');
				else if (ch == 'u') {

					StringBuilder hex = new StringBuilder();

					// expect 4 digits
					if (i + 4 > input.length()) {
						throw new RuntimeException("Not enough unicode digits! ");
					}
					for (char x : input.substring(i, i + 4).toCharArray()) {
						if (!Character.isLetterOrDigit(x)) {
							throw new RuntimeException("Bad character in unicode escape.");
						}
						hex.append(Character.toLowerCase(x));
					}
					i += 4; // consume those four digits.

					int code = Integer.parseInt(hex.toString(), 16);
					builder.append((char) code);
				} else {
					throw new RuntimeException("Illegal escape sequence: \\" + ch);
				}
			} else { // it's not a backslash, or it's the last character.
				builder.append(delimiter);
			}
		}

		return builder.toString();
	}

}
