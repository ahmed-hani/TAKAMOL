package es.ipadCts.baseAction;

import java.util.Hashtable;

import javax.naming.AuthenticationException;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

public class SimpleLdapAuthentication
{
	public static void main(String[] args)
	{
		String username = "khdwes";
		String password = "K123456k";
		//String base = "ou=People,dc=MOMRA,dc=NET";
		String base = "CN=Correspondence Tracking system CTS Admin,OU=Service Accounts,OU=Applications Servers,DC=MOMRA,DC=NET";
		String dn = "uid=" + username + "," + base;
		String ldapURL = "ldap://10.80.10.21";

		// Setup environment for authenticating
		
		Hashtable<String, String> environment = 
			new Hashtable<String, String>();
		environment.put(Context.INITIAL_CONTEXT_FACTORY,
				"com.sun.jndi.ldap.LdapCtxFactory");
		environment.put(Context.PROVIDER_URL, ldapURL);
		environment.put(Context.SECURITY_AUTHENTICATION, "simple");
		environment.put(Context.SECURITY_PRINCIPAL, dn);
		environment.put(Context.SECURITY_CREDENTIALS, password);

		try
		{
			DirContext authContext = 
				new InitialDirContext(environment);
			
			// user is authenticated
			
		}
		catch (AuthenticationException ex)
		{
			
			// Authentication failed
			ex.printStackTrace();

		}
		catch (NamingException ex)
		{
			ex.printStackTrace();
		}
	}
}
