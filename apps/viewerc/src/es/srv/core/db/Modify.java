package es.srv.core.db;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jdom.Element;

import com.google.gwt.thirdparty.guava.common.base.Strings;

import es.cls.control.ControlGeneric;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.RecordSigner.RecordUnicityException;
import es.cls.core.db.TableDesc;
import es.cls.core.db.transaction.RecordSetUtils;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.StringUtil;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.library.z3950.EverString;
import es.cls.prf.prfObjectManager.ProfileObjectException;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.driver.ESPRF;
import es.srv.core.ESServlet;
import nanoxml.XMLElement;

/**
 * <br/>
 * $Revision: 1.38 $ <br/>
 * $Date: 2016/01/11 12:31:19 $
 */
public class Modify extends ESServlet {

	private static final String TAG_SET_UKVALUE_TO = "set_ukvalue_to";

	private static final String TAG_UKVALUE = "#ukvalue#";

	private static final String TAG_DBNAME = "DBName";

	private static final String TAG_TABLENAME = "TableName";

	private static final String TAG_VERSIONTYPE = "VersionType";

	public static String USERNAME = null;
	public static String FROMUSER = null;
	public static String EXPIERDATE = null;


	/**
	 * Process the HTTP Post request.
	 *
	 * @param request
	 *            The http request object
	 * @param response
	 *            The http response object
	 * @exception ServletException
	 *                An Exception object
	 * @exception IOException
	 *                An Exception object
	 */
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		boolean bError = false;
		Hashtable<String, String> htUKVal = new Hashtable<String, String>();
		ArrayList<ArrayList<String>> errorMessages = new ArrayList<ArrayList<String>>();
		ModifyFcts modify = new ModifyFcts(errorMessages);
		long lBegin = System.currentTimeMillis();
		try {
			params = new clsParams(request, response, getServletContext());
			// sql field processing
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				Vector<HashtableParams> vctParams = params.getVector();
				for (int i = 0; (i < vctParams.size()) && (bError == false); i++) {
					bError = !doOneParamBlock(params, vctParams, i, modify, htUKVal);
				}
			}

