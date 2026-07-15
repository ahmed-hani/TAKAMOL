package es.cls.yesserintegration;

import java.sql.ResultSet;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.services.CTSCService;
import es.cls.yesserintegration.manager.YesserManager;

public class YesserScheduler implements ITask {

	@Override
	public void callFromScheduler(String[] arg0) {
		try {
			// read outgoing documents with Yesser_outgoing_status = null and
			// target exist in organizations lookup, then call sendOutgoing() of
			// Yessermanager
			DBUtil dbUtil = null;
			ResultSet rs = null;
			YesserManager yesserManager = new YesserManager();
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			try {
				dbUtil = new DBUtil("CTS");
				String sql = "select * from (select * from "+ctsSchema+".csfolder f"
						+ " where yesser_outgoing_status is null "
						+ " and target in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp) "
						+ " and source in (select mapping_id from "+ctsSchema+".yesser_organizations_lkp) "
						+ " and type = 'Outgoing' and status = 'Created' "
						+ " and exists (select 1 from "+ctsSchema+".cts_transfer where folder_id = f.dkey and transfer_type = 'TO' and parent_transfer is not null and isexternal = 1) "
						+ " and to_char(to_date(SYSDATE,'dd/mm/yyyy'),'dd/mm/yyyy') <= to_char(to_date(creation_date,'dd/mm/yyyy'),'dd/mm/yyyy') "
						+ " ORDER by dkey desc) where ROWNUM <= 30 ";

				rs = dbUtil.execQuery(sql);

				if (rs.next()) {
					int documentId = rs.getInt("DKEY");
					yesserManager.sendOutgoing(String.valueOf(documentId));
				}

			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		} catch (Exception e) {
			e.printStackTrace();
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

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub

	}

}
