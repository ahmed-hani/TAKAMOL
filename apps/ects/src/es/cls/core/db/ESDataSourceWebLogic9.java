package es.cls.core.db;

import java.io.IOException;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.concurrent.atomic.AtomicInteger;

import javax.management.MBeanServerConnection;
import javax.management.ObjectName;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import es.cls.core.clsStaticData;


/**
 *  http://download.oracle.com/docs/cd/E17904_01/web.1111/e13728/understandwls.htm#i1078279<br>
 *  http://download.oracle.com/docs/cd/E17904_01/apirefs.1111/e13951/core/index.html<br>
 *  http://download.oracle.com/docs/cd/E13222_01/wls/docs90/jmx/accessWLS.html<br>
 *  http://download.oracle.com/docs/cd/E17904_01/wls.htm
 *
 * * <br/>$Revision: 1.18 $
 * <br/>$Date: 2016/01/11 09:09:12 $
 */
    

public class ESDataSourceWebLogic9 implements ESDataSource.ESDataSourceHandler {
    
    private static final String PRIVATE_PASSWORD = "******";
    private static final int PRINT_COUNT_MAX = 10;

    private static volatile AtomicInteger s_PrintCount = new AtomicInteger(0); 
    
    private DataSource  dataSource;
    private String      jndiContextName;
    private Hashtable<String, String> jndiProperties;
    private String      defaultCatalog;
    
    
    public ESDataSourceWebLogic9( DataSource ds, String jndiCntxtName, Hashtable<String, String> jndiProps ) throws Exception {
        
        dataSource      = ds;
        jndiContextName = jndiCntxtName;
        jndiProperties  = jndiProps;
        defaultCatalog  = "";
        clsStaticData.tra.debug("ESDataSourceWebLogic9  : " + this.dataSource.toString());
        /*
        initConnection( "t3", "jmf", "7001", "weblogic0", "weblogic0", "weblogic.management.remote" );
        initConnection( "iiop", "jmf", "7001", "weblogic0", "weblogic0", "weblogic.management.remote" );
        initConnection( "rmi", "jmf", "7001", "weblogic0", "weblogic0", "weblogic.management.remote" );
        initConnection( "t3", "jmf", "7002", "weblogic0", "weblogic0", "weblogic.management.remote" );
        initConnection( "iiop", "jmf", "7002", "weblogic0", "weblogic0", "weblogic.management.remote" );
        initConnection( "rmi", "jmf", "7002", "weblogic0", "weblogic0", "weblogic.management.remote" );

        initConnection( "t3", "jmf", "7001", "weblogic0", "weblogic0", "javax.management.remote" );
        initConnection( "iiop", "jmf", "7001", "weblogic0", "weblogic0", "javax.management.remote" );
        initConnection( "rmi", "jmf", "7001", "weblogic0", "weblogic0", "javax.management.remote" );
        initConnection( "t3", "jmf", "7002", "weblogic0", "weblogic0", "javax.management.remote" );
        initConnection( "iiop", "jmf", "7002", "weblogic0", "weblogic0", "javax.management.remote" );
        initConnection( "rmi", "jmf", "7002", "weblogic0", "weblogic0", "javax.management.remote" );
        */
    }

    private static boolean mayprint() {
        return (s_PrintCount.incrementAndGet() < PRINT_COUNT_MAX);
    }

    static class DSInfo {

        String driverUserName;
        String driverPassword;
        String driverClassName;
        String driverURL;
        int runTimeNumAvailable;
        int runTimeActiveConnectionsCurrentCount;

