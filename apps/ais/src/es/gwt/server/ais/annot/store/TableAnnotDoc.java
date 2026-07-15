package es.gwt.server.ais.annot.store;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.json.simple.JSONValue;

import es.cls.core.clsStaticData;
import es.cls.core.db.Connections;
import es.cls.core.db.DBUtil;
import es.cls.core.db.sqlabstract.SQLTable;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.gwt.shared.ais.Annotation;
import es.gwt.shared.ais.Annotation.Font;
import es.gwt.shared.ais.Annotation.FontStyle;
import es.gwt.shared.ais.Annotation.Type;


/**
 *  Storage for documents annotations
 *  
 *  <br/>$Revision: 1.1 $
 *  <br/>$Date: 2017/06/21 08:12:16 $
 */
public class TableAnnotDoc extends SQLTable {

    static private final String TABLENAME = "CSANNOTDOC";
    static private final String TABLEID = "CREATEID_" + TABLENAME;

    static private final String COL_DKEY        = "dKey";
    static private final String COL_DOCURI      = "DocURI";
    static private final String COL_PAGEINDEX   = "PageIndex";
    static private final String COL_AUTHOR      = "Author";
    static private final String COL_TEXT        = "Text";
    static private final String COL_FONT        = "Font";
    static private final String COL_STYLES      = "Styles";
    static private final String COL_FONTSIZE    = "FontSize";
    static private final String COL_CREATEDATE  = "CreateDate";
    static private final String COL_MODIFYDATE  = "ModifyDate";
    static private final String COL_TYPE        = "Type";
    static private final String COL_CLIENTX     = "ClientX";
    static private final String COL_CLIENTY     = "ClientY";
    static private final String COL_WIDTH       = "Width";
    static private final String COL_HEIGHT      = "Height";
    static private final String COL_COLOR       = "Color";
    static private final String COL_PROPERTIES  = "Properties";


    //------------------------------------------
    //      Constructor

    protected TableAnnotDoc( String dbname ) throws Exception {
        super( dbname, TABLENAME, clsStaticData.dPortalDBName, TABLEID );
    }


    //------------------------------------------
    //      Writing labels

