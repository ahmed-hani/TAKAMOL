package es.rest;
import java.rmi.Remote;
import java.util.HashMap;
import java.util.Vector;

import javax.security.auth.Subject;
import javax.ws.rs.WebApplicationException;

import org.apache.axis.MessageContext;
import org.apache.axis.session.Session;
import org.jdom.Element;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsUser;
import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.security.login.AttrName;
import es.cls.core.security.login.FailedLoginCheker;
import es.cls.core.security.login.PrincipalUserCode;
import es.cls.core.security.login.callback.CallbackHandlerFactory;
import es.cls.core.security.login.callback.CallbackHandlerImpl;
import es.cls.core.security.login.replace.LoginContext;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.tools.Base64String;

/**
 * <br/>
 * $ Revision: 1.24 $ <br/>
 * $ Date: yyyy/MM/dd HH:mm:ss $
 */
public class DMSCheckUserConnect implements Remote {

	public static final class esWSLoginIdentifier {
		public static final String S_ESWSLOGIN = "EverSuite_WS_Login";

		private esWSLoginIdentifier() {
			// TODO Auto-generated constructor stub
		}

	}

	/** EverSuite WebService Default UserCode */
	public static final String CST_WSESDEFAULTUSERCODEPARAM = "WSESDefaultUserCode";

	/** EverSuite WebService Force Login */
	public static final String CST_WSESFORCELOGINPARAM = "WSESForceLogin";

	/** EverSuite WS User Code param */
	protected static final String CST_USERCODE = "eswsUserCode";

	/** EverSuite WS User PassWord param */
	protected static final String CST_USERPWD = "eswsUserPwd";

	// /** Not Connected Message */
	// protected static final String _CSTNotConnected = "NotConnected";
	/** Not Connected Message */
	protected static final String CST_NORIGHTS = "NoRights";

	/** Connect */
	protected static final String CST_CONNECT = "Connect";

	/** Context */
	protected static final String CST_WSCONTEXT = "WSContext";

	/** Axis Message Context */
	private MessageContext axisMsgContext;

	/** Axis Session */
	private Session axisSession;

	/** is connected */
	private boolean bIsConnected;

	/** current usercode */
	private String everSuiteUserCode;

	/** error messages */
	private Vector<String> vectMsgs;

	/** commons tools */
	private ESACommons objCommons;

	/** default usercode (guest) */
	protected String cstDefaultUserCode;

	/** force login */
	protected boolean cstForceLogin;

	/** How many threads are using this session */
	static final String AXIS_SESSION_MANAGEMENT_USECOUNT = "AXIS_SESSION_MANAGEMENT__USECOUNT";

	/** Someone asked to invalidate the session */
	static final String AXIS_SESSION_MANAGEMENT_INVALIDATEWANTED = "AXIS_SESSION_MANAGEMENT__INVALIDATEWANTED";

	/**
	 * Constructor
	 */
	public DMSCheckUserConnect() {
		super();
		this.bIsConnected = false;
		this.vectMsgs = new Vector<String>();
		this.everSuiteUserCode = cstDefaultUserCode;
		this.objCommons = new ESACommons();
		// this.axisMsgContext = MessageContext.getCurrentContext();
		// this.axisSession = this.axisMsgContext.getSession();
		this.axisMsgContext = null;
		this.axisSession = null;

		cstDefaultUserCode = clsStaticData.getParamString(CST_WSESDEFAULTUSERCODEPARAM,
				clsStaticData.getGuestUserCode());
		cstForceLogin = clsStaticData.getParamString(CST_WSESFORCELOGINPARAM, String.valueOf(false))
				.equals(String.valueOf(true)) ? true : false;
	}

	/**
	 * @return common tools
	 */
	protected ESACommons getTools() {
		return this.objCommons;
	}

	/**
	 * @return User Code
	 */
	public String getUsercode() {
		return this.everSuiteUserCode;
	}

	/**
	 * @return Array of error messages
	 */
	public String[] getMessages() {
		return (String[]) this.vectMsgs.toArray();
	}