        public DSInfo( MBeanServerConnection connection, ObjectName driverParams, ObjectName datasourceRuntime, boolean askPassword ) {
            
            driverUserName = "";
            driverPassword = PRIVATE_PASSWORD;
            driverClassName = "";
            driverURL = "";
            runTimeNumAvailable = 0;
            runTimeActiveConnectionsCurrentCount = 0;

            if (driverParams != null) {
                driverUserName = getJdbcpropertyString( connection, driverParams, "user" );
                if (askPassword)
                    driverPassword = getAttributeString( connection, driverParams, "Password" );
                driverClassName = getAttributeString( connection, driverParams, "DriverName" );
                driverURL = getAttributeString( connection, driverParams, "Url" );
            }
            if (datasourceRuntime != null) {
                try {
                    runTimeNumAvailable = Integer.parseInt( getAttributeString( connection, datasourceRuntime, "NumAvailable" ) );
                }
                catch (NumberFormatException e) {
                    runTimeNumAvailable = 0;
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
                try {
                    runTimeActiveConnectionsCurrentCount = Integer.parseInt( getAttributeString( connection, datasourceRuntime, "ActiveConnectionsCurrentCount" ) );
                }
                catch (NumberFormatException e) {
                    runTimeActiveConnectionsCurrentCount = 0;
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
            }
        }

        @Override
        public String toString() {
            StringBuffer sb = new StringBuffer();
            sb.append( "Config: user=" );
            sb.append( driverUserName );
            sb.append( ", psw=" );
            sb.append( driverPassword );
            sb.append( ", class=" );
            sb.append( driverClassName );
            sb.append( ", url=" );
            sb.append( driverURL );
            sb.append( "\nRuntime: avail=" );
            sb.append( runTimeNumAvailable );
            sb.append( ", active=" );
            sb.append( runTimeActiveConnectionsCurrentCount );
            return sb.toString();
        }
    }
    
    
    
    

    
    /*
    public static void initConnection( String protocol, String hostname, String portString, String username, String password, String pack ) throws IOException, MalformedURLException {
        try {
            System.out.println( "JMX: --------------------" );
            Integer portInteger = Integer.valueOf( portString );
            int port = portInteger.intValue();
            String jndiroot = "/jndi/";
            String mserver = "weblogic.management.mbeanservers.domainruntime";
            JMXServiceURL serviceURL = new JMXServiceURL( protocol, hostname, port, jndiroot + mserver );
            System.out.println( "JMX: serviceURL=" + serviceURL );
            Hashtable h = new Hashtable();
            h.put( Context.SECURITY_PRINCIPAL, username );
            h.put( Context.SECURITY_CREDENTIALS, password );
            h.put( JMXConnectorFactory.PROTOCOL_PROVIDER_PACKAGES, pack );
            JMXConnector connector = JMXConnectorFactory.connect( serviceURL, h );
            //connection = connector.getMBeanServerConnection();
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
    }
    */

    // Get the JNDI Context
    private Context getJNDIContext() throws NamingException {
        Context context;
        
        context = new InitialContext( jndiProperties );
        if (jndiContextName != null && jndiContextName.length() > 0) {
            Context ctx = null;
            try {
                ctx = (Context) context.lookup( jndiContextName );
            }
            catch (RuntimeException e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
            if (ctx != null) {
                context.close();
                context = ctx;
            }
        }
        
        return context;
    }

    private JMXConnector connectRemote( String mbeanName ) throws Exception {
        JMXConnector connector = null;
        
        String providerUrl = jndiProperties.get( "java.naming.provider.url" );

        HashMap<String,String> map = new HashMap<String,String>( jndiProperties );
        map.remove( Context.PROVIDER_URL );
        map.put( JMXConnectorFactory.PROTOCOL_PROVIDER_PACKAGES, "weblogic.management.remote" );
        //Miled
//        providerUrl = "t3://1921:7001";
        JMXServiceURL serviceUrl = new JMXServiceURL( "service:jmx:" + providerUrl + "/jndi/" + mbeanName );
        System.out.println( "Miled \n\n\n JMX: service_url=" + serviceUrl );
        connector = JMXConnectorFactory.connect( serviceUrl, map );
        
        return connector;
    }
    
    private DSInfo getDataSourceInfo( boolean askPassword ) {
        DSInfo result = null;
        
        JMXConnector connector = null;
        try {
            MBeanServerConnection connection = null;
            String serviceName = "";
            boolean localMode;
            
            String providerUrl = jndiProperties.get( "java.naming.provider.url" );
            if (providerUrl == null || providerUrl.length() == 0) {
                
                if (mayprint())
                    System.out.println( "JMX: No provider URL, get the local initial context." );
                Context context = getJNDIContext();
                connection = (MBeanServerConnection) context.lookup( "java:comp/env/jmx/runtime" );
                serviceName = "com.bea:Name=RuntimeService,Type=weblogic.management.mbeanservers.runtime.RuntimeServiceMBean";
                localMode = true;
            }
            else {
                connector = connectRemote( "weblogic.management.mbeanservers.domainruntime" );
                if (mayprint())
                    System.out.println( "JMX: connected " + connector.getConnectionId() );
                
                System.out.println("\n\n\n Remote");
                connection = connector.getMBeanServerConnection();
                serviceName = "com.bea:Name=DomainRuntimeService,Type=weblogic.management.mbeanservers.domainruntime.DomainRuntimeServiceMBean";
                localMode = false;
            }
            if (mayprint())
                System.out.println( "JMX: server mbean " + connection.toString() );
            
            String datasourceName = jndiProperties.get( "DBName" );
            result = getDatasourceInfo( connection, localMode, datasourceName, serviceName, askPassword );
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        finally {
            if (connector != null) {
                try {
                    connector.close();
                }
                catch (IOException e) {
                }
            }
        }
        
        return result;
    }

    
    
    
    @Override
    public void close( boolean wait ) {
    }

    
    @Override
    public void setDataSourceProperties( org.jdom.Element props ) {
        // No settings via JMX
    }
    
    
    @Override
    public void setDefaultCatalog( String defcat ) {
        
        if (defcat == null) {
            defcat = clsStaticData.dPortalSchema;
        }
        defaultCatalog = defcat;
    }


    public String getDriverClassName() {
        String result = "";

        DSInfo dsi = getDataSourceInfo( false );
        if (dsi != null) {
            result = dsi.driverClassName;
        }
        
        if (result == null || result.length() == 0) {
            result = clsStaticData.dPortalDriver;
        }
        
        return result;
    }
    
    public String getUrl() {
        String result = "";

        DSInfo dsi = getDataSourceInfo( false );
        if (dsi != null) {
            result = dsi.driverURL;
        }
        
        if (result == null || result.length() == 0) {
            result = clsStaticData.dPortalURL;
        }

        return result;
    }
    
    public String getUsername() {
        String result = "";

        DSInfo dsi = getDataSourceInfo( false );
        if (dsi != null) {
            result = dsi.driverUserName;
        }
        
        if (result == null || result.length() == 0) {
            result = clsStaticData.dPortalUser;
        }

        return result;
    }
    
    public String getPassword() {
        String result = "";

        DSInfo dsi = getDataSourceInfo( true );
        if (dsi != null) {
            result = dsi.driverPassword;
        }

        return result;
    }

    public String getDefaultCatalog() {
        String result;
        
        result = defaultCatalog;
                
        if (result == null || result.length() == 0) {
            result = clsStaticData.dPortalDriver;
        }

        return result;
    }
    
    public int getNumIdle() {
        int result = 0;

        DSInfo dsi = getDataSourceInfo( false );
        if (dsi != null) {
            result = dsi.runTimeNumAvailable;
        }

        return result;
    }
    
    public int getNumActive() {
        int result = 0;

        DSInfo dsi = getDataSourceInfo( false );
        if (dsi != null) {
            result = dsi.runTimeActiveConnectionsCurrentCount;
        }

        return result;
    }




    static private DSInfo getDatasourceInfo( MBeanServerConnection connection, boolean localMode, String searchJndiName, String serviceName, boolean askPassword ) throws Exception {
        DSInfo dsi = null;

        ObjectName service = new ObjectName( serviceName );

        ObjectName driverparams = null;
        ObjectName datasourceRuntime = null;
        String datasourceName = null;        
        
        //----------- Search into config

        ObjectName conf = (ObjectName) connection.getAttribute( service, "DomainConfiguration" );
        ObjectName[] srs = (ObjectName[]) connection.getAttribute( conf, "JDBCSystemResources" );
        ObjectName res = getParamsMbeansFromJndi( connection, searchJndiName, srs );
        if (res != null) {
            datasourceName = res.getKeyProperty( "Name" );
            driverparams = (ObjectName) connection.getAttribute( res, "JDBCDriverParams" );
        }
        
        //----------- Search into runtime

        if (localMode) {
            String serverName = (String) connection.getAttribute( service, "ServerName" );
            ObjectName objname = new ObjectName( "com.bea:ServerRuntime=" + serverName + ",Name=" + serverName + ",Type=JDBCServiceRuntime" );
            datasourceRuntime = getDatasourceRuntime( connection, objname, datasourceName );
        }
        else {
            ObjectName[] serverRuntimes = (ObjectName[]) connection.getAttribute( service, "ServerRuntimes" );
            datasourceRuntime = getDatasourceRuntime( connection, serverRuntimes, datasourceName );
        }
        
        //----------- Build total info

        dsi = new DSInfo( connection, driverparams, datasourceRuntime, askPassword );
        
        return dsi;
    }

    static ObjectName getParamsMbeansFromJndi( MBeanServerConnection connection, String searchJndiName, ObjectName[] srs ) throws Exception {
        ObjectName found = null;

        all_resources:
        for (ObjectName sr : srs) {

            ObjectName res = (ObjectName) connection.getAttribute( sr, "JDBCResource" );
            ObjectName dsparams = (ObjectName) connection.getAttribute( res, "JDBCDataSourceParams" );
            String[] jndinames = (String[]) connection.getAttribute( dsparams, "JNDINames" );
            for (String jndiname : jndinames) {

                if (jndiname.equals( searchJndiName )) {

                    // Found, examine if MultiDataSource
                    String dslist = (String) connection.getAttribute( dsparams, "DataSourceList" );
                    if (dslist == null || dslist.length() == 0) {
                        // Mono DataSource
                        found = res;
                    }
                    else {
                        // Multi DataSource
                        String[] list = dslist.split( "," );
                        // TODO - Test if attribute Algorythm is fail-over or load-balancing, to decide
                        //  how to take into account one or al the datasources
                        String searchDatasourceName = list[0];
                        found = getParamsMbeansFromDatasource( connection, searchDatasourceName, srs );
                    }

                    // Break anyway, even if not found
                    break all_resources;
                }
            }
        }

        return found;
    }
    
    static ObjectName getParamsMbeansFromDatasource( MBeanServerConnection connection, String searchDatasourceName, ObjectName[] srs ) throws Exception {
        ObjectName found = null;

        for (ObjectName sr : srs) {

            String datasourceName = sr.getKeyProperty( "Name" );
            if (datasourceName.equals( searchDatasourceName )) {

                ObjectName res = (ObjectName) connection.getAttribute( sr, "JDBCResource" );
                ObjectName dsparams = (ObjectName) connection.getAttribute( res, "JDBCDataSourceParams" );
                String dslist = (String) connection.getAttribute( dsparams, "DataSourceList" );
                if (dslist == null || dslist.length() == 0) {
                    // Mono DataSource
                    found = res;
                }
                else {
                    // Multi DataSource
                    String[] list = dslist.split( "," );
                    found = getParamsMbeansFromDatasource( connection, list[0], srs );
                }

                // Break anyway, even if not found
                break;
            }
        }

        return found;
    }
    
    static ObjectName getDatasourceRuntime( MBeanServerConnection connection, ObjectName[] serverRuntimes, String searchDatasourceName ) throws Exception {
        ObjectName found = null;

        for (int i=0; i < serverRuntimes.length; i++) {
            ObjectName serverRuntime = serverRuntimes[i];
            
            String serverName = (String) connection.getAttribute( serverRuntime, "Name" );
            ObjectName objname = new ObjectName( "com.bea:ServerRuntime=" + serverName + ",Name=" + serverName + ",Location=" + serverName + ",Type=JDBCServiceRuntime" );

            found = getDatasourceRuntime( connection, objname, searchDatasourceName );
            if (found != null) {
                break;
            }
        }

        return found;
    }
    
    static ObjectName getDatasourceRuntime( MBeanServerConnection connection, ObjectName jdbcSrt, String searchDatasourceName ) throws Exception {
        ObjectName found = null;

        try {
            ObjectName[] datasourceRuntimes = (ObjectName[]) connection.getAttribute( jdbcSrt, "JDBCDataSourceRuntimeMBeans" );

            for (int j=0; j < datasourceRuntimes.length; j++) {
                ObjectName datasourceRuntime = datasourceRuntimes[j];
                
                String datasourceName = datasourceRuntime.getKeyProperty( "Name" );
                if (datasourceName.equals( searchDatasourceName )) {
                    
                    found = datasourceRuntime;
                    break;
                }
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }

        return found;
    }

    static String getAttributeString( MBeanServerConnection connection, ObjectName objname, String attrname ) {
        Object value = null;
        
        try {
            value = connection.getAttribute( objname, attrname );
        }
        catch (Exception e) {
            // weblogic.management.NoAccessRuntimeException
            // Access to sensitive attribute in clear text is not allowed due to the setting 
            //  of ClearTextCredentialAccessEnabled attribute in SecurityConfigurationMBean. 
            //  Attr: Password, MBean name: com.bea:Name=dPortalOracle0,Location=base_domain,Type=weblogic.j2ee.descriptor.wl.JDBCDriverParamsBean,Parent=[base_domain]/JDBCSystemResources[dPortalOracle0],Path=JDBCResource[dPortalOracle0]/JDBCDriverParams
            String msg = e.toString();
            if (msg.indexOf( "NoAccessRuntimeException" ) != -1) {
                value = PRIVATE_PASSWORD;
            }
            else {
                value = "*** " + msg;
                System.out.println( value );
            }
        }

        return (value == null) ? "" : value.toString();
    }

    static String getJdbcpropertyString( MBeanServerConnection connection, ObjectName driverparams, String propname ) {
        String value = null;
        
        try {
            ObjectName jdbcPropertiesBean = (ObjectName) connection.getAttribute( driverparams, "Properties" );
            ObjectName[] propertyBeans = (ObjectName[]) connection.getAttribute( jdbcPropertiesBean, "Properties" );
            
            for (int j = 0; j < propertyBeans.length; j++) {
                ObjectName propertyBean = propertyBeans[j];
                
                try {
                    String name = (String) connection.getAttribute( propertyBean, "Name" );
                    if (name.equals( propname )) {
                        value = (String) connection.getAttribute( propertyBean, "Value" );
                        break;
                    }
                }
                catch (Exception e) {
                    es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
                }
            }
        }
        catch (Exception e) {
            value = "*** " + e.getMessage();
            System.out.println( value );
        }

        return (value == null) ? "" : value.toString();
    }
}
