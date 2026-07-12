package es.cls.dms.constants;

/**
 * @author ara
 *
 */
public interface DmsQueries
{
     public static final String INNER_JOIN                     = " INNER JOIN ";
     public static final String LEFT_JOIN                      = " LEFT JOIN ";
     public static final String JOIN                           = " JOIN ";
     public static final String LIKE                           = " LIKE ";
     public static final String FULL_OUTER_JOIN                = " FULL OUTER JOIN ";
     public static final String GENERAL_SELECT                 = " SELECT {0} FROM ";
     public static final String TABLE_SELECT                   = "( SELECT {0} FROM {1} {2}) {3}";
     public static final String ON_EXPRESSION                  = " ON ";
     public static final String AND_EXPRESSION                 = " AND ";
     public static final String QUESTION_MARK                 = " ? ";
     public static final String WHERE_EXPRESSION               = " WHERE ";
     public static final String OR_EXPRESSION                  = " OR ";
     public static final String DOT                            = ".";
     public static final String SPACE                          = " ";
     public static final String STAR                           = " * ";
     public static final String EQUAL_EXPRESSION               = " = ";
     public static final String NOT_EQUAL_EXPRESSION           = " != ";
     public static final String NOT_EQUAL_EXPRESSION_VALUE     = " != ?";
     public static final String EQUAL_EXPRESSION_VALUE         = " = ?";
     public static final String NOT_EXPRESSION                 = " NOT ";
     public static final String EXISTS_EXPRESSION              = " EXISTS ";
     public static final String UNION                          = " UNION ";
     public static final String SET_EXPRESSION                 = " SET ";
     
     public static final String IN_EXPRESSION                  = " IN ";
     public static final String OPENING_BRACKET                = " ( ";
     public static final String CLOSING_BRACKET                = " ) ";
     public static final String OPENING_SQUARE_BRACKET         = "[";
     public static final String CLOSING_SQUARE_BRACKET         = "]";
     public static final String COMMA                          = " , ";
     
     public static final String SIMPLE_DOUBLY_QUOTE            = "\''";
     public static final String SIMPLE_QUOTE                   = "\'";
     public static final String SEPERATOR                      = "_";
     public static final String SIMPLE_CRITERIA                = " {0}.{1} ";
     public static final String EQUAL_CRITERIA                 = " {0} = {1} ";
     
     public static final String TRUE                           = "'true'";
     public static final String SELECT_EXPRESSION              = " SELECT ";
     public static final String ORDER_EXPRESSION               = " ORDER BY ";
     public static final String FROM_EXPRESSION                = " FROM ";
     public static final String DELETE_EXPRESSION              = " DELETE ";
     public static final String UPDATE_EXPRESSION              = " UPDATE ";
     public static final String TEMPSAVEDELETEDITEM            = "DMSTMP_DELETEDITEM";
     public static final String HDSNODE                        = "HDSNODE";
     public static final String INSERT_INTO_EXPRESSON          = " INSERT INTO ";
     public static final String NODE_ID                        = "NODEID";
     public static final String DESC = " DESC ";
     public static final String FIELD_NAME_SEPARATOR           = "^";
     public static final String FIELD_NAME_SEPARATOR_CRITERIA  = "{0}^{1}";
     public static final String GET_ALL_CONTENT_TYPES_FOR_NODE = "SELECT content.dkey, tbl.tablename from DMSNODE_CTTYPE HDS, dmscontenttype content, CSTABLES tbl  WHERE content.dkey = HDS.CONTENTTYPEID  and tbl.dkey = content.cstableid and (NODEID = {0} OR {0} = -99) and content.type = ''{1}''";
     public static final String GET_RECENT_CONTENT_TYPES       = "SELECT DISTINCT dkey, tablename " + "FROM (  " + "     SELECT content.dkey, "
                                                                         + "         tbl.tablename, "
                                                                         + "         row_number() over (order by docs.dkey desc) r  "
                                                                         + "     FROM CSDOCS docs,    " + "         dmscontenttype content,    "
                                                                         + "         CSTABLES tbl  "
                                                                         + "     WHERE tbl.TABLENAME = docs.TABLENAME  AND "
                                                                         + "         tbl.dkey     = content.cstableid  AND "
                                                                         + "         docs.current_version = 'true'  ) recent" + " WHERE r <= 20 "
                                                                         + "order by dkey asc";
     
     public static final String GET_RECORD_CONTENT_TYPE        = "SELECT DKEY FROM DMSCONTENTTYPE WHERE TYPE = 3 ORDER BY DKEY ASC";
     public static final String GET_TYPE_CONTENT_TYPE          = "SELECT TYPE FROM DMSCONTENTTYPE CONTENT, CSTABLES TBL WHERE TBL.DKEY = CONTENT.CSTABLEID AND TBL.TABLENAME = ''{0}''";
     public static final String GET_NODES_TEMPSAVEDELETEDITEM  = "SELECT 1 FROM DMSTMP_DELETEDITEM WHERE TABLENAME = ''HDSNODE'' AND RECORDKEY IN ({0})";
     
     public static final String AIS_MANAGER_URL_PREFIX         = "AisManager?Action=ViewDoc&Location=";
     
     public static final String GET_RECENT_FILES_QUERY         = "SELECT DISTINCT RECORDKEY,TABLENAME,CREDATE FROM CSDOCS WHERE CREUSER=? "
                                                                         + "AND RECORDKEY NOT IN (SELECT RECORDKEY FROM {0}) ORDER BY CREDATE DESC";
     
     public static final String CHECK_DOCUMENT_DUPLICATE       = "SELECT RECORDKEY FROM CSDOCS WHERE TABLENAME = ? AND UPPER(DOCNAME) = UPPER(?) AND RECORDKEY IN ({0})";
     
     public static final String GET_NODE_RELATED_TABLE         = "SELECT C1.tablename FROM cstables C1, {0} C2, {1} C3 "
                                                                         + "WHERE C3.NODEID = ? AND C2.DKEY = C3.CONTENTTYPEID AND C1.DKEY = C2.CSTABLEID;";
     
     public static final String GET_CTTYPE_FOLDER              = "SELECT DCNT.NAME,DCNT.CSTABLEID ,DCNT.DKEY TEMPLATECNTID,TEMPLATE_INSERT,TEMPLATE_VIEW,TEMPLATE_UPDATE "
                                                                         + "FROM {0} HDSCNT INNER JOIN DMSCONTENTTYPE DCNT ON HDSCNT.CONTENTTYPEID = DCNT.DKEY WHERE HDSCNT.NODEID = ? ORDER BY CONTENTTYPEORDER";
     
     
}