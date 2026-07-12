package es.cls.core.db.rs;

import java.io.InputStream;
import java.io.Reader;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.Array;
import java.sql.Blob;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.Date;
import java.sql.NClob;
import java.sql.Ref;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.RowId;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.antlr.grammar.v3.ANTLRParser.throwsSpec_return;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.sqlabstract.DBSpecificManager;
import es.cls.core.tools.ESException;


/**
 * 
 * Some queries selection (e.g. " SELECT 'columns', '*' FROM table ", without WHERE clause  ) may cause too long  execution time, specially if table contains a huge volume of data.
 * <br/>To avoid that, this class simulate a progressive data loading, as needed (NORMAL loading type  by default, see below).
 * 
 * <br/><br/>Insert into initial query and the list of parameters a limitation filter based on LIMIT/OFFSET SQL clauses, depending of database management system. After execution, the ResultSet object will be represented as a inner Page object
 * 
 * <br/>This class can also be used to load data from a specified page (LAZY loading type).
 * 
 * <br/><br/>2 loading types : 
 * <br/>NORMAL: The default mode. Data from next page will be loaded if the current page has no more data to read
 * <br/>LAZY : Only data of specified page will be loaded
 * 
 */
public class ESResultSet implements ResultSet {

    /**
     * inner class made to represent a page containing records
     *
     */
    private class Page {

        private int number;
        private String query;
        private List<Field> parameters;
        private ResultSet data;
        private boolean empty;
        private boolean cursorMoved;
        

        public int getNumber() {
            return number;
        }

        public String getQuery() {
            return query;
        }


        public List<Field> getParameters() {
            return parameters;
        }


        public ResultSet getData() {
            return data;
        }


        public boolean isEmpty() {
            return empty;
        }

        public boolean isCursorMoved() {
            return cursorMoved;
        }


        public void setCursorMoved(boolean cursorMoved) {
            this.cursorMoved = cursorMoved;
        }


        public void setResultSet(ResultSet resultSet) {
            this.data = resultSet;
        }


        public void setEmpty(boolean empty) {
            this.empty = empty;
        }


        /**
         * inner Page object constructor
         * @param pageNumber
         * @param query : the query executed (with SQL LIMIT filter)
         * @param parameters : the parameters used
         * @param data : data of page as a ResultSet object
         */
        public Page(int pageNumber, String query, List<Field> parameters, ResultSet data) {
            
            this.number=pageNumber;
            this.query=query;
            this.parameters=parameters;
            this.data=data;
            this.empty=false;
            this.cursorMoved=false;
        }

        /**
         * check if page is equals to an other page
         */
        @Override
        public boolean equals(Object p) {

            boolean equals=false;
            if(p instanceof Page) {

                Page page=(Page) p;

                if(page!=null) {

                    List<Field> parameters = getParameters();
                    String query=getQuery();
                    int number = getNumber();
                    // compare numbers
                    equals=  number == page.getNumber();

                    if(equals){

                        // compare queries
                        equals=query.equals(page.getQuery());

                        if( equals && (getParameters().size()==page.getParameters().size() ) ) {

                            // compare parameters
                            for (int i=0;i<parameters.size();i++) {

                                if(!parameters.get(i).equals( page.getParameters().get(i) ) ) {
                                    equals=false;
                                    break;
                                }
                            }
                        }
                    }
                }

            } else {
                equals=false;
            }

            return equals;
        }

        /**
         *  close page data
         * @throws SQLException
         */
        public void close() throws SQLException {

            if(getData()!=null) {
                if(getData().getStatement()!=null){
                    getData().getStatement().close();
                }
                getData().close();
                
            }
            setResultSet(null);
        }

    }



    private Page page;

    // initial query and parameters used 
    private String initialQuery;
    private List<DBUtil.Field> initialParameters;


    private int limit;
    private int scrollType;
    private int concurrencyType;
    private Connection connection;
    
    private String tableName;

    // fetch size attributes
    private int fetchSize;
    private static int MIN_FETCH_SIZE=100; 
    private static int MAX_FETCH_SIZE=5000;
    
    private DBSpecificManager dbSpecificManager;
    private DBUtil dbUtil;

    private boolean canApplyFilter;

    //LOAD TYPES
    
    public static enum MODE {

        NORMAL("TSH_KEY"),
        LAZY("TY_KEY");

        private String mode;

        MODE(String mode) {
            this.mode = mode;
        }

