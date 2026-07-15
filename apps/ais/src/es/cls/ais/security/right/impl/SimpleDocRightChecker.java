package es.cls.ais.security.right.impl;

import es.cls.ais.aisRight;
import es.cls.core.clsStaticData;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.DocRightChecker;
import es.cls.core.security.right.RightItem;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceManager;

/**
 * Checks a AIS right specific for this document for access to the document 
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:07:20 $
 */
public class SimpleDocRightChecker implements DocRightChecker {
    
    @Override
    public boolean isActionAllowed(Action action) {
        ServiceManager serviceManager = clsStaticData._serviceManager;
        Service service = serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        aisRight rightManager = (aisRight) service.getRightManager();
        
        // if exclusive mode, default is false
        // if not exclusive mode, default is true 
        boolean allowed = !rightManager.isExclusiveMode();
        try {
            Actor actor = new Actor(Actor.ActorType.STR_USER, action.getUsercode());
            String suppId = action.getGetdocs().toString() + "-1";
            RightItem item = new RightItem(
                    ServiceManager.serviceList.STR_AIS,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.L_DEFAULT_VALUE,
                    suppId,
                    new Boolean(true),
                    action.getActionTypeName(),
                    null);
            // if there is a right defined get it
            if (rightManager.existActorRight(actor, item) != -1) {
                item.setRightValue(new Boolean(true));
                allowed = rightManager.isActorRightTrue(actor, item);
            }
        }
        catch (Exception e) {
            clsStaticData.tra.error(e.getMessage(), e);
        }
        return allowed;
    }

}
