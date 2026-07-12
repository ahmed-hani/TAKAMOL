package es.cls.core.sysobjects;

import java.io.File;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.Vector;

import org.jdom.Element;

import es.cls.bsk.bskBasketAPI;
import es.cls.bsk.bskMngBasket;
import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.db.CheckFields;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.lang.HashMapCount;
import es.cls.core.message.MessagePasswordChanged;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.security.password.PassConfig;
import es.cls.core.security.password.PassTransforms;
import es.cls.core.security.password.PassTransforms.PassTransformException;
import es.cls.core.security.password.Password;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.AppAPI.AppFields;
import es.cls.core.tag.Tag;
import es.cls.core.tag.TagAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.ems.message.ESMessage;
import es.srv.core.sysobjects.CoreMng;

/**
 * <br/>$Revision: 1.102.2.2 $
 * <br/>$Date: 2016/02/22 10:47:04 $
 */ 


public class UserAPI {
    
    //////////////////////////////
    //      Public definitions

    public static final boolean USE_CACHE = true;
    public static final boolean NO_CACHE = false;
    public static final boolean USERCASE_SENSITIVE = false;
    public static final boolean USERCASE_INSENSITIVE = false;


    public static String                 _sCstUser          = "User";
    public static String                 _sCstRoles         = "Roles";
    public static String                 _sCstRole          = "Role";
    public static String                 _sCstApps          = "Apps";
    public static String                 _sCstApp           = "App";
    public static String                 _sCstTables        = "Tables";
    public static String                 _sCstTable         = "Table";


    //////////////////////////////
    //      Static variables

    private static final Object s_SyncAssignRole = new Object();
    private static final String  AVATAR = "avatar";

    private static HashMapCount<String, candidateUser> frequencyUser      = new HashMapCount<String, candidateUser>(100);
    private static HashMapCount<Long, String>          frequencyKeyToCode = new HashMapCount<Long, String>(100);


    //////////////////////////////
    //      Instances variables

    private candidateUser theUser = null;
    private boolean userCaseSensitive;

    private Vector<DBUtil.Field>    vectFields;
    
    
    
    /**
     * Constructor
     * @param lUserId User identifier
     * @throws ESException
     */
    public UserAPI(long lUserId) throws ESException {
        String userCode;

        userCaseSensitive = getDefaultUserCaseSensitive();
        vectFields = new Vector<DBUtil.Field>();

        synchronized (frequencyKeyToCode) {
            userCode = frequencyKeyToCode.get(new Long(lUserId));
        }
        if (userCode == null) {
            theUser = new candidateUser();
            theUser.lUserID = lUserId;
            theUser.bIsValid = load();
            if (!theUser.bIsValid) {
                throw new ESException(
                        "UserDoesNotExist",
                        new String[] { String.valueOf(theUser.lUserID) });
            }
            else {
                userCode = theUser.getUserCode();
                clsStaticData.tra.debug("Instanciating user : " + userCode + "(" + lUserId + ")");
                synchronized (frequencyKeyToCode) {
                    frequencyKeyToCode.put(new Long(lUserId), userCode);
                }
                synchronized (frequencyUser) {
                    frequencyUser.put(userCode, theUser);
                }
            }
        }
        else {
            initUserAPI(userCode, true, getDefaultUserCaseSensitive());
        }
    }


    /**
     * Constructor
     * @param sUserCode User code
     * @param useCache Use cache
     * @param isUsercaseSensitive true/false
     * @throws ESException
     */
    public UserAPI(String sUserCode, boolean useCache, boolean isUsercaseSensitive) throws ESException {
        initUserAPI(sUserCode, useCache, isUsercaseSensitive);
    }
    /**
     * Constructor
     * @param sUserCode User code
     * @param useCache Use cache
     * @throws ESException
     */
    public UserAPI(String sUserCode, boolean useCache) throws ESException {
        initUserAPI(sUserCode, useCache, getDefaultUserCaseSensitive());
    }
    /**
     * Constructor
     * @param sUserCode User code
     * @throws ESException
     */
    public UserAPI(String sUserCode) throws ESException {
        initUserAPI(sUserCode, true, getDefaultUserCaseSensitive());
    }
    
    
    //////////////////////////////
    //      Subclasses

    public static class UserDoesNotExistException extends ESException {
        public UserDoesNotExistException( String usercode ) {
            super( "UserDoesNotExist", new String[] { usercode } );
        }
    }
    
    /**
     * Define the possible user status
     *
     */
    public static enum UserStatus {
        /** user can login (default value)*/
        VALID,
        /** user is desactivated after a certain number of failed login*/
        INVALID,
        /**user is disabled and cannot login*/
        DISABLED
    }

    /**
     * Table CSUSER
     */
    public static final class UserFields {
        public static final String S_CST_TABLENAME       = "CSUSER";
        public static final String S_CST_DKEY            = "DKEY";
        public static final String S_CST_USERCODE        = "USERCODE";
        public static final String S_CST_USERPWD         = "PASSWORD";
        public static final String S_CST_USER_LASTNAME    = "LASTNAME";
        public static final String S_CST_USER_LASTNAME_AR = "LASTNAME_AR";
        public static final String S_CST_USER_FIRSTNAME   = "FIRSTNAME";
        public static final String S_CST_USER_FIRSTNAME_AR= "FIRSTNAME_AR";
        public static final String S_CST_USERROLE        = "ROLE";
        public static final String S_CST_USER_PHONENBR    = "PHONENBR";
        public static final String S_CST_USER_FAXNBR      = "FAXNBR";
        public static final String S_CST_USER_MOBILE      = "MOBILE";
        public static final String S_CST_USER_EMAIL       = "EMAIL";
        public static final String S_CST_USER_ADMIN       = "ADMIN";
        public static final String S_CST_USER_LANGUAGE    = "LANGUAGE";
        public static final String S_CST_USER_FIRSTMENU   = "FIRSTMENU";
        public static final String S_CST_USER_DESCRIPTION = "DESCRIPTION";
        public static final String S_CST_USER_SERVICE     = "SERVICE";
        public static final String S_CST_USER_PREFIX      = "PREFIX";
        public static final String S_CST_USER_STYLESHEET  = "STYLESHEET";
        public static final String S_CST_USER_DCHARSET    = "DCHARSET";
        public static final String S_CST_USER_APPNAME     = "APPNAME";
        public static final String S_CST_USER_STATUS      = "USRSTATUS";
        public static final String S_CST_USER_PASSTRANS   = "PASSTRANS";
        public static final String S_CST_USER_CREDENTIALS = "UCRED";
        public static final String S_CST_USER_HOMEPAGE 	  = "HOMEPAGE";
        public static final String S_CST_USER_BIOGRAPHY   = "INFOS";
        public static final String S_CST_USER_SHOWHIJRI   = "SHOWHIJRI";
        public static final String S_CST_FIELDS          = S_CST_DKEY + "," + S_CST_USERCODE + "," + S_CST_USERPWD + "," + S_CST_USER_LASTNAME + "," + S_CST_USER_LASTNAME_AR + "," + S_CST_USER_FIRSTNAME + ","  + S_CST_USER_FIRSTNAME_AR + ","+ S_CST_USERROLE + "," + S_CST_USER_PHONENBR + "," + S_CST_USER_FAXNBR + "," + S_CST_USER_MOBILE + "," + S_CST_USER_EMAIL + "," + S_CST_USER_ADMIN + "," + S_CST_USER_LANGUAGE + "," + S_CST_USER_FIRSTMENU + "," + S_CST_USER_DESCRIPTION + "," + S_CST_USER_SERVICE + "," + S_CST_USER_PREFIX + "," + S_CST_USER_STYLESHEET + "," + S_CST_USER_DCHARSET + "," + S_CST_USER_APPNAME + "," + S_CST_USER_STATUS + "," + S_CST_USER_PASSTRANS + "," + S_CST_USER_CREDENTIALS + "," + S_CST_USER_HOMEPAGE+ "," + S_CST_USER_BIOGRAPHY;
   
    }

    /**
     * Table CSUSERROLES
     */
    public static final class UserRolesFields {
        public static final String S_CST_TABLENAME = "CSUSERROLES";
        public static final String S_CST_DKEY      = "DKEY";
        public static final String S_CST_ROLEKEY   = "ROLEKEY";
        public static final String S_CST_USERKEY   = "USERKEY";
        public static final String S_CST_PERM      = "PERM";
    }

    /**
     * Table CSUSERMENUS
     */
    public static final class UserMenusFields {
        public static final String S_CST_TABLENAME = "CSUSERMENUS";
        public static final String S_CST_DKEY      = "DKEY";
        public static final String S_CST_MENUKEY   = "MENUKEY";
        public static final String S_CST_USERKEY   = "USERKEY";
        public static final String S_CST_PERM      = "PERM";
    }

    /**
     * Table CSUSERBASKETS
     */
    public static final class UserBasketsFields {
        public static final String S_CST_TABLENAME  = "CSUSERBASKETS";
        public static final String S_CST_DKEY       = "DKEY";
        public static final String S_CST_USERCODE   = "USERCODE";
        public static final String S_CST_BASKETNAME = "BASKETNAME";
        public static final String S_CST_BASKETDESC = "BASKETDESC";
        public static final String S_CST_ROLENAME   = "ROLENAME";
        public static final String S_CST_BASKETTYPE = "BASKETTYPE";
        public static final String S_CST_DFL        = "DFL";
    }

    /**
     * Table CSUSERPORTLETS
     */
    public static final class UserPortletsFields {
        public static final String S_CST_TABLENAME = "CSUSERPORTLETS";
        public static final String S_CST_DKEY      = "DKEY";
        public static final String S_CST_ROLECODE  = "ROLECODE";
        public static final String S_CST_USERCODE  = "USERCODE";
        public static final String S_CST_PUTYPE    = "PUTYPE";
        public static final String S_CST_PUNAME    = "PUNAME";
        public static final String S_CST_PUPORTLET = "PUPORTLET";
        public static final String S_CST_PUCOL     = "PUCOL";
        public static final String S_CST_PUROW     = "PUROW";
        public static final String S_CST_PUSTATUS  = "PUSTATUS";
        public static final String S_CST_PUFORMAT  = "PUFORMAT";
        public static final String S_CST_PUGROUPE  = "PUGROUPE";
        public static final String S_CST_PUCONTENT = "PUCONTENT";

    }

    /**
     * Structure utilisateur
     */
    public static class candidateUser {
    	

        // cache data
        private Vector<RoleAPI>         roleKeys = null;
        private long                    lUserID;
        private String                  sUserCode;
        private Password                sUserPwd;
        private String                  sUserLastName;
        private String                  sUserFirstName;
        private String                  sUserFirstNameAr;
        private String                  sUserLastNameAr;
        private long                    lUserRole;
        private String                  sUserPhoneNbr;
        private String                  sUserBiography;
        private String                  sUserHomepage;
        private String                  sUserFaxNbr;
        private String                  sUserMobile;
        private String                  sUserEMail;
        private String                  sUserAdmin;
        private String                  sUserLanguage;
        private String                  sUserFirstMenu;
        private String                  sUserDescription;
        private String                  sUserService;
        private String                  sUserPrefix;
        private String                  sUserStyleSheet;
        private String                  sUserDCharset;
        private String                  sUserAppName;
        private String                  sUserStatus;
        private String                  sUserCredentials;
        private HashMap<String, String> hshSuppFields;
        private boolean                 bIsValid;
        protected int                   iFrom;
        private Vector<Long> ctsUserMenus;
    	