			if (!Strings.isNullOrEmpty(USERNAME)) {
				Map<String, String> userMail = new HashMap<String, String>();

				try {
					String toEmail = "";
					String touser = "";

					String gettoEmail = "select EMAIL, CONCAT( FIRSTNAME ,LASTNAME ) as FullName from CSUSER where USERCODE ='" + USERNAME + "'";
					SqlTool.selectOneRecordToMap("dPortal", gettoEmail, userMail);
					
					if(userMail.containsKey("EMAIL")){
						toEmail = userMail.get("EMAIL").toString();
					}
					
					if(userMail.containsKey("FullName")){
						touser = userMail.get("FullName").toString();
					}
					
//					String gettouser = "select CONCAT( FIRSTNAME ,LASTNAME ) as FullName from CSUSER where USERCODE ='" + USERNAME + "'";
//					touser = SqlTool.selectOneString("dPortal", gettouser);
					
					String userName = "" ;
					String getuserName = "select CONCAT( FIRSTNAME ,LASTNAME ) as FullName FROM TAKAMOL_PORTAL..CSUSER WHERE USERCODE = '" + FROMUSER + "'";
					userName = SqlTool.selectOneString("dPortal", getuserName);
//
//					String expierdate = "";
//					String getexpierdate = "Select EXPIERY_DATE from TAKAMOL_DMS..V_DMSROU WHERE EXPIERY_DATE = '" + EXPIERDATE + "'";
//					expierdate = SqlTool.selectOneString("dPortal", getexpierdate);

					String body = " (" + touser + ")\n You have a new DMS inbox route From "  + userName + "\n The route will expired on " + EXPIERDATE  ;

					CTSMail ctsMail = new CTSMail("e-service@najm.sa", toEmail, "", "New Route Notofication", body,null);
					ctsMail.send();
				} catch (Exception e) {
					// TODO: handle exception
					e.printStackTrace();
				}
			}

		} catch (Exception e) {
			bError = true;
			showMessage(params, e);
		} finally {
			if (bError) {
				if (errorMessages.size() > 0) {
					params.getMessage().showMessages(errorMessages, clsMessage.ERR_MESSAGE);
				}
				try {
					modify.rollBackDBUtilPool();
				} catch (SQLException e1) {
					showMessage(params, e1);
				}
			} else {
				// on commit
				try {
					modify.commitDBUtilPool();
					long lEnd = System.currentTimeMillis();
					modify.doSignJob();
					modify.doJobOnCommit(lEnd - lBegin);
				} catch (ProfileObjectException e1) {
					ShowException(params, e1);
				} catch (Exception e1) {
					showMessage(params, e1);
				}
				// plus d'appel direct ï¿½ doRedirect, on doit en plus remplacer
				// #ukvalue#
				// OLD : doRedirect(params);
				// REDIRECT
				String strRedirect = params.getRequestParam("redirect", "");

				if (request.getHeader("RequestType") != null
						&& request.getHeader("RequestType").equalsIgnoreCase("XmlHttpStream")) {
					strRedirect = "xmlhttp";
				}

				if (strRedirect.equals("") || strRedirect.equalsIgnoreCase("UseSession")) {
					strRedirect = params.getSessionValue("ComingFrom", "");
				}
				if (strRedirect.equals("") || strRedirect.equalsIgnoreCase("LastURL")) {
					strRedirect = params.getSessionValue("LastURL", "");
				}
				if (strRedirect.equals("") || strRedirect.equalsIgnoreCase("Last-1")) {
					strRedirect = params.getSessionValue("Last-1", "");
				}
				if (!strRedirect.equalsIgnoreCase("xmlhttp") && !strRedirect.equalsIgnoreCase("none")) {
					StringUtil stru = new StringUtil();
					if (htUKVal != null) {
						for (Enumeration<String> e = htUKVal.keys(); e.hasMoreElements();) {
							Object obKey = e.nextElement();
							String strKey = obKey.toString();
							String strValue = htUKVal.get(obKey).toString();
							strRedirect = stru.replace(strRedirect, strKey, strValue);
						}
					}
					strRedirect = replaceSemiColumnInRedirect(strRedirect);
					strRedirect = response.encodeRedirectURL(strRedirect);
					response.sendRedirect(strRedirect);
				} else {
					PrintWriter out = response.getWriter();
					response.setContentType(MimeUtil.TEXT_PLAIN);
					String strNewKey = "";

					if (htUKVal != null) {
						Enumeration<String> enumObj = htUKVal.keys();
						while (enumObj.hasMoreElements()) {
							String strKey = enumObj.nextElement().toString();
							strNewKey = htUKVal.get(strKey).toString();
							out.println("NewKey=" + strNewKey);

							break;
						}
					}

				}
			}
			modify.closeDBUtilPool();
			clsParams.close(params);
		}
	}

	/**
	 * @param vctParams
	 * @param nkey
	 * @param ipos
	 */
	private void storeUKValueInVector(Vector<HashtableParams> vctParams, int nbset, String nkey, int ipos) {
		for (int i = ipos, u = 0; (i < vctParams.size()) && (u < nbset); i++, u++) {
			HashtableParams hsParam = vctParams.elementAt(i);
			// efr -- boolean bdone = false;
			if (hsParam != null) {
				if (!hsParam.containsKey(TAG_SET_UKVALUE_TO)) {
					hsParam.put(TAG_SET_UKVALUE_TO, nkey);
				}
			}
		}
	}

	private Vector<Hashtable<String, Object>> filterRecords(clsParams params, String strDBName, String strTableName,
			Vector<Hashtable<String, Object>> records, prfProfileAPI objProfile, String sContextPrf) {
		Iterator<Hashtable<String, Object>> itRecords;
		Vector<Hashtable<String, Object>> filteredRecords;

		filteredRecords = new Vector<Hashtable<String, Object>>();
		itRecords = records.iterator();
		while (itRecords.hasNext()) {
			Hashtable<String, Object> htRecord;
			String strKey;

			htRecord = itRecords.next();
			strKey = (String) htRecord.get(TAG_UKVALUE);
			clsStaticData.tra.debug("Non Filtered key : " + strKey);
			strKey = GetRecords.getFilteredKeys(params, strDBName, strTableName, strKey, objProfile, sContextPrf);
			clsStaticData.tra.debug("Filtered key : " + strKey);
			if (strKey == null || strKey.length() > 0) { // strKey == null =>
															// Insert
				filteredRecords.add(htRecord);
			}
		}

		return filteredRecords;
	}

	/**
	 * Param request.
	 * 
	 * @param params
	 * @param vctParams
	 * @param iteration
	 * @param modify
	 * @param htUKVal
	 * @return true if done
	 *
	 */
	public boolean doOneParamBlock(clsParams params, Vector<HashtableParams> vctParams, int iteration,
			ModifyFcts modify, Hashtable<String, String> htUKVal) {
		boolean bRet = false;
		try {
			HashtableParams hsParam = vctParams.elementAt(iteration);
			Object o;
			boolean bDelete = false;
			if ((o = hsParam.get("methodName")) != null) {
				bDelete = ((String) o).toUpperCase().startsWith("DELETE");
			}
			String dbName = hsParam.get(TAG_DBNAME).toString();
			if (dbName.equals("null")) {
				dbName = clsStaticData.dPortalDBName;
			}
			String tableName = hsParam.get(TAG_TABLENAME).toString();
			// Profile Management
			String sProfileURI = (String) hsParam.get("ProfileURI");
			String sContextPrf = (String) hsParam.get("ProfileContext");
			prfProfileAPI objProfile = null;
			if (sProfileURI != null && !sProfileURI.equals("") && !sProfileURI.equals("null")) {
				try {
					ESPRF uriPRf = new ESPRF(sProfileURI);
					objProfile = new prfProfileAPI(uriPRf);
				} catch (Exception e2) {
					es.cls.core.clsStaticData.tra.error(e2.getMessage(), e2);
				}
			}
			/////////
			if (bDelete) {
				if ((o = hsParam.get("Data")) != null) {
					String sData = o.toString();
					XMLElement elRoot = new XMLElement();
					elRoot.parseString(sData);
					Vector<XMLElement> vChildren = elRoot.getChildren();
					XMLElement el = vChildren.get(0);
					String keys = el.getProperty("UniqueKeyValue");
					clsStaticData.tra.debug("(I) keys = '" + keys + "'");

					keys = GetRecords.getFilteredKeys(params, dbName, tableName, keys, objProfile, sContextPrf);
					clsStaticData.tra.debug("Filtered key : " + keys);

					if (keys.length() > 0) {
						modify.deleteRecords(objProfile, sContextPrf, dbName, tableName, keys);
					}
					bRet = true;
				} else {
					clsStaticData.tra.warn("(E) method delete called without Data parameter.");
				}
			} else {
				String setNb = (String) hsParam.get("setNbUKValues");
				int nbset = vctParams.size();
				if ((setNb != null) && (!setNb.equalsIgnoreCase(""))) {
					nbset = EverString.atoi(setNb);
				}
				Vector<Hashtable<String, Object>> records = dataTohtList(hsParam);
				if (records == null) {
					records = dataXMLTohtList(hsParam);
				}
				records = filterRecords(params, dbName, tableName, records, objProfile, sContextPrf);
				String keyTo = (String) hsParam.get(TAG_SET_UKVALUE_TO);
				hsParam.remove(TAG_SET_UKVALUE_TO);
				String doCheck = getRequestParam(params.getReqObj(), "check_content", "yes");
				boolean bCheck = (doCheck.equalsIgnoreCase("yes"));

				String checkUnicity = getRequestParam(params.getReqObj(), "CheckUnicity", "yes");
				boolean bCheckUnicity = (checkUnicity.equalsIgnoreCase("yes"));
				// int iRet[] = null;
				// iRet = modify.modifyOneTable(dbName, tableName, bCheck,
				// keyTo, records);
				String[] sRet = null;
				sRet = modify.modifyOneTable(objProfile, sContextPrf, dbName, tableName, bCheck, keyTo, records,
						bCheckUnicity);
				if (new Integer(sRet[0]).intValue() > 0) {
					if (!sRet[1].equals("")) {
						storeUKValueInVector(vctParams, nbset, sRet[1], iteration + 1);
						String struk = "#ukvalue" + (iteration + 1) + "#";
						if (iteration == 0) {
							htUKVal.put(TAG_UKVALUE, sRet[1]);
						}
						htUKVal.put(struk, sRet[1]);
					}
					bRet = true;
				}
			}
		} catch (RecordUnicityException e) {
			ShowException(params, e);
		} catch (ESException e) {
			showMessage(params, e.getMsgCode(), e.getMsgArgs());
		} catch (Exception e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
		}
		return bRet;
	}

	/** Clean up resources */
	public void destroy() {
	}

	/**
	 * @param hsParam
	 * @return Les donnï¿½es reï¿½ues au format XML en vecteur de hashtable
	 *         utilisable par clsCheckFields
	 */
	private Vector<Hashtable<String, Object>> dataTohtList(HashtableParams hsParam) throws Exception {
		Vector<Hashtable<String, Object>> vtListHash = null;
		Hashtable<String, Object> htOneRecord = null;
		String strFieldName = null;
		String strDBName = null;
		String strTableName = null;
		TableDesc tdesc = null;
		boolean isUpdate = false;
		// String strUseCounter = tableDesc.getUseCounter();
		if (hsParam.get("Action") != null) {
			if (hsParam.get("Action").toString().compareToIgnoreCase("UpdateData") == 0) {
				isUpdate = true;
			}
		}
		// on checke les champs passï¿½s en paramï¿½tre.
		// on remplie le hashtable htModified avec les valeurs recues

		for (Iterator<String> it = hsParam.keySet().iterator(); it.hasNext();) {
			String strKey = it.next();
			StringTokenizer stk = new StringTokenizer(strKey, ".");
			if (stk.countTokens() == 3) {
				strDBName = stk.nextToken();
				strTableName = stk.nextToken();
				strFieldName = stk.nextToken();
				String istName = strTableName + "." + strFieldName;
				if (htOneRecord == null) {
					htOneRecord = new Hashtable<String, Object>();
					htOneRecord.put(TAG_DBNAME, strDBName);
					htOneRecord.put(TAG_TABLENAME, strTableName);
					tdesc = new TableDesc(strDBName, strTableName);
				}
				// si c'est un update, et que l'ukfield est cite
				if (isUpdate && (tdesc.getUKField().compareToIgnoreCase(strFieldName) == 0)) {
					htOneRecord.put(TAG_UKVALUE, hsParam.get(strKey).toString());
				} else {
					htOneRecord.put(istName, hsParam.get(strKey).toString());
				}
			}
		}
		if (htOneRecord != null) {
			vtListHash = new Vector<Hashtable<String, Object>>();
			vtListHash.add(htOneRecord);
		}
		return vtListHash;
	}

	/**
	 * @param hsParam
	 * @return Les donnï¿½es reï¿½ues au format XML en vecteur de hashtable
	 *         utilisable par clsCheckFields
	 */
	private Vector<Hashtable<String, Object>> dataXMLTohtList(HashtableParams hsParam) throws Exception {
		Vector<Hashtable<String, Object>> vtListHash = new Vector<Hashtable<String, Object>>();
		Hashtable<String, Object> htOneRecord = null;
		String strData = null;
		String strDBName = null;
		String strTableName = null;
		if (hsParam.containsKey("Data")) {
			strData = hsParam.get("Data").toString();
			strDBName = hsParam.get(TAG_DBNAME).toString();
			strTableName = hsParam.get(TAG_TABLENAME).toString();
			if (strDBName.equals("null")) {
				strDBName = clsStaticData.dPortalDBName;
			}
			TableDesc tdesc = new TableDesc(strDBName, strTableName);
			try {
				Enumeration<Hashtable<String, String>> enFields = tdesc.getFields().elements();
				while (enFields.hasMoreElements()) {
					Hashtable<String, String> hsField = enFields.nextElement();
					String strName = hsField.get("name").toString();
					String strType = hsField.get("formType").toString();
					// efr -- String strCtrl =
					// hsField.get("control").toString();
					if (strType.equalsIgnoreCase("xml")) {
						StringUtil stru = new StringUtil();

						strData = stru.replace(strData, "<" + strName + ">", "<" + strName + "><![CDATA[");
						strData = stru.replace(strData, "<" + strName + ">", "<" + strName + "><![PCDATA[");
						strData = stru.replace(strData, "</" + strName + ">", "]]></" + strName + ">");
					}
				}
				// Analyse strData using nanoxml
				Element eltRoot = ESATools.xmlStringToJDOM(strData, false);
				String strRootTagName = eltRoot.getName();
				if (strRootTagName.equals(strTableName)) {
					// verify table name
					// Determine the unique key field
					// efr -- String strUniqueKeyField = tdesc.getUKField();
					String strUniqueKeyValue = null;
					String strXmlLink = null;
					// Hashtable hshTableTypes =
					// dbData.GetTableTypes(strTableName);
					List<Element> recordLst = eltRoot.getChildren();
					for (int iRcdLst = 0; iRcdLst < recordLst.size(); iRcdLst++) {
						Element eltRcdFields = recordLst.get(iRcdLst);
						Element eltRecord = null;
						boolean bXmlLink = false;
						// get next update record
						String strRecordTagName = eltRcdFields.getName();
						if (strRecordTagName.equals(RecordSetUtils.TAG_RECORD)) {
							// efr -- String strSet = "";
							strUniqueKeyValue = eltRcdFields.getAttributeValue(RecordSetUtils.ATTR_UNIQUEKEYVALUE);
							strXmlLink = eltRcdFields.getAttributeValue(RecordSetUtils.ATTR_XMLLINK);

							// verifier s'il s'agit du cas control details
							if (strXmlLink != null && strXmlLink.equals("yes")) {
								eltRecord = eltRcdFields;
								eltRcdFields = eltRcdFields.getChild(RecordSetUtils.TAG_FIELDS);
								bXmlLink = true;
							}
							List<Element> fieldLst = eltRcdFields.getChildren();
							for (int iFldLst = 0; iFldLst < fieldLst.size(); iFldLst++) {
								Element fieldElt = fieldLst.get(iFldLst);
								// get next update field
								String strFieldName = strTableName + "." + fieldElt.getName();
								String strFieldValue = fieldElt.getText();

								if (strFieldName.equalsIgnoreCase("DMSROUTE.ROUTE_TO")) {
									USERNAME = strFieldValue;
								}
								if (strFieldName.equalsIgnoreCase("DMSROUTE.ROUTE_FROM")) {
									FROMUSER = strFieldValue;
								}
								if (strFieldName.equalsIgnoreCase("DMSROUTE.EXPIERY_DATE")) {
									EXPIERDATE = strFieldValue;
								}
								if (strFieldValue == null) {
									strFieldValue = "";
								}
								if (htOneRecord == null) {
									htOneRecord = new Hashtable<String, Object>();
								}
								ControlGeneric control = tdesc.getControlStartWith(fieldElt.getName(), "link");
								if (control != null) {
									String strSep = tdesc.getSeparator(fieldElt.getName());
									if (strSep != null && strSep.length() > 0) {
										String[] strValues = strFieldValue.split("\\" + strSep);
										String strNewValues = "";
										Vector<String> newValues = new Vector<String>();
										for (String value : strValues) {
											if (value.length() > 0) {
												if (!newValues.contains(value)) {
													if (strNewValues.length() > 0) {
														strNewValues += strSep;
													}
													newValues.add(value);
													strNewValues += value;
												}
											}
										}
										strFieldValue = strNewValues;
									}
								}
								htOneRecord.put(strFieldName, strFieldValue);
							} // while fieldEnum.hasMoreElements ...

							if (bXmlLink) {
								if (htOneRecord == null) {
									htOneRecord = new Hashtable<String, Object>();
								}
								htOneRecord.put(RecordSetUtils.HSH_RECORD, eltRecord);
							}
							if (htOneRecord == null && (strUniqueKeyValue == null || strUniqueKeyValue.length() == 0)) {
								htOneRecord = new Hashtable<String, Object>();
							}
							if (htOneRecord != null) {
								// ajout ukvalue si recu en temp qu'attribut de
								// record
								if (strUniqueKeyValue != null && strUniqueKeyValue.length() > 0) {
									htOneRecord.put(TAG_UKVALUE, strUniqueKeyValue);
								}
								if (hsParam.get(TAG_VERSIONTYPE) != null
										&& ((String) hsParam.get(TAG_VERSIONTYPE)).length() > 0) {
									htOneRecord.put("#VersionType#", hsParam.get(TAG_VERSIONTYPE));
								}

								vtListHash.add(htOneRecord);
								htOneRecord = null;
							}
						} // strRecordTagName.equals("record")
					}
				}
			} catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
				return null;
			}
		} else {
			vtListHash.add(new Hashtable<String, Object>(hsParam));
		}
		return vtListHash;
	}
}
