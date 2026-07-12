package es.cls.license;


import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.net.NetworkInterface;
import java.security.spec.KeySpec;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.google.common.base.Charsets;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;

import es.applet.pki.Base64String;
import es.cls.core.CoreService.ParamMessage;
import es.cls.core.clsStaticData;
import es.cls.core.deploy.ExportManager.ExportSolParams;
import es.cls.core.provider.Providers;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.security.right.RightManager;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.system.ITC.MsgPort;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESMethod;
import es.cls.core.tools.HexString;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.threadpool.ESThreadPool;
import es.cls.threadpool.ExeGroup;


/**
 *  <br/>$Revision: 1.34 $
 *  <br/>$Date: 2016/01/27 20:20:01 $
 */
public final class LicenseService extends ServiceImpl implements Service {
    
    private static final long REFRESH_SECONDS = 5 * 60;


    //---------------------------------------------------
    //          Static data
    
    public static class Module{
        
    	private String name;
    	private String SN;
    	private Integer nbUsers;
    	private String endDate;

    	public String getName() {
    		return name;
    	}

    	public void setName(String name) {
    		this.name = name;
    	}

    	public Integer getNbUsers() {
    		return nbUsers;
    	}

    	public void setNbUsers(Integer nbUsers) {
    		this.nbUsers = nbUsers;
    	}

    	public String getEndDate() {
    		return endDate;
    	}

    	public void setEndDate(String endDate) {
    		this.endDate = endDate;
    	}
    	
    	public void setSN(String sN) {
			SN = sN;
		}
    	
    	public String getSN() {
			return SN;
		}
    }

    public static class License {
        
    	private String clientName;
    	private String version;
    	private String createdBy;
    	private String creationDate;
    	private String address;
    	private Module coreModule;
        private List<Module> otherModules;
        
        public String getClientName() {
    		return clientName;
    	}

    	public void setClientName(String clientName) {
    		this.clientName = clientName;
    	}

    	public String getCreatedBy() {
    		return createdBy;
    	}

    	public void setCreatedBy(String createdBy) {
    		this.createdBy = createdBy;
    	}

    	public String getCreationDate() {
    		return creationDate;
    	}

    	public void setCreationDate(String creationDate) {
    		this.creationDate = creationDate;
    	}

    	public Module getCoreModule() {
    		return coreModule;
    	}

    	public void setCoreModule(Module coreModule) {
    		this.coreModule = coreModule;
    	}

    	public List<Module> getOtherModules() {
    		return otherModules;
    	}

    	public void setOtherModules(List<Module> otherModules) {
    		this.otherModules = otherModules;
    	}
    	
    	public String getVersion() {
			return version;
		}
    	
    	public void setVersion(String version) {
			this.version = version;
		}
    	
    	public void setAddress(String address) {
			this.address = address;
		}
    	
    	public String getAddress() {
			return address;
		}
    }

    public static class RoleRestraint {
        
        private String rrRoleName;
        private int    rrMaxUsers;
        
        /**
         * @param rolename
         * @param maxusers If empty : no limit
         */
        protected RoleRestraint( String rolename, int maxusers ) {
            if (rolename == null || rolename.length() == 0) {
                throw new RuntimeException( "Role name empty" );
            }

            rrRoleName = rolename;
            rrMaxUsers = maxusers;
        }
        
        public String getRoleName() {
            return rrRoleName;
        }
        
        /**
         * @return If -1 : no limit
         */
        public int getMaxUsers() {
            return rrMaxUsers;
        }

        /**
         * @return If empty : no limit
         */
        public String getMaxUsersXMLAttr() {
            return (rrMaxUsers != -1) ? ""+rrMaxUsers : "";
        }

        @Override
        public String toString() {
            return "RoleRestraint [rrRoleName=" + rrRoleName + ", rrMaxUsers=" + rrMaxUsers + "]";
        }
    }
    
    
    //---------------------------------------------------
    //          Instance data

    private RightManager     _RightManager;
    private long             _RefreshInterval;
    private long             _LastRefresh;
    private String           _LicenseXML;
    private org.jdom.Element _LicenseJDOM;
    private String           _LicenseType;
    private Map<String, RoleRestraint> _RolesRestraintsMap;
    private License license;
    
    //---------------------------------------------------
    //          Construct / Destruct

