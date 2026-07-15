package ects.srv.audit;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

import es.cls.core.db.DBUtil;

public class AuditListener implements ServletContextListener {

	private AuditConsumer auditConsumer = null;

	@Override
	public void contextInitialized(ServletContextEvent event) {

		BlockingQueue<Audit> queue = new ArrayBlockingQueue<>(1000);
		auditConsumer = new AuditConsumer(queue);
		Thread consumer = new Thread(auditConsumer);
		consumer.start();

		ServletContext ctx = event.getServletContext();
		ctx.setAttribute("auditQueue", queue);

	}

	@Override
	public void contextDestroyed(ServletContextEvent event) {

		auditConsumer.setExist(false);

		BlockingQueue<Audit> queue = (BlockingQueue<Audit>) event.getServletContext().getAttribute("auditQueue");

		if (queue.size() > 0) {

			DBUtil db = null;
			Statement stmt = null;

			try {

				db = new DBUtil("CTS");
				db.setAutoCommit(false);
				stmt = db.getDBConnection().createStatement();

				int index = 0;
				int size = queue.size();

				while (queue.size() > 0) {
					index++;
					Audit audit = queue.take();
					stmt.addBatch(audit.getQuery());
					if (index == 900) {
						stmt.executeBatch();
						index = 0;
					}
				}

				if (size < 900)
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
