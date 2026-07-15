/*
 * Created on 4 oct. 2004
 *
 * To change the template for this generated file go to Window&gt;Preferences&gt;Java&gt;Code
 * Generation&gt;Code and Comments
 */
package es.cls.ais;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import es.cls.ais.tools.tifftools;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.GenericRightManager;
import es.cls.core.security.right.RightItem;
import es.cls.core.service.ServiceManager;
import es.cls.core.sysobjects.Role;
import es.cls.core.sysobjects.User;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;

/**
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 *
 * <br/>
 * $Revision: 1.1 $
 * <br/>
 * $Date: 2017/06/21 08:12:09 $
 */
public class aisRight extends GenericRightManager {

    public static final String  MASK_TABLE_NAME  = "CSAIS_MASK";

    public static final String  READRIGHT        = "DOCUMENT.READ";

    public static final String  WRITERIGHT       = "DOCUMENT.WRITE";

    public static final String  _DELETERIGHT     = "DOCUMENT.DELETE";

    public static final String  _ISREF           = "DOCUMENT.ISREF";

    public static final String  _OCR             = "DOCUMENT.OCR";

    private static final String TAG_FROM         = " from ";

    private static final String TAG_WHERE        = " where ";

    private static final String TAG_SELECT       = "select ";

    private static final String TAG_AIS_KEY      = "AIS_KEY";

    private static final String TAG_MASK_TYPE    = "MASK_TYPE";

    private static final String TAG_AIS_MASK_KEY = "AIS_MASK_KEY";

    private static final String TAG_R_SUPPID     = "R_SUPPID";

    private static final String TAG_R_KEY        = "R_KEY";

    private boolean             exclusiveMode;

    public aisRight(String dbName, String serviceName, boolean mode, boolean exclusiveMode) {
        super(dbName, serviceName, mode);
        this.exclusiveMode = exclusiveMode;
    }

    private Vector<Long> getAisRightDBKey(String userName, String uri, String page, boolean mode) {

        Actor actor = null;
        RightItem rightItem = null;
        List<String> roleLst = null;
        Vector<Long> vList = null;
        Vector<Long> l;
        vList = new Vector<Long>();
        try {
            //
            // Récupérer la liste des roles de l'utilisateur
            //
            if (mode) {
                User user = new User(userName);
                roleLst = user.getRoles(false);

                rightItem = new RightItem(
                        strServicename,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri + "-" + page,
                        new Boolean(true),
                        READRIGHT);

                for (int i = 0; i < roleLst.size(); i++) {
                    actor = new Actor(Actor.ActorType.STR_ROLE, roleLst.get(i));
                    l = getRightKeyList(actor, rightItem);
                    for (int j = 0; j < l.size(); j++) {
                        Long tmpLong = l.get(j);
                        vList.add(new Long(tmpLong.longValue()));
                    }
                }
            }
            else {
                actor = new Actor(Actor.ActorType.STR_ROLE, userName);
                rightItem = new RightItem(
                        strServicename,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri + "-" + page,
                        new Boolean(true),
                        READRIGHT);
                l = getRightKeyList(actor, rightItem);
                for (int i = 0; i < l.size(); i++) {
                    Long tmpLong = l.get(i);
                    vList.add(new Long(tmpLong.longValue()));
                }
            }

        }
        catch (Exception e) {
            clsStaticData.tra.debug("Can't acces AisRightManager " + e.getMessage());
            vList = null;
        }

        return (vList);
    }

    /**
     * @deprecated hasMaskRegion now search for typezone in (0,5)
     * @param userName
     * @param uri
     * @param page
     * @param typeZone
     * @return true if region exist
     */
    @Deprecated
    public boolean hasMaskRegion(String userName, String uri, String page, int typeZone) {
        clsStaticData.tra.info("DEPRECATED getMaskRegion now return typezo in (0,5) not only typezone " + typeZone);
        return hasMaskRegion(userName, uri, page);
    }

