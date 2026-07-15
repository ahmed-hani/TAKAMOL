import java.util.Hashtable;
import javax.naming.*;
import javax.naming.ldap.*;
import javax.naming.directory.*;
public class LDAPCHECK {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		
	        Hashtable<String, String> environment = new Hashtable<String, String>();

	        environment.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
	        environment.put(Context.PROVIDER_URL, "ldap://10.80.10.22:389");
	        environment.put(Context.SECURITY_AUTHENTICATION, "simple");
	        environment.put(Context.SECURITY_PRINCIPAL, "mnoah@momra.net");
	        environment.put(Context.SECURITY_CREDENTIALS, "Ff@123456");

	        try 
	        {
	        	LdapContext  context  = new InitialLdapContext(environment, null);
	            System.out.println("Connected..");
	            SearchControls searchControls = getSearchControls();
	            getUserInfo("mnoah", context, searchControls);
	            System.out.println(context.getEnvironment());
	            context.close();
	        } 
	        catch (AuthenticationNotSupportedException exception) 
	        {
	            System.out.println("The authentication is not supported by the server");
	        }

	        catch (AuthenticationException exception)
	        {
	            System.out.println("Incorrect password or username");
	        }

	        catch (NamingException exception)
	        {
	            System.out.println("Error when trying to create the context");
	        }
	    }
	
	
	  private static String getUserInfo(String userName, LdapContext ctx, SearchControls searchControls) {
	        System.out.println("*** " + userName + " ***");
	        try {
	            NamingEnumeration<SearchResult> answer = ctx.search("DC=MOMRA,DC=NET", "sAMAccountName=" + userName, searchControls);
	            if (answer.hasMore()) {
	                Attributes attrs = answer.next().getAttributes();
	                System.out.println(attrs.get("distinguishedName"));
	                System.out.println(attrs.get("givenname"));
	                System.out.println(attrs.get("sn"));
	                System.out.println(attrs.get("mail"));
	                System.out.println(attrs.get("telephonenumber"));
	                byte[] photo = (byte[])attrs.get("thumbnailPhoto").get();
//	                savePhoto(userName, photo);
	            } else {
	                System.out.println("user not found.");
	            }
	        } catch (Exception ex) {
	            ex.printStackTrace();
	        }
	        return "";
	    }
	
	
	  private static SearchControls getSearchControls() {
	        SearchControls cons = new SearchControls();
	        cons.setSearchScope(SearchControls.SUBTREE_SCOPE);
	        String[] attrIDs = {"distinguishedName", "sn", "givenname", "mail", "telephonenumber", "thumbnailPhoto"};
	        cons.setReturningAttributes(attrIDs);
	        return cons;
	    }

	static void printAttrs(Attributes attrs) {
	    if (attrs == null) {
	      System.out.println("No attributes");
	    } else {
	      /* Print each attribute */
	      try {
	        for (NamingEnumeration ae = attrs.getAll(); ae.hasMore();) {
	          Attribute attr = (Attribute) ae.next();
	          System.out.println("attribute: " + attr.getID());

	          /* print each value */
	          for (NamingEnumeration e = attr.getAll(); e.hasMore(); System.out
	              .println("value: " + e.next()))
	            ;
	        }
	      } catch (NamingException e) {
	        e.printStackTrace();
	      }
	    }
	  }

}