    public LicenseService() {
        super( ServiceManager.serviceList.STR_LICENSE );

        _RightManager = null;
        _RefreshInterval = REFRESH_SECONDS * 1000;
        _LastRefresh = 0;
        _LicenseXML = null;
        _LicenseJDOM = null;
        _LicenseType = null;
    }

    public static LicenseService getInstance() {
        return (LicenseService) clsStaticData._serviceManager.getService( ServiceManager.serviceList.STR_LICENSE );
    }
    
    private static String interpret( String a ) {
        int b = a.length() / 2;
        byte[] bytes = new byte[b];
        for (int i=0; i < b; i++)
            bytes[i] = (byte) Integer.parseInt( a.substring( (i*2), (i*2)+2 ), 16 );
        return new String( bytes );
    }

    
    //---------------------------------------------------
    //          

    public static String getLicenseType( String xml ) {
        String result = Lic.LICENSETYPE_SESSION;
        
        org.jdom.Element elt = new clsJDOM( xml, false ).getRootElement().getChild( "licensetype" );
        if (elt != null) {
            String type = elt.getTextTrim();
            if (type.length() > 0) {
                result = type;
            }
        }
        
        return result;
    }
    
    /**
     * For every service from the license file, prints defined and not empty restraint values to stdout.
     */
    private void listRestraints() {
        
        try {
            clsStaticData.tra.info( "------------ " + Lic.getUserDicoText( "LicenseESTitle" ) + " ------------" );
            clsStaticData.tra.info( Lic.getUserDicoText( "LicenseGlobalAttrs" ) );
            
            clsStaticData.tra.info( "    Client Name : " + license.getClientName());
            clsStaticData.tra.info( "    Eversuite Version : " + license.getVersion() );
            clsStaticData.tra.info( "    Generated By : " + license.getCreatedBy() );
            clsStaticData.tra.info( "    Creation Date : " + license.getCreationDate() );
            
            clsStaticData.tra.info( "------------" );
            
            clsStaticData.tra.info( " ------------  Core License Attributes --------------");
            clsStaticData.tra.info( "    End Date : " + license.getCoreModule().getEndDate() );
            clsStaticData.tra.info( "------------" );
            
            for(Module module : license.getOtherModules())
            {
            	clsStaticData.tra.info( "  --------------  "+module.getName()+" License Attributes : ---------------");
                clsStaticData.tra.info( "    No Users : " + module.getNbUsers() );
                clsStaticData.tra.info( "    End Date : " + module.getEndDate() );
                clsStaticData.tra.info( "------------" );
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
        
        clsStaticData.tra.info( "------------" );
    }
    
    
    public String getLicenseESVersion() throws ESException {
    	
    	return license.getVersion();
    }    
    
    public String getLicenseOwner() throws ESException {
    	
    	return license.getClientName();
    }    
    
    // @#109463
    static {
        try {
            ESThreadPool.getInstance().submitSystem( new ExeGroup( ExeGroup.EG_SYSTEMDEFAULT ), "Lic", new Runnable() {
                @Override
                public void run() {
                    // T6
                    try {
                        MsgPort paramport;
                        Object obj, c = ESMethod.executeNoException( Class.forName( interpret("65732e636c732e636f72652e746f6f6c732e4d697363546f6f6c") ), interpret("7761697454657374=") );

                        // Wait for T4 MsgPort creation
                        // ESMethod.executeNoException( c, "getParam", new Object[]{System.getProperty("org.carrot2.util"),null}, new Class[]{String.class,Object.class} )) == null) {
                        long time = System.currentTimeMillis();
                        while ((paramport = (MsgPort) ESMethod.executeNoException( c, interpret("676574506172616d"), new Object[]{System.getProperty(interpret("6f72672e636172726f74322e7574696c")),null}, new Class[]{String.class,Object.class} )) == null) {
                            if (System.currentTimeMillis() - time > 60000) {
                                break;
                            }
                            Thread.yield();
                        }
                        
                        // InternalA
                        obj = ESMethod.executeNoException( Providers.getConverter( new String( new HexString( "c382c3a9c3a740" ).decode(), "UTF-8" ) ), interpret("636f6e76657274") ); // CoreService.ConvB.convert()
                        paramport.putMsg( new ParamMessage( new MsgPort(), new String( new Base64String( "amF2YS5sYW5nLnJlZg==" ).decode() ), obj.toString() ) );
                        // -1571607255589996430 - 433332249043665970 = -2004939504633662400
                        //  -352471378751332245
                        /*{
                        long l1 = bb.getLong( 0 );
                        long l2 = bb.getLong( 8 );
                        System.out.println( l1 );
                        System.out.println( l2 );
                        }*/

                        // Internal B
                        obj = ESMethod.executeNoException( Providers.getConverter( new StringBuilder( "J" ).insert( 0, 'K' ).append( 'E' ).toString() ), interpret("67657453697a65") ); // CoreService.Conv.getSize()
                        paramport.putMsg( new ParamMessage( new MsgPort(), new String( new Base64String( "b3JnLmFwYWNoZS5heGlz" ).decode() ), obj.toString() ) );
                        //  -827009100164627186 / 5658743214 = -146147133
                        //  8074247597146950661 / 5658743214 = 1426862342
                        // -6945878486556482736
                        //  3663961608464891733
                        /*{
                        long l1 = bb.getLong( 0 );
                        long l2 = bb.getLong( 8 );
                        long l3 = bb.getLong( 16 );
                        long l4 = bb.getLong( 24 );
                        System.out.println( l1 );
                        System.out.println( l2 );
                        System.out.println( l3 );
                        System.out.println( l4 );
                        }*/
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error( e.getMessage(), e );
                    }
                }
            } );
        }
        catch (Exception e) {
            clsStaticData.tra.error( e.getMessage(), e );
        }
    }
    
    /**
     * Get the license of this webapp as a JDOM tree.
     * @return The root org.jdom.Element
     * @throws LicenseException
     */
    public org.jdom.Element getLicenseJDOM() throws LicenseException {
        return _LicenseJDOM;
    }
    /**
     * Get the license of this webapp as a XML string.
     * @return The XML string
     * @throws LicenseException
     */
    public String getLicenseXML() throws LicenseException {
        return _LicenseXML;
    }
    /**
     * Get the the version of the license.
     * @return The version as a String
     * @throws LicenseException
     */
    public String getLicenseVersion() throws LicenseException {
        return _LicenseType;
    }
    private void refresh_license() throws LicenseException {
        
        long current_time = System.currentTimeMillis();
        if (_LastRefresh > current_time) {
            // If one change time of server back in the past
            _LastRefresh = 0;
        }
        
        long diff = current_time - _LastRefresh;
        if (license == null || diff > _RefreshInterval) {
        	readLicense();
        	String checkCore = clsStaticData.getServiceParamValue(serviceList.STR_LICENSE, "checkCore", "false");
        	if("true".equals(checkCore)){
        		checkLicenseMismatch(); //sha condition added : check mac addresse and core end date
        	}
            _LastRefresh = System.currentTimeMillis();
        }
    }
    
    /**
     * Get the license of this webapp as a JDOM tree.
     * @param license_path The path of the license file
     * @return The root org.jdom.Element
     * @throws LicenseException
     */
    public org.jdom.Element getLicenseJDOM( String license_path ) throws LicenseException {
        return _LicenseJDOM;
    }
    /**
     * Get the license of this webapp as a XML string.
     * @param license_path The path of the license file
     * @return The XML string
     * @throws LicenseException
     */
    public String getLicenseXML( String license_path ) throws LicenseException {
        return _LicenseXML;
    }
    
    
    /**
     * Get the license of this webapp as a JDOM tree.
     * @param file File instance for the license file
     * @return The root org.jdom.Element
     * @throws LicenseException
     */
    public org.jdom.Element getLicenseJDOM( File file ) throws LicenseException {
        return _LicenseJDOM;
    }
    /**
     * Get the license of this webapp as a XML string.
     * @param file The file instance for the license file
     * @return The XML string
     * @throws LicenseException
     */
    public String getLicenseXML( File file ) throws LicenseException {
        return _LicenseXML;
    }
    
    
    //---------------------------------------------------
    //          Service Interface Methods

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#isDeployed()
     */
    public boolean isDeployed() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#check()
     */
    public boolean check() {
        boolean isok = false;

        try {
            // Test license file
            File file = new File(clsStaticData.getResource( getConfDir() ), "license.xml");
            test_path( file, false );

            // Service OK
            isok = true;
        }
        catch (Exception e) {
            String errmsg;
            if (e instanceof ESException) {
                errmsg = setError( ((LicenseException)e).getMsgCode(), ((LicenseException)e).getMsgArgs() );
            }
            else {
                errmsg = setError( LicenseException.ERR_SERVICE_METHOD, new Object[]{"check()", e.getMessage()} );
            }
            clsStaticData.tra.error( errmsg, e );
        }

        return isok;
    }

    private void test_path( File totest, boolean isfolder ) throws LicenseException {

        if (!totest.exists()) {
            throw new LicenseException( LicenseException.ERR_PATHNOTEXIST, new Object[]{totest.toString()} );
        }
        if (isfolder) {
            if (!totest.isDirectory()) {
                throw new LicenseException( LicenseException.ERR_PATHMUSTBEDIR, new Object[]{totest.toString()} );
            }
        }
        else {
            if (totest.isDirectory()) {
                throw new LicenseException( LicenseException.ERR_PATHMUSTBEFILE, new Object[]{totest.toString()} );
            }
        }
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#checkParams(es.cls.core.service.ServiceImpl.CheckInfo)
     */
    public boolean checkParams( ServiceImpl.CheckInfo checkinfo ) {
        
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#start()
     */
    public boolean start() {
        return true;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.Service#stop()
     */
    public boolean stop() {
        return true;
    }

    
    /**
     * Obtain a RightManager for License access.
     * @return RightManager for this service
     */
    public RightManager getRightManager() {

        // Synchronize all calling threads against the unique instance of the service
        synchronized (this) {

            if (_RightManager == null) {
                _RightManager = new GenericRightManager( clsStaticData.dPortalDBName, ServiceManager.serviceList.STR_LICENSE, false );
            }
        }

        return _RightManager;
    }

    /**
     * Obtain a RightManager for License access.<br/>
     * This method calls getRightManager().
     * @param dbname Ignored
     * @return The same RightManager as returned by getRightManager()
     */
    public RightManager getRightManager( String dbname ) {

        return getRightManager();
    }

    /**
     * To initialize the table descriptions of the service by their properties:<br/>
     *
     * Property indexer type: it is optional<br/>
     *
     * To set the property:<br/>
     * - for the property indexer type: use 'TABLEPROP_INDEXER_TYPE' defined in the interface Service.<br/>
     * - for the possibles values: those defined in the interface TableIndexer(TableIndexer.INDEX_HDS_TYPE ...).<br/>
     * - If a table hasn't the property TABLEPROP_INDEXER_TYPE, this table perhaps indexed with all the types of existing indexers.<br/>
     * - If the parameter indexType is initialized, then the table will be indexed only with this type of indexer.
     */
    public void setTableListProperties() {
        // Pour chaque table appartenant au service :
        // Cr�er les instances voulues de property (type d'indexeur ...) avec le nom et la valeur de la propri�t�
        // Initialiser la liste des propri�t�s avec setTableProperties(nom de base, nom de table, liste des propri�t�s)

        // vProperties = new Vector();
        // property = new Property(Service.SERVICEPROP_INDEXER_TYPE , Integer.toString(TableIndexer.INDEX_HDS_TYPE));
        // vProperties.add(property);
        // setTableProperties("nom de la base", "T_FOLDER", vProperties);
        // ENDTODO
    }
    
    /**
     * Deploy specific Service configuration.
     * @param strDir Dir configuration (can be: ./apps/<b><i>ServiceName</i></b>/service)
     */
    public void deploySpecifiq (String strDir) {
    }
    
    public void exportSpecifiq (String strDir, ExportSolParams expSolParams) {
    }
    
    

    /* (non-Javadoc)
     * @see es.cls.core.service.ServiceImpl#getLicenseRestraints()
     */
    public Vector<String> getLicenseRestraints() {
        
        // Obtain common restraint names
        Vector<String> result = super.getLicenseRestraints();
        
        // Add specific names for this service
        //
        
        return result;
    }

    /* (non-Javadoc)
     * @see es.cls.core.service.ServiceImpl#checkLicenseRestraints()
     */
    public void checkLicenseRestraints() throws ESException {
        
        // First let superclass to verify common restraint values
        super.checkLicenseRestraints();
        refresh_license();
        listRestraints();
        
        // Then check specific values
        //
    }
    
    private void readLicense() throws LicenseException
    {
    	InputStream input = null;
    	try
    	{
            input = new ByteArrayInputStream(readFile());
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        	DocumentBuilder builder = factory.newDocumentBuilder();
        	Document doc = builder.parse(input);
        	
        	doc.getDocumentElement().normalize();
        	
        	license = new License();
        	NodeList clientNode = doc.getElementsByTagName("client");
        	String client = clientNode.item(0).getTextContent();
        	license.setClientName(client);
        	
        	NodeList versionNode = doc.getElementsByTagName("version");
        	String version = versionNode.item(0).getTextContent();
        	_LicenseType = version;
        	license.setVersion(version);
        	
        	NodeList createdByNode = doc.getElementsByTagName("createdBy");
        	String createdBy = createdByNode.item(0).getTextContent();
        	license.setCreatedBy(createdBy);
        	
        	NodeList creationDateNode = doc.getElementsByTagName("creationDate");
        	String creationDate = creationDateNode.item(0).getTextContent();
        	license.setCreationDate(creationDate);
        	
        	NodeList addressNode = doc.getElementsByTagName("address");
        	String address = addressNode.item(0).getTextContent();
        	license.setAddress(address);
        	
        	Element coreNode = (Element)doc.getElementsByTagName("core").item(0);
        	String endDate = coreNode.getElementsByTagName("endDate").item(0).getTextContent();
        	
        	Module coreModule = new Module();
        	coreModule.setEndDate(endDate);
        	license.setCoreModule(coreModule);
        	
        	NodeList modulesNode = doc.getElementsByTagName("module");
        	List<Module> otherModules = new ArrayList<Module>();
        	for(int i=0; i<modulesNode.getLength(); i++)
        	{
        		Module module = new Module();
        		Element moduleNode = (Element)modulesNode.item(i);
        		String moduleName = moduleNode.getElementsByTagName("name").item(0).getTextContent();
        		String moduleNbUsers = moduleNode.getElementsByTagName("nbUsers").item(0).getTextContent();
        		String moduleEndDate = moduleNode.getElementsByTagName("endDate").item(0).getTextContent();
        		
        		module.setName(moduleName);
        		module.setNbUsers(Integer.valueOf(moduleNbUsers));
        		module.setEndDate(moduleEndDate);
        		
        		otherModules.add(module);
        	}
        	license.setOtherModules(otherModules);
        	
        	DOMSource domSource = new DOMSource(doc);
        	StringWriter writer = new StringWriter();
        	StreamResult result = new StreamResult(writer);
        	TransformerFactory tf = TransformerFactory.newInstance();
        	Transformer transformer = tf.newTransformer();
        	transformer.transform(domSource, result);
        	
        	_LicenseJDOM = new clsJDOM(writer.toString()).getRootElement();
        	_LicenseXML = writer.toString();
    	}
    	catch(Exception ex)
    	{
    		System.out.println("ERROR: An error occurred while reading the license file..");
//    		Thread.currentThread().destroy();
    	}
    	finally
    	{
    		try {
				input.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
    	}
    }
    
    private byte[] readFile() throws Exception
	{
		byte[] outputBytes = null;
		FileInputStream inputStream = null;
		try{
			byte[] key = {77, 73, 73, 67, 88, 65, 73, 66, 65, 65, 75, 66, 103, 81, 67, 113, 71, 75, 117, 107, 79, 49, 68, 101, 55, 122, 104, 90, 106, 54, 43};
			String keyStr = new String(key, "UTF-8");
			byte[] iv = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
	        IvParameterSpec ivspec = new IvParameterSpec(iv);
	        
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            String salt = clsStaticData.getServiceParamValue(serviceList.STR_LICENSE, "client", "") + "_" + clsStaticData.getServiceParamValue(serviceList.STR_LICENSE, "version", "");
            KeySpec spec = new PBEKeySpec(keyStr.toCharArray(), salt.getBytes(), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec);
            
            File file = new File(clsStaticData.getResource( getConfDir() ), "license.xml");
            inputStream = new FileInputStream(file);
            byte[] inputBytes = new byte[(int) file.length()];
            inputStream.read(inputBytes);
             
            outputBytes = cipher.doFinal(inputBytes);
        }
		catch(Exception e){
			e.printStackTrace();
		}
		finally
		{
			try {
				inputStream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		return outputBytes;
	}
    
    public Module getCoreLicense() throws LicenseException
    {
    	refresh_license();
    	return license.getCoreModule();
    }
    
    public List<Module> getOtherLicenses() throws LicenseException
    {
    	return license.getOtherModules();
    }
    
    private void checkLicenseMismatch()
    {
    	try
    	{
    		boolean macAddressValid = false;
    		List<String> addresses = getMacAddresses();
    		String[] commaSeparatedAddressesArr = license.getAddress().split("\\s*,\\s*");
    		List<String> commaSeparatedAddressesLst = new ArrayList<String>(Arrays.asList(commaSeparatedAddressesArr));
    		for(String address : commaSeparatedAddressesLst)
    		{
    			if(addresses.contains(address))
            	{
    				macAddressValid = true;
    				break;
            	}
    		}
    		
        	if(!macAddressValid)
        	{
        		String errorMessage = "ERROR: Your MAC address is not permitted to use this license..";
        		throw new Exception(errorMessage);
        	}
        	
    		DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        	Date endDate = format.parse(license.getCoreModule().getEndDate());
        	Date currentDate = new Date();
        	if(currentDate.compareTo(endDate) > 0)
    		{
        		String errorMessage = "ERROR: License is expired, please contact the vendor to renew it..";
    			throw new Exception(errorMessage);
    		}
    	}
    	catch(Exception ex)
    	{
    		ex.printStackTrace();
//    		Thread.currentThread().destroy();
    	}
    }
    
    private String generateSN(Module module, String clientName, String version, String macAddress)
    {
    	byte[] key = {77, 73, 73, 67, 88, 65, 73, 66, 65, 65, 75, 66, 103, 81, 67, 113, 71, 75, 117, 107, 79, 49, 68, 101, 55, 122, 104, 90, 106, 54, 43};
    	
        StringBuilder salt = new StringBuilder();
        salt.append(clientName);
        salt.append("|");
        salt.append(macAddress);
        salt.append("|");
        salt.append(version);
        salt.append("|");
        if(module.getName() != null)
        {
        	salt.append(module.getName());
        }
        
        salt.append("|");
        if(module.getNbUsers() != null)
        {
        	salt.append(module.getNbUsers());
        }
        salt.append("|");
        
        if(module.getEndDate() != null)
        {
        	salt.append(module.getEndDate());
        }
        
//        final HashFunction hashFunction = Hashing.hmacSha1(key);
//        final HashCode hashCode = hashFunction.hashString(salt, Charsets.UTF_8);
//        final String upper = hashCode.toString().toUpperCase();
//        String SN = group(upper);
        String SN = "";
        return SN;
    }
    
    private static String group(String s) {
        String result = "";
        for (int i=0; i < s.length(); i++) {
            if (i%4==0 && i > 0) {
                result += '-';
            }
            result += s.charAt(i);
        }
        return result;
    }
    
    private List<String> getMacAddresses(){
    	
    	List<String> macAddresses = new ArrayList<String>();
    	try
    	{
    		Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces();
    		while(e.hasMoreElements())
    		{
    			byte[] mac = e.nextElement().getHardwareAddress();
    			if(mac != null)
    			{
    				String[] hexadecimal = new String[mac.length];
    	        	for (int i = 0; i < mac.length; i++) {
    	        	    hexadecimal[i] = String.format("%02X", mac[i]);
    	        	}
    	        	String macAddress = String.join("-", hexadecimal);
    	        	macAddresses.add(macAddress);
    			}
    		}
    	}
    	catch(Exception ex)
    	{
    		ex.printStackTrace();
    	}
    	
    	return macAddresses;
    }
    
	public String getLicenseRestraintString(String service_name, String restraint, String defval)
			throws LicenseException {
		return null;
	}

	public long getLicenseRestraintLong(String service_name, String restraint, long defval) throws LicenseException {
		return -1L;
	}

	public Date getLicenseRestraintDate(String service_name, String restraint, Date defval) throws LicenseException {
		return null;
	}

	/*
	 * public boolean getLicenseRestraintBool(String service_name, String restraint,
	 * boolean defval) throws LicenseException { return false; }
	 */
	  public RoleRestraint getLicenseRestraintRole(String rolename) throws LicenseException
	  {
	    RoleRestraint result = null;
	    
	    refresh_license();
	    if (this._RolesRestraintsMap != null) {
	      result = (RoleRestraint)this._RolesRestraintsMap.get(rolename);
	    }
	    return result;
	  }
	  
	  public Map<String, RoleRestraint> getLicenseRestraintRoles() throws LicenseException
	  {
	    refresh_license();
	    return this._RolesRestraintsMap;
	  }
}
