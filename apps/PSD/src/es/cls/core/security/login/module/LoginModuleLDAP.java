package es.cls.core.security.login.module;

import es.cls.core.net.clsLDAP;
import es.cls.core.security.login.PrincipalUserCode;
import es.cls.core.security.login.credential.SubjectPrivateSessionAttrs;
import es.cls.core.security.login.credential.SubjectPublicSessionAttrs;
import es.cls.core.tools.HashMapES;
import java.security.Principal;
import javax.security.auth.login.FailedLoginException;
import org.jdom.Element;

public class LoginModuleLDAP
  extends LoginModuleImpl
  implements AuthProvider
{
  public void authenticate(String authUsercode, String paramNotUsed, String authPassword, HashMapES<String, Object> loginmoduleOptions)
    throws Exception
  {
    clsLDAP ldapCnx = null;
    try
    {
      Element ldapConfig = (Element)loginmoduleOptions.get("LDAPConfig");
      


      boolean onlyUserConnect = true;
      ldapCnx = clsLDAP.getUserInstance(authUsercode, authPassword, ldapConfig, onlyUserConnect);
    }
    catch (Exception e)
    {
      throw new FailedLoginException(e.getMessage());
    }
    finally
    {
      if (ldapCnx != null) {
        ldapCnx.close();
      }
    }
  }
  
  public void getSessionAttrs(String eversuiteUsercode, String paramNotUsed, String authPassword, SubjectPublicSessionAttrs publicSessionAttrs, SubjectPrivateSessionAttrs privateSessionAttrs)
    throws Exception
  {}
  
  public Principal getPrincipal(String eversuiteUsercode, String paramNotUsed)
    throws Exception
  {
    return new PrincipalUserCode(eversuiteUsercode);
  }
}
