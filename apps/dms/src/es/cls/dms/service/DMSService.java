package es.cls.dms.service;




import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.container.ParamContainer;
import es.cls.core.deploy.ExportManager.ExportSolParams;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceImpl;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.dms.constants.DmsStaticData;
import es.cls.license.LicenseService;
import es.cls.license.LicenseService.Module;

public class DMSService extends ServiceImpl implements Service
{
     
     public static String       DBName               = "DMS";
     public static String       DBdPortalName        = "dPortal";
     static public final String DMSERR_TABLEMISSING  = "DMSErrTableMissing";
     static public final String DMS_APPLICATION_NAME = "DMS";
     static public final String DMS_SERVICE_NAME     = "dms";
     public DmsStaticData       dmsStaticData        = null;
     static public final String           DMSERR_INVALIDLICENSE        = "DMSErrInvalidLicense";
     
     public DMSService(String strServiceName)
     {
          super(strServiceName);
     }
     
     public DMSService()
     {
          super(DMSService.DMS_SERVICE_NAME);
          setRightManager(new GenericRightManager(clsStaticData.dPortalDBName , DMSService.DMS_SERVICE_NAME , false));
          
          try
          {
               //dmsStaticData = DmsStaticData.getInstance();
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          // new com.aspose.pdf.Document();
          // try {
          // new com.aspose.words.Document();
          // } catch (Exception e) {
          // // TODO Auto-generated catch block
          // e.printStackTrace();
          // }
          // new Workbook();
          // new PresentationEx();
     }
     
     public boolean deploy()
     {
          boolean bRet = true;
          
          // deploying parameters
          deployParam("dmsTemplatesPath" , "apps/dms/Templates");
          deployParam("dmsScriptsPath" , "apps/dms/scripts");
          
          // deploying tables
          
          return bRet;
     }
     
     private void deployParam(String sName, String sValue)
     {
          ParamContainer.Param ppParam = null;
          
          ppParam = this.getParam(sName);
          if (ppParam == null)
          {
               // does not exist, add parameter as default
               clsStaticData.tra.warn("ES-DMS parameter \"" + sName + "\" missing: using default \"" + sValue
                         + "\" (should be in file \"apps/dms/conf/param.xml\").");
               clsStaticData.setParamString(sName , sValue);
          }
     }
     
     @Override
     public boolean isDeployed()
     {
          // TODO Auto-generated method stub
          return true;
     }
     
     @Override
     public boolean check()
     {
          // TODO Auto-generated method stub
          return true;
     }
     
     @Override
     public boolean checkParams(CheckInfo checkinfo)
     {
          // TODO Auto-generated method stub
          return true;
     }
     
     @Override
     public boolean start()
     {
          // TODO Auto-generated method stub
          try
          {
               /*dmsStaticData = DmsStaticData.getInstance();*/
               return true;
          }
          catch (Exception e)
          {
               // TODO Auto-generated catch block
               e.printStackTrace();
               return false;
          }
          
     }
     
     @Override
     public boolean stop()
     {
          // TODO Auto-generated method stub
          return false;
     }
     
     @Override
     public void setTableListProperties()
     {
          // TODO Auto-generated method stub
          
     }
     
     @Override
     public void exportSpecifiq(String strDir, ExportSolParams expSolParams)
     {
          // TODO Auto-generated method stub
          
     }
     
     @Override
     public void deploySpecifiq(String strDir)
     {
          // TODO Auto-generated method stub
          
     }
     
     public static String deleteXmlHeader(String str) throws Exception
     {
          String strResult = "";
          String startStr = "<?xml ";
          String endStr = "?>";
          int vStartPos = str.indexOf(startStr);
          while (vStartPos != -1)
          {
               int vEndPos = str.indexOf(endStr);
               String strTmp = str.substring(0 , vStartPos);
               strTmp += str.substring(vEndPos + endStr.length());
               str = strTmp;
               vStartPos = str.indexOf(startStr);
          }
          strResult = str;
          return strResult;
     }
     
     public String getDMSDBName()
     {
          return "DMS";
     }
     
     @Override
 	public void checkLicenseRestraints() throws ESException {
 		super.checkLicenseRestraints();

 		List<Module> modules = LicenseService.getInstance().getOtherLicenses();
 		Module dmsModule = null;
 		for (Module module : modules) {
 			if (module.getName().equalsIgnoreCase("DMS")) {
 				dmsModule = module;
 				break;
 			}
 		}

 		if (dmsModule == null) {
 			throw new ESException(DMSERR_INVALIDLICENSE, new Object[] {});
 		} else {
 			String endDateStr = dmsModule.getEndDate();
 			DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
 			try {
 				Date endDate = format.parse(endDateStr);
 				if (endDate.compareTo(new Date()) < 0) {
 					throw new ESException(DMSERR_INVALIDLICENSE, new Object[] {});
 				}
 			} catch (Exception ex) {
 				throw new ESException(DMSERR_INVALIDLICENSE, new Object[] {});
 			}

 			int nbUsers = dmsModule.getNbUsers();
 			int activeNbUsers = SqlTool.selectOneInteger("dPortal",  "select count(distinct u.dkey) "
 					+ " from csuser u join csuserroles ur on ur.userkey = u.dkey "
 					+ " join csrole r on ur.rolekey = r.dkey "
 					+ " where ur.active = 'true' and u.usercode not in ('admin', 'guest', 'anonymous', 'da', 'dc', 'dr','et') and r.name = 'DMS User'");
 			if (activeNbUsers > nbUsers) {
 				throw new ESException(DMSERR_INVALIDLICENSE, new Object[] {});
 			}
 		}
 	}
     
}
