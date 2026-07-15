package es.cls.ctsc.objects.model;
import java.util.Hashtable;
import javax.naming.*;
import javax.naming.ldap.*;

import org.json.JSONException;
import org.json.JSONObject;

import es.cls.ctsc.scheduler.DailySMSScheduler;

import javax.naming.directory.*;

import java.util.Hashtable;
import javax.naming.*;
import javax.naming.ldap.*;
import javax.naming.directory.*;
public class CTSLdap {

	org.json.JSONObject jObjldap = new org.json.JSONObject();

	public final org.json.JSONObject getjObjldap() {
		return jObjldap;
	}


	public final void setjObjldap(org.json.JSONObject jObjldap) {
		this.jObjldap = jObjldap;
	}


	public CTSLdap(String usercode) throws Exception {
		// TODO Auto-generated method stub
		 
	        Hashtable<String, String> environment = new Hashtable<String, String>();
	        System.out.println("\n\n Creating CTSLdap ...... ");
	        environment.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
	        environment.put(Context.PROVIDER_URL, "ldap://ub.edu.sa:389");
	        environment.put(Context.SECURITY_AUTHENTICATION, "simple");
	        environment.put(Context.SECURITY_PRINCIPAL, "ub\\cts-ldap-user");
	        environment.put(Context.SECURITY_CREDENTIALS, "Uc963852@##");

	        try 
	        {
	        	LdapContext  context  = new InitialLdapContext(environment, null);
	            System.out.println("\n\n LDAP Connected..");
	            SearchControls searchControls = getSearchControls();
	            this.jObjldap=  getUserInfo(usercode, context, searchControls);
//	            System.out.println(context.getEnvironment());
	            context.close();
	        } 
	        catch (AuthenticationNotSupportedException exception) 
	        {
	            System.out.println("\n\n LDAP The authentication is not supported by the server");
	        }

	        catch (AuthenticationException exception)
	        {
	            System.out.println("\n\n LDAP Incorrect password or username");
	        }

	        catch (NamingException exception)
	        {
	            System.out.println("\n\n LDAP Error when trying to create the context");
	        }
	    }
	
	
	  public static JSONObject  getUserInfo(String userName, LdapContext ctx, SearchControls searchControls) throws JSONException {
	        System.out.println("*** " + userName + " ***");
	        org.json.JSONArray jArray = new org.json.JSONArray();
	        org.json.JSONObject jObj = new org.json.JSONObject();
	        try {
//	        	CN=Correspondence Tracking system CTS,OU=CTS,OU=Tier1-ServiceAccounts,OU=Tier1,OU=Admins-Tiers,DC=MOMRA,DC=NET
	            NamingEnumeration<SearchResult> answer = ctx.search("DC=ub,DC=edu,DC=sa", "sAMAccountName=" + userName, searchControls);
	            
	            
	            if (answer.hasMore()) {
	            	
	            	jObj = new org.json.JSONObject();
	                Attributes attrs = answer.next().getAttributes();
	                jObj.put("givenname", attrs.get("givenname"));
	                jObj.put("mail", attrs.get("mail"));
	                jObj.put("mobile", attrs.get("mobile"));
	                jObj.put("cn", attrs.get("cn"));
	                jObj.put("description", attrs.get("description"));
	                jObj.put("department", attrs.get("department"));
	                jObj.put("sAMAccountName", attrs.get("sAMAccountName"));
	            } else {
	            	jObj.put("error", "error");
	                System.out.println("user not found.");
	            }
	        } catch (Exception ex) {
	        	jObj.put("error", "error");
	            ex.printStackTrace();
	        }
	        return jObj;
	    }
	  
	
	  private static SearchControls getSearchControls() {
	        SearchControls cons = new SearchControls();
	        cons.setSearchScope(SearchControls.SUBTREE_SCOPE);
	        String[] attrIDs = {"distinguishedName", "sn", "givenname", "mail", "mobile", "department","description","sAMAccountName","cn"};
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