        public candidateUser() {
            lUserID = -1;
            sUserCode = null;
            hshSuppFields = new HashMap<String, String>();
        }

        
        public long getUserID() {
            return lUserID;
        }

        public String getUserCode() {
            return sUserCode;
        }

        /**
         * @return If possible? returns the digest of the user password using SHA1, else the encrypted password as it is stored
         */
        public String getUserPwd() {
            Password result = sUserPwd;

            // If non-reversible mode, do not try because cannot be undone
            if (sUserPwd.canBeUndone()) {
                try {
                    Password psw = sUserPwd.clone();
                    result = psw.convert( "S2B.UTF-8;SHA.1;B2S.Base64" );
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
            }
            
            return result.toString();
        }

        public Password getUserPassword() {
            return sUserPwd; // Read-only reference
        }

        public String getUserLastName() {
            return sUserLastName;
        }

        public String getUserFirstName() {
            return sUserFirstName;
        }
        
        public String getUserFirstNameAr() {
            return sUserFirstNameAr;
        }
        
        public String getUserLastNameAr() {
            return sUserLastNameAr;
        }

        public String getFullName() {
			String lang =  CurrentESSession.getAttribute("language1")+""; //CurrentESSession.getPreferedUserLanguage();
			String name = "";
			if (lang.equalsIgnoreCase("ar")) {
				String firstname = getUserFirstNameAr();
				if (firstname == null) {
					firstname = "";
				}
				String lastname = getUserLastNameAr();
				if (lastname == null) {
					lastname = "";
				}
				name = firstname + " " + lastname;
				if (name.trim().length() == 0) {
					name = getUserFirstName() + " " + getUserLastName();
				}
			} else {
				name = getUserFirstName() + " " + getUserLastName();
			}
			return name;
		}
        
        public long getUserRole() {
            return lUserRole;
        }
        
        public String getUserHomePage() {
            return sUserHomepage;
        }

        public String getUserPhoneNbr() {
            return sUserPhoneNbr;
        }
        public String getUserBiography() {
            return sUserBiography;
        }

        public String getUserFaxNbr() {
            return sUserFaxNbr;
        }

        public String getUserMobile() {
            return sUserMobile;
        }

        public String getUserEMail() {
            return sUserEMail;
        }

        public String getUserAdmin() {
            return sUserAdmin;
        }

        public String getUserLanguage() {
            return sUserLanguage;
        }

        public String getUserFirstMenu() {
            return sUserFirstMenu;
        }

        public String getUserDescription() {
            return sUserDescription;
        }

        public String getUserService() {
            return sUserService;
        }

        public String getUserPrefix() {
            return sUserPrefix;
        }

        public String getUserStyleSheet() {
            return sUserStyleSheet;
        }

        public String getUserDCharset() {
            return sUserDCharset;
        }

        public String getUserAppName() {
            return sUserAppName;
        }
        
        public String getUserStatus() {
            return sUserStatus;
        }

        public String getUserCredentials() {
            return sUserCredentials;
        }

        public HashMap<String, String> getFields() {
            HashMap<String, String> fields = new HashMap<String, String>();

            fields.put( UserFields.S_CST_DKEY, String.valueOf(lUserID) );
            fields.put( UserFields.S_CST_USERCODE, sUserCode );
            // Do not include fields password and passtrans to not have them listed everywhere
            fields.put( UserFields.S_CST_USER_LASTNAME, sUserLastName);
            fields.put( UserFields.S_CST_USER_FIRSTNAME, sUserFirstName);
            fields.put( UserFields.S_CST_USER_LASTNAME_AR, sUserLastNameAr);
            fields.put( UserFields.S_CST_USER_FIRSTNAME_AR, sUserFirstNameAr);
            fields.put( UserFields.S_CST_USERROLE, String.valueOf(lUserRole));
            fields.put( UserFields.S_CST_USER_PHONENBR, sUserPhoneNbr);
            fields.put( UserFields.S_CST_USER_BIOGRAPHY, sUserBiography);
            fields.put( UserFields.S_CST_USER_FAXNBR, sUserFaxNbr);
            fields.put( UserFields.S_CST_USER_MOBILE, sUserMobile);
            fields.put( UserFields.S_CST_USER_EMAIL, sUserEMail);
            fields.put( UserFields.S_CST_USER_ADMIN, sUserAdmin);
            fields.put( UserFields.S_CST_USER_LANGUAGE, sUserLanguage);
            fields.put( UserFields.S_CST_USER_FIRSTMENU, sUserFirstMenu);
            fields.put( UserFields.S_CST_USER_DESCRIPTION, sUserDescription);
            fields.put( UserFields.S_CST_USER_SERVICE, sUserService);
            fields.put( UserFields.S_CST_USER_PREFIX, sUserPrefix);
            fields.put( UserFields.S_CST_USER_STYLESHEET, sUserStyleSheet);
            fields.put( UserFields.S_CST_USER_DCHARSET, sUserDCharset);
            fields.put( UserFields.S_CST_USER_APPNAME, sUserAppName);
            fields.put( UserFields.S_CST_USER_STATUS, sUserStatus);
            fields.put( UserFields.S_CST_USER_HOMEPAGE, sUserHomepage);
  
            return fields;
        }


        public HashMap<String, String> getSuppFields() {
            return this.hshSuppFields;
        }

        public String getSuppField(String sSuppFieldName) {
            return this.hshSuppFields.get(sSuppFieldName);
        }


		public Vector<Long> getCtsUserMenus() {
			return ctsUserMenus;
		}


		public void setCtsUserMenus(Vector<Long> ctsUserMenus) {
			this.ctsUserMenus = ctsUserMenus;
		}
    }


    private static PassTransforms[] s_SniffTransforms = null;

