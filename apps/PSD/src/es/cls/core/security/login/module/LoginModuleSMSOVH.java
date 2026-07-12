package es.cls.core.security.login.module;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.Principal;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

import javax.security.auth.login.FailedLoginException;

import es.cls.core.clsStaticData;
import es.cls.core.security.login.LoginGlobals;
import es.cls.core.security.login.PrincipalUserCode;
import es.cls.core.security.login.credential.SubjectPrivateSessionAttrs;
import es.cls.core.security.login.credential.SubjectPublicSessionAttrs;
import es.cls.core.tools.HashMapES;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.sms.SmsService;


/**
 *  This class should not try to authenticate because it is called after
 *  an authentication has been done (external during "Single Sign On")<br>
 *  For example to enable "Single Sign On" with the Tomcat application
 *  server, open the conf/server.xml file and remove the comment around
 *  the "Valve" tag containing:<br>
 *  "authenticator.SingleSignOn".<br>
 *  To have the Application server to ask and authenticate a login/password,
 *  you can add these lines to the web.xml file so a dialog bax will ask
 *  for login information:<br>
 *         <login-config><br>
 *               <auth-method>BASIC</auth-method><br>
 *               <realm-name>Tomcat Manager Application</realm-name><br>
 *         </login-config>
 *
 *  <br/>$Revision: 1.4 $
 *  <br/>$Date: 2015/09/01 14:50:19 $
 */
public class LoginModuleSMSOVH extends LoginModuleImpl implements AuthProvider {

    private String xSMSURL;
    private String xSMSAccount;
    private String xSMSLogin;
    private String xSMSPassword;
    private String xSMSFrom;
    private String xSMSToNumberAttr;
    private String xSMSMessage;
    private long   xSMSValiditySeconds;


    /* (non-Javadoc)
     * @see es.cls.core.security.login.module.LoginModuleImpl#authenticate(java.lang.String, java.lang.String, java.lang.String, java.util.Map)
     */
    @Override
    public void authenticate( String authUsercode, String authCode, String authPassword, HashMapES<String, Object> options ) throws Exception {

        xSMSURL = verifyparam( options, "SMSURL", false );
        xSMSAccount = verifyparam( options, "SMSAccount", true );
        xSMSLogin = verifyparam( options, "SMSLogin", true );
        xSMSPassword = verifyparam( options, "SMSPassword", true );
        xSMSFrom = verifyparam( options, "SMSFrom", true );
        xSMSToNumberAttr = verifyparam( options, "SMSToNumberAttr", false );
        xSMSMessage = verifyparam( options, "SMSMessage", false );
        xSMSValiditySeconds = Long.parseLong( verifyparam( options, "SMSValiditySeconds", false ) );

        clsStaticData.tra.debug( String.format( "=== %s phase 1 OK for user %s", this.getClass().getName(), authUsercode ) );
        setAllowProviderFailure( true );
    }

    private String verifyparam( HashMapES<String, Object> options, String param, boolean encode ) throws FailedLoginException, UnsupportedEncodingException {
        String result;

        result = options.getString( param, "" );
        if (param.length() == 0) {
            throw new FailedLoginException( "Bad login parameter for param " + param );
        }
        if (encode) {
            result = URLEncoder.encode( result, "UTF-8" );
        }

        return result;
    }