	/**
	 * Web Service ES connection
	 * 
	 * @param userToAuthenticate
	 *            User code
	 * @param passwordToAuthenticate
	 *            User passWord
	 * @return true / false
	 * @throws Exception
	 */
	protected boolean connect(String userToAuthenticate, String passwordToAuthenticate) throws Exception {
		long lBegin = System.currentTimeMillis();
		this.bIsConnected = false;

		ESSession ess = CurrentESSession.create(ESSession.RUNAS_WEBSERVICE, ESSession.RUNMODE_INTERACTIVE,
				this.axisSession);
		CurrentESSession.set(ess);

		CallbackHandlerImpl cbh = null;
		try {
			String notConnected = clsStaticData.getGuestUserCode();
			String sessionUsercode = CurrentESSession.getUserCode();
			if (!sessionUsercode.equals(notConnected) && sessionUsercode.equals(userToAuthenticate)) {
				// Session retrieved, User already connected
				this.everSuiteUserCode = sessionUsercode;
				this.bIsConnected = true;
			} else {
				// Start the JAAS authentication process.
				// Configure it with the LoginConfig parameter.
				// Create a CallbackHandler depending on configuration, and pass
				// some context data
				HashMap<String, Object> args = new HashMap<String, Object>();
				args.put(AttrName.USERCODE, userToAuthenticate);
				args.put(AttrName.PASSWORD, passwordToAuthenticate);
				// args.put(AttrName.MESSAGEREQUEST,
				// this.axisMsgContext.getRequestMessage());
				// args.put(AttrName.MESSAGERESPONSE,
				// this.axisMsgContext.getResponseMessage());
				cbh = CallbackHandlerFactory.getInstance(esWSLoginIdentifier.S_ESWSLOGIN, args);

				// Load and initialize LoginModules
				LoginContext logincontext = new LoginContext(esWSLoginIdentifier.S_ESWSLOGIN, cbh);

				// Call the login() and commit() methods of all LoginModules
				// A FailedLoginException informs of authentication failure,
				// so an application could let the user retry a few times.
				// Another LoginException means an error occurred somewhere.
				logincontext.login();

				// Get Subject
				Subject subject = logincontext.getSubject();
				// Retrieve user information
				Object[] ucps = subject.getPrincipals(PrincipalUserCode.class).toArray();
				PrincipalUserCode userPrincipal = (PrincipalUserCode) ucps[0];
				this.everSuiteUserCode = userPrincipal.getName();

				CoreService.checkSameUserRestraints(this.everSuiteUserCode, CurrentESSession.get(), cstForceLogin);

				// Add user session variable for the session id
				// CurrentESSession.setAttribute( AttrName.SESSIONID, );
				// Add user session variables from Subject's session attributes
				CurrentESSession.addSubjectAttributesToSession(subject);
				// Add user and user's role information
				CurrentESSession.loadUserInfo(this.everSuiteUserCode);
				// Add user session variables from Sec_UserInfo parameter
				// new UserInfo().setUserInfo( request, response );

				this.bIsConnected = true;
				String paramMaxage = clsStaticData.getParamString("LoginCookieMaxAge", "36000");
				int maxage = Integer.parseInt(paramMaxage);
				if (maxage > 0) {
					// If authenticated remember cookies
					Base64String b64psw = new Base64String(passwordToAuthenticate.getBytes());
					this.axisSession.set(CST_USERCODE, userToAuthenticate);
					this.axisSession.set(CST_USERPWD, b64psw.toString());
				}
			}
			long lEnd = System.currentTimeMillis();
			bamTools.logActionUser(bamActionsUser.USERCNX, CST_WSCONTEXT, userToAuthenticate, this.everSuiteUserCode,
					null, String.valueOf(lEnd - lBegin), "1");
		} finally {
			// If not authenticated forget cookies
			if (!this.bIsConnected) {
				this.everSuiteUserCode = cstDefaultUserCode;
				clsStaticData.tra.debug("*** login failed for user='" + userToAuthenticate + "'");
				String paramMaxage = clsStaticData.getParamString("LoginCookieMaxAge", "36000");
				int maxage = Integer.parseInt(paramMaxage);
				if (maxage > 0) {
					this.axisSession.set(CST_USERCODE, "");
					this.axisSession.set(CST_USERPWD, "");
				}

				long lEnd = System.currentTimeMillis();
				// build a login checker
				FailedLoginCheker loginchecker = new FailedLoginCheker();
				// add logs
				loginchecker.addLoginFailed(CST_WSCONTEXT, "", userToAuthenticate, lEnd - lBegin);

				if (cbh != null) {
					cbh.authenticationFailed();
				}
			}
			this.objCommons = new ESACommons();
		}
		return this.bIsConnected;
	}

	/**
	 * EverSuite user connection
	 * 
	 * @param sUserCode
	 *            User code
	 * @param sPassWord
	 *            Password
	 * @return JDOM description
	 * @see es.ws.hds.WSESFolder Method(authenticate)
	 */
	protected Element jdomAuthenticate(String sUserCode, String sPassWord) {
		Element eltReturn = getTools().getRoot();
		HashMap<String, String> hshmParams = new HashMap<String, String>();
		hshmParams.put("UserCode", sUserCode);
		hshmParams.put("PassWord", "********");
		try {
			// beginUseSession(); // call it here because begin() is not called
			boolean bRes = connect(sUserCode, sPassWord);
			eltReturn.addContent(getTools().formatRes("authenticate", hshmParams, bRes, null, ""));
		} catch (Exception e) {
			es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
			eltReturn.addContent(getTools().formatRes("authenticate", hshmParams, false, e, ""));
		}
		return eltReturn;

	}

	/**
	 * EverSuite user connection
	 * 
	 * @param sUserCode
	 *            User code
	 * @param sPassWord
	 *            Password
	 * @return <XMP> <root> <information> <command>authenticate</command>
	 *         <arguments> <argument> <name>UserCode</name>
	 *         <value>/tmp/....</value> </argument> <argument>
	 *         <name>PassWord</name> <value>Comment</value> </argument>
	 *         </arguments> <return>true</return> <message/> </information>
	 *         </root> </XMP>
	 */
	public Element authenticate(String sUserCode, String sPassWord) {
		Element eltRes = jdomAuthenticate(sUserCode, sPassWord);
		// return getTools().jdomToXmlString(eltRes, true);
		return eltRes;
	}

	public String jdomToXmlString(Element elm) {
		return getTools().jdomToXmlString(elm, true);
	}

	public static void Authenticate(String sUserCode,String sPassWord) {
		Element resultElem = null;
		// decode User name and password
		if (CurrentESSession.isValidSession()
				&& (sUserCode == null || sUserCode.equals("") || CurrentESSession.getUserCode().equals(sUserCode)))
			return;

		CheckUserConnect common = new CheckUserConnect();
		resultElem = common.authenticate(sUserCode, sPassWord);

		if (resultElem.getChild("information").getChild("return").getValue().equals("false")) {
			disposeSession();
			throw new WebApplicationException(403);
		}
	}

	public static void disposeSession() {
		CurrentESSession.dispose();
	}
}