    public boolean hasMaskRegion(String userName, String uri, String page) {
        boolean retour = false;
        Vector<Long> vList = null;
        String strSQL = null;
        ResultSet rsMask = null;
        DBUtil dbUtil = null;

        try {
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            dbUtil = new DBUtil(strStorageDBName);
            vList = getAisRightDBKey(userName, uri, page, true);
            for (int i = 0; i < vList.size(); i++) {
                Long aiskey = vList.get(i);

                strSQL = TAG_SELECT + "MASK_TOP,MASK_LEFT,MASK_WIDTH,MASK_HEIGHT" + TAG_FROM + MASK_TABLE_NAME + TAG_WHERE + "AIS_KEY= ?";
                strSQL += " AND (MASK_TYPE = ? OR MASK_TYPE = ?)"; // typeZone
                // ;

                vFieldsWhere.add(new DBUtil.Field(
                        TAG_AIS_KEY,
                        aiskey.longValue(),
                        java.sql.Types.NUMERIC));
                vFieldsWhere.add(new DBUtil.Field(
                        TAG_MASK_TYPE,
                        maskRgn.TYPE_MASK,
                        java.sql.Types.NUMERIC));
                vFieldsWhere.add(new DBUtil.Field(
                        TAG_MASK_TYPE,
                        maskRgn.TYPE_HIGHLIGHTMASK,
                        java.sql.Types.NUMERIC));
                rsMask = dbUtil.execQueryPrepareStatement(MASK_TABLE_NAME, strSQL, vFieldsWhere);
                rsMask.last();
                clsStaticData.tra.info("result : " + rsMask.getRow());
                if (rsMask.getRow() > 0) {
                    retour = true;
                    i = vList.size();
                }

            }
        }
        catch (Exception e) {
            clsStaticData.tra.debug(e.toString());
        }
        finally {
            DBUtil.closeRS(rsMask);
            DBUtil.close(dbUtil);
        }

        return retour;
    }

    /**
     * @deprecated getMaskRegion now return all typezone in (0,5)
     * @param userName
     * @param uri
     * @param page
     * @param typeZone
     * @return true if region exist
     */
    @Deprecated
    public Vector<maskRgn> getMaskRegion(String userName, String uri, String page, int typeZone) {
        clsStaticData.tra.warn("DEPRECATED getMaskRegion now return typezo in (0,5) not only typezone " + typeZone);
        return getMaskRegion(userName, uri, page);
    }

    public Vector<maskRgn> getMaskRegion(String userName, String uri, String page) {
        Vector<Long> vList = null;
        Vector<maskRgn> vListMask = null;
        String strSQL = null;
        ResultSet rsMask = null;
        DBUtil dbUtil = null;

        vListMask = new Vector<maskRgn>();
        try {
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            dbUtil = new DBUtil(strStorageDBName);
            vList = getAisRightDBKey(userName, uri, page, true);
            for (int i = 0; i < vList.size(); i++) {
                Long aiskey = vList.get(i);

                strSQL = TAG_SELECT + "AIS_MASK_KEY,MASK_ZONENAME,MASK_TYPE,MASK_TOP,MASK_LEFT,MASK_WIDTH,MASK_HEIGHT" + TAG_FROM + MASK_TABLE_NAME + TAG_WHERE + "AIS_KEY= ?";
                strSQL += " and (MASK_TYPE = ? OR MASK_TYPE = ? )"; // typeZone
                // ;
                vFieldsWhere.add(new DBUtil.Field(
                        TAG_AIS_KEY,
                        aiskey.longValue(),
                        java.sql.Types.NUMERIC));
                vFieldsWhere.add(new DBUtil.Field(
                        TAG_MASK_TYPE,
                        maskRgn.TYPE_MASK,
                        java.sql.Types.NUMERIC));
                vFieldsWhere.add(new DBUtil.Field(
                        TAG_MASK_TYPE,
                        maskRgn.TYPE_HIGHLIGHTMASK,
                        java.sql.Types.NUMERIC));
                clsStaticData.tra.debug(strSQL);
                rsMask = dbUtil.execQueryPrepareStatement(MASK_TABLE_NAME, strSQL, vFieldsWhere);

                while (rsMask.next()) {

                    Rectangle r = new Rectangle(
                            rsMask.getInt("MASK_LEFT"),
                            rsMask.getInt("MASK_TOP"),
                            rsMask.getInt("MASK_WIDTH"),
                            rsMask.getInt("MASK_HEIGHT"));

                    maskRgn mask;
                    int type = rsMask.getInt(TAG_MASK_TYPE);
                    String name = rsMask.getString("MASK_ZONENAME");
                    Color c = new Color(0, 0, 0);
                    if (type == maskRgn.TYPE_HIGHLIGHTMASK) {
                        c = maskRgn.nameToColor(name);
                    }

                    mask = new maskRgn(
                            name,
                            type,
                            0,
                            rsMask.getInt(TAG_AIS_MASK_KEY),
                            r,
                            "",
                            "",
                            uri,
                            c,
                            null,
                            1,
                            0);

                    vListMask.add(mask);
                }

            }
        }
        catch (Exception e) {
            vListMask = null;
        }
        finally {
            DBUtil.closeRS(rsMask);
            DBUtil.close(dbUtil);
        }

        return vListMask;

    }

