package es.cls.mmsc.objects;

import java.util.Vector;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.config.Configuration;
import es.cls.ctsc.objects.config.ConfigurationCacheProvider;
import es.cls.services.CTSCService;
import es.cls.services.MMSCService;

public class MMSConfig extends ACTSDBObject {

	public static final class Table {
		public static final String TableName = "CTS_CONFIG";
		public static final String DKEY = "DKEY";
		public static final String NAMECONFIG = "CONFIG_NAME";
		public static final String DATACONFIG = "CONFIG_DATA";
		public static final String ROLECONFIG = "CONFIG_ROLE";

	}

	public MMSConfig(String id) throws Exception {
		super(Table.TableName, id, true);

	}

	public MMSConfig() throws Exception {
		super(Table.TableName);

	}

	public String getXml() {
		return getStringAttribute(Table.DATACONFIG, "");
	}

	public static Configuration getAdminConfiguration() throws Exception {

		Configuration conf = null;
		CTSObjectsFactory<MMSConfig> fct = new CTSObjectsFactory<>(MMSConfig.class, MMSConfig.Table.TableName);

		ObjectList<MMSConfig> configs = fct.list("select * from " + Table.TableName);

		if (configs.size() == 0) {
			String xml = clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, MMSCService.ParamNames.MMSCTREE, "");
			conf = new Configuration(xml);
		} else {

			for (MMSConfig config : configs) {
				if (conf == null) {
					conf = new Configuration(config.getXml());
				} else {
					conf.mergeWith(new Configuration(config.getXml()));
				}
			}
		}

		return conf;
	}

	public static Configuration getConfigurationForAuser(HashtableParams params, String usercode) throws Exception {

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
				} else {
					strRoles += ",'" + role.getRole().getRoleName() + "'";
				}
			}
			CTSObjectsFactory<MMSConfig> fct = new CTSObjectsFactory<>(MMSConfig.class, MMSConfig.Table.TableName);

			ObjectList<MMSConfig> configs = fct.list("select * from " + Table.TableName + " where " + Table.ROLECONFIG + " in (" + strRoles + ")");
			if (configs.size() == 0) {
				xml = clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, MMSCService.ParamNames.MMSCTREE, "");
//				xml = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, CTSCService.ParamNames.CTSCTREE, "");
				conf = new Configuration(xml);
			} else {

				for (MMSConfig config : configs) {
					if (conf == null) {
						conf = new Configuration(config.getXml());
					} else {
						conf.mergeWith(new Configuration(config.getXml()));
					}
				}
			}
			ConfigurationCacheProvider.getInstance().putObject(usercode, conf);
		}
		conf.setParams(params);
		return conf;
	}
	
	public static Configuration getConfigurationForAuserVip(HashtableParams params, String usercode) throws Exception {
		
		Configuration conf = ConfigurationCacheProvider.getInstance().getObject(usercode+"_VIP");
		
		if (conf == null) {
			String xml = "";
			
			UserAPI uapi = new UserAPI(usercode);
			Vector<RoleAPI> vroles = uapi.getRoles();
			String strRoles = "";
			for (RoleAPI role : vroles) {
				if (strRoles.length() == 0) {
					strRoles = "'" + role.getRole().getRoleName() + "'";
				} else {
					strRoles += ",'" + role.getRole().getRoleName() + "'";
				}
			}
			CTSObjectsFactory<MMSConfig> fct = new CTSObjectsFactory<>(MMSConfig.class, MMSConfig.Table.TableName);
			
			ObjectList<MMSConfig> configs = fct.list("select * from " + Table.TableName + " where " + Table.ROLECONFIG + " in (" + strRoles + ")");
			if (configs.size() == 0) {
				xml = clsStaticData.getServiceParamValue(MMSCService.SERVICE_NAME_MMSC, "VIPEXTREE", "");
				conf = new Configuration(xml);
			} else {
				
				for (MMSConfig config : configs) {
					if (conf == null) {
						conf = new Configuration(config.getXml());
					} else {
						conf.mergeWith(new Configuration(config.getXml()));
					}
				}
			}
			ConfigurationCacheProvider.getInstance().putObject(usercode+"_VIP", conf);
		}
		conf.setParams(params);
		return conf;
	}

}
