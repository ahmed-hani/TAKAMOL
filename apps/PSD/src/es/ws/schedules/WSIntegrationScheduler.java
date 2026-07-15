package es.ws.schedules;
import es.cls.core.schedule.ITask;

public class WSIntegrationScheduler implements ITask {
	JeddahDocumentSubmitter   JeddahDSubmitter=	 null;
	MakaDocumentSubmitter   MakaDocumentSubmitter =   null;
	AlriyadDocumentSubmitter alriyadSubmitter;
	DammamDocumentSubmitter dammamSubmitter;
	AseerDocumentSubmitter aseerDocumentSubmitter;
	AlhasaDocumentSubmitter alhasaDocumentSubmitter;
	/**
	 * Add the WS tasks that submits documents to the array-list below
	 */
	private void init() {
		 JeddahDSubmitter=	new JeddahDocumentSubmitter() ;
		 MakaDocumentSubmitter =	new MakaDocumentSubmitter();
		 alriyadSubmitter = new AlriyadDocumentSubmitter();
		    
	    dammamSubmitter = new DammamDocumentSubmitter();
	    aseerDocumentSubmitter = new AseerDocumentSubmitter();
	    alhasaDocumentSubmitter = new AlhasaDocumentSubmitter();
	}

	@Override
	public void callFromScheduler(String[] arg0) {
		init();
 		System.out.println("####### Starting Integration with Maka #######");
 		MakaDocumentSubmitter.submitDocuments();
 	//	System.out.println("####### Starting Integration with Jeddah #######");		
  	  //	JeddahDSubmitter.submitDocuments();
  	 //	System.out.println("####### Starting Integration with Dammam #######");
 	 // 	dammamSubmitter.submitDocuments();
 	 	System.out.println("####### Starting Integration with alriyad #######");
 	  	alriyadSubmitter.submitDocuments();	 	
 	 	System.out.println("####### Starting Integration with aseer #######");
 	 	aseerDocumentSubmitter.submitDocuments();	 
 	 	
 	 	System.out.println("####### Starting Integration with alhasaDocumentSubmitter #######");
 	  	alhasaDocumentSubmitter.submitDocuments();	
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
