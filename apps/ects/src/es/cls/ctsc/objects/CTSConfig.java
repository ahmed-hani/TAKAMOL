package es.cls.ctsc.objects;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.config.ConfigurationCacheProvider;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import java.util.Vector;

public class CTSConfig extends ACTSDBObject {
  public static final class Table {
    public static final String TableName = "CTS_CONFIG";
    
    public static final String DKEY = "DKEY";
    
    public static final String NAMECONFIG = "CONFIG_NAME";
    
    public static final String DATACONFIG = "CONFIG_DATA";
    
    public static final String ROLECONFIG = "CONFIG_ROLE";
  }
  
  public CTSConfig(String id) throws Exception {
    super("CTS_CONFIG", id, true);
  }
  
  public CTSConfig() throws Exception {
    super("CTS_CONFIG");
  }
  
  public String getXml() {
    return getStringAttribute("CONFIG_DATA", "");
  }
  
  public static Configuration getAdminConfiguration() throws Exception {
    Configuration conf = null;
    CTSObjectsFactory<CTSConfig> fct = new CTSObjectsFactory(CTSConfig.class, "CTS_CONFIG");
    ObjectList<CTSConfig> configs = fct.list("select * from CTS_CONFIG");
    if (configs.size() == 0) {
      String xml = clsStaticData.getServiceParamValue("ctsc", "CTSEXTREE", "");
      conf = new Configuration(xml);
    } else {
      for (CTSConfig config : configs) {
        if (conf == null) {
          conf = new Configuration(config.getXml());
          continue;
        } 
        conf.mergeWith(new Configuration(config.getXml()));
      } 
    } 
    return conf;
  }
  
  public static Configuration getConfigurationForAuser(HashtableParams params, String usercode) throws Exception {
    //CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getDefaultDepartmentByUser(CurrentCTSPreferences.getCtsUserId()));
    Configuration conf = ConfigurationCacheProvider.getInstance().getObject(usercode);
    conf = null;
    if (conf == null) {
      String xml = "";
      UserAPI uapi = new UserAPI(usercode);
      Vector<RoleAPI> vroles = uapi.getRoles();
      String strRoles = "";
      for (RoleAPI role : vroles) {
        if (strRoles.length() == 0) {
          strRoles = "'" + role.getRole().getRoleName() + "'";
          continue;
        } 
        strRoles = String.valueOf(strRoles) + ",'" + role.getRole().getRoleName() + "'";
      } 
//      CTSObjectsFactory<CTSConfig> fct = new CTSObjectsFactory(CTSConfig.class, "CTS_CONFIG");
//      ObjectList<CTSConfig> configs = fct.list("select * from CTS_CONFIG where CONFIG_ROLE in (" + strRoles + ")");
        xml = clsStaticData.getServiceParamValue("ctsc", "CTSEXTREE", "");
        conf = new Configuration(xml);
      ConfigurationCacheProvider.getInstance().putObject(usercode, conf);
    } 
    conf.setParams(params);
    return conf;
  }
  
  public static Configuration getConfigurationForAuserVip(HashtableParams params, String usercode) throws Exception {
    Configuration conf = ConfigurationCacheProvider.getInstance().getObject(String.valueOf(usercode) + "_VIP");
    if (conf == null) {
      String xml = "";
      UserAPI uapi = new UserAPI(usercode);
      Vector<RoleAPI> vroles = uapi.getRoles();
      String strRoles = "";
      for (RoleAPI role : vroles) {
        if (strRoles.length() == 0) {
          strRoles = "'" + role.getRole().getRoleName() + "'";
          continue;
        } 
        strRoles = String.valueOf(strRoles) + ",'" + role.getRole().getRoleName() + "'";
      } 
      CTSObjectsFactory<CTSConfig> fct = new CTSObjectsFactory(CTSConfig.class, "CTS_CONFIG");
      ObjectList<CTSConfig> configs = fct.list("select * from CTS_CONFIG where CONFIG_ROLE in (" + strRoles + ")");
      if (configs.size() == 0) {
        xml = clsStaticData.getServiceParamValue("ctsc", "VIPEXTREE", "");
        conf = new Configuration(xml);
      } else {
        for (CTSConfig config : configs) {
          if (conf == null) {
            conf = new Configuration(config.getXml());
            continue;
          } 
          conf.mergeWith(new Configuration(config.getXml()));
        } 
      } 
      ConfigurationCacheProvider.getInstance().putObject(String.valueOf(usercode) + "_VIP", conf);
    } 
    conf.setParams(params);
    return conf;
  }
}
