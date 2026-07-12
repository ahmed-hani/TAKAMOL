package es.cls.dms.schedular;

import java.sql.ResultSet;
import java.time.Clock;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

import org.apache.commons.lang.StringUtils;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.core.service.ServiceManager;
import es.cls.dms.baseclass.OCRThread;
import es.cls.doc.ESDocAPI;

public class AttachmentsOCRSchedular implements ITask {

	@Override
	public void setArguments(String[] args) {

	}

	@Override
	public void callFromScheduler(String[] args) {

		DBUtil dbUtil = null;

		ResultSet res = null;

		int i = 0;

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		String periods[] = clsStaticData.getParamString("ATTACHMENTS_BACKUP_START_END_TIME").split("~~");

		LocalTime nowUtcTime = LocalTime.now(Clock.systemDefaultZone());
		boolean executeJob = true;
		for (String period : periods) {
			LocalTime time1 = LocalTime.parse(period.split("-")[0]);
			LocalTime time2 = LocalTime.parse(period.split("-")[1]);

			if (nowUtcTime.isAfter(time1) && nowUtcTime.isBefore(time2)) {
				System.out.println("---------------------   Attachment OCR Time  -- " + time1 + "--- " + time2);
				executeJob = true;
				continue;
			}

		}

		if (executeJob) {
			System.out.println("---------------------   Attachment OCR Job Started -- " + nowUtcTime);

			try {


				dbUtil = new DBUtil("dPortal");
				String dmsSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dmsSchema", "")+".";
				
				String attachmentsQuery = "SELECT C.DKEY, (select DKEY from "+dmsSchema+".hdsdatalst hds\r\n"
						+ " INNER JOIN "+dmsSchema+".PRFHDS PROF\r\n"
						+ "             ON PROF.PLKPRFCODE = hds.OBJ_TABLENAME\r\n"
						+ " where HDS.OBJ_DKEY = C.RECORDKEY and PROF.PLKTBNAME = C.TABLENAME and C.DBNAME = HDS.OBJ_DBNAME ) HDSDKEY\r\n"
						+ "  FROM csdocs c\r\n" + " WHERE OCR_TEXT IS NULL AND ROWNUM < 100 ";
				res = dbUtil.execQuery(attachmentsQuery);

				while (res.next()) {
					try {
					//	dbUtil.execModify("UPDATE CSDOCS SET OCR_TEXT = 'STARTED' WHERE DKEY = " + res.getString("DKEY"));
						ESDocAPI doc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + res.getString("DKEY"));

						String hdsDkey = res.getString("HDSDKEY");

					//	OCRThread ocrThread = new OCRThread(doc, hdsDkey);
					//	ocrThread.start();
						i++;
					} catch (Exception e) {

						e.printStackTrace();

					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(res);
				DBUtil.close(dbUtil);

				System.out.println("---------------------   Attachment OCR Job Completed -- files count =  " + i);

			}
		}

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

}