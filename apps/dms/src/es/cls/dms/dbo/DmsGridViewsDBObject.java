package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.db.DBUtil.Field;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;

public class DmsGridViewsDBObject extends DMSObject {

    public static class TABLE {
        public static final String TABLE_NAME = "DMS_GRID_VIEWS";

        public static final String DKEY = "DKEY";
        public static final String VIEWNAME = "VIEWNAME";
        public static final String FORGRID = "FORGRID";
        public static final String NODE_ID = "NODE_ID";
        public static final String IS_DEFAULT = "IS_DEFAULT";
        public static final String USER_CODE = "USER_CODE";

    }

    public String getIsDeafult() {
        return (String) getAttribute(TABLE.IS_DEFAULT);
    }

    public void setIsDeafult(String value) {
        this.setAttribute(TABLE.IS_DEFAULT, value);
    }

    public String getViewName() {
        return (String) getAttribute(TABLE.VIEWNAME);
    }

    public void setViewName(String value) {
        this.setAttribute(TABLE.VIEWNAME, value);
    }

    public String getForGrid() {
        return (String) getAttribute(TABLE.FORGRID);
    }

    public void setForGrid(String value) {
        this.setAttribute(TABLE.FORGRID, value);
    }

    public String getNodeId() {
        return (String) getAttribute(TABLE.NODE_ID);
    }

    public void setNodeId(String value) {
        this.setAttribute(TABLE.NODE_ID, value);
    }

    public String getUserCode() {
        return (String) getAttribute(TABLE.USER_CODE);
    }

    public void setUserCode(String value) {
        this.setAttribute(TABLE.USER_CODE, value);
    }

    public DmsGridViewsDBObject() throws Exception {
        super(TABLE.TABLE_NAME);
    }

    public DmsGridViewsDBObject(String Dkey) throws Exception {
        super(TABLE.TABLE_NAME, Dkey);
    }

    public static DmsGridViewsDBObject getDefaultViewByNode(String nodeId, String userCode) throws DMSException {
        ObjectsFactory<DmsGridViewsDBObject> objectsFactory = null;
        List<Field> vFieldsWhere = null;
        try {
            objectsFactory = new ObjectsFactory<DmsGridViewsDBObject>(DmsGridViewsDBObject.class, DMSService.DBName,
                    TABLE.TABLE_NAME);
            vFieldsWhere = new ArrayList<>();
            vFieldsWhere.add(new Field(TABLE.NODE_ID, nodeId, Types.VARCHAR));
            vFieldsWhere.add(new Field(TABLE.IS_DEFAULT, "true", Types.VARCHAR));
            vFieldsWhere.add(new Field(TABLE.USER_CODE, userCode, Types.VARCHAR));

            return objectsFactory.GetObject(DmsStaticData.getInstance().getDmsTablesMap().get(TABLE.TABLE_NAME),
                    vFieldsWhere, false,null);
        } catch (Exception e) {
            throw new DMSException(DMS_ERROR.GRID_VIEW_ERROR, e);
        }

    }

    public static DmsGridViewsDBObject getDefaultView() throws DMSException {
        ObjectsFactory<DmsGridViewsDBObject> objectsFactory = null;
        try {
            objectsFactory = new ObjectsFactory<DmsGridViewsDBObject>(DmsGridViewsDBObject.class, DMSService.DBName,
                    TABLE.TABLE_NAME);
            return objectsFactory.GetObject("SELECT * FROM " + TABLE.TABLE_NAME + " WHERE (" + TABLE.NODE_ID
                    + " ='' OR " + TABLE.NODE_ID + " IS NULL) AND (" + TABLE.USER_CODE + " ='' OR " + TABLE.USER_CODE
                    + " IS NULL) AND IS_DEFAULT='true'");
        } catch (Exception e) {
            throw new DMSException(DMS_ERROR.GRID_VIEW_ERROR, e);
        }
    }

}
