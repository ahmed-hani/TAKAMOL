package ects.pdfjs.annotations;
import java.util.Vector;

import es.cls.bam.actions.bamActions;
import es.cls.bam.actions.bamActionsImpl;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;

public class BamActionsViewer extends bamActionsImpl implements bamActions {

	protected String _sBamAction;
	public static final class Actions {
		public static final String OPEN 			= "OPEN";
		public static final String SAVE 			= "SAVE";
		public static final String DOWNLOAD 		= "DOWNLOAD";
		public static final String OPENDOCUMENT 	= "OPENDOCUMENT";
		public static final String CHECKOUT 		= "CHECKOUT";
		public static final String DISCARDCHECKOUT  = "DISCARDCHECKOUT";
		public static final String CHECKIN 			= "CHECKIN";
		public static final String ADDSIGNATURE 	= "ADDSIGNATURE";
		public static final String REORDERPAGES 	= "REORDERPAGES";
		public static final String REMOVESIGNATURE 	= "REMOVESIGNATURE";
		public static final String ADDANNOTATION 	= "ADDANNOTATION";
		public static final String DELETEANNOTATION = "DELETEANNOTATION";
		public static final String ADDPAGE 			= "ADDPAGE";
		public static final String DELETEPAGE		= "DELETEPAGE";

	}

	/**
	 * Constructor
	 * 
	 * @param sAction
	 *            String BAM Action
	 * @param sServiceName
	 *            Service Name
	 * @throws Exception
	 */
	public BamActionsViewer(String sAction) throws Exception {
		//super(sAction, serviceList.strAis);
		//jean
		super(sAction, serviceList.STR_AIS);

	}

	/**
	 * Get Record log Actions
	 * 
	 * @return Vector of String
	 */
	public Vector<String> getRcdLogActions() {
		Vector<String> vectReturn;
		vectReturn = new Vector<String>();

		return vectReturn;
	}

	/**
	 * Get Others log Actions
	 * 
	 * @return Vector of String
	 */
	public Vector<String> getOthersLogActions() {
		Vector<String> vectReturn;
		vectReturn = new Vector<String>();
		vectReturn.add(Actions.OPEN);
		vectReturn.add(Actions.SAVE);
		vectReturn.add(Actions.DOWNLOAD);
		vectReturn.add(Actions.OPENDOCUMENT);
		vectReturn.add(Actions.CHECKOUT);
		vectReturn.add(Actions.DISCARDCHECKOUT);
		vectReturn.add(Actions.CHECKIN);
		vectReturn.add(Actions.ADDSIGNATURE);
		vectReturn.add(Actions.REMOVESIGNATURE);
		vectReturn.add(Actions.ADDANNOTATION);
		vectReturn.add(Actions.DELETEANNOTATION);
		vectReturn.add(Actions.ADDPAGE);
		vectReturn.add(Actions.DELETEPAGE);
		//JEAN
		loadParamActions(ServiceManager.serviceList.STR_AIS, vectReturn);
		return vectReturn;
	}

	/**
	 * set BAM Specific Action java object
	 * 
	 * @throws Exception
	 */
	public void setSpecificAction(String sAction) throws Exception {

		_sBamAction = sAction.toUpperCase();

	}

}