    public Password sniffPossibleTransforms( String password ) {
        Password result = null;
        
        if (s_SniffTransforms == null) {
            try {
                s_SniffTransforms = new PassTransforms[] {
                    // Some transformations which could be received and sniffed, add others if necessary
                    new PassTransforms( "" ), // Clear
                    new PassTransforms( "S2B.UTF-8;B2S.Base64" ), // Base64
                    new PassTransforms( "S2B.UTF-8;B2S.Hex" ),    // COdage hexad�cimal
                    new PassTransforms( "S2B.UTF-8;AES.0;B2S.Base64" ), // AES v1 + Base64
                    new PassTransforms( "S2B.UTF-8;AES.0;B2S.Hex" ),    // AES v1 + Hexad�cimal
                    new PassTransforms( "S2B.UTF-8;SHA.1;B2S.Base64" ), // SHA-1 + Base64 
                    new PassTransforms( "S2B.UTF-8;SHA.1;B2S.Hex" ),    // SHA-1 + Hexad�cimal
                    new PassTransforms( "S2B.UTF-8;SHA.256;B2S.Base64" ), // SHA-256 + Base64 
                    new PassTransforms( "S2B.UTF-8;SHA.256;B2S.Hex" ),    // SHA-256 + Hexad�cimal
                    new PassTransforms( "S2B.UTF-8;SHA.256;AES.0;B2S.Base64" ), // SHA-256 + AES + Base64 
                    new PassTransforms( "S2B.UTF-8;SHA.256;AES.0;B2S.Hex" ),    // SHA-256 + AES + Hexad�cimal
                    new PassTransforms( "S2B.Default;RSA.WebApp;B2S.Base64" ),          // RSA default CSUSER when column PASSTRANS is empty 
                    new PassTransforms( "S2B.UTF-8;RSA.CryptUserPassword;B2S.Base64" ), // RSA specific CSUSER keystore
                };
            }
            catch (PassTransformException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }

        // If CSUSER is in non-reversible mode, try the CSUSER first, because 
        //  then getUserPwd() will not return SHA1, but CUSER transformed psw
        try {
            PassTransforms trans = PassConfig.getPassTransforms( PassConfig.CSUSER );
            if (! trans.canBeUndone()) {
                // Non-reversible mode, it should be the same as for CUSER
                Password psw = new Password( trans.applyTo( password ), trans );
                if (psw.equals( theUser.sUserPwd )) {
                    // Return the secure password
                    result = theUser.sUserPwd;
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        
        // If not in non-reversible mode or not ok, try others
        if (result == null) {
            for (PassTransforms tran : s_SniffTransforms) {
                try {
                    if (tran != null) {
                        // Imagine that the password could be encoded using this transformation
                        Password psw = new Password( password, tran );
                        // Try to compare passwords, the compare-algorithm will synchronize transformations as possible
                        if (psw.equals( theUser.sUserPwd )) {
                            // Return the secure password, not the one in clear
                            result = theUser.sUserPwd;
                            break;
                        }
                    }
                }
                catch (PassTransformException e) {
                    // Do not trace errors due to incompatibilities between data ans algos
                    // es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
            }
        }
        
        return result;
    }
    
    
    public static class DocumentCategory implements Comparable<DocumentCategory>{

        private String sID;

        private String sLabel;

    	
        public DocumentCategory(String sID, String sLABEL) {
            this.sID = sID;
            this.sLabel = sLABEL;
        }

        public String getId() {
            return sID;
        }

        public String getLabel() {
            return sLabel;
        }

        public Element toJDOM() {
            Element eltCategory = new Element("category");
            Element eltName = new Element("name");
            Element eltLabel = new Element("label");
            eltName.setText(sID != null ? sID : "");
            eltLabel.setText(sLabel != null ? sLabel : "");
            eltCategory.addContent(eltName);
            eltCategory.addContent(eltLabel);
            return eltCategory;
        }

        public int compareTo(DocumentCategory arg0) {
            return arg0.sLabel.compareToIgnoreCase(sLabel);
        }
    }



    //////////////////////////////////////////////////////////////////////////////////////////



    public String toString() {
        return "[" + theUser.sUserCode + "] " + theUser.sUserFirstName + " " + theUser.sUserLastName;
    }

    public void clearThisCache() {
        synchronized (frequencyUser) {
            frequencyUser.remove(theUser.sUserCode);
        }
        synchronized (frequencyKeyToCode) {
            frequencyKeyToCode.remove(new Long(theUser.lUserID));
        }
    }

    // Clear All users except "guest" user since it won't change
    public static void clearAllCache() {
    	candidateUser guestUser = null;
        synchronized (frequencyUser) {
        	guestUser = frequencyUser.get("guest");
            frequencyUser.clear();
            if(guestUser != null)
            {
            	frequencyUser.put("guest", guestUser);
            }
        }
        synchronized (frequencyKeyToCode) {
            frequencyKeyToCode.clear();
            if(guestUser != null)
            {
            	frequencyKeyToCode.put(guestUser.getUserID(), guestUser.getUserCode());
            }
        }
    }



  
    /**
     * Init
     * @param sUserCode User code
     * @param useCache Use cache
     * @throws ESException
     */
    public void initUserAPI(String sUserCode, boolean useCache, boolean isUsercaseSensitive) throws ESException {

        userCaseSensitive = isUsercaseSensitive;
        vectFields = new Vector<DBUtil.Field>();
        
        if (useCache) {
            synchronized (frequencyUser) {
                theUser = frequencyUser.get(sUserCode);
            }
        }
        else {
            theUser = null;
        }
        if (theUser == null) {
            theUser = new candidateUser();
            theUser.sUserCode = sUserCode;
            theUser.bIsValid = load();
            if (!theUser.bIsValid) {
                throw new ESException("UserDoesNotExist", new String[] { theUser.sUserCode });
            }
            else {
                clsStaticData.tra.debug("Instanciating user : " + sUserCode);
                synchronized (frequencyUser) {
                    frequencyUser.put(sUserCode, theUser);
                }
            }
        }
    }


    /**
     * Default value. A value passed to the constructor has priority,
     * can be passed by a LoginModule depending on its XML option.
     * Could be obtained from a core parameter.
     * @return default, true/false
     */
    public static boolean getDefaultUserCaseSensitive() {
        return USERCASE_SENSITIVE;
    }




    /**
     * Initialisation d'un CNX JDBC (DBUtil)
     *
     * @return DBUtil
     */
    private static DBUtil initCnx() throws Exception {
        DBUtil dbReturn;
        dbReturn = null;
        dbReturn = new DBUtil(clsStaticData.strSecurityDB);
        return dbReturn;
    }

    /**
     * Close connection
     *
     * @param dbCnx
     *            DBUtil
     */
    private static void closeCnx(DBUtil dbCnx) {
        DBUtil.close(dbCnx);
    }

    public static int getCount() {
        int count = 0;

        DBUtil dbCnx = null;
        ResultSet rs = null;
        try {
            dbCnx = initCnx();
            String request = "SELECT count(dkey) FROM " + UserFields.S_CST_TABLENAME;
            rs = dbCnx.execQueryPrepareStatement(UserFields.S_CST_TABLENAME,
                                                 request,
                                                 (ArrayList<DBUtil.Field>)null);
            if (rs != null && rs.next()) {
                count = rs.getInt(1);
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rs);
            closeCnx(dbCnx);
        }

        return count;
    }

    /**
     * Charger l'utilisateur
     *
     * @return true/false
     */
    private boolean load() throws ESException {
        boolean bReturn;
        bReturn = execQry();
        if (!bReturn) {
            // Load from XML ?
            theUser.iFrom = ToolsAPI.LoadFrom.I_CST_XML;
            // TODO LOAD FROM ?
        }
        return bReturn;
    }

    /**
     * Select de l'utilisateur
     *
     * @return true/false
     */
    private boolean execQry() throws ESException {
        boolean bReturn;
        ResultSet rsUser;
        String sUserQry;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;


        sUserQry = "SELECT * FROM " + UserFields.S_CST_TABLENAME + " WHERE ";
        List<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        if (theUser.lUserID != -1) {
            sUserQry += UserFields.S_CST_DKEY + " = ?";
            fields.add(new DBUtil.Field(UserFields.S_CST_DKEY, new Long(theUser.lUserID)));
        }
        else {
                sUserQry += "lower("+UserFields.S_CST_USERCODE + ") = ?";
                fields.add( new DBUtil.Field( UserFields.S_CST_USERCODE, theUser.sUserCode.toLowerCase() ) );
        }

        rsUser = null;
        try {
            dbCnx = initCnx();
            // Use a PreparedStatement to query because MySQL does error when parsing
            // domain \ user into the request, because of the back slash
            rsUser = dbCnx.execQueryPrepareStatement(UserFields.S_CST_TABLENAME, sUserQry, fields);

            if (rsUser != null && rsUser.next()) {
                theUser.lUserID = rsUser.getLong(UserFields.S_CST_DKEY);
                theUser.sUserCode = rsUser.getString(UserFields.S_CST_USERCODE);
                
                // Create a Password instance to represent and manipulate the stored passord.
                // If the PASSTRANS column is empty, the name CSUSER_OLD is used to read the
                //  defalut transformation from parameter PasswordConfig.
                String psw = rsUser.getString( UserFields.S_CST_USERPWD );
                String trans = null;
                try {
                    trans = rsUser.getString( UserFields.S_CST_USER_PASSTRANS );
                }
                catch (Exception e1) {
                    clsStaticData.tra.warn("Cannot find "+UserFields.S_CST_USER_PASSTRANS+". Reason:" + e1.getMessage());
                }
                theUser.sUserPwd = new Password( psw, trans, PassConfig.CSUSER_OLD );
                // Mark as read only so getUserPassword() can return this reference without cloning it
                theUser.sUserPwd.setReadOnly();
                
                theUser.sUserLastName = rsUser.getString(UserFields.S_CST_USER_LASTNAME);
                theUser.sUserFirstName = rsUser.getString(UserFields.S_CST_USER_FIRSTNAME);
                theUser.sUserFirstNameAr = rsUser.getString(UserFields.S_CST_USER_FIRSTNAME_AR);
                theUser.sUserLastNameAr = rsUser.getString(UserFields.S_CST_USER_LASTNAME_AR);
                String sUserRole;
                sUserRole = rsUser.getString(UserFields.S_CST_USERROLE);
                if (sUserRole != null && !sUserRole.equals("")) {
                    theUser.lUserRole = Long.parseLong(sUserRole);
                }
                else {
                    theUser.lUserRole = -1;
                }
                theUser.sUserPhoneNbr = rsUser.getString(UserFields.S_CST_USER_PHONENBR);
                theUser.sUserFaxNbr = rsUser.getString(UserFields.S_CST_USER_FAXNBR);
                theUser.sUserMobile = rsUser.getString(UserFields.S_CST_USER_MOBILE);
                theUser.sUserEMail = rsUser.getString(UserFields.S_CST_USER_EMAIL);
                theUser.sUserAdmin = rsUser.getString(UserFields.S_CST_USER_ADMIN);
                theUser.sUserLanguage = rsUser.getString(UserFields.S_CST_USER_LANGUAGE);
               	theUser.sUserFirstMenu = rsUser.getString(UserFields.S_CST_USER_FIRSTMENU);
                theUser.sUserDescription = rsUser.getString(UserFields.S_CST_USER_DESCRIPTION);
                theUser.sUserService = rsUser.getString(UserFields.S_CST_USER_SERVICE);
                theUser.sUserPrefix = rsUser.getString(UserFields.S_CST_USER_PREFIX);
                theUser.sUserStyleSheet = rsUser.getString(UserFields.S_CST_USER_STYLESHEET);
                theUser.sUserDCharset = rsUser.getString(UserFields.S_CST_USER_DCHARSET);
                theUser.sUserAppName = rsUser.getString(UserFields.S_CST_USER_APPNAME);
                try {
                    theUser.sUserStatus = rsUser.getString(UserFields.S_CST_USER_STATUS);
                }
                catch(Exception e){
                     clsStaticData.tra.warn("Cannot find "+UserFields.S_CST_USER_STATUS+". Reason:" + e.getMessage());
                }
                try {
                    theUser.sUserCredentials = rsUser.getString(UserFields.S_CST_USER_CREDENTIALS);
                }
                catch(Exception e) {
                    theUser.sUserCredentials = "";
                    clsStaticData.tra.warn("Cannot find "+UserFields.S_CST_USER_CREDENTIALS+". Reason:" + e.getMessage());
                }
                try {
                    theUser.sUserHomepage = rsUser.getString(UserFields.S_CST_USER_HOMEPAGE);
                    }
                catch(Exception e) {
                    theUser.sUserHomepage = "home";//not the first connection for admin access
                    clsStaticData.tra.warn("Cannot find "+UserFields.S_CST_USER_HOMEPAGE+". Reason:" + e.getMessage());
                }
                try {
                	 theUser.sUserBiography = rsUser.getString(UserFields.S_CST_USER_BIOGRAPHY);
                    }
                catch(Exception e) {
                    theUser.sUserBiography = "";
                    clsStaticData.tra.warn("Cannot find "+UserFields.S_CST_USER_BIOGRAPHY+". Reason:" + e.getMessage());
                }
                
                bReturn = true;
                theUser.iFrom = ToolsAPI.LoadFrom.I_CST_SQL;
                loadSuppFields(rsUser);
            }
            else {
                throw new UserDoesNotExistException( theUser.sUserCode );
            }
        }
        catch (Exception e) {
            if (e instanceof UserDoesNotExistException) {
                throw (UserDoesNotExistException)e;
            }
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsUser);
            closeCnx(dbCnx);
        }

        return bReturn;
    }


    public static boolean isEsField(String sFieldName) {
        boolean bReturn = true;
        String sUFieldName = sFieldName.toUpperCase();
        String sURoleFields = "," + UserFields.S_CST_FIELDS.toUpperCase() + ",";
        if (sURoleFields.indexOf(sUFieldName) == -1) {
            bReturn = false;
        }
        return bReturn;
    }

    private void loadSuppFields(ResultSet rs) throws Exception {
        ResultSetMetaData rsmd = rs.getMetaData();
        int iNbColumns = rsmd.getColumnCount();
        String sFieldName, sFieldValue;
        for (int i = 1; i <= iNbColumns; i++) {
            sFieldName = rsmd.getColumnLabel(i);
            if (sFieldName != null && sFieldName.length() > 0 && !isEsField(sFieldName)) {
                sFieldValue = rs.getString(sFieldName);
                if (sFieldValue != null) {
                    theUser.hshSuppFields.put(sFieldName, sFieldValue);
                }
            }
        }
    }

    /**
     * Create default basket to a user with all rights
     * @return JDOM description
     * @throws ESException
     * @throws Exception
     */
    public bskBasketAPI createDefaultBasket() throws Exception{
        bskBasketAPI objBasket = null;

        try {
            // check exist
            objBasket = new bskBasketAPI(theUser.sUserCode);
        } catch (Exception e) {
            bskMngBasket objBskMng = new bskMngBasket();
            objBasket = objBskMng.createDefaultStaticBasket(theUser.sUserCode, theUser.sUserFirstName + " " + theUser.sUserLastName);
        }
        return objBasket;
    }

    /**
     * Utilisateur valide ou non
     *
     * @return true/false
     */
    public boolean isValid() {
        return theUser.bIsValid;
    }

    /**
     * @return true if user comparison is made case-sensitive
     */
    public boolean isUserCaseSensitive() {
        return userCaseSensitive;
    }



    /**
     * Fermer
     */
    public void close() {
    }

    /**
     * (non-Javadoc)
     *
     * @see java.lang.Object#finalize()
     */
    @Override
    protected void finalize() throws Throwable {
        try {
            close();
        }
        finally {
            super.finalize();
        }
    }

    /**
     * Obtenir l'utilisateur
     *
     * @return candidateUser
     */
    public candidateUser getUser() {
        return theUser;
    }

    /**
     * Renseigner l'�l�ment DOM
     *
     * @param elt
     *            El�ment DOM � mettre � jour
     * @param sInfo
     *            Tag de l'info
     * @param sValue
     *            Valeur de l'info
     * @see getXml
     */
    private void addInfo(Element elt, String sInfo, String sValue) {
        Element eltInfo;
        eltInfo = new Element(sInfo);
        eltInfo.setText(sValue);
        elt.addContent(eltInfo);
    }

    /**
     * Description JDOM de l'objet
     *
     * @return El�ment JDOM
     */
    public Element getJDOM() {
        Element eltReturn;
        eltReturn = new Element(_sCstUser);
        
        // Get all fields but password/passtrans
        HashMap<String, String> fields =   theUser.getFields();
        // Add them to jdom
        for (Entry<String, String> pair :  fields.entrySet()) {
            addInfo(eltReturn, pair.getKey(), pair.getValue());
        }
        
        // Add info about the password properties
        Element eltOi = clsJDOM.addContent( eltReturn, "PasswordInfo" );
        clsJDOM.addContent( eltOi, "IsReversible", theUser.getUserPassword().canBeUndone() ? "true" : "false" );
        clsJDOM.addContent( eltOi, "IsEncoded"   , theUser.getUserPassword().isEncoded()   ? "true" : "false" );
        clsJDOM.addContent( eltOi, "IsEncrypted" , theUser.getUserPassword().isEncrypted() ? "true" : "false" );
        clsJDOM.addContent( eltOi, "IsInClear"   , theUser.getUserPassword().isInClear()   ? "true" : "false" );
        clsJDOM.addContent( eltOi, "IsInsecure"  , theUser.getUserPassword().isInsecure()  ? "true" : "false" );
        
        return eltReturn;
    }

    /**
     * Changer le mot de passe utilisateur
     *
     * @param oldpsw
     *            Ancien mot de passe
     * @param newpsw
     *            Nouveau mot de passe
     * @return true/false
     * @throws Exception
     */
    public boolean changePwd( Password oldpsw, Password newpsw ) throws Exception {
        boolean bReturn = false;
        
        if (! oldpsw.equals( theUser.getUserPassword() )) {
            throw new ESException("BadOldPassWord", null);
        }
        else {
            prepareUpdateUser( UserFields.S_CST_USERPWD, newpsw.toString() );
            prepareUpdateUser( UserFields.S_CST_USER_PASSTRANS, newpsw.getPassTransforms().toString() );
            bReturn = doUpdateUser();
            if (bReturn) {
                try {
                    // TODO JMF : pass Password instead of String into EMS message
                    ESMessage msg = new MessagePasswordChanged( theUser.getUserCode(), oldpsw.toString(), newpsw.toString() );
                    CoreService.getInstance().sendMessage( msg );
                }
                catch (Exception e) {
                    clsStaticData.tra.error(e.getMessage(),e);
                }
            }
        }
        
        return bReturn;
    }
    
    public boolean updateUserStatus(UserStatus status) {
        prepareUpdateUser(UserFields.S_CST_USER_STATUS, status.toString());
        return doUpdateUser();
    }

    /**
     * Pr�pare et met � jour un champ (sauf Id et usercode)
     *
     * @param sFieldName
     *            Nom du champ
     * @param sFieldValue
     *            Valeur du champ
     * @return true/false
     * @see UserAPI.UserFields
     */
    public boolean updateFieldUser(String sFieldName, String sFieldValue) {
        prepareUpdateUser(sFieldName, sFieldValue);
        return doUpdateUser();
    }

    /**
     * Pr�pare la mise � jour d'un champ de la table (sauf Id et usercode)
     *
     * @param sFieldName
     *            Nom du champ UserAPI
     * @param sFieldValue
     *            Valeur du champ
     * @see UserAPI.UserFields
     */
    public void prepareUpdateUser(String sFieldName, String sFieldValue) {
        if (!sFieldName.equals(UserFields.S_CST_DKEY) && !sFieldName.equals(UserFields.S_CST_USERCODE)) {
        	clsStaticData.tra.debug(sFieldName);
            if (vectFields == null) {
                vectFields = new Vector<DBUtil.Field>();
            }
            vectFields.add(new DBUtil.Field(sFieldName, sFieldValue));
        }
    }
    
    
    /**
     * Modifier l'utilisateur
     *
     * @return true/false
     */
    public boolean doUpdateUser() {
        boolean bret = false;
        try {
            bret = doUpdateUser(false);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        return bret;
    }
    
    /**
     * 
     * Modify the user
     * @param checkMandFields
     * @return true/false
     * @throws Exception
     */
    public boolean doUpdateUser(boolean checkMandFields) throws Exception{
        boolean doUpdate = false;
        boolean bReturn = false;
        
        if (checkMandFields) {
            Hashtable<String, Object> htModified = MiscTool.dBUtilFieldArrayToHashtableObject( vectFields.toArray( new DBUtil.Field[vectFields.size()] ) );
            Hashtable<String, Object> htOrig = new Hashtable<String, Object>();
            htOrig.put( "#ukvalue#", String.valueOf( theUser.lUserID ) );
            
            CheckFields checkFields;
            checkFields = new CheckFields( clsStaticData.strSecurityDB, UserAPI.UserFields.S_CST_TABLENAME);
            if (checkFields.executeFull( htOrig, htModified, true )) {
                doUpdate = true;
            }
            else {
                throw new Exception( checkFields.getErrorMessages() );
            }
        }
        else {
            doUpdate = true;
        }
        
        if (doUpdate) {
            if (vectFields.size() > 0) {
                // If present, convert password transformations according to the CSUSER wanted transformations
                normalizePasswordFieldsToStore( vectFields );
                // Update table and refresh this instance
                DBUtil dbCnx = null;
                try {
                    dbCnx = initCnx();
                    dbCnx.execUpdatePrepareStatement( UserFields.S_CST_TABLENAME, vectFields, UserFields.S_CST_DKEY + " = " + theUser.lUserID );
                    // re init utilisateur
                    execQry();
                    bReturn = true;
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
                finally {
                    closeCnx( dbCnx );
                }
                vectFields.clear();
            }
        }
        
        return bReturn;
    }

    protected static void normalizePasswordFieldsToStore( Vector<DBUtil.Field> fields ) throws Exception {
        
        DBUtil.Field fieldpassw = null;
        DBUtil.Field fieldtrans = null;
        
        // Look for fields
        for (DBUtil.Field field : fields) {
            if (field.getName().equalsIgnoreCase( UserFields.S_CST_USERPWD )) {
                fieldpassw = field;
            }
            else if (field.getName().equalsIgnoreCase( UserFields.S_CST_USER_PASSTRANS )) {
                fieldtrans = field;
            }
        }
        
        // If no password field, do nothing
        if (fieldpassw != null) {
            
            String passw = (String) fieldpassw.getValue();
            if (passw == null || passw.length() == 0) {
                // If no password, make all to null
                fieldpassw.setValue( null );
                if (fieldtrans != null) {
                    fieldtrans.setValue( null );
                }
            }
            else {
                // If a transforms field exists, get its value (null and empty are accepted)
                String trans = (fieldtrans != null) ? (String) fieldtrans.getValue() : null;
                // Build a Password instance from the fields, and default transforms to CSUSER transforms
                Password storepsw = new Password( passw, trans );
                
                // If the transforms of the password is not the right CSUSER transforms, convert it
                try {
                    storepsw.convert( PassConfig.getPassTransforms( PassConfig.CSUSER ) );
                }
                catch (Exception e) {
                    // If a transform cannot be disapplied (like SHA) do not convert, store it asis
                    // Message is : "PassTransformException: Cannot disapply enough the actual 'xxx' to convert to 'yyy'
                    clsStaticData.tra.info( "NormalizePasswordFieldsToStore : " + e.getMessage() );
                }
                
                // Set back the passord to its field
                fieldpassw.setValue( storepsw.toString() );
                // Set back or add the transforms to its field
                trans = storepsw.getPassTransforms().toString();
                if (fieldtrans == null) {
                    fields.add( new DBUtil.Field( UserFields.S_CST_USER_PASSTRANS, trans ) );
                }
                else {
                    fieldtrans.setValue( trans );
                }
            }
        }
    }
    

    /**
     * Ajouter un r�le � l'utilisateur
     *
     * @param objRole
     *            Obj r�le
     * @return Nombre de r�les ajout�s
     * @see RoleAPI
     */
    public int assignRole(RoleAPI objRole) {
        Vector<RoleAPI> vectRole;
        vectRole = new Vector<RoleAPI>();
        vectRole.add(objRole);
        return assignRoles(vectRole);
    }

    /**
     * Existence du r�le pour l'utilisateur
     *
     * @param objRole
     *            Objet r�le
     * @return Id ou -1
     */
    private long existRole(RoleAPI objRole) {
        long lReturn;
        lReturn = -1;
        ResultSet rsUserRole;
        DBUtil dbCnx;
        dbCnx = null;
        rsUserRole = null;
        List<Field> vFieldsRS = new ArrayList<>();
        vFieldsRS.add(new Field(UserAPI.UserRolesFields.S_CST_DKEY));
        List<Field> vFieldsWhere = new ArrayList<>();
        vFieldsWhere.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
        vFieldsWhere.add(new Field(UserAPI.UserRolesFields.S_CST_ROLEKEY, objRole.getRole().getRoleID(), Types.BIGINT));
        try {
            dbCnx = initCnx();
            rsUserRole = dbCnx.execQueryPrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, vFieldsRS, vFieldsWhere);
            if (rsUserRole != null) {
                if (rsUserRole.next()) {
                    lReturn = rsUserRole.getLong(UserAPI.UserRolesFields.S_CST_DKEY);
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsUserRole);
            closeCnx(dbCnx);
        }
        return lReturn;
    }

    /**
     * Ajouter des r�les � l'utilisateur
     *
     * @param vectRoles
     *            Vector des r�les
     * @return Nombre de r�les ajout�s
     * @see RoleAPI
     */
    public int assignRoles(Vector<RoleAPI> vectRoles) {
        int iReturn;
        Vector<DBUtil.Field> vectFields;
        RoleAPI objRole;
        DBUtil dbCnx;

        dbCnx = null;
        iReturn = 0;
        if (vectRoles != null && vectRoles.size() > 0) {
            try {
                dbCnx = initCnx();
                for (int i = 0; i < vectRoles.size(); i++) {
                    objRole = vectRoles.get(i);
                    if (objRole.isValid()) {
                        vectFields = new Vector<DBUtil.Field>();
                        vectFields.add( new DBUtil.Field( UserAPI.UserRolesFields.S_CST_USERKEY, String.valueOf( theUser.lUserID ) ) );
                        vectFields.add( new DBUtil.Field( UserAPI.UserRolesFields.S_CST_ROLEKEY, String.valueOf( objRole.getRole().getRoleID() ) ) );
                        vectFields.add( new DBUtil.Field( UserAPI.UserRolesFields.S_CST_PERM, ToolsAPI.FieldsValues.S_CST_PERMYES ) );
                        try {
                            long lID;
                            synchronized (s_SyncAssignRole) {
                                lID = existRole(objRole);
                                if (lID == -1) {
                                    dbCnx.execInsertPrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, vectFields);
                                    objRole.clearUsersCache();
                                    
                                    CoreService.checkMaxUsersPerRoleRestraint( objRole.getRole().getRoleName() );
                                }
                            }
                            // Update only if not doing the insert, so when lID != -1
                            if (lID != -1) {
                                dbCnx.execUpdatePrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME,
                                                                 vectFields,
                                                                 UserAPI.UserRolesFields.S_CST_DKEY + " = " + String.valueOf(lID));
                            }
                            iReturn++;
                        }
                        catch (Exception e2) {
                            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
            clearRolesCache();
        }
        return iReturn;
    }

    /**
     * Restreindre la liste des menus
     *
     * @param objMenu
     *            Obj menu
     * @return Nombre de menus enlev�s
     */
    public int restrictMenu(MenuAPI objMenu) {
        Vector<MenuAPI> vectMenu;
        vectMenu = new Vector<MenuAPI>();
        vectMenu.add(objMenu);
        return rightMenus(vectMenu, false);
    }

    /**
     * Ajouter un menu
     *
     * @param objMenu
     *            Obj des menus
     * @return Nombre de menus ajout�s
     */
    public int assignMenu(MenuAPI objMenu) {
        Vector<MenuAPI> vectMenu;
        vectMenu = new Vector<MenuAPI>();
        vectMenu.add(objMenu);
        return rightMenus(vectMenu, true);
    }

    /**
     * Restreindre le menu
     *
     * @param objMenu
     *            Obj des menus
     * @return Nombre de menus enlev�s
     */
    public int restrict(MenuAPI objMenu) {
        Vector<MenuAPI> vectMenu;
        vectMenu = new Vector<MenuAPI>();
        vectMenu.add(objMenu);
        return rightMenus(vectMenu, false);
    }

    /**
     * Restreindre la liste des menus
     *
     * @param vectMenus
     *            Vector des menus
     * @return Nombre de menus enlev�s
     */
    public int restrictMenus(Vector<MenuAPI> vectMenus) {
        return rightMenus(vectMenus, false);
    }

    /**
     * Ajouter des menus
     *
     * @param vectMenus
     *            Vector des menus
     * @return Nombre de menus ajout�s
     */
    public int assignMenus(Vector<MenuAPI> vectMenus) {
        return rightMenus(vectMenus, true);
    }

    private long existRightMenu(MenuAPI objMenu) {
        long lReturn;
        lReturn = -1;
        if (objMenu.isValid()) {
            DBUtil dbCnx;
            ResultSet rs;
            dbCnx = null;
            rs = null;
            List<Field> vFieldsRS = new ArrayList<>();
            vFieldsRS.add(new Field(UserAPI.UserMenusFields.S_CST_DKEY));
            List<Field> vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(UserAPI.UserMenusFields.S_CST_MENUKEY, objMenu.getMenu().getMenuID(), Types.BIGINT));
            vFieldsWhere.add(new Field(UserAPI.UserMenusFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            try {
                dbCnx = initCnx();
                rs = dbCnx.execQueryPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, vFieldsRS, vFieldsWhere);
                if (rs != null) {
                    if (rs.next()) {
                        lReturn = rs.getLong(UserAPI.UserMenusFields.S_CST_DKEY);
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rs);
                closeCnx(dbCnx);
            }
        }
        return lReturn;
    }

    /**
     * Ajouter ou enlever des menus
     *
     * @param vectMenus
     *            Vector des menus
     * @param bPermYes
     *            Droit oui ou non
     * @return Nombre de menus mis � jour
     */
    private int rightMenus(Vector<MenuAPI> vectMenus, boolean bPermYes) {
        int iReturn;
        Vector<DBUtil.Field> vectFields;
        MenuAPI objMenu;
        iReturn = 0;
        if (vectMenus != null && vectMenus.size() > 0) {
            DBUtil dbCnx;
            dbCnx = null;
            try {
                dbCnx = initCnx();
                for (int i = 0; i < vectMenus.size(); i++) {
                    objMenu = vectMenus.get(i);
                    if (objMenu.isValid()) {
                        vectFields = new Vector<DBUtil.Field>();
                        vectFields.add(new DBUtil.Field(
                                UserAPI.UserMenusFields.S_CST_USERKEY,
                                String.valueOf(theUser.lUserID)));
                        vectFields.add(new DBUtil.Field(
                                UserAPI.UserMenusFields.S_CST_MENUKEY,
                                String.valueOf(objMenu.getMenu().getMenuID())));
                        vectFields.add(new DBUtil.Field(
                                UserAPI.UserMenusFields.S_CST_PERM,
                                ToolsAPI.FieldsValues.getPerm(bPermYes)));
                        try {
                            long lId = existRightMenu(objMenu);
                            if (lId == -1) {
                                dbCnx.execInsertPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME,
                                                                 vectFields);
                            }
                            else {
                                dbCnx.execUpdatePrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME,
                                                                 vectFields,
                                                                 UserAPI.UserMenusFields.S_CST_DKEY + " = " + String.valueOf(lId));
                            }
                            iReturn++;
                        }
                        catch (Exception e2) {
                            es.cls.core.clsStaticData.tra.error(e2.getMessage(),e2);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
        }
        return iReturn;
    }

    /**
     * Ajouter une corbeille � l'utilisateur
     *
     * @param sBasketName
     *            Nom de la corbeille
     * @param sBasketType
     *            Type de la corbeille
     * @return true/false
     */
    public boolean assignBasket(String sBasketName, String sBasketType) {
        boolean bReturn;
        Vector<DBUtil.Field> vectFields;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        vectFields = new Vector<DBUtil.Field>();
        vectFields.add(new DBUtil.Field(
                UserAPI.UserBasketsFields.S_CST_USERCODE,
                theUser.sUserCode));
        vectFields.add(new DBUtil.Field(UserAPI.UserBasketsFields.S_CST_BASKETNAME, sBasketName));
        vectFields.add(new DBUtil.Field(UserAPI.UserBasketsFields.S_CST_BASKETTYPE, sBasketType));
        try {
            dbCnx = initCnx();
            dbCnx.execInsertPrepareStatement(UserAPI.UserBasketsFields.S_CST_TABLENAME, vectFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Ajouter un filtre � l'utilisateur
     *
     * @param sFilterName
     *            Nom du filtre
     * @param sFilterType
     *            Type du filtre
     * @param sFilter
     *            Filtre
     * @param sDBName
     *            Nom de la base
     * @param sTableName
     *            Nom de la table
     * @return true/false
     */
    public boolean assignFilter(
                                String sFilterName,
                                String sFilterType,
                                String sFilter,
                                String sDBName,
                                String sTableName) {
        boolean bReturn;
        Vector<DBUtil.Field> vectFields;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        vectFields = new Vector<DBUtil.Field>();

        vectFields.add(new DBUtil.Field(
                ToolsAPI.FilterFields.S_CST_FILTER_USERCODE,
                theUser.sUserCode));
        vectFields.add(new DBUtil.Field(ToolsAPI.FilterFields.S_CST_FILTERNAME, sFilterName));
        vectFields.add(new DBUtil.Field(ToolsAPI.FilterFields.S_CST_FILTERTYPE, sFilterType));
        vectFields.add(new DBUtil.Field(ToolsAPI.FilterFields.S_CST_FILTER_TEXT, sFilter));
        vectFields.add(new DBUtil.Field(ToolsAPI.FilterFields.S_CST_FILTER_DBNAME, sDBName));
        vectFields.add(new DBUtil.Field(ToolsAPI.FilterFields.S_CST_FILTER_TABLENAME, sTableName));
        try {
            dbCnx = initCnx();
            dbCnx.execInsertPrepareStatement(ToolsAPI.FilterFields.S_CST_CSFILTER, vectFields);
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    protected void clearRolesCache() {
        this.theUser.roleKeys = null;
    }

    /**
     * Obtenir la liste des r�les
     *
     * @return Vector des r�les
     * @see RoleAPI
     */
    public Vector<RoleAPI> getRoles() {
        if (this.theUser.roleKeys == null) {
            Vector<RoleAPI> vectReturn;
            String sQryRoles;
            ResultSet rsRoles;
            RoleAPI objRole;
            DBUtil dbCnx;

            dbCnx = null;
            vectReturn = new Vector<RoleAPI>();

            List<DBUtil.Field> vFields = new Vector<DBUtil.Field>();
            vFields.add(new DBUtil.Field("nop",Long.valueOf(theUser.lUserID),java.sql.Types.BIGINT));
            vFields.add(new DBUtil.Field("nop",ToolsAPI.FieldsValues.S_CST_PERMYES));

//            sQryRoles = " SELECT " + "usrrole." + UserAPI.UserRolesFields.S_CST_ROLEKEY + ", roleT." + RoleAPI.RoleFields.S_CST_ROLENAME + " FROM " + RoleAPI.RoleFields.S_CST_TABLENAME + " roleT, " + UserAPI.UserRolesFields.S_CST_TABLENAME + " usrrole " + " WHERE " + "usrrole." + UserAPI.UserRolesFields.S_CST_USERKEY + "=? AND " + "roleT." + RoleAPI.RoleFields.S_CST_DKEY + " = " + "usrrole." + UserAPI.UserRolesFields.S_CST_ROLEKEY + " AND " + "usrrole." + UserAPI.UserRolesFields.S_CST_PERM + "=? AND (usrrole.ACTIVE = 'true' OR roleT.name = 'Admin' OR roleT.name = 'Public')";
            sQryRoles = " SELECT " + "usrrole." + UserAPI.UserRolesFields.S_CST_ROLEKEY + ", roleT." + RoleAPI.RoleFields.S_CST_ROLENAME + " FROM " + RoleAPI.RoleFields.S_CST_TABLENAME + " roleT, " + UserAPI.UserRolesFields.S_CST_TABLENAME + " usrrole " + " WHERE " + "usrrole." + UserAPI.UserRolesFields.S_CST_USERKEY + "=? AND " + "roleT." + RoleAPI.RoleFields.S_CST_DKEY + " = " + "usrrole." + UserAPI.UserRolesFields.S_CST_ROLEKEY + " AND " + "usrrole." + UserAPI.UserRolesFields.S_CST_PERM + "=?";
            rsRoles = null;
            try {
                dbCnx = initCnx();
                rsRoles = dbCnx.execQueryPrepareStatement(RoleAPI.RoleFields.S_CST_TABLENAME, sQryRoles, vFields);
                if (rsRoles != null) {
                    while (rsRoles.next()) {
                        objRole = new RoleAPI(rsRoles.getLong(UserAPI.UserRolesFields.S_CST_ROLEKEY));
                        if (objRole.isValid()) {
                            vectReturn.add(objRole);
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rsRoles);
                closeCnx(dbCnx);
            }
            this.theUser.roleKeys = vectReturn;
        }
        return this.theUser.roleKeys;
    }

    private TreeMap<String, MenuAPI> getRolesMenus() {
        TreeMap<String, MenuAPI> hshRolesMenus = new TreeMap<String, MenuAPI>();
        Vector<RoleAPI> vectRoles = getRoles();
        for (int i = 0; i < vectRoles.size(); i++) {
            RoleAPI objRole = vectRoles.get(i);
            Vector<MenuAPI> vectMenus = objRole.getMenus();
            for (int j = 0; j < vectMenus.size(); j++) {
                MenuAPI objMenu = vectMenus.get(j);
                if (!hshRolesMenus.containsKey(String.valueOf(objMenu.getMenu().getMenuName()))) {
                    hshRolesMenus.put(String.valueOf(objMenu.getMenu().getMenuName()), objMenu);
                }
            }
        }
        return hshRolesMenus;
    }

    /**
     * Get User tables rights
     *
     * @return array of tables
     */
    public RoleAPI.TableRight[] getTableRights() {
        Vector<RoleAPI.TableRight> vectReturn = new Vector<RoleAPI.TableRight>();
        TreeMap<String, RoleAPI.TableRight> hshTBRight = new TreeMap<String, RoleAPI.TableRight>();
        Vector<RoleAPI> vectRoles = getRoles();
        for (int i = 0; i < vectRoles.size(); i++) {
            RoleAPI objRole = vectRoles.get(i);
            Vector<RoleAPI.TableRight> vectTBRights = objRole.getTablesRights();
            for (int j = 0; j < vectTBRights.size(); j++) {
                RoleAPI.TableRight obTBRight = vectTBRights.get(j);
                if (!hshTBRight.containsKey(obTBRight.getObjTable().getTable().getDBName() + "." + obTBRight.getObjTable().getTable().getTableName())) {
                    hshTBRight.put(obTBRight.getObjTable().getTable().getDBName() + "." + obTBRight.getObjTable().getTable().getTableName(),
                                   obTBRight);
                }
            }
        }
        Iterator<String> iterator = hshTBRight.keySet().iterator();
        while (iterator.hasNext()) {
            String sKey = iterator.next();
            vectReturn.add(hshTBRight.get(sKey));
        }

        return vectReturn.toArray(new RoleAPI.TableRight[vectReturn.size()]);
    }

    /**
     * Obtenir la liste des menus
     *
     * @return Vector des menus
     * @see MenuAPI
     */
    public Vector<MenuAPI> getMenus() {
        Vector<MenuAPI> vectReturn;
        String sQryMenus;
        ResultSet rsMenus;
        DBUtil dbCnx;

        dbCnx = null;
        vectReturn = new Vector<MenuAPI>();

        TreeMap<String, MenuAPI> hshRolesMenus = getRolesMenus();

        sQryMenus = getRestrictMenusQuery();
        rsMenus = null;
        try {
            dbCnx = initCnx();
            rsMenus = dbCnx.execQueryPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, sQryMenus, new ArrayList<Field>());
            if (rsMenus != null) {
                while (rsMenus.next()) {
                    String sMenuName = rsMenus.getString(MenuAPI.MenuFields.S_CST_MENUNAME);
                    if (hshRolesMenus.containsKey(sMenuName)) {
                        hshRolesMenus.remove(sMenuName);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsMenus);
            closeCnx(dbCnx);
        }
        Iterator<String> iterator = hshRolesMenus.keySet().iterator();
        while (iterator.hasNext()) {
            String sKey = iterator.next();
            vectReturn.add(hshRolesMenus.get(sKey));
        }
        return vectReturn;
    }

    private String getRestrictMenusQuery() {
        String sQryMenus;
        sQryMenus = " SELECT usermenu." + UserAPI.UserMenusFields.S_CST_MENUKEY + ", menu." + MenuAPI.MenuFields.S_CST_MENUNAME + " FROM " + UserAPI.UserMenusFields.S_CST_TABLENAME + " usermenu" + " , " + MenuAPI.MenuFields.S_CST_TABLENAME + " menu" + " WHERE " + "usermenu." + UserAPI.UserMenusFields.S_CST_USERKEY + " = " + String.valueOf(theUser.lUserID) + " AND " + "usermenu." + UserAPI.UserMenusFields.S_CST_MENUKEY + " = " + "menu." + MenuAPI.MenuFields.S_CST_DKEY + " AND " + "usermenu." + UserAPI.UserMenusFields.S_CST_PERM + " = '" + ToolsAPI.FieldsValues.S_CST_PERMNO + "'";
        sQryMenus += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + ESASQL.SQLSyntax.CST_ASC;
        return sQryMenus;

    }

    /**
     * Obtenir la liste des menus enlev�s
     *
     * @return Vector des menus
     * @see MenuAPI
     */
    public Vector<MenuAPI> getRestrictMenus() {
        Vector<MenuAPI> vectReturn;
        String sQryMenus;
        ResultSet rsMenus;
        MenuAPI objMenu;
        DBUtil dbCnx;

        dbCnx = null;
        vectReturn = new Vector<MenuAPI>();
        sQryMenus = getRestrictMenusQuery();
        rsMenus = null;
        try {
            dbCnx = initCnx();
            rsMenus = dbCnx.execQueryPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, sQryMenus, new ArrayList<Field>());
            if (rsMenus != null) {
                while (rsMenus.next()) {
                    objMenu = new MenuAPI(rsMenus.getLong(UserAPI.UserMenusFields.S_CST_MENUKEY));
                    if (objMenu.isValid()) {
                        vectReturn.add(objMenu);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsMenus);
            closeCnx(dbCnx);
        }
        return vectReturn;
    }

    public Vector<Long> getRestrictMenusId() {
    	
    	Vector<Long> userMenus = theUser.getCtsUserMenus();
    	if(userMenus == null)
    	{
    		Vector<Long> vectReturn;
            String sQryMenus;
            ResultSet rsMenus;
            MenuAPI objMenu;
            DBUtil dbCnx;

            dbCnx = null;
            vectReturn = new Vector<Long>();
            sQryMenus = getRestrictMenusQuery();
            rsMenus = null;
            try {
                dbCnx = initCnx();
                rsMenus = dbCnx.execQueryPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, sQryMenus, new ArrayList<Field>());
                if (rsMenus != null) {
                    while (rsMenus.next()) {
                            vectReturn.add(rsMenus.getLong(UserAPI.UserMenusFields.S_CST_MENUKEY));
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rsMenus);
                closeCnx(dbCnx);
            }
            
            userMenus = vectReturn;
		    this.theUser.setCtsUserMenus(userMenus);
		    
		    synchronized (frequencyUser) {
                frequencyUser.put(theUser.sUserCode, theUser);
            }
    	}
        
        return userMenus;
    }
    
    /**
     * Supprimer les liens Utilisateur/Filtres
     *
     * @return true/false
     * @throws Exception 
     */
    public boolean removeUserFilters() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(ToolsAPI.FilterFields.S_CST_FILTER_USERCODE, theUser.getUserCode()));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount(dbCnx, ToolsAPI.FilterFields.S_CST_CSFILTER, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(ToolsAPI.FilterFields.S_CST_CSFILTER, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer les liens entre utilisateur et CSPERM
     *
     * @return true/false
     */
    public boolean removeUserPerms() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        try {
            dbCnx = initCnx();
            List<Field> whereFields = new ArrayList<Field>();
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTORTYPE, "user"));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTOR, theUser.getUserCode()));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_URI, DBUtil.CMPOP_LIKE, "esdb://" + clsStaticData.strSecurityDB + "/" + UserAPI.UserBasketsFields.S_CST_TABLENAME + "/%"));
            if (SqlTool.selectCount(dbCnx, ToolsAPI.PermFields.S_CST_CSPERM, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(ToolsAPI.PermFields.S_CST_CSPERM, whereFields);
            }
            
            whereFields.clear();
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTORTYPE, "user"));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTOR, theUser.getUserCode()));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_URI, DBUtil.CMPOP_LIKE, "esdb://" + clsStaticData.strSecurityDB + "/" + UserAPI.UserPortletsFields.S_CST_TABLENAME + "/%"));
            if (SqlTool.selectCount(dbCnx,ToolsAPI.PermFields.S_CST_CSPERM, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(ToolsAPI.PermFields.S_CST_CSPERM, whereFields);
            }
            
            whereFields.clear();
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTORTYPE, "user"));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_ACTOR, theUser.getUserCode()));
            whereFields.add(new Field(ToolsAPI.PermFields.S_CST_PE_URI, DBUtil.CMPOP_LIKE, "esdb://" + clsStaticData.strSecurityDB + "/" + UserAPI.UserFields.S_CST_TABLENAME + "/" + String.valueOf(theUser.getUserID())));
            if (SqlTool.selectCount( dbCnx, ToolsAPI.PermFields.S_CST_CSPERM, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(ToolsAPI.PermFields.S_CST_CSPERM, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer les liens Utilisateur/Portlets
     *
     * @return true/false
     */
    public boolean removeUserPortlets() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserPortletsFields.S_CST_USERCODE, theUser.getUserCode()));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount( dbCnx, UserAPI.UserPortletsFields.S_CST_TABLENAME, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(UserAPI.UserPortletsFields.S_CST_TABLENAME, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer les liens Utilisateur/Baskets
     *
     * @return true/false
     */
    public boolean removeUserBaskets() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserBasketsFields.S_CST_USERCODE, theUser.getUserCode()));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount( dbCnx, UserAPI.UserBasketsFields.S_CST_TABLENAME, whereFields) > 0) {
                dbCnx.execDeletePrepareStatement(UserAPI.UserBasketsFields.S_CST_TABLENAME, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer un lien Utilisateur/Corbeille
     *
     * @param sBasketName
     *            Nom de la corbeille
     * @return Nombre de suppressions
     */
    public int removeBasket(String sBasketName) {
        int iReturn;
        DBUtil dbCnx;

        dbCnx = null;
        iReturn = 0;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserBasketsFields.S_CST_USERCODE, theUser.getUserCode()));
        whereFields.add(new Field(UserAPI.UserBasketsFields.S_CST_BASKETNAME, sBasketName));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount(dbCnx, UserAPI.UserBasketsFields.S_CST_TABLENAME, whereFields) > 0) {
                iReturn = dbCnx.execDeletePrepareStatement(UserAPI.UserBasketsFields.S_CST_TABLENAME, whereFields);
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return iReturn;
    }

    /**
     * Supprimer le lien Utilisateur/Menus
     *
     * @param objMenu
     *            Menu
     * @return true/false
     * @see MenuAPI
     */
    public boolean removeMenu(MenuAPI objMenu) {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserMenusFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
        whereFields.add(new Field(UserAPI.UserMenusFields.S_CST_MENUKEY, objMenu.getMenu().getMenuID(), Types.BIGINT));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount(dbCnx, UserAPI.UserMenusFields.S_CST_TABLENAME, whereFields) >0) {
                dbCnx.execDeletePrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, whereFields);
            }
            bReturn = true;
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer les liens Utilisateur/Menus
     *
     * @return true/false
     */
    public boolean removeUserMenus() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserMenusFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount(dbCnx, UserAPI.UserMenusFields.S_CST_TABLENAME, whereFields) >0) {
                dbCnx.execDeletePrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        return bReturn;
    }

    /**
     * Supprimer les liens Utilisateur/R�les
     *
     * @return true/false
     */
    public boolean removeUserRoles() throws Exception {
        boolean bReturn;
        DBUtil dbCnx;

        dbCnx = null;
        bReturn = false;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
        try {
            dbCnx = initCnx();
            if (SqlTool.selectCount(dbCnx, UserAPI.UserRolesFields.S_CST_TABLENAME, whereFields) >0) {
                dbCnx.execDeletePrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, whereFields);
            }
            bReturn = true;
        }
        finally {
            closeCnx(dbCnx);
        }
        Vector<RoleAPI> vectRoles = getRoles();
        for (int i = 0; i < vectRoles.size(); i++) {
            RoleAPI objRole = vectRoles.get(i);
            objRole.clearUsersCache();
        }
        clearRolesCache();
        
        return bReturn;
    }

    /**
     * L'utilisateur a-t-il le r�le
     *
     * @param objRole
     *            Objet R�le
     * @return true/false
     * @throws ESException
     */
    public boolean hasRole(RoleAPI objRole) throws ESException {
        boolean bReturn;
        bReturn = false;
        if (objRole.isValid()) {
            ResultSet rsUserRole;
            DBUtil dbCnx;
            dbCnx = null;
            rsUserRole = null;
            List<Field> vFieldsRS = new ArrayList<>();
            vFieldsRS.add(new Field(UserAPI.UserRolesFields.S_CST_PERM));
            List<Field> vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            vFieldsWhere.add(new Field(UserAPI.UserRolesFields.S_CST_ROLEKEY, objRole.getRole().getRoleID(), Types.BIGINT));
            try {
                dbCnx = initCnx();
                rsUserRole = dbCnx.execQueryPrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, vFieldsRS, vFieldsWhere);
                if (rsUserRole != null) {
                    if (rsUserRole.next()) {
                        String sPermValue;
                        sPermValue = rsUserRole.getString(UserAPI.UserRolesFields.S_CST_PERM);
                        if (sPermValue.equals(ToolsAPI.FieldsValues.S_CST_PERMYES)) {
                            bReturn = true;
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rsUserRole);
                closeCnx(dbCnx);
            }
        }
        else {
            throw new ESException(
                    "RoleDoesNotExist",
                    new String[] { objRole.getRole().getRoleName() });
        }
        return bReturn;
    }

    /**
     * L'utilisateur a-t-il le menu
     *
     * @param objMenu
     *            Objet Menu
     * @return true/false
     * @throws ESException
     */
    public boolean hasMenu(MenuAPI objMenu) throws ESException {
        boolean bReturn;
        bReturn = false;
        if (objMenu.isValid()) {
            ResultSet rsUserMenu;
            DBUtil dbCnx;
            dbCnx = null;
            rsUserMenu = null;
            List<Field> vFieldsRS = new ArrayList<>();
            vFieldsRS.add(new Field(UserAPI.UserMenusFields.S_CST_PERM));
            List<Field> vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(UserAPI.UserMenusFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            vFieldsWhere.add(new Field(UserAPI.UserMenusFields.S_CST_MENUKEY, objMenu.getMenu().getMenuID(), Types.BIGINT));
            try {
                dbCnx = initCnx();
                rsUserMenu = dbCnx.execQueryPrepareStatement(UserAPI.UserMenusFields.S_CST_TABLENAME, vFieldsRS, vFieldsWhere);
                if (rsUserMenu != null) {
                    if (rsUserMenu.next()) {
                        String sPermValue;
                        sPermValue = rsUserMenu.getString(UserAPI.UserMenusFields.S_CST_PERM);
                        if (sPermValue.equals(ToolsAPI.FieldsValues.S_CST_PERMYES)) {
                            bReturn = true;
                        }
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                DBUtil.closeRS(rsUserMenu);
                closeCnx(dbCnx);
            }
        }
        else {
            throw new ESException(
                    "MenuDoesNotExist",
                    new String[] { objMenu.getMenu().getMenuName() });
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Utilisateur/R�le
     *
     * @param objRole
     *            Obj Role
     * @return true/false
     * @throws ESException
     */
    public boolean removeRole(RoleAPI objRole) throws ESException {
        boolean bReturn;
        bReturn = false;
        if (objRole.isValid()) {
            DBUtil dbCnx;

            // Clear eventual service error if this role had too many users
            CoreService.clearMaxUsersPerRoleRestraint( objRole.getRole().getRoleName() );
            
            dbCnx = null;
            List<Field> whereFields = new ArrayList<Field>();
            whereFields.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            whereFields.add(new Field(UserAPI.UserRolesFields.S_CST_ROLEKEY, objRole.getRole().getRoleID(), Types.BIGINT));
            try {
                dbCnx = initCnx();
                dbCnx.execDeletePrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, whereFields);
                bReturn = true;
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            finally {
                closeCnx(dbCnx);
            }
            objRole.clearUsersCache();
            clearRolesCache();
            
            // Check if there is still too many users for the role
            CoreService.checkMaxUsersPerRoleRestraint( objRole.getRole().getRoleName() );
        }
        else {
            throw new ESException("RoleDoesNotExist", new String[] { objRole.getRole().getRoleName() });
        }
        return bReturn;
    }

    /**
     * Supprimer le lien Utilisateur/Filtre
     *
     * @param sFilterName
     *            Nom du filtre
     * @return Nombre de suppressions
     */
    public int removeFilter(String sFilterName) {
        int iReturn;
        DBUtil dbCnx;

        dbCnx = null;
        iReturn = 0;
        List<Field> whereFields = new ArrayList<Field>();
        whereFields.add(new Field(ToolsAPI.FilterFields.S_CST_FILTER_USERCODE, theUser.getUserCode()));
        whereFields.add(new Field(ToolsAPI.FilterFields.S_CST_FILTERNAME, sFilterName));
        try {
            dbCnx = initCnx();
            iReturn = dbCnx.execDeletePrepareStatement(ToolsAPI.FilterFields.S_CST_CSFILTER, whereFields);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            closeCnx(dbCnx);
        }
        return iReturn;
    }

    @Override
    public int hashCode() {
    	//
    	return super.hashCode();
    }
    /* (non-Javadoc)
     * @see java.lang.Object#equals(java.lang.Object)
     */
    public boolean equals(Object obj) {
        boolean result;

        UserAPI user = (UserAPI) obj;
        if (user == null) {
            result = false;
        }
        else {
            String thisUsercode = getUser().getUserCode();
            String objUsercode = user.getUser().getUserCode();

            if (userCaseSensitive) {
                result = thisUsercode.equals( objUsercode );
            }
            else {
                result = thisUsercode.equalsIgnoreCase( objUsercode );
            }
        }

        return result;
    }

    /**
     * Get the roles, apps and tables of a user in a xml format
     *
     * @return jDom Element containing roles, apps and tables of a user
     */
    public Element getRoleNames() {
        DBUtil db = null;
        ResultSet rsRole, rsApp, rsTable;
        Element elRoles = new Element(_sCstRoles);
        Element elRole = new Element(_sCstRole);
        Element elApps = new Element(_sCstApps);
        Element elApp = new Element(_sCstApp);
        Element elTables = new Element(_sCstTables);
        Element elTable = new Element(_sCstTable);
        int i, j;
        try {

            db = new DBUtil();
            String sql = "select r.NAME,r.DKEY,r.DESCRIPTION from CSROLE r,CSUSERROLES c where r.Dkey=c.ROLEKEY and USERKEY=?";
            List<Field> vFields = new ArrayList<Field>();
            vFields.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            rsRole = db.execQueryPrepareStatement(RoleAPI.RoleFields.S_CST_TABLENAME, sql, vFields);
            i = 0;
            while (rsRole.next()) {
                i++;
                elRole = new Element(_sCstRole);
                elRole.setAttribute("name", rsRole.getString("NAME"));
                elRole.setAttribute("key", rsRole.getString("DKEY"));
                elRole.setAttribute("desc", rsRole.getString("DESCRIPTION"));
                // add the applications of the roles
                elApps = new Element(_sCstApps);
                sql = "select  A.APPNAME,a.DKEY,a.APPDESC from CSAPPS A,CSROLEAPPS RA where A.DKEY=RA.APPKEY AND RA.ROLEKEY=?";
                List<Field> vFieldsApp = new ArrayList<Field>();
                vFieldsApp.add(new Field(RoleAPI.RoleAppsFields.S_CST_ROLEKEY, rsRole.getString("DKEY"), Types.BIGINT));
                rsApp = db.execQueryPrepareStatement(AppAPI.AppFields.S_CST_TABLENAME, sql, vFieldsApp);
                j = 0;
                while (rsApp.next()) {
                    j++;
                    elApp = new Element(_sCstApp);
                    elApp.addContent(rsApp.getString("APPNAME"));
                    elApp.setAttribute("key", rsApp.getString("DKEY"));
                    elApp.setAttribute("desc", rsApp.getString("APPDESC"));
                    elApps.addContent(elApp);
                }
                elApps.setAttribute("count", String.valueOf(j));

                elRole.addContent(elApps);
                // add the Tables of the roles
                elTables = new Element(_sCstTables);
                sql = "select  A.TABLENAME,A.DKEY,A.DESCRIPTION from CSTABLES A,CSROLETABLES RA where A.DKEY=RA.TABLEKEY AND RA.ROLEKEY=?";
                List<Field> vFieldsTable = new ArrayList<Field>();
                vFieldsTable.add(new Field(RoleAPI.RoleTablesFields.S_CST_ROLEKEY, rsRole.getString("DKEY"), Types.BIGINT));
                rsTable = db.execQueryPrepareStatement(TableAPI.TableFields.S_CST_TABLENAME, sql, vFieldsTable);
                j = 0;
                while (rsTable.next()) {
                    j++;
                    elTable = new Element(_sCstTable);
                    elTable.addContent(rsTable.getString("TABLENAME"));
                    elTable.setAttribute("key", rsTable.getString("DKEY"));
                    elTable.setAttribute("desc", rsTable.getString("DESCRIPTION"));
                    elTables.addContent(elTable);
                }
                elTables.setAttribute("count", String.valueOf(j));
                elRole.addContent(elTables);

                elRoles.addContent(elRole);
            }
            elRoles.setAttribute("count", String.valueOf(i));
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            return null;
        }

        finally {
            db.close();
        }
        return elRoles;

    }

    /**
     * Get the names of all applications that the user have right to access
     *
     * @return jDom Element containing all the names of the applications that the user have right to
     *         access
     */
    public Element getAppNames() {
        DBUtil db = null;
        Element element = new Element(_sCstApps);
        Element element2 = new Element(_sCstApp);
        try {

            db = new DBUtil();
            String sql = "select distinct A.APPNAME from CSAPPS A,CSUSERROLES R,CSROLEAPPS RA where A.DKEY=RA.APPKEY AND RA.ROLEKEY=R.ROLEKEY and R.USERKEY=?";
            List<Field> vFields = new ArrayList<Field>();
            vFields.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            ResultSet rs = db.execQueryPrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, sql, vFields);

            while (rs.next()) {
                element2 = new Element(_sCstApp);
                element2.addContent(rs.getString("APPNAME"));
                element.addContent(element2);
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            return null;
        }

        finally {
            db.close();
        }
        return element;

    }

    /**
     * Get the names of all tables that the user have right to access
     *
     * @return jDom Element containing all the names of the tables that the user have right to
     *         access
     */
    public Element getTablesNames() {
        DBUtil db = null;
        Element element = new Element(_sCstTables);
        Element element2 = new Element(_sCstTable);
        try {
            db = new DBUtil();
            String sql = "select distinct A.TABLENAME from CSTABLES A,CSUSERROLES R,CSROLETABLES RA where A.DKEY=RA.TABLEKEY AND RA.ROLEKEY=R.ROLEKEY and R.USERKEY=?";
            List<Field> vFields = new ArrayList<Field>();
            vFields.add(new Field(UserAPI.UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            ResultSet rs = db.execQueryPrepareStatement(UserAPI.UserRolesFields.S_CST_TABLENAME, sql, vFields);

            while (rs.next()) {
                element2 = new Element(_sCstTable);
                element2.addContent(rs.getString("TABLENAME"));
                element.addContent(element2);
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            return null;
        }
        finally {
            db.close();
        }
        return element;
    }



    /**
     * Get user categories
     *
     * @return Vector of categories code (ID)
     */
    public Vector<Tag> getCategories() {
      return new TagAPI().getCategoriesByUser(this);
    }

    /**
     * Get user applications
     *
     * @param bTop
     *            In top menu or not
     * @return Array of applications
     */
    public AppAPI[] getMyApps(boolean bTop) {
        Vector<AppAPI> vectReturn = new Vector<AppAPI>();
        String sQuery;
        List<Field> vFields = new ArrayList<Field>();
        
        if (clsStaticData.isAdmin(this.theUser.sUserCode)) {
            sQuery = ESASQL.SQLSyntax.CST_SELECT + " " + ESASQL.SQLSyntax.CST_DISTINCT + " app." + AppFields.S_CST_DKEY + ", app." + AppFields.S_CST_APP_NAME + " " + ESASQL.SQLSyntax.CST_FROM + " " + AppFields.S_CST_TABLENAME + " app";
            if (bTop) {
                sQuery += ", " + MenuAPI.MenuFields.S_CST_TABLENAME + " menu";
            }
            if (bTop) {
                sQuery += " " + ESASQL.SQLSyntax.CST_WHERE + " (app." + AppFields.S_CST_APPMENUNAME + " = menu." + MenuAPI.MenuFields.S_CST_MENUNAME + " " + ESASQL.SQLSyntax.CST_AND + " menu." + MenuAPI.MenuFields.S_CST_MENUPARENTMENU + " = ?)" + " " + ESASQL.SQLSyntax.CST_OR + " app." + AppFields.S_CST_APP_NAME + " = ?";
                vFields.add(new Field(MenuAPI.MenuFields.S_CST_MENUPARENTMENU, "top", Types.VARCHAR));
                vFields.add(new Field(AppFields.S_CST_APP_NAME, "Admin", Types.VARCHAR));
            }
            sQuery += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + ESASQL.SQLSyntax.CST_ASC;

        }
        else {
            sQuery = ESASQL.SQLSyntax.CST_SELECT + " " + ESASQL.SQLSyntax.CST_DISTINCT + " app." + AppFields.S_CST_DKEY + ", app." + AppFields.S_CST_APP_NAME + " " + ESASQL.SQLSyntax.CST_FROM + " " + AppFields.S_CST_TABLENAME + " app" + ", " + UserRolesFields.S_CST_TABLENAME + " usrrole" + ", " + RoleAPI.RoleAppsFields.S_CST_TABLENAME + " roleapp";
            if (bTop) {
                sQuery += ", " + MenuAPI.MenuFields.S_CST_TABLENAME + " menu";
            }
            sQuery += " " + ESASQL.SQLSyntax.CST_WHERE + " app." + AppFields.S_CST_DKEY + " = roleapp." + RoleAPI.RoleAppsFields.S_CST_APPKEY + " " + ESASQL.SQLSyntax.CST_AND + " roleapp." + RoleAPI.RoleAppsFields.S_CST_ROLEKEY + " = usrrole." + UserRolesFields.S_CST_ROLEKEY + " " + ESASQL.SQLSyntax.CST_AND + " usrrole." + UserRolesFields.S_CST_USERKEY + " = ?";
            vFields.add(new Field(UserRolesFields.S_CST_USERKEY, theUser.lUserID, Types.BIGINT));
            if (bTop) {
                sQuery += " " + ESASQL.SQLSyntax.CST_AND + " ((app." + AppFields.S_CST_APPMENUNAME + " = menu." + MenuAPI.MenuFields.S_CST_MENUNAME + " " + ESASQL.SQLSyntax.CST_AND + " menu." + MenuAPI.MenuFields.S_CST_MENUPARENTMENU + " = ?)" + " " + ESASQL.SQLSyntax.CST_OR + " (app." + AppFields.S_CST_APP_NAME + " = ?))";
                vFields.add(new Field(MenuAPI.MenuFields.S_CST_MENUPARENTMENU, "top", Types.VARCHAR));
                vFields.add(new Field(AppFields.S_CST_APP_NAME, "Admin", Types.VARCHAR));
            }
            sQuery += " " + ESASQL.SQLSyntax.CST_ORDERBY + " 2 " + ESASQL.SQLSyntax.CST_ASC;
        }
        DBUtil dbCnx;
        ResultSet rsQry;
        vectReturn = new Vector<AppAPI>();
        dbCnx = null;
        rsQry = null;
        try {
            dbCnx = initCnx();
            rsQry = dbCnx.execQueryPrepareStatement(AppFields.S_CST_TABLENAME, sQuery,vFields);
            if (rsQry != null) {
                AppAPI objApp;
                while (rsQry.next()) {
                    objApp = new AppAPI(rsQry.getLong(AppAPI.AppFields.S_CST_DKEY));
                    if (objApp.isValid()) {
                        vectReturn.add(objApp);
                    }
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            DBUtil.closeRS(rsQry);
            closeCnx(dbCnx);
        }

        return vectReturn.toArray(new AppAPI[vectReturn.size()]);
    }

    /**
     * Mettre � jour la description de la table pour faire appara�tre les droits
     *
     * @param eltDom
     *            Element DOM de description de la table
     * @param sLabelRight
     *            Libell� du droit
     * @param bRightValue
     *            Valeur du droit
     */
    private void addTableRight(Element eltDom, String sLabelRight, Boolean bRightValue) {
        eltDom.setAttribute(sLabelRight, ToolsAPI.FieldsValues.getPerm(bRightValue.booleanValue()));
    }

    public Element toJDOMReport() {
        Element eltReturn = getJDOM();
        // APPLICATIONS
        AppAPI[] arrayApps = getMyApps(false);
        Element eltApps = new Element(CoreMng.Params._sCstAppsCategory);
        for (int i = 0; i < arrayApps.length; i++) {
            eltApps.addContent(arrayApps[i].getJDOM());
        }
        eltReturn.addContent(eltApps);

        // ROLES
        Vector<RoleAPI> vectRoles = getRoles();
        RoleAPI objRole;
        Element eltRoles = new Element(CoreMng.Params._sCstRolesCategory);
        for (int i = 0; i < vectRoles.size(); i++) {
            objRole = vectRoles.get(i);
            Element eltRole = objRole.getJDOM();
            eltRoles.addContent(eltRole);
        }
        eltReturn.addContent(eltRoles);

        // TABLES
        RoleAPI.TableRight[] arrayTBRight = getTableRights();
        Element eltTables = new Element(CoreMng.Params._sCstTablesCategory);
        for (int i = 0; i < arrayTBRight.length; i++) {

            Element eltTableRight = arrayTBRight[i].getObjTable().getJDOM();
            addTableRight(eltTableRight,
                          RoleAPI.RoleTablesFields.S_CST_QUERYPERM,
                          arrayTBRight[i].getRightQuery());
            addTableRight(eltTableRight,
                          RoleAPI.RoleTablesFields.S_CST_UPDATEPERM,
                          arrayTBRight[i].getRightUpdate());
            addTableRight(eltTableRight,
                          RoleAPI.RoleTablesFields.S_CST_DELETEPERM,
                          arrayTBRight[i].getRightDelete());
            addTableRight(eltTableRight,
                          RoleAPI.RoleTablesFields.S_CST_INSERTPERM,
                          arrayTBRight[i].getRightInsert());

            eltTables.addContent(eltTableRight);
        }
        eltReturn.addContent(eltTables);

        // MENUS
        Vector<MenuAPI> vectMenus = getMenus();
        MenuAPI objMenu;
        Element eltMenus = new Element(CoreMng.Params._sCstMenusCategory);
        for (int j = 0; j < vectMenus.size(); j++) {
            objMenu = vectMenus.get(j);
            eltMenus.addContent(objMenu.getJDOM());
        }
        eltReturn.addContent(eltMenus);
        // RESTRICTED MENUS
        Vector<MenuAPI> vectRMenus = getRestrictMenus();
        Element eltRMenus = new Element("RestrictedMenus");
        for (int j = 0; j < vectRMenus.size(); j++) {
            objMenu = vectRMenus.get(j);
            eltRMenus.addContent(objMenu.getJDOM());
        }
        eltReturn.addContent(eltRMenus);

        return eltReturn;
    }
    public String getAvatar() throws Exception {
        String avatarURL = null;

        ESDocAPI doc = getDocAvatar();
        if (doc != null) {
            avatarURL = doc.getFileName(ESDoc.FILENAMETYPE_GETDOCS);
        }
        return avatarURL;
    }

    private ESDocRecordAPI getDocRecord() throws Exception {
        long userkey = getUser().getUserID();
        return new ESDocRecordAPI(clsStaticData.dPortalDBName, UserAPI.UserFields.S_CST_TABLENAME, Long.toString(userkey));
    }

    private ESDocAPI getDocAvatar() throws Exception {
        ESDocAPI avatardoc = null;

        ESDocAPI[] docs = es.cls.doc.ESDocAPI.fromRecord(getDocRecord(), ESDocAPI.RIGHT_VIEW, null);
        for (ESDocAPI doc : docs) {
            String description = doc.getDescription();
            if (description != null && description.equals(AVATAR)) {
                avatardoc = doc;
            }
        }
        return avatardoc;
    }

    public void setAvatar(File file) throws Exception {
        ESDocParams docParams = new ESDocParams(file);
        docParams.setDescription(AVATAR);

        ESDocAPI doc = getDocAvatar();
        if (doc != null) {
            doc.addRevision(docParams);
        } 
        else {
            getDocRecord().attachDoc(docParams);
        }

    }

    public void setFirstConnexion(boolean firstConnexion) {
		if (firstConnexion){
            prepareUpdateUser(UserFields.S_CST_USER_HOMEPAGE, "confPassword"); // "confPassword" 0 in HOMEPAGE
			 doUpdateUser();
		}
		else {
            prepareUpdateUser(UserFields.S_CST_USER_HOMEPAGE, "home"); // "home" 1 in HOMEPAGE
			doUpdateUser();
		}
    }
}
