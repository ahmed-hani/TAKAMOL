package es.ipadCts.baseAction;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.sql.ResultSet;
//import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.security.auth.Subject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;

import org.antlr.grammar.v3.ANTLRParser.throwsSpec_return;
import org.apache.commons.codec.binary.Base64;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.tempuri.HeaderHandlerResolver;
import org.tempuri.IService;
import org.tempuri.Service;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsUser;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.security.login.AttrName;
import es.cls.core.security.login.LoginConfiguration;
import es.cls.core.security.login.callback.CallbackHandlerFactory;
import es.cls.core.security.login.callback.CallbackHandlerImpl;
import es.cls.core.security.login.replace.Configuration;
import es.cls.core.security.login.replace.LoginContext;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.RoleAPI.candidateRole;
import es.cls.core.sysobjects.UserAPI;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.service.CTSCService;
import es.srv.core.ESServlet;

public class BaseAction extends ESServlet
{
	protected Gson gson 	= new GsonBuilder().serializeNulls().create();
	protected String baseAttachmentPath = "";
	//Mortada Decrypt
//	protected String decrypt(String message) throws Exception 
//	{
//        message 	   	   = message.replaceAll("\\s+", "+");
////        message =  message.substring(32, message.length() - 32) + "==";
////        message =  message.substring(32, message.length() - 32);
//	    Cipher cipher  	   = Cipher.getInstance("AES/CBC/PKCS5Padding");
//	    byte [] iv 	   	   = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
//	    byte [] str 	   = "xxxYYYxxxZZZxxxE".getBytes();
//	    SecretKeySpec sKey = new SecretKeySpec(str, "AES");
//	    cipher.init(Cipher.DECRYPT_MODE, sKey, new IvParameterSpec(iv));
//	    byte [] decodedBytes = Base64.decodeBase64(message);
//	    byte [] ciphertext   = cipher.doFinal("JFTEF72r92BhEqBSJUG9IlA==".getBytes());
//	    return new String(ciphertext);
//	}
	
	
	
//	public static void main(String[] args)
//	{
//		Service service = new Service();
//		HeaderHandlerResolver handlerResolver = new HeaderHandlerResolver();
//		service.setHandlerResolver(handlerResolver);
//		IService port = service.getBasicHttpBindingIService();
//		Boolean auth =  port.userLogin("mbayssari", "Az123456");
//		System.out.println(auth);
//	}
	
	
	protected String decrypt(String message) throws Exception 
	{
	   byte[] encryptionKey = "xxxYYYxxxZZZxxxE".getBytes(StandardCharsets.UTF_8);
	   AdvancedEncryptionStandard advancedEncryptionStandard = new AdvancedEncryptionStandard(encryptionKey);
	   String password = advancedEncryptionStandard.decrypt(message); 
	   return  advancedEncryptionStandard.decrypt(message);
	}
	