        public String get() {
            return mode;
        }

        @Override
        public String toString() {
            return mode;
        }
    }
    
    private MODE loadType;

    
    // GETTERS AND SETTERS

    /**
     * get the current page 
     * @return
     */
    public Page getPage() {
        return page;
    }


    // CONSTRUCTORS
    
    /**
     * 
     * @param query : the initial query to execute, without clauses or operators
     * @param parameters : the initial parameters 's list
     * @param scrollType : the ResultSet scroll type
     * @param concurrencyType : the ResultSet concurrency type
     * @param limit : the max number of data per page 
     * @param dbUtil
     * Default loading type : NORMAL
     * @throws ESException
     * @throws SQLException
     */
    public ESResultSet(String query,List<Field> parameters, int scrollType, int concurrencyType, int limit,DBUtil dbUtil) throws ESException, SQLException  {
        this(query, parameters, scrollType, concurrencyType, limit, 1,MODE.NORMAL,dbUtil,dbUtil.getDBConnection(), null);
    }
    
    
    public ESResultSet(String query,List<Field> parameters, int scrollType, int concurrencyType, int limit,DBUtil dbUtil, String tableName) throws ESException, SQLException  {
        this(query, parameters, scrollType, concurrencyType, limit, 1, MODE.NORMAL,dbUtil,dbUtil.getDBConnection(), tableName);
    }
    
    public ESResultSet(String query,List<Field> parameters, int limit,DBUtil dbUtil, MODE mode) throws ESException, SQLException  {
        this(query, parameters, -1, -1, limit, 1,mode,dbUtil,dbUtil.getDBConnection(), null);
    }
    
    public ESResultSet(String query,List<Field> parameters, int limit, int page, DBUtil dbUtil, MODE mode) throws ESException, SQLException  {
        this(query, parameters, -1, -1, limit, page, mode,dbUtil,dbUtil.getDBConnection(), null);
    }

    /**
     * 
     * @param query : the initial query to execute, without clauses or operators
     * @param parameters : the initial parameters 's list
     * @param scrollType : the ResultSet scroll type
     * @param concurrencyType : the ResultSet concurrency type
     * @param limit : the max number of data per page 
     * @param pageNumber : the number of page 
     * @param dbUtil
     * @throws ESException
     * @throws SQLException
     */
    public ESResultSet(String query,  List<Field> parameters, int scrollType, int concurrencyType, int limit, int pageNumber,DBUtil dbUtil) throws ESException, SQLException  {
        this(query, parameters, scrollType, concurrencyType, limit, pageNumber,MODE.NORMAL,dbUtil,null, null);
    }

    public ESResultSet(String query, List<Field> parameters, int scrollType, int concurrencyType, int limit, DBUtil dbUtil, Connection connection) throws ESException, SQLException  {
        this(query, parameters, scrollType, concurrencyType, limit, 1,MODE.NORMAL,dbUtil,connection, null);
    }

    public ESResultSet(String query, List<Field> parameters, int scrollType, int concurrencyType, int limit, int pageNumber,MODE loadMode, DBUtil dbUtil) throws ESException, SQLException  {
        this(query, parameters, scrollType, concurrencyType, limit, pageNumber,loadMode,dbUtil,null, null);
    }

    /**
     * 
     * @param query : the initial query to execute, without clauses or operators
     * @param parameters : the initial parameters 's list
     * @param scrollType : the ResultSet scroll type 
     * @param concurrencyType : the ResultSet concurrency type
     * @param limit : the max number of data per page 
     * @param page : the number of page 
     * @param loadType :  the loading type : </br>
     * LAZY : the ResultSet will fetch only data for specified page </br>
     * FULL : the ResultSet will try to fetch data from next page if the present page has no more data 
     * @param dbUtil
     * @param connection 
     * @throws ESException
     * @throws SQLException
     */
    public ESResultSet(String query, List<Field> parameters, int scrollType, int concurrencyType, int limit, int page, MODE mode, DBUtil dbUtil, Connection connection, String tableName) throws ESException, SQLException {


        this.initialQuery= query;
        
        this.initialParameters=parameters;
        this.limit=limit;
        
        
        this.scrollType = scrollType;
        this.concurrencyType = concurrencyType;
        
        
        if(scrollType < 0) {
            this.scrollType = ResultSet.TYPE_FORWARD_ONLY;
        }
        
        if(concurrencyType < 0) {
            this.concurrencyType = ResultSet.CONCUR_READ_ONLY;
        }
        
        this.connection=connection;
        this.dbUtil = dbUtil;
        this.dbSpecificManager=new DBSpecificManager(dbUtil);
        this.tableName=tableName;

        // set fetch size
        this.fetchSize=  Math.round( limit/3);

        if(this.fetchSize<MIN_FETCH_SIZE){
            this.fetchSize=MIN_FETCH_SIZE;
        }
        
        if(this.fetchSize>MAX_FETCH_SIZE){
            this.fetchSize=MAX_FETCH_SIZE;
        }
        
        
        // set load type to NORMAL if not correctly specified
        this.loadType=MODE.NORMAL;
        
        if(mode.equals(MODE.NORMAL) || mode.equals(MODE.LAZY)){
            this.loadType=mode;
        }
        
        this.canApplyFilter=canApplyLimitFilter();
        
        // try to load page
        loadPage(page);

    }
   