    private void updatePage(aisJai picture, maskRgnList maskList, int pageNumber) {
        ArrayList<maskRgn> list = maskList.getVector();

        if ((list.size() > 0) || (maskList.getOrientation(pageNumber) != 0)) {
            if (maskList.getOrientation(pageNumber) != 0) {
                picture.freeRotate(maskList.getOrientation(pageNumber));
            }
            if (list.size() > 0) {
                maskRgn m = list.get(0);
                for (int i = 0; i < list.size() + 0; i++) {
                    m = list.get(i);
                    if (m.getTypeZone() == maskRgn.TYPE_CROP) {
                        Rectangle r = m.getMaskRgn();
                        picture.addMaskToPicture(r.x, r.y, r.width, r.height, m.getColorRgn());
                    }
                    else if (m.getTypeZone() == maskRgn.TYPE_TEXT) {
                        Point p = new Point(m.getX(), m.getY());
                        picture.addTextToPicture(m.getName(), p, m.getFont());
                    }
                    else if (m.getTypeZone() == maskRgn.TYPE_LINE) {
                        Rectangle r = m.getMaskRgn();
                        if (m.getOrientation() == maskRgn.ORIENT_NE_TO_SW) {
                            picture.addLineToPicture(r.x + r.width,
                                                     r.y,
                                                     r.x,
                                                     r.y + r.height,
                                                     m.getColorRgn(),
                                                     m.getLineWidth());
                        }
                        else {
                            picture.addLineToPicture(r.x,
                                                     r.y,
                                                     r.x + r.width,
                                                     r.y + r.height,
                                                     m.getColorRgn(),
                                                     m.getLineWidth());
                        }
                    }
                }
            }
        }
    }

