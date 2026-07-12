package ects.srv.audit;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.BlockingQueue;

import es.cls.core.db.DBUtil;

public class AuditConsumer implements Runnable {
	
	private BlockingQueue<Audit> queue;
	private boolean exist = true;
	
	private DBUtil db = null;
	private Statement stmt = null;

	public AuditConsumer(BlockingQueue<Audit> queue2) {
		this.queue = queue2;
	}

	public void run() {

		while (exist) {

			if (queue.size() >= 15) {

				try {

					db = new DBUtil("CTS");
					db.setAutoCommit(false);
					stmt = db.getDBConnection().createStatement();

					int index = 0;

					while (index <= 20) {
						Audit audit = queue.take();
						stmt.addBatch(audit.getQuery());
             //System.out.print("\n Audit Query : "+audit.getQuery());
						index++;
					}

					stmt.executeBatch();
				} catch (Exception e) {
					e.printStackTrace();
					try {
						db.getConnection().rollback();
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				} finally {
					
					try {
						DBUtil.closeStatement(stmt);
						db.commit();
						db.setAutoCommit(true);
						DBUtil.close(db);
					} catch (SQLException e) {
						e.printStackTrace();
					}
				}
			}
		}
	}

	public void setExist(boolean exist){
		this.exist = exist;
	}
}
