package es.cls.ais.security.right.impl;

import es.cls.core.commons.ESATools;
import es.cls.core.security.right.DocRightChecker;
import es.cls.uri.driver.ESDB;

/**
 * Checks right on the record table for access to the document 
 * <br/>$Revision: 1.1 $
 * <br/>$Date: 2017/06/21 08:07:20 $
 */
public class DBDocRightChecker implements DocRightChecker {

    @Override
    public boolean isActionAllowed(Action action) {
        boolean allowed = false;
        ESDB esdb = action.getEsdb();
        allowed = ESATools.hasRightOnTable(esdb.getPart(ESDB.PART_DBNAME), 
                                           esdb.getPart(ESDB.PART_TABLENAME), action.getUsercode(), action.getPerm());
        return allowed;
    }

}
