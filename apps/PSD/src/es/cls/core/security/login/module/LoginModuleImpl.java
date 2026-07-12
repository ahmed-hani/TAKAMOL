package es.cls.core.security.login.module;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.security.Principal;
import java.util.Map;

import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;

import es.cls.core.clsMessage;
import es.cls.core.clsStaticData;
import es.cls.core.security.login.callback.AuthCodeCallback;
import es.cls.core.security.login.callback.ParamsCallback;
import es.cls.core.security.login.credential.SubjectPrivateSessionAttrs;
import es.cls.core.security.login.credential.SubjectPublicSessionAttrs;
import es.cls.core.tools.HashMapES;

public abstract class LoginModuleImpl
  implements LoginModule
{
  private Subject subject;
  protected CallbackHandler callbackHandler;
  protected HashMapES<String, Object> callbackHandler_Params;
  private Map<String, String> sharedState;
  private HashMapES<String, Object> options;
  private boolean isAuthenticated;
  private boolean isCommited;
  private UserRolesProvider userRolesProvider;
  private boolean allowProviderFailure;
  private Principal principal;
  private SubjectPublicSessionAttrs publicAttrs;
  private SubjectPrivateSessionAttrs privateAttrs;
  
  public final void initialize(Subject subject, CallbackHandler callbackhandler, Map<String,?> sharedstate, Map<String, ?> options)
  {
    this.subject = subject;
    this.callbackHandler = callbackhandler;
    this.callbackHandler_Params = null;
    this.sharedState = (Map<String, String>) sharedstate;
    this.options = new HashMapES(options);
    
    this.isAuthenticated = false;
    this.isCommited = false;
    
    this.userRolesProvider = null;
    this.allowProviderFailure = false;
    
    this.principal = null;
    this.publicAttrs = new SubjectPublicSessionAttrs();
    this.privateAttrs = new SubjectPrivateSessionAttrs();
  }
  
  protected void setAllowProviderFailure(boolean allow)
  {
    this.allowProviderFailure = allow;
  }
  
  protected Map<String, String> getSharedState()
  {
    return this.sharedState;
  }
  
  public final boolean login()
    throws LoginException
  {
    this.isAuthenticated = false;
    this.isCommited = false;
    String errmsg = "";
    try
    {
      String usercode = (String)this.sharedState.get("javax.security.auth.login.name");
      String password = (String)this.sharedState.get("javax.security.auth.login.password");
      String authcode = (String)this.sharedState.get("es.cls.core.security.login.authcode");
      if ((usercode == null) || (usercode.length() == 0))
      {
        char[] passchars = null;
        char[] codechars = null;
        

        NameCallback cbName = new NameCallback("UserName");
        PasswordCallback cbPswd = new PasswordCallback("Password", false);
        AuthCodeCallback cbCode = new AuthCodeCallback("AuthCode", false);
        ParamsCallback cbParams = new ParamsCallback();
        Callback[] callbacks = { cbName, cbPswd, cbCode, cbParams };
        

        this.callbackHandler.handle(callbacks);
        
        usercode = cbName.getName();
        passchars = cbPswd.getPassword();
        codechars = cbCode.getAuthCode();
        this.callbackHandler_Params = cbParams.getParams();
        if ((usercode == null) || (passchars == null))
        {
          errmsg = clsMessage.buildMessageString("ErrUsercodePasswordNull", null);
          throw new LoginException(errmsg);
        }
        if (usercode.length() == 0)
        {
          errmsg = clsMessage.buildMessageString("ErrUsercodeEmpty", null);
          throw new LoginException(errmsg);
        }
        password = String.valueOf(passchars);
        authcode = String.valueOf(codechars);
        

        this.sharedState.put("javax.security.auth.login.name", usercode);
        this.sharedState.put("javax.security.auth.login.password", password);
        this.sharedState.put("es.cls.core.security.login.authcode", authcode);
      }
      try
      {
        authenticate(usercode, authcode, password, this.options);
        

        String userroleproviderClassname = this.options.getString("UserRolesProvider", "es.cls.core.security.login.module.UserRolesProviderCSUSER");
        Class<?> c = Class.forName(userroleproviderClassname);
        Class<?>[] argClasses = { String.class, String.class, HashMapES.class, HashMapES.class };
        // password is passed as null in order to get the user attributes using user password.
        Object[] argObjects = { usercode, null, this.callbackHandler_Params, this.options };
        Constructor<?> constructor = c.getConstructor(argClasses);
        try
        {
          this.userRolesProvider = ((UserRolesProvider)constructor.newInstance(argObjects));
        }
        catch (Exception e)
        {
          if (this.allowProviderFailure)
          {
            Class<?> c2 = Class.forName(UserRolesProviderCSUSER.class.getName());
            Constructor<?> constructor2 = c2.getConstructor(argClasses);
            this.userRolesProvider = ((UserRolesProvider)constructor2.newInstance(argObjects));
            clsStaticData.tra.error(e.getMessage(), e);
          }
          else
          {
            throw e;
          }
        }
        this.isAuthenticated = true;
      }
      catch (Exception e)
      {
        if ((e instanceof InvocationTargetException)) {
          errmsg = ((InvocationTargetException)e).getTargetException().getMessage();
        } else {
          errmsg = e.getMessage();
        }
      }
      if (!this.isAuthenticated) {
        throw new FailedLoginException(errmsg);
      }
    }
    catch (LoginException e)
    {
      throw e;
    }
    catch (Exception e)
    {
      throw new LoginException("*** Login error: " + e.getMessage());
    }
    return this.isAuthenticated;
  }
  
  public final boolean commit()
    throws LoginException
  {
    this.isCommited = false;
    boolean rc;
    try
    {
      if (this.isAuthenticated)
      {
        Principal princpal;
        try
        {
          this.userRolesProvider.getSessionAttrs(this.publicAttrs, this.privateAttrs);
          

          this.publicAttrs.addSessionAttr("usercode", this.userRolesProvider.getESUsercode());
          this.privateAttrs.addSessionAttr("password", this.userRolesProvider.getAuthPassword());
          

          getSessionAttrs(this.userRolesProvider.getESUsercode(), "", this.userRolesProvider.getAuthPassword(), this.publicAttrs, this.privateAttrs);
          

          //this.userRolesProvider.updateUserAndRoles();
          

          princpal = getPrincipal(this.userRolesProvider.getESUsercode(), "");
          
          /*StringBuffer msg = new StringBuffer();
          msg.append("=== ");
          msg.append(getClass().getSimpleName());
          msg.append(" user authenticated as: '");
          msg.append(this.userRolesProvider.getAuthUsercode());
          msg.append("', in CSUSER as '");
          msg.append(this.userRolesProvider.getESUsercode());
          msg.append("', Principal as '");
          msg.append(princpal.getName());
          msg.append("', roles found: '");
          msg.append(this.userRolesProvider.getRolesToString());
          msg.append("'");
          clsStaticData.tra.debug(msg.toString());*/
        }
        catch (Exception e)
        {
        	e.printStackTrace();
        	throw new LoginException(e.getMessage());
        }
        this.principal = princpal;
        this.subject.getPrincipals().add(this.principal);
        

        this.subject.getPublicCredentials().add(this.publicAttrs);
        this.subject.getPrivateCredentials().add(this.privateAttrs);
        
        rc = true;
      }
      else
      {
        rc = false;
      }
      this.isCommited = true;
    }
    finally {}
    return rc;
  }
  
  public final boolean abort()
    throws LoginException
  {
    boolean rc;
    if (this.isAuthenticated)
    {
      if (this.isCommited) {
        cleanupSubject();
      }
      rc = true;
    }
    else
    {
      rc = false;
    }
    this.isAuthenticated = false;
    this.isCommited = false;
    
    return rc;
  }
  
  public final boolean logout()
    throws LoginException
  {
    if (this.isAuthenticated) {
      if (this.isCommited) {
        cleanupSubject();
      }
    }
    this.isAuthenticated = false;
    this.isCommited = false;
    

    return true;
  }
  
  private void cleanupSubject()
    throws LoginException
  {
    try
    {
      this.subject.getPrincipals().remove(this.principal);
      if (!this.subject.isReadOnly())
      {
        this.subject.getPublicCredentials().remove(this.publicAttrs);
        this.subject.getPrivateCredentials().remove(this.privateAttrs);
      }
      this.publicAttrs.destroy();
      this.privateAttrs.destroy();
    }
    catch (Exception e)
    {
      throw new LoginException("Error during destroy of credentials: " + e.getMessage());
    }
  }
  
  public abstract void authenticate(String paramString1, String paramString2, String paramString3, HashMapES<String, Object> paramHashMapES)
    throws Exception;
  
  public abstract void getSessionAttrs(String paramString1, String paramString2, String paramString3, SubjectPublicSessionAttrs paramSubjectPublicSessionAttrs, SubjectPrivateSessionAttrs paramSubjectPrivateSessionAttrs)
    throws Exception;
  
  public abstract Principal getPrincipal(String paramString1, String paramString2)
    throws Exception;
}