    public int EraseZoneAndWriteMarks(maskRgnList maskList) {
        int retour = -1;
        ArrayList<maskRgn> list = maskList.getVector();
        File f = null;

        if ((list.size() > 0) || (maskList.hasRotation())) {
            try {
                aisJai picture = new aisJai();
                maskRgn m = null;
                String uri = maskList.getURIDoc();

                if (list.size() > 0) {
                    m = list.get(0);
                    uri = m.getURIDoc();
                }

                ESURI esuri = URISolver.resolve(uri, null);
                // String filename = uri.obtainHttpFile();
                String filename = esuri.obtainFile();

                if (picture.loadPicture(filename, 1) != -1) {
                    int nbPage = picture.getMaxPage();
                    // // fichier multitiff
                    if (nbPage > 1) {
                        tifftools tools = new tifftools();
                        tools.addURi(uri);
                        Vector<aisJai> page = tools.ExplodeVector();
                        if (page != null && page.size() > 0) {
                            // //
                            // // Appliquer les zones a detruire
                            // // sur la page en fonction du vecteur
                            // // remonte par l'application.
                            // //
                            try {
                                if (m != null) {
                                    int index = m.getURI().lastIndexOf('-');
                                    String strPage = m.getURI().substring(index + 1,
                                                                          m.getURI().length());
                                    if (index > 0) {
                                        int pageNumber = new Integer(strPage).intValue();
                                        picture = page.get(pageNumber - 1);
                                        updatePage(picture, maskList, pageNumber);
                                    }
                                    page.set(new Integer(strPage).intValue() - 1, picture);
                                }
                                else {
                                    for (int i = 0; i < page.size(); i++) {
                                        if (maskList.getOrientation(i + 1) != 0) {
                                            picture = page.get(i);
                                            updatePage(picture, maskList, i + 1);
                                        }
                                    }
                                }
                                f = File.createTempFile("mergetiff",
                                                        ".tif",
                                                        new File(
                                                                System.getProperty("java.io.tmpdir")));
                                tools.mergeMultiTiff(f.getAbsolutePath());
                                tools.removeURIs();
                            }
                            catch (Exception e) {
                                clsStaticData.tra.info(e.getMessage());
                            }
                        }
                    }
                    else {
                        updatePage(picture, maskList, 1);
                        f = File.createTempFile("upd",
                                                filename.substring(filename.lastIndexOf('.')),
                                                new File(System.getProperty("java.io.tmpdir")));
                        picture.writePictureToFile(f.getAbsolutePath(), picture.getFormat());
                    }
                }

                // if update was done
                if (f != null) {
                    ESDocAPI doc = new ESDocAPI(uri);
                    ESDocParams param = new ESDocParams(f);
                    param.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
                    doc.lock();
                    doc.replaceRevision(param);
                    doc.unlock();
                    retour = 0;
                }
            }
            catch (Exception e) {
                clsStaticData.tra.info(e.getMessage());
            }
            finally {
                if (f != null) {
                    f.delete();
                }
            }
        }
        return retour;
    }

    private int updateMask(maskRgn mask) {
        int retour = 0;
        DBUtil dbUtil = null;
        if (!mask.equals(new Rectangle(0, 0, 0, 0))) {
            try {
                dbUtil = new DBUtil(strStorageDBName);
                String strSQL;
                Rectangle r = mask.getMaskRgn();
                strSQL = "UPDATE " + MASK_TABLE_NAME + " SET MASK_TOP=" + r.y + ",MASK_LEFT=" + r.x + ",MASK_WIDTH=" + r.width + ",MASK_HEIGHT=" + r.height + ",MASK_TYPE=" + mask.getTypeZone() + " WHERE AIS_MASK_KEY=" + mask.getDBMaskKey();
                clsStaticData.tra.debug(strSQL);
                dbUtil.executeUpdate(strSQL);
            }
            catch (SQLException e) {
                clsStaticData.tra.info(e.getMessage());
                retour = -1;
            }
            catch (Exception e) {
                clsStaticData.tra.info(e.getMessage());
                retour = -1;
            }
            finally {
                DBUtil.close(dbUtil);
            }
        }
        else {
            retour = 0;
        }
        return (retour);
    }

    private int getDBKeyFromMask(maskRgn mask) {
        int returnKey = -1;
        Vector<Long> vList;
        String strURI = mask.getURI();
        String strPage = strURI.substring(strURI.indexOf("-") + 1);
        strURI = strURI.substring(0, strURI.indexOf("-"));
        vList = getAisRightDBKey(mask.getRole(), strURI, strPage, false);
        if (vList.size() > 0) {
            Long key = vList.get(0);
            returnKey = key.intValue();
        }
        return returnKey;
    }