	//Mortada Encrypt
	protected String encrypt(String message) throws Exception
	{
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        byte [] iv    = new byte[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte [] str   = "xxxYYYxxxZZZxxxE".getBytes();
        Key sKey      = new SecretKeySpec(str, "AES");
        cipher.init(Cipher.ENCRYPT_MODE, sKey, new IvParameterSpec(iv));
        byte [] ciphertext = cipher.doFinal(message.getBytes());
        return Base64.encodeBase64String(ciphertext);// Base64.getEncoder().encodeToString(ciphertext) ;//
    }
	
	
	protected Boolean validationConvert(String sUserCode, String sPassWord, HttpServletResponse response, HttpServletRequest  request) throws Exception
	{
		boolean bSSOMode     	= false;
		boolean bIsConnected 	= false;
		String passwordDec   	= decrypt(sPassWord);
	//  sUserCode 				= decrypt(sUserCode);
	//	String passwordDec   	= sPassWord;
		if ((sUserCode == null || sUserCode.length() == 0))
		{
			sUserCode   = getUserFromCookie(request);
			passwordDec = getPasswdFromCookie(request);
		}
		if (sUserCode != null && sUserCode.length() > 0)
		{
			try
			{
				String sSessionUSerCode = CurrentESSession.getUserCode();
				if (sSessionUSerCode.equalsIgnoreCase(sUserCode))
				{
					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);
					CurrentESSession.loadUserInfo(sUserCode);
					bIsConnected  = true;
				}
			} 
			catch (Exception e)
			{
				clsStaticData.tra.debug("session expired, new connexion (" + e.getMessage() + ")");
			}
			if (!bIsConnected)
			{
				try
				{
					long lBegin = System.currentTimeMillis();
					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);
					CallbackHandlerImpl cbh = null;
					String login_identifier = "";
					login_identifier = "EverSuite_Servlet_Login_Param";
					LoginConfiguration config = (LoginConfiguration) Configuration.getConfiguration();
					if (bSSOMode)
					{
						login_identifier = "EverSuite_Servlet_Login_SSO";
					}
					else
					{
						if (!config.doesAppConfigurationExist(login_identifier))
						{
							login_identifier = "EverSuite_Servlet_Login";
						}
					}
					
					clsStaticData.tra.debug("=== login - via user_name");
					HashMap<String, Object> args = new HashMap<String, Object>();
					args.put(AttrName.USERCODE, sUserCode);
					args.put(AttrName.PASSWORD, passwordDec);
//					args.put(AttrName.AUTHCODE, "S2B.UTF-8;SHA.256;AES.0;B2S.Hex");
					args.put(AttrName.HTTPREQUEST, request);
					args.put(AttrName.HTTPRESPONSE, response);
					args.put(AttrName.HTTPAPPLMESSAGE, "EverSuite - Login");
					cbh = CallbackHandlerFactory.getInstance(login_identifier, args);
					LoginContext logincontext = new LoginContext(login_identifier, cbh);
					logincontext.login();
					Subject subject = logincontext.getSubject();
					CoreService.checkSameUserRestraints(sUserCode, CurrentESSession.get(), true);
					if (!clsStaticData.isAdmin(sUserCode))
					{
//						CoreService.getInstance().checkLicenseRestraints();
					}
					CoreService.checkMaintenance(sUserCode, CurrentESSession.getRunMode(), false);
					CurrentESSession.addSubjectAttributesToSession(subject);
					CurrentESSession.loadUserInfo(sUserCode);
					setUserCookies(response, sUserCode, passwordDec);
					bIsConnected = true;
					long lEnd	 = System.currentTimeMillis();
					bamTools.logActionUser(bamActionsUser.USERCNX, bamTools.CONTEXT_LOGIN, login_identifier, sUserCode, null, String.valueOf(lEnd - lBegin), "1");
				} 
				catch (Exception e)
				{
					e.printStackTrace();
					bIsConnected = false;
				}
			}
		}
	    return  bIsConnected;
	}
	
	protected Boolean validation(String sUserCode, String sPassWord, HttpServletResponse response, HttpServletRequest  request) throws Exception
	{
		boolean bSSOMode     	= false;
		boolean bIsConnected 	= false;
//		String passwordDec   	= decrypt(sPassWord);
//		sUserCode 				= decrypt(sUserCode);
		String passwordDec   	= sPassWord;
		if ((sUserCode == null || sUserCode.length() == 0))
		{
			sUserCode   = getUserFromCookie(request);
			passwordDec = getPasswdFromCookie(request);
		}
		if (sUserCode != null && sUserCode.length() > 0)
		{
			try
			{
				String sSessionUSerCode = CurrentESSession.getUserCode();
				if (sSessionUSerCode.equalsIgnoreCase(sUserCode))
				{
					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);
					CurrentESSession.loadUserInfo(sUserCode);
					bIsConnected  = true;
				}
			} 
			catch (Exception e)
			{
				clsStaticData.tra.debug("session expired, new connexion (" + e.getMessage() + ")");
			}
			if (!bIsConnected)
			{
				try
				{
					long lBegin = System.currentTimeMillis();
					ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
					CurrentESSession.set(ess);
					CallbackHandlerImpl cbh = null;
					String login_identifier = "";
					login_identifier = "EverSuite_Servlet_Login_Param";
					LoginConfiguration config = (LoginConfiguration) Configuration.getConfiguration();
					if (bSSOMode)
					{
						login_identifier = "EverSuite_Servlet_Login_SSO";
					}
					else
					{
						if (!config.doesAppConfigurationExist(login_identifier))
						{
							login_identifier = "EverSuite_Servlet_Login";
						}
					}
					clsStaticData.tra.debug("=== login - via user_name");
//					HashMap<String, Object> args = new HashMap<String, Object>();
//					args.put(AttrName.USERCODE, sUserCode);
//					args.put(AttrName.PASSWORD, passwordDec);
//					args.put(AttrName.HTTPREQUEST, request);
//					args.put(AttrName.HTTPRESPONSE, response);
//					args.put(AttrName.HTTPAPPLMESSAGE, "EverSuite - Login");
//					System.out.println("******passwordDec********"+passwordDec);
//
//					System.out.println("******riballllll********"+args);
//					cbh = CallbackHandlerFactory.getInstance(login_identifier, args);
//					LoginContext logincontext = new LoginContext(login_identifier, cbh);
//					logincontext.login();
//					Subject subject = logincontext.getSubject();
//					CoreService.checkSameUserRestraints(sUserCode, CurrentESSession.get(), true);
//					if (!clsStaticData.isAdmin(sUserCode))
//					{
////						CoreService.getInstance().checkLicenseRestraints();
//					}
					
//					Service service = new Service();
//					HeaderHandlerResolver handlerResolver = new HeaderHandlerResolver();
//					service.setHandlerResolver(handlerResolver);
//					IService port = service.getBasicHttpBindingIService();
//					System.out.println("---sUserCode-- :"+sUserCode);
//					System.out.println("---passwordDec-- :"+passwordDec);
//					Boolean auth =  port.userLogin(sUserCode, passwordDec);
//					System.out.println("\n\n\n validation :"+auth);
					boolean auth = true;
					if(auth)
					{
						CoreService.checkMaintenance(sUserCode, CurrentESSession.getRunMode(), false);
//						CurrentESSession.addSubjectAttributesToSession(subject);
						CurrentESSession.loadUserInfo(sUserCode);
						setUserCookies(response, sUserCode, passwordDec);
						bIsConnected = true;
						long lEnd	 = System.currentTimeMillis();
						bamTools.logActionUser(bamActionsUser.USERCNX, bamTools.CONTEXT_LOGIN, "", sUserCode, null, String.valueOf(lEnd - lBegin), "1");
					}
					else
					{
						throw new Exception();
					}
					
				} 
				catch (Exception e)
				{
					e.printStackTrace();
					bIsConnected = false;
				}
			}
		}
	    return  bIsConnected;
	}
	protected List<Element> getXMLElements(String strXML, String rootElt) throws JDOMException, IOException 
	{
		SAXBuilder builder  = new SAXBuilder();
		Document doc	    = builder.build(new StringReader(strXML));
		Element rootElement = doc.getRootElement();
		List<Element> fld   = rootElement.getChildren(rootElt);
		return fld;
	}
	//GetInboxItemsName
	protected String getInboxItemsName(String inboxId, String sUserCode)  throws JDOMException, IOException, Exception
	{
		HashtableParams ht		= new HashtableParams();
		CTSCService service   = (CTSCService) clsStaticData.getService("ctsc");
		List<Element> eltTree   = getXMLElements(ESATools.jdomToXmlString(service.getTreeStructure(ht, sUserCode), true),"NODE");
		String id			    = null;
		String inboxItemsName	= null;
		for (int i = 0; i < eltTree.size(); i++)
		{
			id = eltTree.get(i).getAttribute("id").getValue();
			if(id.equals(inboxId))
			{
				inboxItemsName    = eltTree.get(i).getAttribute("name").getValue();
			}
		}
		return inboxItemsName;
	}
	protected Map getAllInboxesIds(String sUserCode)  throws JDOMException, IOException, Exception
	{
		HashtableParams ht			= new HashtableParams();
		CTSCService service   	= (CTSCService) clsStaticData.getService("ctsc");
		List<Element> eltTree   	= getXMLElements(clsStaticData.getServiceParamValue("ctsc", "CTSTreeMobile", ""),"NODES");
		Element tmpElement 			= null;
		Map inboxItems				= new HashMap();	
		for (int i = 0; i < eltTree.size(); i++)
		{
			tmpElement = eltTree.get(i);
			System.out.println(tmpElement.getAttribute("name").getValue()+" "+tmpElement.getAttribute("type").getValue());
			if(eltTree.get(i).getAttribute("visible").getValue().equals("false"))
			{
				continue;
			}
			inboxItems.put(tmpElement.getAttribute("id").getValue(),tmpElement.getAttribute("name").getValue()+" "+tmpElement.getAttribute("type").getValue());
		}
		return inboxItems;
	}
	//IsCC
	protected Boolean getIsCC(String transferType)
	{
		Boolean IsCC = true;
		try
		{
			if(transferType.equals("TO"))
			{
				IsCC = false;
			}
		} 
			catch (Exception e)
		{
			e.printStackTrace();
		}
		return IsCC;
	}
	protected String getCurrentDepartment(String token)
	{
	
		Preference 	 preference     =  null;
		String currentDep = null;
		try 
		{
			
			preference= CurrentCTSPreferences.getCTSUserPreference(token);
			currentDep =   preference.getDefaultDepartment();
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return currentDep;
	}
	
	public int getTotalCorrespondences(String sUserCode, String inboxName) throws Exception
	{

		DBUtil db = null;
		ResultSet rs = null;
		String sql = null;
		int total = 0;
		StringBuffer strBufRoles = new StringBuffer();
		try
		{
			/*ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(sUserCode);
			for (int i = 0; i < departments.size(); i++)
			{
				strBufRoles.append("'");
				strBufRoles.append(departments.get(i).getRoleName().toString());
				strBufRoles.append("'");
				if (i != departments.size() - 1)
				{
					strBufRoles.append(",");
				}
			}*/
			db = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));
			sql = "select count(*) as total";
			sql += " from " + FolderTransfer.Table.TableName;
			sql += " WHERE " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and type = '"+inboxName+"'   and ((" + FolderTransfer.Table.TRANSFER_TO + " = '" + sUserCode+"' and COALESCE(privacy,'0') <	= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"') or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode,null)+ "))";
			System.out.println(sql);
			rs = db.execQuery(sql);
			while (rs != null && rs.next())
			{
				total  = rs.getInt("total");
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			rs.close();
			DBUtil.close(db);
		}
		return total;
	}
	public boolean checkIfLocked(String transferId) throws Exception
	{
		Transfer transfer 			= new Transfer(transferId);
		LockManager lm			    = new LockManager();
		ObjectList<FolderLock> lock = lm.checkIfLocked(transfer);
		return lock.size() > 0;
	}
	protected int getTotal(String sUserCode, Map<String, String> typeMap,boolean fromTotal) 
	{
		String filter;
		DBUtil db = null;
		ResultSet rs = null;
		int total = 0;
		try
		{
			db = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));
			filter = getFilter(typeMap,sUserCode,fromTotal);
			String sql = "select count(*) as total from CTS_FOLDER_TRANSFER_INBOX where  "+filter;
			rs = db.execQuery(sql);
			while (rs.next() )
			{
				total = rs.getInt("total");
			}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
		
		return total;
	}
	protected Map<String,String> getType(String inboxId) throws ParserConfigurationException, SAXException, IOException, XPathExpressionException
	{
		
		String inboxMobile 				   = clsStaticData.getServiceParamValue("ctsc", "CTSTreeMobile", "");
		Map<String,String> inboxMap = new HashMap<String,String>();
		String type = null;
		String filter = null;
		String status = null;
		String isReply = null;
		String tableName = null;
		String name = null;
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		DocumentBuilder builder = factory.newDocumentBuilder();
		
		org.w3c.dom.Document doc = builder.parse(new InputSource(new ByteArrayInputStream(inboxMobile.getBytes("utf-8"))));;
		XPathFactory xPathfactory  = XPathFactory.newInstance();
		javax.xml.xpath.XPath xpath = xPathfactory.newXPath();
		XPathExpression expr = xpath.compile("//NODES[@id="+inboxId+"]");
		NodeList nl = (NodeList) expr.evaluate(doc, XPathConstants.NODESET);
		Node node = nl.item(0);
		
		status  = node.getAttributes().getNamedItem("status").getNodeValue();
		type 	= node.getAttributes().getNamedItem("type").getNodeValue();
		filter 	= node.getAttributes().getNamedItem("filter").getNodeValue();
		isReply = node.getAttributes().getNamedItem("isReply").getNodeValue();
		tableName = node.getAttributes().getNamedItem("tableName").getNodeValue();
		name = node.getAttributes().getNamedItem("name").getNodeValue();
		
		inboxMap.put("Type", type);
		inboxMap.put("Status", status);
		inboxMap.put("isReply", isReply);
		inboxMap.put("tableName", tableName);
		inboxMap.put("filter", filter);
		inboxMap.put("name", name);
		
		return inboxMap;
	}
	protected String getFilter(Map<String,String> typeMap,String sUserCode, boolean isTotal) throws Exception
	{
		
		String status = typeMap.get("Status");
		String type = typeMap.get("Type").toString();
		String isReply = typeMap.get("isReply").toString();
		UserAPI userapi = new UserAPI(sUserCode);
		String userid = String.valueOf(userapi.getUser().getUserID());
		String ctsDepartment =  getCurrentDepartment(sUserCode);
		RoleAPI rolapi= new RoleAPI(ctsDepartment);
		String branchid=Long.toString(rolapi.getRole().getsRoleBranchID());
		String dpt = String.valueOf(rolapi.getRole().getRoleID());
		String ctsMaxUserPrivacy = CurrentCTSPreferences.getMaxUserPrivacy(sUserCode);
		String userDepartmentPrivacy = CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode);
		String canSeeAllClose = CurrentESSession.getAttribute("cts_is_can_see_closeall")!= null?CurrentESSession.getAttribute("cts_is_can_see_closeall").toString():"";
		String canSeeAllSent = CurrentESSession.getAttribute("cts_is_can_see_sentall")!= null?CurrentESSession.getAttribute("cts_is_can_see_sentall").toString():"";
		String strucRecFltr = CurrentESSession.getAttribute("strucRecFltr")!= null?CurrentESSession.getAttribute("strucRecFltr").toString():"";
		CurrentCTSPreferences currentpref = new CurrentCTSPreferences();
		String filter = null;
		System.out.println("Filter\n\n"+ typeMap.get("filter").toString());
		System.out.println("\n\n status "+status);
		switch(status)
		{
			case "Inbox": 
//				filter = "TYPE  = '"+type+"' and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') "
//						+ " and ((TRANSFER_TO = '"+sUserCode+"' and TRANSFER_TO_DEPT in ("+getDepartments(sUserCode)+")  "
//						+ " and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')  "
//						+ " or (TRANSFER_TO is null and TRANSFER_TO_DEPT in ("+getDepartments(sUserCode)+") ";
//				
//				if(CurrentESSession.getAttribute("strucRecFltr") != null)
//					filter += CurrentESSession.getAttribute("strucRecFltr") ;
//				
//				filter +=" and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) "
//						+ " and (DELETE_FLAG != '1' OR DELETE_FLAG IS NULL)";
				filter = (typeMap.get("filter").toString()).replace("${se.ctsActiveUser}", sUserCode);
				filter = (typeMap.get("filter").toString()).replace("${se.ctsUserId}", userid);
				filter = filter.replace("${se.ctsDepartmentID}", dpt);//${se.branch_id}
				filter = filter.replace("${se.branch_id}", branchid);
				filter = filter.replace("${se.strucRecFltr}", strucRecFltr);
				filter = filter.replace("${se.ctsMaxUserPrivacy}", ctsMaxUserPrivacy);
				filter = filter.replace("${se.ctsUserDepartmentPrivacy}", userDepartmentPrivacy);
//				filter = filter.replaceAll("${se.ctsActiveUser}", sUserCode);
//				filter = filter.replaceAll("${se.ctsDepartment}", getDepartments(sUserCode));
//				filter = filter.replaceAll("${se.ctsMaxUserPrivacy}", CurrentCTSPreferences.getMaxUserPrivacy(sUserCode));
				
//				filter = FolderTransfer.Table.TYPE + " = '"+type+"' and "+FolderTransfer.Table.TRANSFER_STATUS +" = '"+status+"' and ";				
//				filter += "((("+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"' and COALESCE(privacy,'0') <	= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode,null)+") OR DELEGATE_FOR = '"+sUserCode+"' )";
				//TYPE = 'Incoming' and TRANSFER_STATUS = 'Inbox' and (((TRANSFER_TO = 'm.alangari' and COALESCE(privacy,'0') <	= '1')) or (TRANSFER_TO_DEPT in('6427') and COALESCE(privacy,'0') <=1) OR DELEGATE_FOR = 'm.alangari' )
				// TYPE in ('Incoming', 'Internal', 'Outgoing') and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and ((TRANSFER_TO = '${se.ctsActiveUser}' and TRANSFER_TO_DEPT in('${se.ctsDepartment}')  and COALESCE(privacy,'0') &lt;= '${se.ctsMaxUserPrivacy}')  or (TRANSFER_TO is null and TRANSFER_TO_DEPT in('${se.ctsDepartment}') ${se.strucRecFltr} and COALESCE(privacy,'0') &lt;= '${se.ctsMaxUserPrivacy}')) and (DELETE_FLAG != '1' OR DELETE_FLAG IS NULL)
			break;
			case "Received":
			case "Closed" : 
			case "Hold":
			{
				//WHERE " + FolderTransfer.Table.TYPE + " = '"+inboxItemsName+"' and "+FolderTransfer.Table.TRANSFER_STATUS+" = 'Inbox' and ((("+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"' and COALESCE(privacy,'0') <	= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode)+") )order by rownum,"+FolderTransfer.Table.REFERENCE_NUMBER+" desc ) where rn between "+intIndex+" and "+intPageSize;
//				filter = FolderTransfer.Table.TYPE + " = '"+type+"' and "+FolderTransfer.Table.TRANSFER_STATUS +" = '"+status+"' and ";
//				filter += "((("+FolderTransfer.Table.TRANSFER_TO+" = '"+sUserCode+"' and COALESCE(privacy,'0') <	= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) or ("+CurrentCTSPreferences.getUserDepartmentPrivacy(sUserCode,null)+"))";
				
				filter = (typeMap.get("filter").toString()).replace("${se.ctsActiveUser}", sUserCode);
				filter = (typeMap.get("filter").toString()).replace("${se.ctsUserId}", userid);
				filter = filter.replace("${se.ctsDepartmentID}", dpt);//${se.branch_id}
				filter = filter.replace("${se.branch_id}", branchid);
				filter = filter.replace("${se.strucRecFltr}", strucRecFltr);
				filter = filter.replace("${se.ctsMaxUserPrivacy}", ctsMaxUserPrivacy);
			}
			break;
			case "Sent" : 
			{
				filter = (typeMap.get("filter").toString()).replace("${se.ctsActiveUser}", sUserCode);
				filter = filter.replace("'${se.ctsDepartment}'", getCurrentDepartment(sUserCode));
				filter = (typeMap.get("filter").toString()).replace("${se.ctsUserId}", userid);
				filter = filter.replace("${se.ctsDepartmentID}", dpt);//${se.branch_id}
				filter = filter.replace("${se.branch_id}", branchid);
				filter = filter.replace("${se.strucRecFltr}", strucRecFltr);
				filter = filter.replace("${se.ctsUserDepartmentPrivacy}", userDepartmentPrivacy);
				filter = filter.replace("${se.cts_is_can_see_closeall}", canSeeAllClose);
				filter = filter.replace("${se.cts_is_can_see_sentall}", canSeeAllSent);

				System.err.println("userDepartmentPrivacy = " + userDepartmentPrivacy);

//				filter = FolderTransfer.Table.TYPE +" = '"+type+"' and "+FolderTransfer.Table.TRANSFER_FROM +" = '"+sUserCode+"' and "+FolderTransfer.Table.TRANSFER_FROM_DEPT+" in ("+getDepartments(sUserCode)+") and ("+FolderTransfer.Table.TRANSFER_TO+" not in ('"+sUserCode+"') or "+FolderTransfer.Table.TRANSFER_TO +" is null )";
			}
			break;
			case "Created" :
			{
				filter = FolderTransfer.Table.TYPE +" = '"+type+"' and "+FolderTransfer.Table.TRANSFER_STATUS+ " = '"+status+"' and ";
				filter += " "+ FolderTransfer.Table.TRANSFER_FROM_DEPT+" = '"+getCurrentDepartment(sUserCode)+"' and "+FolderTransfer.Table.TRANSFER_FROM +" = '"+sUserCode+"'";
			}
			break ;
			
			
			
		}
		return filter;
	}
	public String getDepartments (String userCode) throws Exception
	{
		StringBuffer strBufRoles = new StringBuffer();
		 ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserDepartements(userCode);
          for(int i =0;i<departments.size();i++)
           {
        	   strBufRoles.append("'");
        	   strBufRoles.append(departments.get(i).getRoleName().toString());
        	   strBufRoles.append("'");
        	   if(i!=departments.size()-1)
        	   {
        		   strBufRoles.append(",");
        	   }
           }
          return strBufRoles.toString();
	}
    public String arabicToDecimal(String number) {
        char[] chars = new char[number.length()];
        for(int i=0;i<number.length();i++) {
            char ch = number.charAt(i);
            if (ch >= 0x0660 && ch <= 0x0669)
               ch -= 0x0660 - '0';
            else if (ch >= 0x06f0 && ch <= 0x06F9)
               ch -= 0x06f0 - '0';
            chars[i] = ch; 
        }
        return new String(chars);
    }

}
