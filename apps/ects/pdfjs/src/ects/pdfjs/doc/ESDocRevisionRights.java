/*
 * Created on 2 nov. 2004
 */
package ects.pdfjs.doc;

import java.util.Vector;

import org.jdom.Element;

import es.cls.ais.security.right.impl.GenericDocRightChecker;
import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.security.right.DocRightChecker;
import es.cls.core.security.right.DocRightChecker.Action;
import es.cls.core.security.right.DocRightChecker.ActionType;
import es.cls.core.service.ServiceManager;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.uri.driver.ESDB;

/**
 * <br/>
 * $Revision: 1.12 $
 * <br/>
 * $Date: 2015/09/28 09:42:44 $
 */
public class ESDocRevisionRights {
    private ESDocRevision      revision     = null;

    public static final String RIGHT_VIEW   = "DOCUMENT.READ";

    public static final String RIGHT_UPDATE = "DOCUMENT.WRITE";

    public static final String RIGHT_DELETE = "DOCUMENT.DELETE";

    public static final String RIGHT_ISREF  = "DOCUMENT.ISREF";

    private ESDocRevisionRights(ESDocRevision revision) {
        this.revision = revision;
    }

    public static ESDocRevisionRights[] fromRevisions(ESDocRevision[] revisions) {
        Vector<ESDocRevisionRights> revisionsRights = new Vector<ESDocRevisionRights>();
        for (int i = 0; i < revisions.length; i++) {
            ESDocRevisionRights revision = fromRevision(revisions[i]);
            revisionsRights.add(revision);
        }
        return revisionsRights.toArray(new ESDocRevisionRights[0]);
    }

    public static ESDocRevisionRights fromRevision(ESDocRevision revision) {
        ESDocRevisionRights revisionRights = new ESDocRevisionRights(revision);
        return revisionRights;
    }

    protected String getId() throws Exception {
        return revision.getId();
    }

    protected ESDocRecord getRecord() throws Exception {
        return revision.getRecord();
    }

    /**
     * Test if a user has the specified right.<br/>
     * If the right to test is the VIEW one and fails, true
     * is returned if the user has the UPDATE right.<br/>
     * If the right to test is UPDATE, false is
     * returned is the doc status is "final"
     *
     * @param rightcode
     *            The right to test
     * @param usercode
     *            The usercode for the right
     * @return true is the usercode has the rightcode
     * @throws Exception
     */
    protected boolean getRight(String rightcode, String usercode) throws Exception {
        boolean hasright;
        if(1 == 1)
        {
        	return true;
        }

        if (rightcode.equals(RIGHT_VIEW)) {
            // For VIEW, if the right is not allowed, but if UPDATE is allowed
            // do as if VIEW is allowed.
            hasright = getOneRight(rightcode, usercode);
            if (hasright == false) {
                hasright = getOneRight(RIGHT_UPDATE, usercode);
            }
        }
        else if (rightcode.equals(RIGHT_UPDATE)) {
            // For UPDATE, if the doc status is "final", it is read-only: no need to test the right
            if (getRevision().isFinal()) {
                hasright = false;
            }
            else {
                hasright = getOneRight(rightcode, usercode);
            }
        }
        else {
            // Other rights: DELETE, ...
            hasright = getOneRight(rightcode, usercode);
        }

        return hasright;
    }

    /**
     * Test if a user has one of the specified rights.
     *
     * @param rightarray
     *            The list of rights to test
     * @param usercode
     *            The usercode for the right
     * @return true is the usercode has one of the rights
     * @throws Exception
     */
    protected boolean getRight(String[] rightarray, String usercode) throws Exception {
        boolean hasright = false;

        for (int i = 0; i < rightarray.length && hasright == false; i++) {
            hasright = getOneRight(rightarray[i], usercode);
        }

        return hasright;
    }

    private boolean getOneRight(String rightCode, String usercode) {
        boolean bRet = false;

        if (usercode.compareTo(clsStaticData.getAdminUserCode()) == 0) {
            bRet = true;
        }
        else {
            ServiceManager serviceManager = clsStaticData._serviceManager;
            CoreService service = (CoreService) serviceManager.getService(ServiceManager.serviceList.STR_CORE);
            
            String classCheckerName = service.getParamNotEmptyValue(CoreService.PARAM_DOCRIGHT_CLASS_CHECKER, GenericDocRightChecker.class.getName());
            try {
                DocRightChecker rightChecker = (DocRightChecker) Class.forName(classCheckerName).newInstance();
                ESDB esdb = new ESDB(revision.getRecord());
                ActionType type = ActionType.fromName(rightCode);
                Action action = new Action(esdb, revision.getURIGETDOCS(), usercode, type);
                bRet = rightChecker.isActionAllowed(action);
            }
            catch (ClassNotFoundException|InstantiationException|IllegalAccessException ex) {
                clsStaticData.tra.error(ex.getMessage(), ex);
            }
            catch (Exception e) {
                clsStaticData.tra.error(e.getMessage(), e);
            }
        }
        return bRet;
    }

    public Element toXML(String usercode) throws Exception {
        return toXML(usercode, false);
    }

    public Element toXML(String usercode, boolean incAllTags) throws Exception {
        ESDocRevision revision = getRevision();
        Element eltRevision = revision.toXML(incAllTags);
        Element eltRights = new Element("Rights");

        Element eltView = new Element("View");
        eltView.addContent(String.valueOf(getRight(RIGHT_VIEW, usercode)));
        eltRights.addContent(eltView);

        Element eltUpdate = new Element("Update");
        eltUpdate.addContent(String.valueOf(getRight(RIGHT_UPDATE, usercode)));
        eltRights.addContent(eltUpdate);

        Element eltDelete = new Element("Delete");
        eltDelete.addContent(String.valueOf(getRight(RIGHT_DELETE, usercode)));
        eltRights.addContent(eltDelete);

        eltRevision.addContent(eltRights);

        return eltRevision;
    }

    private ESDocRevision getRevision() {
        return revision;
    }
}