    private int insertMask(maskRgn mask) {
        int retour = 0;
        DBUtil dbUtil = null;
        int aisKey = -1;
        if (!mask.equals(new Rectangle(0, 0, 0, 0))) {
            if ((aisKey = getDBKeyFromMask(mask)) != -1) {
                try {
                    dbUtil = new DBUtil(strStorageDBName);
                    String strSQL;
                    Rectangle r = mask.getMaskRgn();
                    String name = mask.getFullName();

                    strSQL = "INSERT INTO " + MASK_TABLE_NAME + " (AIS_KEY,MASK_LEFT,MASK_TOP,MASK_WIDTH,MASK_HEIGHT,MASK_ZONENAME,MASK_TYPE) VALUES(" + aisKey + "," + r.x + "," + r.y + "," + r.width + "," + r.height + "," + "\'" + name + "\'" + "," + mask.getTypeZone() + ")";
                    clsStaticData.tra.debug(strSQL);
                    dbUtil.execInsert(strSQL);

                }
                catch (SQLException e) {
                    clsStaticData.tra.info(e.getMessage());
                    retour = -1;
                }
                catch (Exception e) {
                    clsStaticData.tra.info(e.getMessage());
                    retour = -1;
                }
                finally {
                    DBUtil.close(dbUtil);
                }
            }
            else {
                Actor actor = new Actor(Actor.ActorType.STR_ROLE, mask.getRole());
                try {
                    RightItem rightItem = new RightItem(
                            strServicename,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.L_DEFAULT_VALUE,
                            mask.getURI(),
                            new Boolean(true),
                            READRIGHT);
                    setActorRight(actor, rightItem);
                    rightItem = new RightItem(
                            strServicename,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.L_DEFAULT_VALUE,
                            mask.getURI(),
                            new Boolean(true),
                            WRITERIGHT);
                    setActorRight(actor, rightItem);
                    rightItem = new RightItem(
                            strServicename,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.L_DEFAULT_VALUE,
                            mask.getURI(),
                            new Boolean(true),
                            _DELETERIGHT);
                    setActorRight(actor, rightItem);
                    insertMask(mask);
                }
                catch (Exception e) {
                    clsStaticData.tra.info(e.getMessage());
                    retour = -1;

                }
            }
        }
        else {
            retour = 0;
        }
        return (retour);

    }

    private int deleteMask(maskRgn mask) {
        int retour = 0;
        DBUtil dbUtil = null;
        int aisKey = -1;
        aisKey = getDBKeyFromMask(mask);
        if (aisKey != -1) {
            try {
                dbUtil = new DBUtil(strStorageDBName);
                String strSQL;

                strSQL = "DELETE FROM " + MASK_TABLE_NAME + " WHERE AIS_MASK_KEY=" + mask.getDBMaskKey();
                clsStaticData.tra.debug(strSQL);
                dbUtil.execModify(strSQL);

            }
            catch (SQLException e) {
                clsStaticData.tra.info(e.getMessage());
                retour = -1;
            }
            catch (Exception e) {
                clsStaticData.tra.info(e.getMessage());
                retour = -1;
            }
            finally {
                DBUtil.close(dbUtil);
            }
        }
        return (retour);

    }

    public int updateMaskRegionList(maskRgnList maskList) {
        AisService service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        AisCache cache = service.getAisCache();
        int retour = 0;
        List<maskRgn> list = maskList.getVector();
        maskRgn mask;
        mask = null;
        boolean imageToUpdate = false;

        if (maskList.hasRotation()) {
            imageToUpdate = true;
        }

        for (int i = 0; i < list.size(); i++) {
            mask = list.get(i);
            if (mask != null) {
                int dkey = mask.getDBkey();
                switch (dkey) {
                case -1:
                    switch (mask.getTypeZone()) {
                    case maskRgn.TYPE_CROP:
                    case maskRgn.TYPE_LINE:
                    case maskRgn.TYPE_TEXT:
                        imageToUpdate = true;
                        break;
                    case maskRgn.TYPE_HIGHLIGHTMASK:
                    case maskRgn.TYPE_MASK:
                        retour = insertMask(mask);
                        break;
                    }
                    break;
                case -2:
                    retour = deleteMask(mask);
                    break;
                default:
                    switch (mask.getTypeZone()) {
                    case maskRgn.TYPE_CROP:
                    case maskRgn.TYPE_LINE:
                    case maskRgn.TYPE_TEXT:
                        imageToUpdate = true;
                        break;
                    case maskRgn.TYPE_HIGHLIGHTMASK:
                    case maskRgn.TYPE_MASK:
                        retour = updateMask(mask);
                        break;
                    }
                    break;
                }
            }

        }
        if (mask != null) {
            cache.purgeBrowserCache(mask.getURIDoc());
        }
        if (imageToUpdate) {
            // il y a des zones de l'image a effacer
            cache.purgeBrowserCache(maskList.getURI());
            retour = EraseZoneAndWriteMarks(maskList);
        }

        return retour;
    }

