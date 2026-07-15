package es.gwt.shared.ais;

import java.io.Serializable;

import es.gwt.shared.ihm.rights.ARights;
import es.gwt.shared.ihm.rights.IAction;

public class AisRights extends ARights implements Serializable {
	
	public enum Action implements IAction {
		ANNOTATE;
		        
        public String getService() {
            return null;
        }

        public String getRightName() {
            return null;
        }

    }
	
	
	@Override
	public IAction[] getActions() {
		return Action.values();
	}

}
