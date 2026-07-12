package es.cls.ctsc.scheduler;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.doc.ESDocAPI;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

public class WeeklyCorrespondenceEmailScheduler implements ITask{

	CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
	String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
	
	@Override
	public void callFromScheduler(String[] arg0) {
		
		try {
			sendEmailFromAmanat();
			sendEmailFromAmanatToMO();
			sendEmailFromMinistry();
			sendEmailFromMinsterOffice();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	
	Integer FromMinistryWeekly = SqlTool.selectOneInteger("CTS", "select DKEY from "+portalSchema+".CSDOCS D where D.DOCNAME = 'FromMinistry_Weekly.jrxml'") ;
	Integer FromMinisterOfficeWeekly = SqlTool.selectOneInteger("CTS","select DKEY from "+portalSchema+".CSDOCS D where D.DOCNAME = 'FromMinisterOffice_Weekly.jrxml'") ;
	Integer FromAmanatWeekly = SqlTool.selectOneInteger("CTS", "select DKEY from "+portalSchema+".CSDOCS D where D.DOCNAME = 'FromAmanat_Weekly.jrxml''") ;
	Integer FromAmanatTOMinisterOfficeWeekly = SqlTool.selectOneInteger("CTS", "select DKEY from "+portalSchema+".CSDOCS D where D.DOCNAME = 'FromAmanat _TO_MinisterOfficeWeekly.jrxml'") ;
	

	
	/*** From Ministry to Amanat **/

	public void sendEmailFromMinistry() throws Exception {

		String from = "ctsstgadmin@momra.gov.sa";
		String to = "Mroely@momra.gov.sa";
		String cc = null;
		String subject = "From Ministry to Amanat -Weekly";
		String body = " Dear \n\n please find the attached - Weekly Correspondence \n\n Best Regards";
		ArrayList<ESURI> attachments = new ArrayList<ESURI>();

		InputStream inputStream = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		OutputStream outputfile = null;

		ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + FromMinistryWeekly);

		inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
		String fileName = "EnajzReport";
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
		outputfile = new FileOutputStream(tmpfile.getFileObject());
		Map parameters = new HashMap();
		JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
		JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new DBUtil("CTS").getConnection());
		JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

		ESURI uri = URISolver.resolve(tmpfile.getURL());
		attachments.add(uri);

		CTSMail sendEmail = new CTSMail(from, to, cc, subject, body, attachments);
         sendEmail.send();

	}
	
	/*** From Minister Office to Amanat **/

	public void sendEmailFromMinsterOffice() throws Exception {

		String from = "ctsstgadmin@momra.gov.sa";
		String to = "khdwes@MOMRA.GOV.SA";
		String cc = null;
		String subject = "From Minister Office to Amanat -Weekly";
		String body = " Dear \n\n please find the attached - Weekly Correspondence \n\n Best Regards";
		ArrayList<ESURI> attachments = new ArrayList<ESURI>();

		InputStream inputStream = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		OutputStream outputfile = null;

		ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + FromMinisterOfficeWeekly);

		inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
		String fileName = "EnajzReport";
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
		outputfile = new FileOutputStream(tmpfile.getFileObject());
		Map parameters = new HashMap();
		JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
		JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new DBUtil("CTS").getConnection());
		JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

		ESURI uri = URISolver.resolve(tmpfile.getURL());
		attachments.add(uri);

		CTSMail sendEmail = new CTSMail(from, to, cc, subject, body, attachments);
        sendEmail.send();

	}
	
	
	/*** From Amanat to Minster Office **/
	
	public void sendEmailFromAmanatToMO() throws Exception {

		String from = "ctsstgadmin@momra.gov.sa";
		String to = "khdwes@MOMRA.GOV.SA";
		String cc = null;
		String subject = "From Amanat to Minster Office -Weekly";
		String body = " Dear \n\n please find the attached - Weekly Correspondence \n\n Best Regards";
		ArrayList<ESURI> attachments = new ArrayList<ESURI>();

		InputStream inputStream = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		OutputStream outputfile = null;

		ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + FromAmanatTOMinisterOfficeWeekly);

		inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
		String fileName = "EnajzReport";
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
		outputfile = new FileOutputStream(tmpfile.getFileObject());
		Map parameters = new HashMap();
		JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
		JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new DBUtil("CTS").getConnection());
		JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

		ESURI uri = URISolver.resolve(tmpfile.getURL());
		attachments.add(uri);

		CTSMail sendEmail = new CTSMail(from, to, cc, subject, body, attachments);
         sendEmail.send();

	}
	
	/*** From Amanat to Ministry **/

	public void sendEmailFromAmanat() throws Exception {

		String from = "ctsstgadmin@momra.gov.sa";
		String to = "Mroely@momra.gov.sa";
		String cc = null;
		String subject = "From Amanat to Ministry -Weekly";
		String body = " Dear \n\n please find the attached - Weekly Correspondence \n\n Best Regards";
		ArrayList<ESURI> attachments = new ArrayList<ESURI>();

		InputStream inputStream = null;
		JRBeanCollectionDataSource beanColDataSource = null;
		OutputStream outputfile = null;

		ESDocAPI api = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + FromAmanatWeekly);

		inputStream = new FileInputStream(api.getFile().getAbsoluteFile());
		String fileName = "EnajzReport";
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		TmpFile tmpfile = TmpFile.createNew("temp.pdf", "temp.pdf", true);
		outputfile = new FileOutputStream(tmpfile.getFileObject());
		Map parameters = new HashMap();
		JasperDesign jasperDesign = JRXmlLoader.load(inputStream);
		JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new DBUtil("CTS").getConnection());
		JasperExportManager.exportReportToPdfFile(jasperPrint, tmpfile.getFileObject().getAbsolutePath());

		ESURI uri = URISolver.resolve(tmpfile.getURL());
		attachments.add(uri);

		CTSMail sendEmail = new CTSMail(from, to, cc, subject, body, attachments);
         sendEmail.send();

	}

	

	
	
	
	
	@Override
	public void cancel() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getIdentity() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getResult() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub
		
	}

}
