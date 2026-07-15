package es.esci.tools;

import java.net.MalformedURLException;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrRequest;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.apache.solr.client.solrj.impl.LBHttpSolrClient;

import es.cls.core.clsStaticData;

public class SolrClientFactory {
    
    public static String readUserName, readPassWord, adminUserName, adminPassWord, zkHost, lbHttp, credProvider = null;
    static {
        
        boolean isSolrSecure  = clsStaticData.getParamString("esci.solr.secure", "true").equalsIgnoreCase("true");

        if (isSolrSecure) {
            System.setProperty("zkCredentialsProvider", "org.apache.solr.common.cloud.VMParamsSingleSetCredentialsDigestZkCredentialsProvider");
            System.setProperty("zkACLProvider", "org.apache.solr.common.cloud.VMParamsAllAndReadonlyDigestZkACLProvider");
            
            System.setProperty("zkDigestUsername", clsStaticData.getParamString("esci.zk-admin.name", "everteam.admin"));
            System.setProperty("zkDigestPassword", clsStaticData.getParamString("esci.zk-admin.password", "everadminsolr"));
            
            System.setProperty("zkDigestReadonlyUsername", clsStaticData.getParamString("esci.zk-read.name", "everteam.readonly"));
            System.setProperty("zkDigestReadonlyPassword", clsStaticData.getParamString("esci.zk-read.password", "everusersolr"));

            credProvider = System.getProperty("zkCredentialsProvider");
            
            readUserName = System.getProperty("zkDigestReadonlyUsername");
            readPassWord = System.getProperty("zkDigestReadonlyPassword");

            adminUserName = System.getProperty("zkDigestUsername");
            adminPassWord = System.getProperty("zkDigestPassword");

        }
        
        zkHost = clsStaticData.getParamString("esci.zookeeper");
        lbHttp = clsStaticData.getParamString("esci.http.servers");
    
    }
    
    public static enum ROLES {
        Admin,
        ReadOnly
    }
    
    public static void setBasicAuthCredentials(SolrRequest<?> request, ROLES role) {
        if (credProvider != null && credProvider.length() > 0) {
            if (role.equals(ROLES.Admin))  
                request.setBasicAuthCredentials(adminUserName, adminPassWord);
            else if (role.equals(ROLES.ReadOnly))  
                request.setBasicAuthCredentials(readUserName, readPassWord);
        }
    }
    
    public static SolrClient getClient()  {
        SolrClient client = null;
        if (lbHttp != null && lbHttp.length() > 0) {
            String[] servers = lbHttp.split(",");
            try {
                if (servers.length == 1) {
                    client = new HttpSolrClient(lbHttp);
                    clsStaticData.tra.debug(">>> HttpSolrClient : " + lbHttp);
                }
                else {
                    client = new LBHttpSolrClient(servers);
                    clsStaticData.tra.debug(">>> LBHttpSolrClient : " + lbHttp);
                }
            }
            catch (MalformedURLException e) {
                clsStaticData.tra.error(e);
            }
        } 
        else {
            client = new CloudSolrClient(zkHost);
            clsStaticData.tra.debug(">>> CloudSolrClient : " + zkHost);
        }
        return client;
    }

}
