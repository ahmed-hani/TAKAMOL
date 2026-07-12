package es.cls.ctsc.scheduler;

import ects.srv.workspace.DMSOCRIndexSchedulerThread;
import es.cls.core.schedule.ITask;

public class DMSOCRScheduler implements ITask{

	@Override
	public void callFromScheduler(String[] arg0) {
		// TODO Auto-generated method stub
		try {
			System.out.println("--callFromScheduler -DMS OCR");

			this.runOCRThread();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private void runOCRThread(){


		
			DMSOCRIndexSchedulerThread th = new DMSOCRIndexSchedulerThread();
			
             th.run();
            
		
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