    /**
     * @param conn
     * @param uri
     * @param annot
     * @return
     * @throws Exception
     */
    protected int insert( Connections conn, String uri, Annotation annot ) throws Exception {
        int result = -1;

        Long dkey = new Long( Connections.obtainNewKey( this ) );
        Timestamp createdate = new Timestamp( System.currentTimeMillis() );
        
        // Record information
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_DKEY      , dkey ) );
        fields.add( new DBUtil.Field( COL_DOCURI    , uri ) );
        fields.add( new DBUtil.Field( COL_PAGEINDEX , new Integer( annot.getPageIndex() ) ) );
        fields.add( new DBUtil.Field( COL_AUTHOR    , annot.getUsercode() ) );
        fields.add( new DBUtil.Field( COL_TEXT      , annot.getText() ) );
        fields.add( new DBUtil.Field( COL_FONT      , annot.getFont(Font.ARIAL).name() ) );
        fields.add( new DBUtil.Field( COL_STYLES    , list_to_string( annot.getStyles() ) ) );
        fields.add( new DBUtil.Field( COL_FONTSIZE  , new Integer( annot.getFontSize(12) ) ) );
        fields.add( new DBUtil.Field( COL_CREATEDATE, createdate ) );
        fields.add( new DBUtil.Field( COL_MODIFYDATE, createdate ) );
        fields.add( new DBUtil.Field( COL_TYPE      , annot.getType().name() ) );
        fields.add( new DBUtil.Field( COL_CLIENTX   , new Integer( annot.getClientX() ) ) );
        fields.add( new DBUtil.Field( COL_CLIENTY   , new Integer( annot.getClientY() ) ) );
        fields.add( new DBUtil.Field( COL_WIDTH     , new Integer( annot.getWidth() ) ) );
        fields.add( new DBUtil.Field( COL_HEIGHT    , new Integer( annot.getHeight() ) ) );
        fields.add( new DBUtil.Field( COL_COLOR     , annot.getColor() ) );
        fields.add( new DBUtil.Field( COL_PROPERTIES, props_to_json( annot.getProperties() ) ) );

        result = insertRecord( conn, fields );
        if (result > 0) {
            annot.setId( dkey.toString() );
            annot.setCreateDate( createdate );
        }
        
        return result;
    }

    /**
     * @param conn
     * @param uri
     * @param annot
     * @return
     * @throws Exception
     */
    protected int update( Connections conn, String uri, Annotation annot ) throws Exception {
        int result = -1;

        Long dkey = Long.valueOf( annot.getId() );
        Timestamp modifydate = new Timestamp( System.currentTimeMillis() );

        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        wherefields.add( new DBUtil.Field( COL_DKEY, dkey ) );
        
        Vector<DBUtil.Field> fields = new Vector<DBUtil.Field>();
        fields.add( new DBUtil.Field( COL_DOCURI    , uri ) );
        fields.add( new DBUtil.Field( COL_PAGEINDEX , new Integer( annot.getPageIndex() ) ) );
        fields.add( new DBUtil.Field( COL_AUTHOR    , annot.getUsercode() ) );
        fields.add( new DBUtil.Field( COL_TEXT      , annot.getText() ) );
        fields.add( new DBUtil.Field( COL_FONT      , annot.getFont(Font.ARIAL).name() ) );
        fields.add( new DBUtil.Field( COL_STYLES    , list_to_string( annot.getStyles() ) ) );
        fields.add( new DBUtil.Field( COL_FONTSIZE  , new Integer( annot.getFontSize() ) ) );
        fields.add( new DBUtil.Field( COL_CREATEDATE, new Timestamp( annot.getCreateDate().getTime() ) ) );
        fields.add( new DBUtil.Field( COL_MODIFYDATE, modifydate ) );
        fields.add( new DBUtil.Field( COL_TYPE      , annot.getType().name() ) );
        fields.add( new DBUtil.Field( COL_CLIENTX   , new Integer( annot.getClientX() ) ) );
        fields.add( new DBUtil.Field( COL_CLIENTY   , new Integer( annot.getClientY() ) ) );
        fields.add( new DBUtil.Field( COL_WIDTH     , new Integer( annot.getWidth() ) ) );
        fields.add( new DBUtil.Field( COL_HEIGHT    , new Integer( annot.getHeight() ) ) );
        fields.add( new DBUtil.Field( COL_COLOR     , annot.getColor() ) );
        fields.add( new DBUtil.Field( COL_PROPERTIES, props_to_json( annot.getProperties() ) ) );

        result = updateRecord( conn, fields, wherefields );
        if (result > 0) {
            annot.setModifyDate( modifydate );
            initFullName(annot );
        }
        
        return result;
    }


    private void initFullName(Annotation annot) throws ESException {
        UserAPI userapi = new UserAPI(annot.getUsercode());
        String fullname = userapi.getUser().getUserFirstName() + " " + userapi.getUser().getUserLastName();
        annot.setFullname(fullname);
    }


    //------------------------------------------
    //      retrieving annotations

    /**
     * @param conn
     * @param id
     * @return
     * @throws Exception
     */
    protected Annotation query( Connections conn, String id ) throws Exception {
        Annotation result = null;
        
        Vector<Annotation> vec = query( conn, id, null, -1, null );
        if (vec.size() > 0) {
            result = vec.get( 0 );
        }
        
        return result;
    }
    
    /**
     * @param conn
     * @param uri
     * @param pageindex
     * @return
     * @throws Exception
     */
    protected Vector<Annotation> query( Connections conn, String uri, int pageindex, Type type ) throws Exception {
        return query( conn, null, uri, pageindex, (type!=null) ? type.toString():null );
    }
    

    //------------------------------------------
    //      Deleting annotations

    /**
     * @param conn
     * @param annot
     * @return
     * @throws Exception
     */
    protected int delete( Connections conn, Annotation annot ) throws Exception {
        int result = -1;

        if (annot.getId().equalsIgnoreCase( Annotation.NO_ID )) {
            throw new Exception( "Cannot delete annotation with no id" );
        }
        Long dkey = Long.valueOf( annot.getId() );
        
        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        wherefields.add( new DBUtil.Field( COL_DKEY, dkey ) );

        result = super.deleteRecord( conn, wherefields );
        /*if (result > 0) {
            annot.setId( Annotation.NO_ID );
        }*/
        
        return result;
    }

    /**
     * @param conn
     * @param uri
     * @param pageindex
     * @return
     * @throws Exception
     */
    protected int delete( Connections conn, String uri, int pageindex ) throws Exception {
        int result = -1;

        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        wherefields.add( new DBUtil.Field( COL_DOCURI, uri ) );
        if (pageindex != -1) {
            wherefields.add( new DBUtil.Field( COL_PAGEINDEX, new Integer( pageindex ) ) );
        }

        result = super.deleteRecord( conn, wherefields );
        
        return result;
    }
    
    /**
     * @param conn
     * @param uri
     * @param author
     * @param type
     * @return
     * @throws Exception
     */
    protected int delete( Connections conn, String uri, String author, Type type ) throws Exception {
        int result = -1;

        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        wherefields.add( new DBUtil.Field( COL_DOCURI, uri ) );
        wherefields.add( new DBUtil.Field( COL_AUTHOR, author ) );
        wherefields.add( new DBUtil.Field( COL_TYPE, type.name() ) );

        result = super.deleteRecord( conn, wherefields );
        
        return result;
    }

    protected int delete( Connections conn, String uri, int pageindex, Type type  ) throws Exception {
        int result = -1;

        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        wherefields.add( new DBUtil.Field( COL_DOCURI, uri ) );
        wherefields.add( new DBUtil.Field( COL_TYPE, type.name() ) );
        wherefields.add( new DBUtil.Field( COL_PAGEINDEX, new Integer( pageindex ) ) );

        result = super.deleteRecord( conn, wherefields );
        
        return result;
    }
    
    
    //===================================================================
    //      Privates
    
    private Vector<Annotation> query( Connections conn, String id, String uri, int pageindex, String type ) throws Exception {
        Vector<Annotation> result = new Vector<Annotation>();

        Vector<DBUtil.Field> wherefields = new Vector<DBUtil.Field>();
        if (id != null) {
            // Search by Id
            wherefields.add( new DBUtil.Field( COL_DKEY, Long.valueOf( id ) ) );
        }
        else {
            // Search by Document
            wherefields.add( new DBUtil.Field( COL_DOCURI, uri ) );
            if (pageindex != -1) {
                wherefields.add( new DBUtil.Field( COL_PAGEINDEX, new Integer( pageindex ) ) );
            }
            if (type != null) {
                wherefields.add( new DBUtil.Field( COL_TYPE, type ) );
            }
        }
        
        ResultSet rs = null;
        try {
            rs = query( conn, null, wherefields );
            if (rs != null) {
                while (rs.next()) {
                    Annotation annot = new Annotation(
                            rs.getString( COL_DKEY ),
                            rs.getInt   ( COL_PAGEINDEX  ),
                            rs.getString( COL_AUTHOR),
                            rs.getString( COL_TEXT       ),
                            Font.valueOf( rs.getString( COL_FONT ) ),
                            string_to_list( rs.getString( COL_STYLES ) ),
                            rs.getInt   ( COL_FONTSIZE   ),
                            rs.getDate  ( COL_CREATEDATE ),
                            rs.getDate  ( COL_MODIFYDATE ),
                            Type.valueOf( rs.getString( COL_TYPE ) ),
                            rs.getInt   ( COL_CLIENTX    ),
                            rs.getInt   ( COL_CLIENTY    ),
                            rs.getInt   ( COL_WIDTH      ),
                            rs.getInt   ( COL_HEIGHT     ),
                            rs.getString( COL_COLOR      ),
                            json_to_props( rs.getString( COL_PROPERTIES ) )
                            );
                    
                    initFullName(annot);
                    
                    result.add(  annot  );
                }
            }
        }
        finally {
            DBUtil.closeRS( rs );
        }

        return result;
    }
    
    private String list_to_string( List<FontStyle> list ) {
        StringBuilder sb = new StringBuilder();
        
        for (FontStyle ft : list) {
            
            if (sb.length() > 0) {
                sb.append( '+' );
            }
            sb.append( ft.name() );
        }
        
        return sb.toString();
    }

    private List<FontStyle> string_to_list( String info ) {
        ArrayList<FontStyle> result = new ArrayList<>();
        
        if (info != null && info.length() > 0) {
            for (String val : info.split( "\\+" )) {

                if (val.length() > 0) {
                    result.add( FontStyle.valueOf( val ) );
                }
            }
        }
        
        return result;
    }
    
    private String props_to_json( Annotation.Properties props ) {
        
        return (props == null) ? null : JSONValue.toJSONString( props );
    }
    
    private Annotation.Properties json_to_props( String props ) {
        Annotation.Properties result = null;
        
        if (props != null) {
            result = new Annotation.Properties();
            result.putAll( (Map<String,String>) JSONValue.parse( props ) );
        }
        
        return  result;
    }
}