    /**
     * load page data
     * check if SQL limitation filter can be inserted into initial query
     * @param pageNumber
     * @return true
     * @throws SQLException
     * @throws ESException
     */
    private boolean loadPage(int pageNumber) throws SQLException, ESException  {

        ResultSet rs=null;
        String query=initialQuery;
        List<Field> parameters=initialParameters;
        boolean loaded=false;
        Connection cnn=connection;
        HashMap<String, Object> data = new HashMap<>();

        if(cnn==null){
            cnn=dbUtil.getDBConnection();
        }

        try {

            // check if filter can be applied before query execution
            if( canApplyFilter ) {
                
                int offset = getOffset(pageNumber);

                // add limitation filter on query and parameters list
                data = dbSpecificManager.getDbSpecific().insertLimitationFilter(query, parameters, limit, offset, cnn);

                query=  (String) data.get("QUERY") ;
                parameters = (List<Field>) data.get("PARAMETERS");

            }
            

            // correct data and execute query
            dbSpecificManager.getDbSpecific().correctInputData( parameters );
            
            if(query.contains("CTS_FOLDER_TRANSFER"))
            {
            	String plainQuery = (String)data.get("PLAIN_QUERY");
            	
            	try {
					rs = dbUtil.execQuery(plainQuery);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					throw new SQLException();
				}
            }
            else
            {
            	rs=dbUtil.query(cnn,query,tableName, parameters, scrollType, concurrencyType, fetchSize);
            }
            
            
            // create a new page Object if resultset is not null
            
            if(rs!=null) {

                
                Page page  = new Page(pageNumber,query, parameters,rs);
                
                // override the previous page if exist and different from
                if(this.page==null || !this.page.equals(page)) {
                    
                    loaded=true;
                    this.close();
                    this.page = page;
                    
                }
            }

        }
        catch(SQLException | ESException e) {
            clsStaticData.tra.error(query + " ("+parameters+")");
            throw e;
        }

        return loaded;
    }


    /**
     * check if limit filter can be inserted into initial query
     * @return
     */
    private boolean canApplyLimitFilter() {
        
        boolean canApplyFilter=true;
        List<String> sqlOperators= Arrays.asList("COUNT", "MAX", "MIN","AVG","SUM");
        String query=initialQuery.toUpperCase();
        
        String pattern;
        Pattern p;
        
        // check if query contains key work, using a regular expression
        for (String sqlOperator : sqlOperators) {
            
            pattern = "\\b"+sqlOperator+"\\b";
            p = Pattern.compile(pattern);
            
            if(p.matcher(query).find()) {
                
                canApplyFilter=false;
                loadType=MODE.LAZY;
                break;
            }
        }

        return canApplyFilter;
    }

    