    /* (non-Javadoc)
     * @see es.cls.core.security.login.module.LoginModuleImpl#getSessionAttrs(java.lang.String, java.lang.String, java.lang.String, es.cls.core.security.login.credential.SubjectPublicSessionAttrs, es.cls.core.security.login.credential.SubjectPrivateSessionAttrs)
     */
    @Override
    public void getSessionAttrs( String eversuiteUsercode, String paramNotUsed, String authPassword, SubjectPublicSessionAttrs publicSessionAttrs, SubjectPrivateSessionAttrs privateSessionAttrs ) throws Exception {

        // This method is called after previous loginmodules have been called OK
        // So now can
        // - read user's attributes set by previous loginmodule (
        // - generate a new code and send it via SMS

        try {
            // User's phone number
            String userphone = (String) publicSessionAttrs.getSessionAttr( xSMSToNumberAttr );
            if (userphone == null || userphone.length() == 0) {
                throw new FailedLoginException( "No phone number for user " + eversuiteUsercode );
            }

            // Generate new code to send with SMS
            SecureRandom rnd = new SecureRandom();
            rnd.setSeed( System.currentTimeMillis() );
            String authcode = "" + (100000 + rnd.nextInt( 900000 ));

//            // Message translation
//            String message = clsStaticData.getDico().translate( xSMSMessage, CurrentESSession.getPreferedUserLanguage() );
//            message = URLEncoder.encode( message, "UTF-8" ) + "%0d" + authcode;
//
//            // Build SMS url
//            StringBuilder sb = new StringBuilder( xSMSURL );
//            sb.append( "account=" ).append( xSMSAccount ).append( '&' );
//            sb.append( "login=" ).append( xSMSLogin ).append( '&' );
//            sb.append( "password=" ).append( xSMSPassword ).append( '&' );
//            sb.append( "from=" ).append( xSMSFrom ).append( '&' );
//            sb.append( "to=" ).append( userphone ).append( '&' );
//            sb.append( "message=" ).append( message ).append( '&' );
//            sb.append( "noStop=1" ).append( '&' );
//            sb.append( "class=1" ).append( '&' );
//            sb.append( "smsCoding=2" ).append( '&' );
//            sb.append( "contentType=text/plain" );
            
            Map<String, String> data = new HashMap<>();
            String sql = "SELECT LANGUAGE, MOBILE from CSUSER WHERE USERCODE = '" + eversuiteUsercode + "'";
    		SqlTool.selectOneRecordToMap("dPortal", sql, data);
    		String language = data.get("LANGUAGE");
    		String mobile = data.get("MOBILE");
    		String text = "OTP message";
    		
			if (language != null && "EN".equalsIgnoreCase(language)) {
				text = "One-time password" + " \nCode: " + authcode + " \nfor: CTS";
			} else {
				text = "\u0643\u0644\u0645\u0629 \u0645\u0631\u0648\u0631 \u0635\u0627\u0644\u062D\u0629 \u0644\u0645\u0631\u0629 \u0648\u0627\u062D\u062F\u0629"
						+ "\n\u0631\u0645\u0632: " + authcode
						+ "\n\u0644\u0640: \u0646\u0638\u0627\u0645 \u0625\u062F\u0627\u0631\u0629 \u0627\u0644\u0648\u062B\u0627\u0626\u0642";
						
			}
			
			// System.out.println("sql: " + sql + ", language: " + language + ", mobile: " + mobile);
			// System.out.println("text: " + text);
			System.out.println("mobile: " + mobile);
			System.out.println("authcode: " + authcode);
			SmsService.sendSms(text, mobile);
            
            // If sending OK store code info for TOTP step 2
            String uniqueid = LoginGlobals.addTOTPCredentials( eversuiteUsercode, authPassword, authcode, xSMSValiditySeconds );
            
            // Redirect to the page for the user to enter it.
            String redirecturl = "ShowPage?Template=LoginTOTP2.htm&UseFM=yes&UserTOTP2=" + eversuiteUsercode + "&IdTOTP1=" + uniqueid;
            getSharedState().put( "es.cls.core.security.login.NextPhaseURL", redirecturl );
        }
        catch (Exception e) {
            throw new FailedLoginException( e.getMessage() );
        }
    }

//    private void sendSMS( String usercode, String url ) throws FailedLoginException {
//
//        HttpURLConnection urlconnection = null;
//        BufferedReader rd = null;
//        try {
//            // Connect to server
//            urlconnection = (HttpURLConnection) new URL( url ).openConnection();
//            urlconnection.setRequestMethod( "GET" );
//            int httpcode = urlconnection.getResponseCode();
//            if (httpcode != 200) {
//                throw new FailedLoginException( "HTTP response code " + httpcode );
//            }
//            // Get response
//            rd = new BufferedReader( new InputStreamReader( urlconnection.getInputStream() ) );
//            String[] lines = new String[] { null, null, null };
//            for (int i = 0; i < 3 && (lines[i] = rd.readLine()) != null; i++) {
//            }
//            while (rd.readLine() != null) {
//            }
//            // Test response result
//            if (lines[0] == null) {
//                throw new FailedLoginException( "No response body from SMS server" );
//            }
//            if (!lines[0].equalsIgnoreCase( "OK" )) { // [0] = KO, [1] = Error message
//                throw new FailedLoginException( "SMS server response error : " + lines[0] + " " + lines[1] );
//            }
//            // Warn if SMS credit is low
//            if (lines[1] != null) {
//                try {
//                    float count = Float.parseFloat( lines[1] );
//                    if (count < 10) {
//                        clsStaticData.tra.warn( "*** SMS credit is low : " + count );
//                    }
//                }
//                catch (NumberFormatException e) {
//                }
//            }
//        }
//        catch (Exception e) {
//            throw new FailedLoginException( "Error while sending SMS for user " + usercode + " : " + e.getMessage() );
//        }
//        finally {
//            Cleaner.close( rd );
//            if (urlconnection != null) {
//                urlconnection.disconnect();
//            }
//        }
//    }


    /* (non-Javadoc)
     * @see es.cls.core.security.login.module.LoginModuleImpl#getPrincipal(java.lang.String, java.lang.String)
     */
    @Override
    public Principal getPrincipal( String eversuiteUsercode, String paramNotUsed ) throws Exception {
        return new PrincipalUserCode( eversuiteUsercode );
    }
}