    public Vector<String> getReferenceListURI(String user) {
        Vector<String> vt = null;
        Vector<String> finalVector = null;
        try {
            Actor actor = new Actor(Actor.ActorType.STR_USER, user);
            RightItem r = new RightItem(
                    strServicename,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.L_DEFAULT_VALUE,
                    "%",
                    new Boolean(true),
                    _ISREF);
            vt = getRightSupInfoList(actor, r);
            for (int i = 0; i < vt.size(); i++) {
                String tmpString = vt.get(i);
                tmpString = tmpString.substring(0, tmpString.lastIndexOf("-"));
                vt.set(i, tmpString);
            }
            // tri du vecteur pour dedoublonner
            //

            finalVector = new Vector<String>();
            for (int i = 0; i < vt.size(); i++) {
                if (!finalVector.contains(vt.get(i))) {
                    finalVector.add(vt.get(i));
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
        return finalVector;
    }

    public boolean setMaskFromReference(String uri, String refURI, boolean deleteBefore) {
        boolean retour = false;
        DBUtil dbUtil = null;
        ResultSet rs = null;
        String strSQL = null;

        // ///
        // // L'URI de réréfence ne doit pas contenir l'information de page
        // // pour que la duplication soit complète sur toutes les pages
        // // Les droits associés a une image possèdent toujours l'info de la page
        // // ici -xxx ou xxx est la page. elle est retirée avant traitement
        // //
        if (refURI.lastIndexOf("-") != -1) {
            refURI = refURI.substring(0, refURI.lastIndexOf("-"));
        }

        try {
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            dbUtil = new DBUtil(strStorageDBName);
            strSQL = "select R_SUPPID from " + strStorageTablename + " where (R_SUPPID like ? and R_RULENAME= ?)";
            vFieldsWhere.add(new DBUtil.Field(TAG_R_SUPPID, refURI + "%"));
            vFieldsWhere.add(new DBUtil.Field("R_RULENAME", aisRight.READRIGHT));
            rs = dbUtil.execQueryPrepareStatement(strStorageTablename, strSQL, vFieldsWhere);
            while (rs.next()) {
                maskRgnList listRef = getAllMaskRegionList(rs.getString(TAG_R_SUPPID));
                if (listRef != null) {
                    String page = rs.getString(TAG_R_SUPPID).substring(rs.getString(TAG_R_SUPPID).lastIndexOf("-"));
                    maskRgnList listURI = getAllMaskRegionList(uri + page);
                    if (deleteBefore && listURI != null) {
                        for (int j = 0; j < listURI.getVector().size(); j++) {
                            deleteMask(listURI.getVector().get(j));
                        }
                    }
                    for (int i = 0; i < listRef.getVector().size(); i++) {
                        maskRgn m = listRef.getVector().get(i);
                        m.setURI(uri + page);
                        insertMask(m);
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
            retour = false;
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbUtil);
        }
        return retour;
    }

    public maskRgnList getAllMaskRegionList(String uri) {
        maskRgnList list;
        String strSQL = null;
        ResultSet rs = null;
        ResultSet rsMask = null;
        DBUtil dbUtil = null;
        list = new maskRgnList(uri);
        try {
            List<DBUtil.Field> vFieldsWhere = new Vector<DBUtil.Field>();
            dbUtil = new DBUtil(strStorageDBName);
            strSQL = TAG_SELECT + "R_KEY,R_ACTOR,R_ACTORTYPE" + TAG_FROM + strStorageTablename.toUpperCase() + TAG_WHERE + "R_SUPPID= ?";
            vFieldsWhere.add(new DBUtil.Field(TAG_R_SUPPID, uri));
            clsStaticData.tra.debug(strSQL);
            rs = dbUtil.execQueryPrepareStatement(strStorageTablename.toUpperCase(),
                                                  strSQL,
                                                  vFieldsWhere);
            while (rs.next()) {
                List<DBUtil.Field> vFieldWhere = new Vector<DBUtil.Field>();
                strSQL = TAG_SELECT + "AIS_MASK_KEY,MASK_ZONENAME,MASK_TYPE,MASK_TOP,MASK_LEFT,MASK_WIDTH,MASK_HEIGHT" + TAG_FROM + MASK_TABLE_NAME + TAG_WHERE + "AIS_KEY= ?";
                vFieldWhere.add(new DBUtil.Field(
                        TAG_AIS_KEY,
                        rs.getString(TAG_R_KEY),
                        java.sql.Types.NUMERIC));
                clsStaticData.tra.debug(strSQL);
                rsMask = dbUtil.execQueryPrepareStatement(strStorageTablename.toUpperCase(),
                                                          strSQL,
                                                          vFieldWhere);
                while (rsMask.next()) {
                    Rectangle r = new Rectangle(
                            rsMask.getInt("MASK_LEFT"),
                            rsMask.getInt("MASK_TOP"),
                            rsMask.getInt("MASK_WIDTH"),
                            rsMask.getInt("MASK_HEIGHT"));
                    maskRgn mask;
                    int key = rsMask.getInt(TAG_AIS_MASK_KEY);
                    int type = rsMask.getInt(TAG_MASK_TYPE);
                    String name = rsMask.getString("MASK_ZONENAME");
                    Color c = new Color(0, 0, 0);
                    if (type == maskRgn.TYPE_HIGHLIGHTMASK) {
                        c = maskRgn.nameToColor(name);
                    }

                    if (rs.getString("R_ACTORTYPE").equalsIgnoreCase("role")) {
                        mask = new maskRgn(
                                name,
                                type,
                                rs.getInt(TAG_R_KEY),
                                rsMask.getInt(TAG_AIS_MASK_KEY),
                                r,
                                rs.getString("R_ACTOR"),
                                "",
                                uri,
                                c,
                                null,
                                1,
                                0);
                    }
                    else {
                        mask = new maskRgn(
                                name,
                                type,
                                rs.getInt(TAG_R_KEY),
                                rsMask.getInt(TAG_AIS_MASK_KEY),
                                r,
                                "",
                                rs.getString("R_ACTOR"),
                                uri,
                                c,
                                null,
                                1,
                                0);
                    }
                    mask.setName(name + "  (" + key + ")");
                    list.addRgn(mask, mask.getName());
                }
                DBUtil.closeRS(rsMask);
                rsMask = null;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.debug(e.getMessage());
        }
        finally {
            DBUtil.closeRS(rsMask);
            DBUtil.closeRS(rs);
            DBUtil.close(dbUtil);
        }

        return list;
    }

    public boolean isExclusiveMode() {
        return exclusiveMode;
    }

    public int setAllRightFromList(String uri, Vector<aisRightItem> vList) {
        int retour;
        aisRightItem aisItem;

        retour = 0;
        for (int i = 0; i < vList.size(); i++) {
            aisItem = vList.get(i);
            RightItem rightItem = new RightItem(
                    strServicename,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.STR_DEFAULT_VALUE,
                    RightItem.L_DEFAULT_VALUE,
                    uri,
                    new Boolean("true"),
                    aisItem.getRightName());// ,new Boolean(aisItem.getValue()));
            Actor actor = new Actor(Actor.ActorType.STR_ROLE, aisItem.getRole());
            Boolean rightValue = new Boolean(aisItem.getValue());
            try {
                if (this.existActorRight(actor, rightItem) != -1) {
                    if (rightValue.booleanValue()) {
                        if (isActorRightFalse(actor, rightItem)) {
                            updateActorRight(actor, rightItem, rightValue.booleanValue());
                        }
                    }
                    else {
                        if (isActorRightTrue(actor, rightItem)) {
                            updateActorRight(actor, rightItem, rightValue.booleanValue());
                        }
                    }
                }
                else {
                    rightItem = new RightItem(
                            strServicename,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.STR_DEFAULT_VALUE,
                            RightItem.L_DEFAULT_VALUE,
                            uri,
                            new Boolean("true"),
                            aisItem.getRightName(),
                            rightValue);
                    if (rightValue.booleanValue()) {
                        setActorRight(actor, rightItem);
                    }
                    else {
                        unsetActorRight(actor, rightItem);
                    }
                }
                retour = 0;
            }
            catch (Exception e) {
                clsStaticData.tra.info(e.getMessage());
                retour = -1;
            }
        }
        return retour;
    }

    public Vector<aisRightItem> getAllRightForURI(String uri, boolean mode) {

        // TODO
        //
        // Le mode a true permet d'obtenir les droit meme si un enregistrement
        // n'est pas citer ds les tables AIS
        // a prevoir un parametre pour fixer cette valeur.
        // par d‚faut : a false sur l'appel depuis ESAIS.

        Actor actor = null;
        RightItem rightItem = null;
        List<String> roleLst = null;
        Vector<aisRightItem> vList = null;
        aisRightItem aisItem;

        vList = new Vector<aisRightItem>();
        try {
            //
            // Récupérer la liste des roles
            //
            Role r = new Role();
            roleLst = r.getlistName(false);
            for (int i = 0; i < roleLst.size(); i++) {
                actor = new Actor(Actor.ActorType.STR_ROLE, roleLst.get(i));
                rightItem = new RightItem(
                        strServicename,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri,
                        new Boolean(true),
                        READRIGHT);
                boolean value = false;

                if (this.existActorRight(actor, rightItem) != -1) {
                    value = this.isActorRightTrue(actor, rightItem);
                    aisItem = new aisRightItem(null, roleLst.get(i), READRIGHT, value);
                    vList.add(aisItem);
                }
                else {
                    if (!this.isExclusiveMode()) {
                        value = true;
                        if (mode) {
                            aisItem = new aisRightItem(null, roleLst.get(i), READRIGHT, value);
                            vList.add(aisItem);
                        }
                    }
                    else {
                        value = false;
                        aisItem = new aisRightItem(null, roleLst.get(i), READRIGHT, value);
                        vList.add(aisItem);
                    }
                }

                rightItem = new RightItem(
                        strServicename,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri,
                        new Boolean(true),
                        WRITERIGHT);
                value = false;
                if (this.existActorRight(actor, rightItem) != -1) {
                    value = this.isActorRightTrue(actor, rightItem);
                    aisItem = new aisRightItem(null, roleLst.get(i), WRITERIGHT, value);
                    vList.add(aisItem);
                }
                else {
                    if (!this.isExclusiveMode()) {
                        value = true;
                        if (mode) {
                            aisItem = new aisRightItem(null, roleLst.get(i), WRITERIGHT, value);
                            vList.add(aisItem);
                        }
                    }
                    else {
                        value = false;
                        aisItem = new aisRightItem(null, roleLst.get(i), WRITERIGHT, value);
                        vList.add(aisItem);
                    }
                }

                rightItem = new RightItem(
                        strServicename,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.STR_DEFAULT_VALUE,
                        RightItem.L_DEFAULT_VALUE,
                        uri,
                        new Boolean(true),
                        _DELETERIGHT);
                value = false;
                if (this.existActorRight(actor, rightItem) != -1) {
                    value = this.isActorRightTrue(actor, rightItem);
                    aisItem = new aisRightItem(null, roleLst.get(i), _DELETERIGHT, value);
                    vList.add(aisItem);
                }
                else {
                    if (!this.isExclusiveMode()) {
                        value = true;
                        if (mode) {
                            aisItem = new aisRightItem(null, roleLst.get(i), _DELETERIGHT, value);
                            vList.add(aisItem);
                        }
                    }
                    else {
                        value = false;
                        aisItem = new aisRightItem(null, roleLst.get(i), _DELETERIGHT, value);
                        vList.add(aisItem);
                    }
                }
            }
        }
        catch (Exception e) {
            clsStaticData.tra.debug("Can't acces AisRightManager " + e.getMessage());
            vList = null;
        }

        return (vList);
    }

    public boolean isActorRightTrue(Actor actor, RightItem right) throws Exception {
        boolean bReturn = false;
        AisService service = (AisService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_AIS);
        if (service.getFundamentalRightList().contains(right.getRightName())) {
            bReturn = super.isActorRightTrue(actor, right);
        }
        else {
            bReturn = super.isActorRightFalse(actor, right);
        }

        return bReturn;
    }

    public static void main(String[] args) {
    }
}