    /**
     * return offset from page number and limit
     * @param pageNumber
     * @return the default offset
     */
    private int getOffset(int pageNumber) {

        // get offset using page number and limit
        int offset = ((pageNumber - 1) * limit);

        if (offset < 0 || pageNumber == 1) {
            offset = 0;
        }
        return offset;
    }


    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return page.getData().isWrapperFor(iface);
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return page.getData().unwrap(iface);
    }

    @Override
    public boolean absolute(int row) throws SQLException {

        boolean hasAbsolute=false;

        // get the correct page number and row index using limit defined
        int pageNumber =  (int) (Math.floor(row/limit) +1);
        int rowIndex= row % limit;

        // check if the current page was not already loaded
        if(page==null || page.getNumber()!=pageNumber) {

            try {
                
                // set the new page object
                hasAbsolute=loadPage(pageNumber);
            }
            catch (Exception e) {
                hasAbsolute=false;
            } 
        }

        // execute method 
        if (rowIndex > 0) {
            hasAbsolute=page.getData().absolute(rowIndex);
        }
        else {
            hasAbsolute = true;
        }

        return hasAbsolute;
    }


    @Override
    public void afterLast() throws SQLException {
        page.getData().afterLast();

    }

    @Override
    public void beforeFirst() throws SQLException {
        page.getData().beforeFirst();

    }

    @Override
    public void cancelRowUpdates() throws SQLException {
        page.getData().cancelRowUpdates();
    }

    @Override
    public void clearWarnings() throws SQLException {
        page.getData().clearWarnings();
    }

    @Override
    public void close() throws SQLException  {

        if(page!=null) {
            page.close();
            page=null;
        }
    }

    @Override
    public void deleteRow() throws SQLException {
        page.getData().deleteRow();
    }

    @Override
    public int findColumn(String columnLabel) throws SQLException {
        return page.getData().findColumn(columnLabel);
    }

    @Override
    public boolean first() throws SQLException {
        return page.getData().first();
    }

    @Override
    public Array getArray(int columnIndex) throws SQLException {
        return page.getData().getArray(columnIndex);
    }

    @Override
    public Array getArray(String columnLabel) throws SQLException {
        return page.getData().getArray(columnLabel);
    }

    @Override
    public InputStream getAsciiStream(int columnIndex) throws SQLException {
        return page.getData().getAsciiStream(columnIndex);
    }

    @Override
    public InputStream getAsciiStream(String columnLabel) throws SQLException {
        return page.getData().getAsciiStream(columnLabel);
    }

    @Override
    public BigDecimal getBigDecimal(int columnIndex) throws SQLException {
        return page.getData().getBigDecimal(columnIndex);
    }

    @Override
    public BigDecimal getBigDecimal(String columnLabel) throws SQLException {
        return page.getData().getBigDecimal(columnLabel);
    }

    @SuppressWarnings("deprecation")
    @Override
    public BigDecimal getBigDecimal(int columnIndex, int scale) throws SQLException {
        return page.getData().getBigDecimal(columnIndex, scale);
    }

    @SuppressWarnings("deprecation")
    @Override
    public BigDecimal getBigDecimal(String columnLabel, int scale) throws SQLException {
        return page.getData().getBigDecimal(columnLabel,scale);
    }

    @Override
    public InputStream getBinaryStream(int columnIndex) throws SQLException {
        return page.getData().getBinaryStream(columnIndex);
    }

    @Override
    public InputStream getBinaryStream(String columnLabel) throws SQLException {
        return page.getData().getBinaryStream(columnLabel);
    }

    @Override
    public Blob getBlob(int columnIndex) throws SQLException {
        return page.getData().getBlob(columnIndex);
    }

    @Override
    public Blob getBlob(String columnLabel) throws SQLException {
        return page.getData().getBlob(columnLabel);
    }

    @Override
    public boolean getBoolean(int columnIndex) throws SQLException {
        return page.getData().getBoolean(columnIndex);
    }

    @Override
    public boolean getBoolean(String columnLabel) throws SQLException {
        return page.getData().getBoolean(columnLabel);
    }

    @Override
    public byte getByte(int columnIndex) throws SQLException {
        return page.getData().getByte(columnIndex);
    }

    @Override
    public byte getByte(String columnLabel) throws SQLException {
        return page.getData().getByte(columnLabel);
    }

    @Override
    public byte[] getBytes(int columnIndex) throws SQLException {
        return page.getData().getBytes(columnIndex);
    }

    @Override
    public byte[] getBytes(String columnLabel) throws SQLException {
        return page.getData().getBytes(columnLabel);
    }

    @Override
    public Reader getCharacterStream(int columnIndex) throws SQLException {
        return page.getData().getCharacterStream(columnIndex);
    }

    @Override
    public Reader getCharacterStream(String columnLabel) throws SQLException {
        return page.getData().getCharacterStream(columnLabel);
    }

    @Override
    public Clob getClob(int columnIndex) throws SQLException {
        return page.getData().getClob(columnIndex);
    }

    @Override
    public Clob getClob(String columnLabel) throws SQLException {
        return page.getData().getClob(columnLabel);
    }

    @Override
    public int getConcurrency() throws SQLException {
        return page.getData().getConcurrency();
    }

    @Override
    public String getCursorName() throws SQLException {
        return page.getData().getCursorName();
    }

    @Override
    public Date getDate(int columnIndex) throws SQLException {
        return page.getData().getDate(columnIndex);
    }

    @Override
    public Date getDate(String columnLabel) throws SQLException {
        return page.getData().getDate(columnLabel);
    }

    @Override
    public Date getDate(int columnIndex, Calendar cal) throws SQLException {
        return page.getData().getDate(columnIndex,cal);
    }

    @Override
    public Date getDate(String columnLabel, Calendar cal) throws SQLException {
        return page.getData().getDate(columnLabel,cal);
    }

    @Override
    public double getDouble(int columnIndex) throws SQLException {
        return page.getData().getDouble(columnIndex);
    }

    @Override
    public double getDouble(String columnLabel) throws SQLException {
        return page.getData().getDouble(columnLabel);
    }

    @Override
    public int getFetchDirection() throws SQLException {
        return page.getData().getFetchDirection();
    }

    @Override
    public int getFetchSize() throws SQLException {
        return fetchSize;
    }

    @Override
    public float getFloat(int columnIndex) throws SQLException {
        return page.getData().getFloat(columnIndex);
    }

    @Override
    public float getFloat(String columnLabel) throws SQLException {
        return page.getData().getFloat(columnLabel);
    }

    @Override
    public int getHoldability() throws SQLException {
        return page.getData().getHoldability();
    }

    @Override
    public int getInt(int columnIndex) throws SQLException {
        return page.getData().getInt(columnIndex);
    }

    @Override
    public int getInt(String columnLabel) throws SQLException {
        return page.getData().getInt(columnLabel);
    }

    @Override
    public long getLong(int columnIndex) throws SQLException {
        return page.getData().getLong(columnIndex);
    }

    @Override
    public long getLong(String columnLabel) throws SQLException {
        return page.getData().getLong(columnLabel);
    }

    @Override
    public ResultSetMetaData getMetaData() throws SQLException {
        return page.getData().getMetaData();
    }

    @Override
    public Reader getNCharacterStream(int columnIndex) throws SQLException {
        return page.getData().getNCharacterStream(columnIndex);
    }

    @Override
    public Reader getNCharacterStream(String columnLabel) throws SQLException {
        return page.getData().getNCharacterStream(columnLabel);
    }

    @Override
    public NClob getNClob(int columnIndex) throws SQLException {
        return page.getData().getNClob(columnIndex);
    }

    @Override
    public NClob getNClob(String columnLabel) throws SQLException {
        return page.getData().getNClob(columnLabel);
    }

    @Override
    public String getNString(int columnIndex) throws SQLException {
        return page.getData().getNString(columnIndex);
    }

    @Override
    public String getNString(String columnLabel) throws SQLException {
        return page.getData().getNString(columnLabel);
    }

    @Override
    public Object getObject(int columnIndex) throws SQLException {
        return page.getData().getObject(columnIndex);
    }

    @Override
    public Object getObject(String columnLabel) throws SQLException {
        return page.getData().getObject(columnLabel);
    }

    @Override
    public Object getObject(int columnIndex, Map<String, Class<?>> map) throws SQLException {
        return page.getData().getObject(columnIndex, map);
    }

    @Override
    public Object getObject(String columnLabel, Map<String, Class<?>> map) throws SQLException {
        return page.getData().getObject(columnLabel, map);
    }

    @Override
    public <T> T getObject(int columnIndex, Class<T> type) throws SQLException {
        return page.getData().getObject(columnIndex, type);
    }

    @Override
    public <T> T getObject(String columnLabel, Class<T> type) throws SQLException {
        return page.getData().getObject(columnLabel, type);
    }

    @Override
    public Ref getRef(int columnIndex) throws SQLException {
        return page.getData().getRef(columnIndex);
    }

    @Override
    public Ref getRef(String columnLabel) throws SQLException {
        return page.getData().getRef(columnLabel);
    }

    @Override
    public int getRow() throws SQLException {
        int row = page.getData().getRow();
        if (page.number > 0) {
            row = (page.number -1) * limit + page.getData().getRow();
        }
        return row;
    }

    @Override
    public RowId getRowId(int columnIndex) throws SQLException {
        return page.getData().getRowId(columnIndex);
    }

    @Override
    public RowId getRowId(String columnLabel) throws SQLException {
        return page.getData().getRowId(columnLabel);
    }

    @Override
    public SQLXML getSQLXML(int columnIndex) throws SQLException {
        return page.getData().getSQLXML(columnIndex);
    }

    @Override
    public SQLXML getSQLXML(String columnLabel) throws SQLException {
        return page.getData().getSQLXML(columnLabel);
    }

    @Override
    public short getShort(int columnIndex) throws SQLException {
        return page.getData().getShort(columnIndex);
    }

    @Override
    public short getShort(String columnLabel) throws SQLException {
        return page.getData().getShort(columnLabel);
    }

    @Override
    public Statement getStatement() throws SQLException {
        return page.getData().getStatement();
    }

    @Override
    public String getString(int columnIndex) throws SQLException {
        return page.getData().getString(columnIndex);
    }

    @Override
    public String getString(String columnLabel) throws SQLException {
        return page.getData().getString(columnLabel);
    }

    @Override
    public Time getTime(int columnIndex) throws SQLException {
        return page.getData().getTime(columnIndex);
    }

    @Override
    public Time getTime(String columnLabel) throws SQLException {
        return page.getData().getTime(columnLabel);
    }

    @Override
    public Time getTime(int columnIndex, Calendar cal) throws SQLException {
        return page.getData().getTime(columnIndex,cal);
    }

    @Override
    public Time getTime(String columnLabel, Calendar cal) throws SQLException {
        return page.getData().getTime(columnLabel,cal);
    }

    @Override
    public Timestamp getTimestamp(int columnIndex) throws SQLException {
        return page.getData().getTimestamp(columnIndex);
    }

    @Override
    public Timestamp getTimestamp(String columnLabel) throws SQLException {
        return page.getData().getTimestamp(columnLabel);
    }

    @Override
    public Timestamp getTimestamp(int columnIndex, Calendar cal) throws SQLException {
        return page.getData().getTimestamp(columnIndex,cal);
    }

    @Override
    public Timestamp getTimestamp(String columnLabel, Calendar cal) throws SQLException {
        return page.getData().getTimestamp(columnLabel,cal);
    }

    @Override
    public int getType() throws SQLException {
        return page.getData().getType();
    }

    @Override
    public URL getURL(int columnIndex) throws SQLException {
        return page.getData().getURL(columnIndex);
    }

    @Override
    public URL getURL(String columnLabel) throws SQLException {
        return page.getData().getURL(columnLabel);
    }

    @SuppressWarnings("deprecation")
    @Override
    public InputStream getUnicodeStream(int columnIndex) throws SQLException {
        return page.getData().getUnicodeStream(columnIndex);
    }

    @SuppressWarnings("deprecation")
    @Override
    public InputStream getUnicodeStream(String columnLabel) throws SQLException {
        return page.getData().getUnicodeStream(columnLabel);
    }

    @Override
    public SQLWarning getWarnings() throws SQLException {
        return page.getData().getWarnings();
    }

    @Override
    public void insertRow() throws SQLException {
        page.getData().insertRow();
    }

    @Override
    public boolean isAfterLast() throws SQLException {
        return page.getData().isAfterLast();
    }

    @Override
    public boolean isBeforeFirst() throws SQLException {
        return page.getData().isBeforeFirst();
    }

    @Override
    public boolean isClosed() throws SQLException {
        return page.getData().isClosed();
    }

    @Override
    public boolean isFirst() throws SQLException {
        return page.getData().isFirst();
    }

    @Override
    public boolean isLast() throws SQLException {
        return page.getData().isLast();
    }

    @Override
    public boolean last() throws SQLException {
        return page.getData().last();
    }

    @Override
    public void moveToCurrentRow() throws SQLException {
        page.getData().moveToCurrentRow();

    }

    @Override
    public void moveToInsertRow() throws SQLException {
        page.getData().moveToInsertRow();
    }

    @Override
    public boolean next() throws SQLException {

        boolean hasRows=false;

        if(page!=null){

            if(page.getData()!=null) {

                hasRows=page.getData().next();

                // prevent useless query executions : check if page data was already empty on first call
                if(!page.isCursorMoved()){
                    
                    page.setEmpty(!hasRows);
                    page.setCursorMoved(true);
                }

                // when we don't find any more data, we try to load data from next page, unless the load type is set to LAZY
                if(!hasRows && !page.isEmpty()  && loadType.equals(MODE.NORMAL) ) {
                    
                    try {

                        loadPage( page.getNumber() +1 );
                        hasRows=page.getData().next();
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                } 
            }
        }

        return hasRows;

    }

    @Override
    public boolean previous() throws SQLException {

        boolean hasPrevious=false;

        if(page!=null) {

            if(page.getData()!=null) {

                hasPrevious=page.getData().previous();
                if(!hasPrevious &&  this.loadType.equals(MODE.NORMAL)) {
                    
                    try {
                        
                        loadPage( page.getNumber() - 1 );
                        hasPrevious=page.getData().previous();
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }



        return hasPrevious;
    }

    @Override
    public void refreshRow() throws SQLException {
        page.getData().refreshRow();

    }

    @Override
    public boolean relative(int rows) throws SQLException {
        return page.getData().relative(rows);
    }

    @Override
    public boolean rowDeleted() throws SQLException {
        return page.getData().rowDeleted();
    }

    @Override
    public boolean rowInserted() throws SQLException {
        return page.getData().rowInserted();
    }

    @Override
    public boolean rowUpdated() throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void setFetchDirection(int direction) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void setFetchSize(int rows) throws SQLException {
        this.fetchSize=rows;
    }

    @Override
    public void updateArray(int columnIndex, Array x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateArray(String columnLabel, Array x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, int length) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, int length)
            throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(int columnIndex, InputStream x, long length) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateAsciiStream(String columnLabel, InputStream x, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBigDecimal(int columnIndex, BigDecimal x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBigDecimal(String columnLabel, BigDecimal x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, int length) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, int length)
            throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(int columnIndex, InputStream x, long length) throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBinaryStream(String columnLabel, InputStream x, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");
    }

    @Override
    public void updateBlob(int columnIndex, Blob x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBlob(String columnLabel, Blob x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBlob(int columnIndex, InputStream inputStream, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBlob(String columnLabel, InputStream inputStream, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBoolean(int columnIndex, boolean x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBoolean(String columnLabel, boolean x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateByte(int columnIndex, byte x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateByte(String columnLabel, byte x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBytes(int columnIndex, byte[] x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateBytes(String columnLabel, byte[] x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, int length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, int length)
            throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(int columnIndex, Reader x, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateCharacterStream(String columnLabel, Reader reader, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(int columnIndex, Clob x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(String columnLabel, Clob x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(int columnIndex, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(String columnLabel, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(int columnIndex, Reader reader, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateClob(String columnLabel, Reader reader, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateDate(int columnIndex, Date x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateDate(String columnLabel, Date x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateDouble(int columnIndex, double x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateDouble(String columnLabel, double x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateFloat(int columnIndex, float x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateFloat(String columnLabel, float x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateInt(int columnIndex, int x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateInt(String columnLabel, int x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateLong(int columnIndex, long x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateLong(String columnLabel, long x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNCharacterStream(int columnIndex, Reader x, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNCharacterStream(String columnLabel, Reader reader, long length)
            throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(int columnIndex, NClob nClob) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(String columnLabel, NClob nClob) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(int columnIndex, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(String columnLabel, Reader reader) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(int columnIndex, Reader reader, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNClob(String columnLabel, Reader reader, long length) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNString(int columnIndex, String nString) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNString(String columnLabel, String nString) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNull(int columnIndex) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateNull(String columnLabel) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateObject(int columnIndex, Object x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateObject(String columnLabel, Object x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateObject(int columnIndex, Object x, int scaleOrLength) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateObject(String columnLabel, Object x, int scaleOrLength) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateRef(int columnIndex, Ref x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateRef(String columnLabel, Ref x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateRow() throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateRowId(int columnIndex, RowId x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateRowId(String columnLabel, RowId x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateSQLXML(int columnIndex, SQLXML xmlObject) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateSQLXML(String columnLabel, SQLXML xmlObject) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateShort(int columnIndex, short x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateShort(String columnLabel, short x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateString(int columnIndex, String x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateString(String columnLabel, String x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateTime(int columnIndex, Time x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateTime(String columnLabel, Time x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateTimestamp(int columnIndex, Timestamp x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public void updateTimestamp(String columnLabel, Timestamp x) throws SQLException {
        throw new SQLException("Not implemented method");

    }

    @Override
    public boolean wasNull() throws SQLException {
        return page.getData().wasNull();
    }


}
