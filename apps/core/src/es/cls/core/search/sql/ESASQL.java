package es.cls.core.search.sql;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.regex.Pattern;
import org.jdom.CDATA;
import org.jdom.Element;
import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsDflt;
import es.cls.core.HashtableParams;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESACommons;
import es.cls.core.commons.ESATools;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Restriction.FilterRestriction;
import es.cls.core.db.TableDesc;
import es.cls.core.db.rs.CachedResultSet;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.prf.prfObject;
import es.cls.prf.prfObjectManager;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.face.core.ESATableDesc;
import es.face.core.ESATableDesc.ESAFieldDesc;

/**
 * <br/>
 * $ Revision: 1.62 $ <br/>
 * $ Date: yyyy/MM/dd HH:mm:ss $
 */
public class ESASQL extends ESACommons {
    /** Query modes */
    public static final class QueryModes {
        public static final String CST_QUERY  = "query";
        public static final String CST_SHOW   = "show";
        public static final String CST_UPDATE = "update";
        public static final String CST_INSERT = "insert";
        public static final String CST_SEARCH = "search";
    }

    /** SQL syntax */
    public static final class SQLSyntax {
        public static final String CST_UNION       = "UNION";
        public static final String CST_DISTINCT    = "DISTINCT";
        public static final String CST_DELETE      = "DELETE";
        public static final String CST_UPDATE      = "UPDATE";
        public static final String CST_SET         = "SET";
        public static final String CST_SELECT      = "SELECT";
        public static final String CST_INSERT      = "INSERT";
        public static final String CST_INSERTINTO  = "INSERT INTO";
        public static final String CST_FROM        = "FROM";
        public static final String CST_WHERE       = "WHERE";
        public static final String CST_ORDERBY     = "ORDER BY";
        public static final String CST_AND         = "AND";
        public static final String CST_OR          = "OR";
        public static final String CST_IN          = "IN";
        public static final String CST_CS_UK_FIELD = "CSUKFIELD";
        public static final String CST_NOT         = "NOT";
        public static final String CST_LIKE        = "LIKE";
        public static final String CST_DESC        = "DESC";
        public static final String CST_ASC         = "ASC";
        protected static final class Pattern {
            protected static final String _CSTSELECT   = "\\bselect\\b";
            protected static final String _CSTFROM     = "\\bfrom\\b";
            protected static final String _CST_WHERE   = "\\bwhere\\b";
            protected static final String _CST_ORDERBY = "\\border\\sby\\b";
            protected static final String _CST_GROUPBY = "\\bgroup\\sby\\b";
        }
    }

    /** XML result tags */
    public static final class ResultTags {
        public static final String _RECORDS          = "Records";
        public static final String _TABLEDESC        = "TableDesc";
        public static final String _DB_TABLE         = "DBTable";
        public static final String _DB_NAME          = "DBName";
        public static final String _TABLE_NAME       = "TableName";
        public static final String _TOTAL_COUNT      = "TotalCount";
        public static final String _PAGE_COUNT       = "PageCount";
        public static final String _CURRENT_PAGE     = "CurrentPage";
        public static final String _NUMBER_OF_PAGES  = "NumberOfPages";
        public static final String _RECORD           = "Record";
        public static final String _UK_VALUE         = "UKValue";
        public static final String _UK_NAME          = "UKName";
        public static final String _UK_TYPE          = "UKType";
        public static final String _UK_LABEL         = "UKLabel";
        public static final String _FIELD            = "Field";
        public static final String _FIELD_VALUE      = "FieldValue";
        public static final String _SQL_FIELD_VALUE  = "SQLFieldValue";
        public static final String _SQL_FIELD_OBJECT = "SQLFieldObject";
        public static final String _FIELD_NAME       = "FieldName";
        public static final String _FIELD_TYPE       = "FieldType";
        public static final String _FIELD_LABEL      = "FieldLabel";
        public static final String _FIELD_GROUP      = "FieldGroup";
        public static final String _FIELD_HTML       = "FieldHtml";
    }

    /** Result Object */
    public class result {
        /** Table description */
        private ESATableDesc   objTableDesc;
        /** Number or results */
        private int            iTotalCount;
        /** Maximum page count */
        private int            iPageCount;
        /** Current page */
        private int            iCurrentPage;
        /** Table description */
        private TableDesc      tdesc;
        /** List of records */
        private Vector<record> vectRecords;
        /** show, update, insert, search, query */
        private String         sMode;

        /**
         * Constructor
         * 
         * @param tdesc
         *            Table description
         * @param iTotalCount
         *            Number or results
         * @param iPageCount
         *            Maximum page count
         * @param iCurrentPage
         *            Current page
         * @param sMode
         *            show, update, insert, query, search
         */
        public result(TableDesc tdesc, int iTotalCount, int iPageCount, int iCurrentPage, String sMode) {
            this.tdesc = tdesc;
            this.iTotalCount = iTotalCount;
            this.iPageCount = iPageCount;
            this.iCurrentPage = iCurrentPage;
            this.vectRecords = new Vector<record>();
            this.sMode = sMode;
            this.objTableDesc = new ESATableDesc(this.tdesc, this.sMode);

        }

        /**
         * @return show, update, insert, search, query
         */
        public String mode() {
            return this.sMode;
        }

        /**
         * @return Number or results
         */
        public int totalcount() {
            return this.iTotalCount;
        }

        /**
         * @return Maximum page count
         */
        public int pageCount() {
            return this.iPageCount;
        }

        /**
         * @return Current page
         */
        public int currentPage() {
            return this.iCurrentPage;
        }

        /**
         * @return Table description
         */
        public ESATableDesc tableDesc() {
            return this.objTableDesc;
        }

        /**
         * @return List of records
         */
        public Vector<record> records() {
            return this.vectRecords;
        }

        /**
         * add record to list
         * 
         * @param objRecord
         *            record
         */
        public void addRecord(record objRecord) {
            this.vectRecords.add(objRecord);
        }

        /**
         * @param bFullDesc
         *            get full table description (files, types, controls,...)
         * @return Result JDOM description <XMP> <Records> <DBName></DBName>
         *         <DBTable></DBTable> <TableName></TableName>
         *         <TableDesc></TableDesc> <TotalCount></TotalCount>
         *         <PageCount></PageCount> <CurrentPage></CurrentPage>
         *         <NumberOfPages></NumberOfPages> <Record> <UKName></UKName>
         *         <UKLabel></UKLabel> <UKType></UKType> <UKValue></UKValue>
         *         <Field> <FieldName></FieldName> <FieldLabel></FieldLabel>
         *         <FieldType></FieldType> <FieldValue></FieldValue> </Field>
         *         ... </Record> ... </Records> </XMP>
         */
        public Element jdom(boolean bFullDesc) {
            Element eltReturn = new Element(ResultTags._RECORDS);
            Element eltTableDesc, eltDBTable, eltTableName, eltDBName;
            Element eltTotalCount, eltPageCount, eltCurrentPageNumber;
            Element eltNumberOfPages;

            eltTableDesc = new Element(ResultTags._TABLEDESC);
            eltDBTable = new Element(ResultTags._DB_TABLE);
            eltTableName = new Element(ResultTags._TABLE_NAME);
            eltDBName = new Element(ResultTags._DB_NAME);
            eltTotalCount = new Element(ResultTags._TOTAL_COUNT);
            eltPageCount = new Element(ResultTags._PAGE_COUNT);
            eltCurrentPageNumber = new Element(ResultTags._CURRENT_PAGE);
            eltNumberOfPages = new Element(ResultTags._NUMBER_OF_PAGES);

            int iNumberOfPages = this.iTotalCount / this.iPageCount;
            double dModulo = ((double) this.iTotalCount) % ((double) this.iPageCount);
            if (dModulo > 0) {
                iNumberOfPages++;
            }
            eltTableDesc.addContent(new CDATA(this.tdesc.getDescription()));
            eltDBTable.addContent(new CDATA(this.tdesc.getDBTable()));
            eltTableName.addContent(new CDATA(this.tdesc.getTableName()));
            eltDBName.addContent(new CDATA(this.tdesc.getDBName()));
            eltTotalCount.addContent(new CDATA(String.valueOf(this.iTotalCount)));
            eltPageCount.addContent(new CDATA(String.valueOf(this.iPageCount)));
            eltCurrentPageNumber.addContent(new CDATA(String.valueOf(this.iCurrentPage)));
            eltNumberOfPages.addContent(new CDATA(String.valueOf(iNumberOfPages)));

            eltReturn.addContent(eltDBName);
            eltReturn.addContent(eltDBTable);
            eltReturn.addContent(eltTableName);
            eltReturn.addContent(eltTableDesc);
            eltReturn.addContent(eltTotalCount);
            eltReturn.addContent(eltPageCount);
            eltReturn.addContent(eltCurrentPageNumber);
            eltReturn.addContent(eltNumberOfPages);

            int iSize = this.vectRecords.size();
            if (iSize > 0) {
                record objRecord;
                for (int i = 0; i < iSize; i++) {
                    objRecord = this.vectRecords.get(i);
                    eltReturn.addContent(objRecord.JDOM(bFullDesc));
                }
            }
            return eltReturn;
        }

        public Element jdomGetRecords() {
            Element eltReturn = new Element(this.tdesc.getTableName());
            Element eltTDesc, eltDBTable, eltUKField, eltUKType, eltReadOrder;
            Element eltDocsDBName, eltFirstRecNbr, eltLastRecNbr;
            Element eltNumberOfRecords, eltRecordCount, eltPage, eltCurrentPage, eltNbrOfPages;
            long nbrPages = 0;

            eltTDesc = new Element("TableDesc");
            eltDBTable = new Element("DBTable");
            eltUKField = new Element("UKField");
            eltUKType = new Element("UKType");
            eltReadOrder = new Element("ReadOrder");
            eltDocsDBName = new Element("DocsDBName");
            eltFirstRecNbr = new Element("FirstRecNbr");
            eltLastRecNbr = new Element("LastRecNbr");
            eltNumberOfRecords = new Element("NumberOfRecords");
            eltRecordCount = new Element("RecordCount");
            eltNbrOfPages = new Element("NbrOfPages");
            eltPage = new Element("Page");
            eltCurrentPage = new Element("CurrentPage");

            if (this.iTotalCount % this.iPageCount != 0) {
                nbrPages = (this.iTotalCount / this.iPageCount) + 1;
            }
            else {
                nbrPages = this.iTotalCount / this.iPageCount;
            }

            eltTDesc.setText(this.tdesc.getDescription());
            eltDBTable.setText(this.tdesc.getDBTable());
            String sUKField = this.tdesc.getUKField();
            eltUKField.setText(sUKField);
            String sUKType = this.tdesc.getFieldProp(sUKField, ESATableDesc.ConstantesDesc.CST_ESTYPE);
            eltUKType.setText(sUKType);
            eltReadOrder.setText(this.tdesc.getReadOrder());
            eltDocsDBName.setText(this.tdesc.getDocsDBName());
            eltFirstRecNbr.setText("-1");
            eltLastRecNbr.setText("-1");
            eltNumberOfRecords.setText(String.valueOf(this.iTotalCount));
            eltRecordCount.setText(String.valueOf(this.iPageCount));
            eltPage.setText(String.valueOf(this.iCurrentPage));
            eltCurrentPage.setText(String.valueOf(this.iCurrentPage));
            eltNbrOfPages.setText(String.valueOf(nbrPages));

            eltReturn.addContent(eltTDesc);
            eltReturn.addContent(eltDBTable);
            eltReturn.addContent(eltUKField);
            eltReturn.addContent(eltUKType);
            eltReturn.addContent(eltReadOrder);
            eltReturn.addContent(eltDocsDBName);
            eltReturn.addContent(eltFirstRecNbr);
            eltReturn.addContent(eltLastRecNbr);
            eltReturn.addContent(eltNumberOfRecords);
            eltReturn.addContent(eltRecordCount);
            eltReturn.addContent(eltPage);
            eltReturn.addContent(eltCurrentPage);
            eltReturn.addContent(eltNbrOfPages);

            int iSize = this.vectRecords.size();
            if (iSize > 0) {
                record objRecord;
                for (int i = 0; i < iSize; i++) {
                    objRecord = this.vectRecords.get(i);
                    eltReturn.addContent(objRecord.jdomGetRecords());
                }
            }

            return eltReturn;
        }
    }

    /** Record object */
    public class record {
        /** Record Identifier value */
        private String        sUKValue;
        /** Record idenfitier Field */
        private String        sUKName;
        /** Record idenfitier type */
        private String        sUKType;
        /** Record idenfitier Label */
        private String        sUKLabel;
        /** Fields list */
        private Vector<field> vectFields;

        /**
         * Constructor
         * 
         * @param sUKValue
         *            Record Identifier value
         * @param sUKName
         *            Record idenfitier Field
         * @param sUKType
         *            Record idenfitier type
         * @param sUKLabel
         *            Record idenfitier Label
         */
        protected record(String sUKValue, String sUKName, String sUKType, String sUKLabel) {
            this.sUKValue = sUKValue;
            this.sUKName = sUKName;
            this.sUKType = sUKType;
            this.sUKLabel = sUKLabel;
            this.vectFields = new Vector<field>();
        }

        /**
         * @return Record Identifier value
         */
        public String ukValue() {
            return this.sUKValue;
        }

        /**
         * @return Record Identifier Field
         */
        public String ukName() {
            return this.sUKName;
        }

        /**
         * @return Record Identifier type
         */
        public String ukType() {
            return this.sUKType;
        }

        /**
         * @return Record Identifier label
         */
        public String ukLabel() {
            return this.sUKLabel;
        }

        /**
         * @return Fields list
         */
        public Vector<field> fields() {
            return this.vectFields;
        }

        /**
         * @return Hash fields (key = SQL Field)
         */
        public HashMap<String, field> hshFields() {
            HashMap<String, field> hshReturn = new HashMap<String, field>();
            field objField;
            int iSizeFields;
            iSizeFields = this.vectFields.size();
            for (int iFields = 0; iFields < iSizeFields; iFields++) {
                objField = this.vectFields.get(iFields);
                hshReturn.put(objField.fieldName(), objField);
            }
            return hshReturn;
        }

        /**
         * add field to list
         * 
         * @param objField
         *            field
         */
        protected void addField(field objField) {
            this.vectFields.add(objField);
        }

        /**
         * @param bFullDesc
         *            full description
         * @return Result JDOM description <XMP> <Record> <UKName></UKName>
         *         <UKLabel></UKLabel> <UKType></UKType> <UKValue></UKValue>
         *         <Field> <FieldName></FieldName> <FieldLabel></FieldLabel>
         *         <FieldType></FieldType> <FieldValue></FieldValue> </Field>
         *         ... </Record> </XMP>
         */
        public Element JDOM(boolean bFullDesc) {
            Element eltReturn = new Element(ResultTags._RECORD);
            Element eltUKValue, eltUKName, eltUKType, eltUKLabel;
            eltUKValue = new Element(ResultTags._UK_VALUE);
            eltUKName = new Element(ResultTags._UK_NAME);
            eltUKType = new Element(ResultTags._UK_TYPE);
            eltUKLabel = new Element(ResultTags._UK_LABEL);

            eltUKValue.addContent(new CDATA(this.sUKValue));
            eltUKName.addContent(new CDATA(this.sUKName));
            eltUKType.addContent(new CDATA(this.sUKType));
            eltUKLabel.addContent(new CDATA(this.sUKLabel));

            eltReturn.addContent(eltUKName);
            eltReturn.addContent(eltUKLabel);
            eltReturn.addContent(eltUKType);
            eltReturn.addContent(eltUKValue);

            int iSize = this.vectFields.size();
            if (iSize > 0) {
                field objField;
                for (int i = 0; i < iSize; i++) {
                    objField = this.vectFields.get(i);
                    eltReturn.addContent(objField.jdom(bFullDesc));
                }
            }
            return eltReturn;
        }

        public Element jdomGetRecords() {
            Element eltReturn = new Element("record");
            Element eltCSUKFIELD, eltUniqueKeyValue;
            eltCSUKFIELD = new Element("CSUKFIELD");
            eltUniqueKeyValue = new Element("UniqueKeyValue");

            eltCSUKFIELD.setText(this.sUKValue);
            eltCSUKFIELD.setAttribute("label", "CSUKFIELD");
            eltUniqueKeyValue.setText(this.sUKValue);

            eltReturn.addContent(eltCSUKFIELD);
            eltReturn.addContent(eltUniqueKeyValue);

            int iSize = this.vectFields.size();
            if (iSize > 0) {
                field objField;
                for (int i = 0; i < iSize; i++) {
                    objField = this.vectFields.get(i);
                    eltReturn.addContent(objField.jdomGetRecords());
                }
            }
            return eltReturn;
        }
    }

    /** Fielfd object */
    public class field {
        /** Field description */
        private ESATableDesc objTableDesc;
        /** Field name */
        private String       sFieldName;
        /** Field type */
        private String       sFieldType;
        /** Field label */
        private String       sFieldLabel;
        /** Field value */
        private String       sFieldValue;
        /** SQL Field value */
        private String       sSQLFieldValue;
        /** SQL Field Object value */
        private Object       oSQLField;

        /**
         * Constructor
         * 
         * @param objTableDesc
         *            Table description
         * @param sFieldName
         *            Field name
         * @param sFieldType
         *            Field type
         * @param sFieldLabel
         *            Field label
         * @param sFieldValue
         *            Field value
         * @param sSQLFieldValue
         *            SQLField value
         */
        protected field(ESATableDesc objTableDesc, String sFieldName, String sFieldType, String sFieldLabel, String sFieldValue, String sSQLFieldValue, Object oSQLField) {
            this.objTableDesc = objTableDesc;
            this.sFieldName = sFieldName;
            this.sFieldType = sFieldType;
            this.sFieldLabel = sFieldLabel;
            this.sFieldValue = sFieldValue;
            this.sSQLFieldValue = sSQLFieldValue;
            this.oSQLField = oSQLField;
        }

        /** Field description */
        public ESAFieldDesc fieldDesc() {
            return this.objTableDesc.getFieldDesc(this.sFieldName);
        }

        /** Field name */
        public String fieldName() {
            return this.sFieldName;
        }

        /** Field type */
        public String fieldType() {
            return this.sFieldType;
        }

        /** Field label */
        public String fieldLabel() {
            return this.sFieldLabel;
        }

        /** Field value */
        public String fieldValue() {
            return this.sFieldValue;
        }

        /** SQL Field value */
        public String fieldSQLValue() {
            return this.sSQLFieldValue;
        }

        /** SQL Object value */
        public Object fieldSQLObject() {
            return this.oSQLField;
        }

        /**
         * @param bFullDesc
         *            Full description
         * @return Result JDOM description <XMP> <Field> <FieldName></FieldName>
         *         <FieldLabel></FieldLabel> <FieldType></FieldType>
         *         <FieldValue></FieldValue>
         *         <SQLFieldValue></SQLFieldValue> </Field> </XMP>
         */
        public Element jdom(boolean bFullDesc) {
            Element eltReturn = new Element(ResultTags._FIELD);
            Element eltFieldValue, eltSQLFieldValue, eltFieldName, eltFieldType;
            Element eltFieldLabel, eltFieldGrp, eltFieldHtml, eltSQLFieldObject;
            eltFieldValue = new Element(ResultTags._FIELD_VALUE);
            eltSQLFieldValue = new Element(ResultTags._SQL_FIELD_VALUE);
            eltSQLFieldObject = new Element(ResultTags._SQL_FIELD_OBJECT);
            eltFieldName = new Element(ResultTags._FIELD_NAME);
            eltFieldType = new Element(ResultTags._FIELD_TYPE);
            eltFieldLabel = new Element(ResultTags._FIELD_LABEL);
            eltFieldGrp = new Element(ResultTags._FIELD_GROUP);
            eltFieldHtml = new Element(ResultTags._FIELD_HTML);

            eltFieldValue.addContent(new CDATA(this.sFieldValue));
            eltSQLFieldValue.addContent(new CDATA(this.sSQLFieldValue));
            eltSQLFieldObject.addContent(new CDATA( this.oSQLField == null ? "" : this.oSQLField.toString()));
            eltFieldName.addContent(new CDATA(this.sFieldName));
            eltFieldType.addContent(new CDATA(this.sFieldType));
            eltFieldLabel.addContent(new CDATA(this.sFieldLabel));
            if (this.objTableDesc.fieldExist(this.sFieldName)) {
                eltFieldGrp.addContent(new CDATA(translate(fieldDesc().getGroup())));

                HashtableParams htValues = new HashtableParams();
                htValues.put("value", this.sFieldValue);
                String sHtmlElement = this.objTableDesc.getDesc().getHtmlElement(this.sFieldName, htValues, getLanguage());
                eltFieldHtml.addContent(new CDATA(sHtmlElement));
            }

            eltReturn.addContent(eltFieldName);
            eltReturn.addContent(eltFieldLabel);
            eltReturn.addContent(eltFieldType);
            eltReturn.addContent(eltFieldValue);
            eltReturn.addContent(eltSQLFieldValue);
            eltReturn.addContent(eltSQLFieldObject);
            eltReturn.addContent(eltFieldGrp);
            eltReturn.addContent(eltFieldHtml);

            if (bFullDesc && this.objTableDesc.fieldExist(this.sFieldName)) {
                eltReturn.addContent(fieldDesc().toJDOM());
            }
            return eltReturn;
        }

        public Element jdomGetRecords() {
            Element eltReturn = new Element(this.sFieldName);
            eltReturn.addContent(new CDATA(this.sFieldValue));
            eltReturn.setAttribute("name", this.sFieldName);
            eltReturn.setAttribute("label", this.sFieldLabel);
            return eltReturn;
        }
    }

    /** Is BAM Enabled */
    private boolean   bSQLEnableBAM;
    /** */
    protected boolean bUpperCase;
    /** */
    protected boolean bTranslate;

    /**
     * Constructor
     */
    public ESASQL() {
        super();
        this.bSQLEnableBAM = true;
        this.bUpperCase = clsStaticData.dPortalUpperCase();
        this.bTranslate = true; // sd.getParamValue("FieldDesc").equalsIgnoreCase("dico");
    }

    /** Disable BAM */
    protected void disableSQLBAM() {
        this.bSQLEnableBAM = false;
    }

    /** Enable BAM */
    protected void enableSQLBAM() {
        this.bSQLEnableBAM = true;
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sObjectURI
     *            Object URI (esdb:///DBName/TableName/Code)
     * @param bShow
     *            Mode "show" or "update"
     * @return result object
     * @throws Exception
     */
    public result SQLRecord(String sProfileURI, String sObjectURI, boolean bShow) throws Exception {
        prfProfileAPI objProfile = null;
        TableDesc tdesc = null;
        ESDB esdbURI = null;
        ESPRF esprfURI = null;
        if (sProfileURI != null && sProfileURI.length() > 0) {
            ESURI esuriObject = URISolver.resolve(sObjectURI);
            ESURI esuriProfile = URISolver.resolve(sProfileURI);
            if (esuriObject.getScheme().equals(ESDB.SCHEME_PART)) {
                if (esuriProfile.getScheme().equals(ESPRF.SCHEME_PART)) {
                    esdbURI = (ESDB) esuriObject;
                    esprfURI = (ESPRF) esuriProfile;
                    objProfile = getProfile(esprfURI.getPart(ESPRF.PART_PRFDBNAME), esprfURI.getPart(ESPRF.PART_PRFCODE));
                    tdesc = new TableDesc( esdbURI.getPart(ESDB.PART_DBNAME), esdbURI.getPart(ESDB.PART_TABLENAME));
                    if (!objProfile.profile().getProfileDBName().equals(tdesc.getDBName()) || !objProfile.profile().getProfileDBTable().equals(tdesc.getDBTable())) {
                        throw new ESException("UncompatibleURIs", new String[] { sObjectURI, sProfileURI });
                    }
                }
                else {
                    throw new ESException("NotESPRFURI", new String[] { sProfileURI });
                }
            }
            else {
                throw new ESException("NotESBDURI", new String[] { sObjectURI });
            }
        }
        else {
            ESURI esuriObject = URISolver.resolve(sObjectURI);
            if (esuriObject.getScheme().equals(ESDB.SCHEME_PART)) {
                esdbURI = (ESDB) esuriObject;
                tdesc = new TableDesc(esdbURI.getPart(ESDB.PART_DBNAME), esdbURI.getPart(ESDB.PART_TABLENAME));
            }
            else {
                throw new ESException("NotESBDURI", new String[] { sObjectURI });
            }
        }
        return SQLRecord(objProfile, esdbURI, bShow, false);
    }

    /**
     * SQL Record Search
     * 
     * @param objProfile
     *            Profile
     * @param esdbURI
     *            ESDB
     * @param bShow
     *            Mode "show" or "update"
     * @param bForceAllfields
     *            force to obtain all fields
     * @return result
     * @throws Exception
     */
    public result SQLRecord(prfProfileAPI objProfile, ESDB esdbURI, boolean bShow, boolean bForceAllfields) throws Exception {
        String sMode = bShow ? QueryModes.CST_SHOW : QueryModes.CST_UPDATE;
        TableDesc tdesc = new TableDesc( esdbURI.getPart(ESDB.PART_DBNAME), esdbURI.getPart(ESDB.PART_TABLENAME));
        boolean bIsUKNum = tdesc.isNumeric(tdesc.getUKField());
        String sQuote = "";
        if (!bIsUKNum) {
            sQuote = "'";
        }
        String sSQLQuery = SQLSyntax.CST_SELECT + " " + (bForceAllfields ? tdesc.getAllFields() : tdesc.getAllFields(sMode)) + " " + SQLSyntax.CST_FROM + " " + tdesc.getDBTable() + " " + SQLSyntax.CST_WHERE + " " + tdesc.getUKField() + " = " + sQuote + esdbURI.getPart(ESDB.PART_CODE) + sQuote;
        return sql(objProfile, tdesc, verifyQuery(sSQLQuery, null, tdesc), sMode, 1, 1, bForceAllfields);
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param sValue
     *            Value to search
     * @param orderBy
     *            SQL sort order
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    public result SQLSimple(String sProfileURI, String sDBName, String sTableName, String sValue, String orderBy, int iCurrentPage, int iPageCount) throws Exception {
        TableDesc tdesc = new TableDesc(sDBName, sTableName);

        prfProfileAPI objProfile = getProfile(sProfileURI);
        return SQLSimple(objProfile, tdesc, sValue, orderBy, iCurrentPage, iPageCount);
    }

    /**
     * SQL Record Search from criteria
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param criteria
     *            Criterion list
     * @param orderBy
     *            SQL sort order
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */

    public result SQLCriteria(String sProfileURI, String sDBName, String sTableName, es.cls.core.db.Filter filter, String orderBy, int iCurrentPage, int iPageCount) throws Exception {
        TableDesc tdesc = new TableDesc(sDBName, sTableName);
        prfProfileAPI objProfile = getProfile(sProfileURI);

        FilterRestriction restriction = filter.toSQL();
        String sqlWhere = restriction.getStatement();

        List<DBUtil.Field> fields = restriction.getParameters();

        if (orderBy == null || orderBy.length() == 0) {
            orderBy = tdesc.getIdentFieldsWithSortOrder();
            if (orderBy.length() == 0) {
                orderBy = tdesc.getUKField();
            }
        }

        String statement = SQLSyntax.CST_SELECT + " " + tdesc.getIdentFields() + ", " + tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD + " " + SQLSyntax.CST_FROM + " " + tdesc.getDBTable() + " ";

        if (sqlWhere.length() > 0) {
            statement += SQLSyntax.CST_WHERE + " " + sqlWhere + " ";
        }
        if (orderBy.length() > 0) {
            statement += SQLSyntax.CST_ORDERBY + " " + orderBy;
        }

        return sql(objProfile, tdesc, statement, fields, QueryModes.CST_QUERY, iCurrentPage, iPageCount, false);

    }

    private static String getSQLWhere(TableDesc tdesc, List<String> searchFields, String sValue, boolean useIsUpperParameter, boolean searchOnDate, List<DBUtil.Field> fields) {
        if (searchFields == null) {
            searchFields = Arrays.asList(tdesc.getAllFields(QueryModes.CST_QUERY).split(","));
        }

        String separator = "OR";
        StringBuilder sb = new StringBuilder();
        for (String sf : searchFields) {
            String sqlCriterion = getSQLCriterion(tdesc, sf, sValue, useIsUpperParameter, searchOnDate, fields);
            if (sqlCriterion != null) {
                if (sb.length() > 0) {
                    sb.append(" " + separator + " ");
                }
                sb.append(sqlCriterion);
            }
        }
        return sb.toString();
    }

    private static String getSQLCriterion(TableDesc tdesc, String fieldname, String value, boolean useIsUpperParameter, boolean searchOnDate, List<DBUtil.Field> fields) {
        String sqlCriterion = null;

        boolean exact = true;
        String operatorSQL = "=";
        if (value.indexOf('%') > 0) {
            exact = false;
            operatorSQL = "like";
        }
        boolean bNumericValue = parseLong(value);

        String sFieldName;
        sFieldName = fieldname.trim();
        if (tdesc.isNumeric(sFieldName)) {
            if (!exact) {
                sqlCriterion = sFieldName + " " + operatorSQL + " ?";
                fields.add(new Field(sFieldName, value));
            }
            else if (bNumericValue) {
                sqlCriterion = sFieldName + " " + operatorSQL + " ?";
                fields.add(new Field(sFieldName, value));
            }

        }
        else {
            if (searchOnDate || !tdesc.isDateType(sFieldName)) {
                String sPrefix = "";
                String sSufix = "";

                // CLOB in oracle can not be asked via equal(=) operator
                operatorSQL = "like";

                if (useIsUpperParameter && tdesc.isUpper(sFieldName)) {
                    sPrefix = "UPPER(";
                    sSufix = ")";
                }

                // we'll use PrepareStatement after
                if (fields != null) {
                    sqlCriterion = sPrefix + sFieldName + sSufix + " " + operatorSQL + " " + sPrefix + "?" + sSufix;
                    fields.add(new Field(sFieldName, value));
                }
                // Plain text SQL query
                else {
                    sqlCriterion += sPrefix + sFieldName + sSufix + " " + operatorSQL + " " + sPrefix + "'" + value + "'" + sSufix;
                }
            }
        }
        return sqlCriterion;
    }

    /**
     * SQL Record Search
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param sValue
     *            Value to search
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    protected result SQLSimple(prfProfileAPI objProfile, TableDesc tdesc, String sValue, String orderBy, int iCurrentPage, int iPageCount) throws Exception {
        if (objProfile != null) {
            if (!objProfile.profile().getProfileDBName().equals(tdesc.getDBName()) || !objProfile.profile().getProfileDBTable().equals(tdesc.getDBTable())) {
                throw new ESException("UncompatibleProfileAndTable", new String[] {objProfile.profile().getProfileCode(), tdesc.getDBName(), tdesc.getDBTable() });
            }
        }

        List<DBUtil.Field> fields = new ArrayList<DBUtil.Field>();
        String statement = getSimpleSQLQuery(tdesc, sValue, orderBy, fields);

        return sql(objProfile, tdesc, statement, fields, QueryModes.CST_QUERY, iCurrentPage, iPageCount, false);
    }

    private static boolean parseLong(String sValue) {
        boolean bReturn = false;
        try {
            Long.parseLong(sValue);
            bReturn = true;
        }
        catch (Exception e) {
            // es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            bReturn = false;
        }
        return bReturn;
    }

    private prfProfileAPI getProfile(String sProfileURI) throws ESURIException, Exception, ESException {
        prfProfileAPI objProfile = null;
        if (sProfileURI != null && sProfileURI.length() > 0) {
            ESURI esuriProfile = URISolver.resolve(sProfileURI);
            if (esuriProfile.getScheme().equals(ESPRF.SCHEME_PART)) {
                ESPRF esprfURI = (ESPRF) esuriProfile;
                objProfile = getProfile(esprfURI.getPart(ESPRF.PART_PRFDBNAME), esprfURI.getPart(ESPRF.PART_PRFCODE));
            }
            else {
                throw new ESException("NotESPRFURI", new String[] { sProfileURI });
            }
        }
        return objProfile;
    }

    /**
     * get SQL Query from search value
     * 
     * @param tdesc
     *            Table description
     * @param sValue
     *            Value to search
     * @return SQL Query
     */
    private String getSimpleSQLQuery(TableDesc tdesc, String sValue, String orderBy, List<DBUtil.Field> fields) {
        String sReturn;
        if (sValue != null && sValue.length() > 0) {

            String sUsedFieldList, sSQLWhere;

            sUsedFieldList = tdesc.getIdentFieldsWithSortOrder();
            if (orderBy != null && orderBy.length() > 0) {
                sUsedFieldList = orderBy;
            }

            sSQLWhere = getSQLWhere(tdesc, sValue, true, false, fields);
            sReturn = SQLSyntax.CST_SELECT + " " + tdesc.getIdentFields() + ", " + tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD + " " + SQLSyntax.CST_FROM + " " + tdesc.getDBTable() + " " + SQLSyntax.CST_WHERE + " " + sSQLWhere;

            if (sUsedFieldList.length() > 0) {
                sReturn += " " + SQLSyntax.CST_ORDERBY + " " + sUsedFieldList;
            }
        }
        else {
            sReturn = verifyQuery(null, null, orderBy, tdesc);
        }
        return sReturn;
    }

    public static String getSQLWhere(TableDesc tdesc, String sValue) {
        return getSQLWhere(tdesc, sValue, false, true, null);
    }

    private static String getSQLWhere(TableDesc tdesc, String sValue, boolean useIsUpperParameter, boolean searchOnDate, List<DBUtil.Field> fields) {

        return getSQLWhere(tdesc, null, sValue, useIsUpperParameter, searchOnDate, fields);
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(String sProfileURI, String sDBName, String sTableName, String sSQLQuery, String sFieldsList, int iCurrentPage, int iPageCount) throws Exception {
        return SQLQuery(sProfileURI, sDBName, sTableName, sSQLQuery, sFieldsList, iCurrentPage, iPageCount, true);
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param fields
     *            parameters for substitute values in statement
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(String sProfileURI, String sDBName, String sTableName, String sSQLQuery, String sFieldsList, List<DBUtil.Field> fields, int iCurrentPage, int iPageCount) throws Exception {
        return SQLQuery(sProfileURI, sDBName, sTableName, sSQLQuery, sFieldsList, fields, iCurrentPage, iPageCount, true);
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bCheckQuery
     *            check query
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(String sProfileURI, String sDBName, String sTableName, String sSQLQuery, String sFieldsList, int iCurrentPage, int iPageCount, boolean bCheckQuery) throws Exception {
        return SQLQuery(sProfileURI, sDBName, sTableName, sSQLQuery, sFieldsList, null, iCurrentPage, iPageCount, bCheckQuery);
    }

    /**
     * SQL Record Search
     * 
     * @param sProfileURI
     *            Profile URI (esprf:///SysPrfDBName/PrfCode/)
     * @param sDBName
     *            Database Name
     * @param sTableName
     *            TableName
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param fields
     *            parameters for substitute values in statement
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bCheckQuery
     *            check query
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(String sProfileURI, String sDBName, String sTableName, String sSQLQuery, String sFieldsList, List<DBUtil.Field> fields, int iCurrentPage, int iPageCount, boolean bCheckQuery) throws Exception {
        prfProfileAPI objProfile = null;
        ESPRF esprfURI = null;
        TableDesc tdesc = new TableDesc(sDBName, sTableName);
        if (sProfileURI != null && sProfileURI.length() > 0) {
            ESURI esuriProfile = URISolver.resolve(sProfileURI);
            if (esuriProfile.getScheme().equals(ESPRF.SCHEME_PART)) {
                esprfURI = (ESPRF) esuriProfile;
                objProfile = getProfile(esprfURI.getPart(ESPRF.PART_PRFDBNAME), esprfURI.getPart(ESPRF.PART_PRFCODE));
            }
            else {
                throw new ESException("NotESPRFURI", new String[] { sProfileURI });
            }
        }
        return SQLQuery(objProfile, tdesc, sSQLQuery, sFieldsList, fields, iCurrentPage, iPageCount, bCheckQuery);
    }

    /**
     * SQL Record Search
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(prfProfileAPI objProfile, TableDesc tdesc, String sSQLQuery, String sFieldsList, int iCurrentPage, int iPageCount) throws Exception {
        return SQLQuery(objProfile, tdesc, sSQLQuery, sFieldsList, iCurrentPage, iPageCount, true);
    }

    /**
     * SQL Record Search
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bCheckQuery
     *            check query
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(prfProfileAPI objProfile, TableDesc tdesc, String sSQLQuery, String sFieldsList, int iCurrentPage, int iPageCount, boolean bCheckQuery) throws Exception {
        return SQLQuery(objProfile, tdesc, sSQLQuery, sFieldsList, null, iCurrentPage, iPageCount, bCheckQuery);
    }

    /**
     * SQL Record Search
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query (SELECT ... FROM ... WHERE ...)
     * @param sFieldsList
     *            Field list for SELECT query
     * @param fields
     *            parameters for substitute values in statement
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bCheckQuery
     *            check query
     * @return result object
     * @throws Exception
     */
    public result SQLQuery(prfProfileAPI objProfile, TableDesc tdesc, String sSQLQuery, String sFieldsList, List<DBUtil.Field> fields, int iCurrentPage, int iPageCount, boolean bCheckQuery) throws Exception {
        if (objProfile != null) {
            if (!objProfile.profile().getProfileDBName().equals(tdesc.getDBName()) || !objProfile.profile().getProfileDBTable().equals(tdesc.getDBTable())) {
                throw new ESException("UncompatibleProfileAndTable", new String[] { objProfile.profile().getProfileCode(), tdesc.getDBName(), tdesc.getDBTable() });
            }
        }
        return sql(objProfile, tdesc, bCheckQuery ? verifyQuery(sSQLQuery, sFieldsList, tdesc) : sSQLQuery, fields, QueryModes.CST_QUERY, iCurrentPage, iPageCount, true);
    }

    /**
     * Verify SQL query
     * 
     * @param sSQLQuery
     *            SQL Query
     * @param sFieldsList
     *            Field list for SELECT query
     * @param tdesc
     *            Table description
     * @return SQL Command
     */
    public static String verifyQuery(String sSQLQuery, String sFieldsList, TableDesc tdesc) {
        return verifyQuery(sSQLQuery, sFieldsList, null, tdesc);
    }

    /**
     * Verify SQL query
     * 
     * @param sSQLQuery
     *            SQL Query
     * @param sFieldsList
     *            Field list for SELECT query
     * @param tdesc
     *            Table description
     * @return SQL Command
     */
    public static String verifyQuery(String sSQLQuery, String sFieldsList, String orderBy, TableDesc tdesc) {
        // SELECT [ ALL | DISTINCT [ ON ( expression [, ...] ) ] ]
        // expression [ <![AS]> name ] [,...]
        // [ INTO [ TEMPORARY | TEMP ] [ TABLE ] new_table ]
        // [ FROM {table | (select query)} [ alias ] [,...] ]
        // [ {{LEFT | RIGHT} [OUTER] | NATURAL |[FULL] OUTER} JOIN table alias
        // {ON condition | USING(col1,col2,...)} ]
        // [ WHERE {condition | EXISTS (correlated subquery)} ]
        // [ GROUP BY column [,...] ]
        // [ HAVING condition [,...] ]
        // [ { UNION [ ALL ] | INTERSECT | EXCEPT | MINUS } select ]
        // [ ORDER BY {column | int} [ ASC | DESC | USING operator ] [,...] ]
        // [ FOR UPDATE [ OF class_name [,...] ] ]
        // LIMIT { count | ALL } [ { OFFSET | ,} start ]

        StringBuffer sbReturn = new StringBuffer();
        if (sSQLQuery != null && sSQLQuery.length() > 0) {
            String sLCaseSQLQuery = sSQLQuery.toLowerCase();
            // does query contain "SELECT"
            int iIdxSelect = -1;
            Pattern tpSelect = Pattern.compile(SQLSyntax.Pattern._CSTSELECT, Pattern.MULTILINE | Pattern.DOTALL);
            String[] sTabSplitSelect = tpSelect.split(new StringBuffer(sLCaseSQLQuery));
            if (sTabSplitSelect.length > 1) {
                iIdxSelect = sTabSplitSelect[0].length();
            }
            int iIdxFrom = -1;
            Pattern tpFrom = Pattern.compile(SQLSyntax.Pattern._CSTFROM, Pattern.MULTILINE | Pattern.DOTALL);
            String[] sTabSplitFrom = tpFrom.split(new StringBuffer(sLCaseSQLQuery));
            if (sTabSplitFrom.length > 1) {
                iIdxFrom = sTabSplitFrom[0].length();
            }
            if (iIdxSelect == -1) {
                // query doesn't contain "SELECT"
                String sLCaseFields = sFieldsList;
                if (sFieldsList == null || sFieldsList.length() == 0) {
                    sLCaseFields = tdesc.getIdentFields();
                    sbReturn.append(SQLSyntax.CST_SELECT + " " + tdesc.getIdentFields());
                }
                else {
                    sLCaseFields = sFieldsList;
                    sbReturn.append(SQLSyntax.CST_SELECT + " " + sFieldsList);
                }
                sLCaseFields = sLCaseFields.toLowerCase();

                String sUKFieldRegex = "\\b" + tdesc.getUKField().toLowerCase() + "\\b";
                Pattern tpUKField = Pattern.compile(sUKFieldRegex, Pattern.MULTILINE | Pattern.DOTALL);
                String[] sTabSplitUKField = tpUKField.split(new StringBuffer(sLCaseFields));
                if (sTabSplitUKField.length > 1) {

                }
                else {
                    sbReturn.append(", " + tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD);
                }
                // find "FROM" to complete query
                if (iIdxFrom == -1) {
                    // query doesn't contain "FROM"
                    sbReturn.append(" " + SQLSyntax.CST_FROM + " " + tdesc.getDBTable());
                    // find "WHERE" to complete query
                    int iIdxWhere = -1;
                    Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE, Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitWhere.length > 1) {
                        iIdxWhere = sTabSplitWhere[0].length();
                    }
                    if (iIdxWhere != -1) {
                        // query contains "WHERE"
                        sbReturn.append(" " + sSQLQuery.substring(iIdxWhere));
                    }
                    else {
                        sbReturn.append(" " + SQLSyntax.CST_WHERE + " " + sSQLQuery);
                    }
                }
                else {
                    // query contains "FROM"
                    sbReturn.append(" " + sSQLQuery.substring(iIdxFrom));
                }
            }
            else {
                if (iIdxFrom != -1) {
                    sbReturn.append(sSQLQuery.substring(0, iIdxFrom));
                    Pattern tpGroupBy = Pattern.compile(SQLSyntax.Pattern._CST_GROUPBY, Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitGroupBy = tpGroupBy.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitGroupBy.length > 1) {
                    }
                    else {
                        if (sbReturn.indexOf("*") == -1 && sbReturn.indexOf(tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD) == -1) {
                            sbReturn.append(", " + tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD);
                        }
                    }
                    int iIdxOrderBy = -1;
                    Pattern tpOrderBy = Pattern.compile(SQLSyntax.Pattern._CST_ORDERBY, Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitOrderBy.length > 1) {
                        iIdxOrderBy = sTabSplitOrderBy[0].length();
                    }
                    if (iIdxOrderBy != -1 && sbReturn.indexOf(tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD) != -1) {
                        sbReturn.append(" " + sSQLQuery.substring(iIdxFrom, iIdxOrderBy));
                        Pattern tpDkey = Pattern.compile(" " + tdesc.getUKField() + " ", Pattern.MULTILINE | Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
                        String[] arrayDKey = tpDkey.split(new StringBuffer( sTabSplitOrderBy[1].replaceAll(",", " , ")));
                        sbReturn.append(" " + SQLSyntax.CST_ORDERBY);
                        int i;
                        for (i = 0; i < arrayDKey.length - 1; i++) {
                            sbReturn.append(" " + arrayDKey[i] + " " + SQLSyntax.CST_CS_UK_FIELD);
                        }
                        sbReturn.append(" " + arrayDKey[i]);
                    }
                    else {
                        sbReturn.append(" " + sSQLQuery.substring(iIdxFrom));
                    }
                }
                else {
                    sbReturn.append(sSQLQuery);
                }
            }
        }
        else {
            String sUsedFieldList;
            if (sFieldsList == null || sFieldsList.length() == 0) {
                sUsedFieldList = tdesc.getIdentFields();
            }
            else {
                sUsedFieldList = sFieldsList;
            }
            sbReturn.append(SQLSyntax.CST_SELECT + " " + sUsedFieldList);
            sbReturn.append(", " + tdesc.getUKField() + " as " + SQLSyntax.CST_CS_UK_FIELD);
            sbReturn.append(" " + SQLSyntax.CST_FROM + " " + tdesc.getDBTable());
            sUsedFieldList = sUsedFieldList.replaceAll(tdesc.getUKField(), SQLSyntax.CST_CS_UK_FIELD);

            String sortOrder = tdesc.getIdentFieldsWithSortOrder();
            if (orderBy != null && orderBy.length() > 0) {
                sortOrder = orderBy;
            }
            if (sortOrder != null && sortOrder.length() > 0) {
                sbReturn.append(" " + SQLSyntax.CST_ORDERBY + " " + sortOrder);
            }
        }
        return sbReturn.toString();
    }

    /**
     * update Record object with fields object
     * 
     * @param dbData
     *            db connexion
     * @param rs
     *            Resulset to the current position
     * @param objTableDesc
     *            Table description
     * @param objrecord
     *            record object to update
     * @param sMode
     *            "show", "update", ...
     * @param bForceAllfields
     *            force to obtain all fields
     * @param hshCache
     *            getKeyValues cache
     * @throws Exception
     */
    protected void getFields(DBUtil dbData, ResultSet rs, ESATableDesc objTableDesc, record objrecord, String sMode, boolean bForceAllfields, HashMap<String, String> hshCache) throws Exception {
        ResultSetMetaData rsmd = rs.getMetaData();
        int iNbColumns = rsmd.getColumnCount();
        String sColName, sFieldName, sSQLFieldValue, sFieldValue, sFieldLabel, sFieldType;
        for (int i = 1; i <= iNbColumns; i++) {
            sColName = rsmd.getColumnLabel(i);
            if (!sColName.equals(SQLSyntax.CST_CS_UK_FIELD)) {
                if (bForceAllfields || sMode.equalsIgnoreCase(QueryModes.CST_QUERY) || objTableDesc.getDesc().getFieldProp(sColName, sMode).equalsIgnoreCase(CommonsValues.CST_CHECKED)) {
                    if (this.bUpperCase) {
                        sFieldName = sColName.toUpperCase();
                    }
                    else {
                        sFieldName = sColName;
                    }
                    sFieldValue = dbData.getFieldValue(rs, rsmd, i, objTableDesc.getDesc());
                    if (sFieldValue == null) {
                        sFieldValue = "";
                    }
                    Object oSQLField = dbData.getFieldObject(rs, rsmd, i);
                    sSQLFieldValue = sFieldValue;
                    String sControl = objTableDesc.getDesc().getFieldProp(sFieldName, ESATableDesc.ConstantesDesc.CST_CONTROL);
                    if (sControl.startsWith("link") || sControl.startsWith("thes") || sControl.startsWith("tm") || sControl.startsWith("cats") || sControl.startsWith("typoAtt")) {
                        sFieldValue = clsStaticData.getInstance().getKeyValues(objTableDesc.getDesc(), sFieldName, sFieldValue, this.getLanguage(), hshCache);
                    }
                    else if (sControl.startsWith("list")) {
                        sFieldValue = clsStaticData.getCodedListValues(objTableDesc.getDesc(), sFieldName, sFieldValue);
                    }
                    sFieldLabel = objTableDesc.getDesc().getFieldProp(sColName, ESATableDesc.ConstantesDesc.CST_LABEL);
                    if (this.bTranslate) {
                        sFieldLabel = translate(sFieldLabel);
                    }
                    sFieldType = objTableDesc.getDesc().getFieldProp(sColName, ESATableDesc.ConstantesDesc.CST_ESTYPE);

                    field objField = new field( objTableDesc, sFieldName, sFieldType, sFieldLabel, sFieldValue, sSQLFieldValue, oSQLField);
                    objrecord.addField(objField);
                }
            }
        }
    }

    /**
     * get record object
     * 
     * @param rs
     *            Resulset to the current position
     * @param tdesc
     *            Table description
     * @return record Object
     */
    protected record getRecordUK(ResultSet rs, TableDesc tdesc) {
        record objrecord;
        String sUKValue = null;
        try {
            sUKValue = rs.getString(SQLSyntax.CST_CS_UK_FIELD);
        }
        catch (Exception e) {
            try {
                sUKValue = rs.getString(tdesc.getUKField());
            }
            catch (Exception e2) {
                // clsStaticData.tra.debug("No UKField");
            }
        }
        if (sUKValue == null) {
            sUKValue = "-1";
        }
        String sUKField = tdesc.getUKField();
        String sUKType = tdesc.getFieldProp(sUKField, ESATableDesc.ConstantesDesc.CST_ESTYPE);
        String sUKLabel = tdesc.getFieldProp(sUKField, ESATableDesc.ConstantesDesc.CST_LABEL);
        if (this.bTranslate) {
            sUKLabel = translate(sUKLabel);
        }
        String sUKName = sUKField;
        if (this.bUpperCase) {
            sUKName = sUKField.toUpperCase();
        }
        objrecord = new record(sUKValue, sUKName, sUKType, sUKLabel);
        return objrecord;
    }

    /**
     * do SQL search
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query
     * @param sMode
     *            Mode (query,show,update)
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bForceAllfields
     *            force to obtain all fields
     * @return result object
     * @throws Exception
     */
    private result sql(prfProfileAPI objProfile, TableDesc tdesc, String sSQLQuery, String sMode, int iCurrentPage, int iPageCount, boolean bForceAllfields) throws Exception {
        return sql(objProfile, tdesc, sSQLQuery, null, sMode, iCurrentPage, iPageCount, bForceAllfields);
    }

    /**
     * do SQL search from statement and fields
     * 
     * @param objProfile
     *            Profile
     * @param tdesc
     *            Table description
     * @param statement
     *            SQL Query statement
     * @param fields
     *            Field list statement
     * @param sMode
     *            Mode (query,show,update)
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @param bForceAllfields
     *            force to obtain all fields
     * @return result object
     * @throws Exception
     */
    private result sql(prfProfileAPI objProfile, TableDesc tdesc, String statement, List<DBUtil.Field> fields, String sMode, int iCurrentPage, int iPageCount, boolean bForceAllfields) throws Exception {
        long lBegin = System.currentTimeMillis();
        result resultReturn = null;
        DBUtil dbData = null;
        ResultSet rs = null;
        Perm objPerm = Perm.queryPerm();
        if (sMode.equals(QueryModes.CST_UPDATE)) {
            objPerm = Perm.updatePerm();
        }
      //  ESATools.hasRightOnTable(tdesc.getDBName(), tdesc.getTableName(), this.getUsercode(), objPerm, new ESRightException("NoRightOnTable", new String[] { sMode, tdesc.getDBName(), tdesc.getTableName() }));

        String sQuery = getFilteredSQLQuery(null, tdesc, statement, objProfile, CST_ESA);
        int iTotalCount = -1;
        String sUkValue = "";
        int iMaxCount;
        if (iPageCount == -1) {
            iMaxCount = tdesc.getQueryMaxRows();
        }
        else {
            iMaxCount = iPageCount;
        }

        try {
            HashMap<String, String> hshCache = new HashMap<String, String>();
            dbData = new DBUtil(tdesc.getDBName());
            dbData.checkQuery(sQuery);
            if (fields == null) {
                fields = new ArrayList<DBUtil.Field>();
            }

            rs = prepareAndExecuteQuery(sQuery, new Vector<DBUtil.Field>(fields), dbData, tdesc, iMaxCount, iCurrentPage);

            // rs = dbData.execQueryPrepareStatement(tdesc.getTableName(), sQuery, new
            // Vector<DBUtil.Field>(fields),
            // ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);

            if (rs != null && !tdesc.getRecordsPaging().equalsIgnoreCase("no")) {
                int iCount = 0;
                // get number of records
                rs.last();
                iTotalCount = rs.getRow();
                // get first record in resultset
                int iFirst = 0;
                if (iCurrentPage > 1) {
                    iFirst = (iCurrentPage - 1) * iMaxCount;
                    if (iFirst > iTotalCount) {
                        iFirst = 0;
                        iCurrentPage = 1;
                    }
                }
                else {
                    iCurrentPage = 1;
                    iFirst = 0;
                }
                if (iFirst > 0) {
                    rs.absolute(iFirst);
                }
                else {
                    rs.beforeFirst();
                }
                resultReturn = new result(tdesc, iTotalCount, iMaxCount, iCurrentPage, sMode);
                while (rs.next() && iCount < iMaxCount) {
                    record objrecord = getRecordUK(rs, tdesc);
                    sUkValue = objrecord.ukValue();
                    getFields(dbData, rs, resultReturn.tableDesc(), objrecord, sMode, bForceAllfields, hshCache);
                    resultReturn.addRecord(objrecord);
                    iCount++;
                }
            }
            else {
                resultReturn = new result(tdesc, iTotalCount, iMaxCount, 0, sMode);
            }
        }
        finally {
            DBUtil.closeRS(rs);
            DBUtil.close(dbData);
        }

        int iIdxWhere = -1;
        String sLCaseSQLQuery = statement.toLowerCase();
        Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE, Pattern.MULTILINE | Pattern.DOTALL);
        String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
        if (sTabSplitWhere.length > 1) {
            iIdxWhere = sTabSplitWhere[0].length();
        }
        String sWhere = "*";
        if (iIdxWhere != -1) {
            sWhere = statement.substring(iIdxWhere);
        }

        long lEnd = System.currentTimeMillis();
        if (this.bSQLEnableBAM) {
            long lTime = lEnd - lBegin;
            if (objProfile != null) {
                if (sMode.equals(QueryModes.CST_QUERY)) {
                    try {
                        ESPRF uri;
                        uri = new ESPRF(ESPRF.toURI(objProfile.prfDBName(), objProfile.profile().getProfileCode(), ""));
                        bamTools.logActionRcdCheckTableName(bamActionsDflt.SEARCH, CST_ESA, sWhere, "", null, uri, String.valueOf(lTime), String.valueOf(iTotalCount));
                    }
                    catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                    }
                }
                else if (sMode.equals(QueryModes.CST_SHOW) || sMode.equals(QueryModes.CST_UPDATE)) {
                    try {
                        ESURI uri;
                        prfObjectManager objMng;
                        uri = URISolver.resolve(ESDB.toURI(objProfile.profile().getProfileDBName(), objProfile.profile().getProfileDBTable(), sUkValue));
                        objMng = new prfObjectManager(uri, objProfile);
                        objMng.doAction(prfObject.RMActions.GET, CST_ESA, sMode, "", String.valueOf(lTime), "1");
                    }
                    catch (Exception e) {
                        es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
                    }
                }
            }
            else {
                ESURI uri;
                if (sMode.equals(QueryModes.CST_QUERY)) {
                    uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), ""));
                    bamTools.logActionRcdCheckTableName(bamActionsDflt.SEARCH, CST_ESA, sWhere, "", uri, null, String.valueOf(lTime), String.valueOf(iTotalCount));
                }
                else if (sMode.equals(QueryModes.CST_SHOW) || sMode.equals(QueryModes.CST_UPDATE)) {
                    uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName(), tdesc.getTableName(), sUkValue));
                    bamTools.logActionRcdCheckTableName(bamActionsDflt.GET, CST_ESA, sMode, "", uri, null, String.valueOf(lTime), "1");
                }
            }
        }
        return resultReturn;
    }

    /**
     * prepare and execute a request
     * add limit / offset clauses if basic paging is disabled
     * 
     * @param sqlCommand
     *            initial request to execute
     * @param parameters
     *            array containing initial parameters
     * @param dbData
     *            database utility
     * @param tdesc
     * @return result set
     * @throws Exception
     */
    private ResultSet prepareAndExecuteQuery(String sqlCommand, List<Field> parameters, DBUtil dbData, TableDesc tdesc, int maxRows, int currentPage) throws Exception {
        ResultSet rs = null;
        String strTableName = tdesc.getTableName();

        if (!tdesc.getRecordsPaging().equalsIgnoreCase("no")) {
            rs = dbData.execQueryPrepareStatement(strTableName, sqlCommand, parameters, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        }
        else {
            rs = new ESResultSet(sqlCommand, parameters, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY, maxRows, currentPage,  ESResultSet.MODE.LAZY, dbData);
        }

        return rs;
    }

    /**
     * do SQL search from select, search field and query
     * 
     * @param objProfile
     *            Profile
     * @param dbname
     *            Table description
     * @param tablename
     * @param selectFields
     *            Select field list (chp1, chp2)
     * @param query
     *            search request
     * @param searchFields
     *            Search field list (if null, search with all search fields)
     * @param orderby
     *            SQL sort
     * @param groupby
     *            SQL group
     * @param useIsUpperParameter
     * @param searchOnDate
     *            search on SQL Date type field
     * @param iCurrentPage
     *            Current page
     * @param iPageCount
     *            Maximum page count
     * @return result object
     * @throws Exception
     */
    public result SQL(prfProfileAPI objProfile, String dbname, String tablename, String selectFields, String query, List<String> searchFields, String orderby, String groupby, boolean useIsUpperParameter, boolean searchOnDate, int iCurrentPage, int iPageCount) throws Exception {

        List<DBUtil.Field> fields = new ArrayList<DBUtil.Field>();
        TableDesc tdesc = new TableDesc(dbname, tablename);

        String statement = "select " + selectFields + " from " + tdesc.getDBTable() + " where " + getSQLWhere(tdesc, searchFields, query, useIsUpperParameter, searchOnDate, fields);

        statement += " group by " + groupby;
        statement += " order by " + orderby;

        return sql(objProfile, tdesc, statement, fields, QueryModes.CST_QUERY, iCurrentPage, iPageCount, false);
    }

    /**
     * verify Filters and Profiles JOIN
     * 
     * @param params
     *            clsParams or null
     * @param sDBName
     *            Table database
     * @param sTableName
     *            Table Name
     * @param sSQLQuery
     *            SQL Query
     * @param objProfile
     *            Profile or null
     * @param sContextPrf
     *            Profile context
     * @return SQL query
     */
    public static final String getFilteredSQLQuery(
                                                   clsParams params,
                                                   String sDBName,
                                                   String sTableName,
                                                   String sSQLQuery,
                                                   prfProfileAPI objProfile,
                                                   String sContextPrf) {
        String sReturn = sSQLQuery;
        try {
            TableDesc tdesc = new TableDesc(sDBName, sTableName);
            sReturn = getFilteredSQLQuery(params, tdesc, sSQLQuery, objProfile, sContextPrf);
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
        }
        return sReturn;
    }

    /**
     * verify Filters and Profiles JOIN
     * 
     * @param params
     *            clsParams or null
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query
     * @param userCode
     *            User Code
     * @param objProfile
     *            Profile or null
     * @param sContextPrf
     *            Profile context
     * @return SQL query
     */
    public static final String getFilteredSQLQuery(clsParams params, TableDesc tdesc, String userCode, String sSQLQuery, prfProfileAPI objProfile, String sContextPrf) {
        String sFilter, sLCaseSQLQuery;
        StringBuffer sbBuf = new StringBuffer(sSQLQuery);
        Filter esFilter;
        try {
          
            esFilter = new Filter();
 
            sFilter = esFilter.getFilter(userCode, Filter.STR_FILTER_TYPE_SQL, tdesc.getDBName(), tdesc.getTableName());
            if (sSQLQuery.length() > 0 && sFilter.trim().length() > 0) {
            	 
                int iIdxWhere, iIdxOrdGrp, iIdxOrd, iIdxGrp;
                Template tmpl;

                tmpl = new Template();
                if (params != null) {
                    // replace variables with request parameters / attributes
                    sFilter = tmpl.fillParams(sFilter, params.getReqObj());
                }
                // replace ${sd.xxx} variables with static data
                sFilter = tmpl.fillParams(sFilter);
                // replace ={se.xxx} variables with session variales
                sFilter = tmpl.fillParamsSession(sFilter);
                sLCaseSQLQuery = sSQLQuery.toLowerCase();

                iIdxWhere = -1;
                iIdxOrd = -1;
                iIdxGrp = -1;

                // Find first Where
                Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE, Pattern.MULTILINE | Pattern.DOTALL);
                String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
                if (sTabSplitWhere.length > 1) {
                    iIdxWhere = sTabSplitWhere[0].length();
                }
                // Find first Order by
                Pattern tpOrderBy = Pattern.compile(SQLSyntax.Pattern._CST_ORDERBY, Pattern.MULTILINE | Pattern.DOTALL);
                String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(sLCaseSQLQuery));
                if (sTabSplitOrderBy.length > 1) {
                    iIdxOrd = sTabSplitOrderBy[0].length();
                }
                // Find first Group by
                Pattern tpGroupBy = Pattern.compile(SQLSyntax.Pattern._CST_GROUPBY, Pattern.MULTILINE | Pattern.DOTALL);
                String[] sTabSplitGroupBy = tpGroupBy.split(new StringBuffer(sLCaseSQLQuery));
                if (sTabSplitGroupBy.length > 1) {
                    iIdxGrp = sTabSplitGroupBy[0].length();
                }
                // Normalement ordre group by ... order by ...
                // Aucune raison de trouver order by ... group by ...
                // !!!!
                if (iIdxOrd != -1 && iIdxGrp != -1) {
                    if (iIdxOrd < iIdxGrp) {
                        iIdxOrdGrp = iIdxOrd;
                    }
                    else {
                        iIdxOrdGrp = iIdxGrp;
                    }
                }
                else {
                    if (iIdxOrd != -1) {
                        iIdxOrdGrp = iIdxOrd;
                    }
                    else if (iIdxGrp != -1) {
                        iIdxOrdGrp = iIdxGrp;
                    }
                    else {
                        iIdxOrdGrp = -1;
                    }
                }
                if (iIdxWhere == -1) {
                    sFilter = " " + SQLSyntax.CST_WHERE + " (" + sFilter + ") ";
                }
                else {
                    sbBuf.insert(iIdxWhere + 5, " (");
                    if (iIdxOrdGrp != -1) {
                        iIdxOrdGrp++;
                    }
                    sFilter = ") " + SQLSyntax.CST_AND + " (" + sFilter + ") ";
                }
                if (iIdxOrdGrp == -1) {
                    sbBuf.append(sFilter);
                }
                else {
                    sbBuf.insert(iIdxOrdGrp, sFilter);
                }
            }
        }
        catch (Exception e) {
            // showMessage(e);
        	e.printStackTrace();
            es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
             String essFilter =" 1 = 2 " ;
           try{
        	   if (sSQLQuery.length() > 0  ) {
                   int iIdxWhere, iIdxOrdGrp, iIdxOrd, iIdxGrp;
                    
                   sLCaseSQLQuery = sSQLQuery.toLowerCase();

                   iIdxWhere = -1;
                   iIdxOrd = -1;
                   iIdxGrp = -1;

                   // Find first Where
                   Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE, Pattern.MULTILINE | Pattern.DOTALL);
                   String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
                   if (sTabSplitWhere.length > 1) {
                       iIdxWhere = sTabSplitWhere[0].length();
                   }
                   // Find first Order by
                   Pattern tpOrderBy = Pattern.compile(SQLSyntax.Pattern._CST_ORDERBY, Pattern.MULTILINE | Pattern.DOTALL);
                   String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(sLCaseSQLQuery));
                   if (sTabSplitOrderBy.length > 1) {
                       iIdxOrd = sTabSplitOrderBy[0].length();
                   }
                   // Find first Group by
                   Pattern tpGroupBy = Pattern.compile(SQLSyntax.Pattern._CST_GROUPBY, Pattern.MULTILINE | Pattern.DOTALL);
                   String[] sTabSplitGroupBy = tpGroupBy.split(new StringBuffer(sLCaseSQLQuery));
                   if (sTabSplitGroupBy.length > 1) {
                       iIdxGrp = sTabSplitGroupBy[0].length();
                   }
                   // Normalement ordre group by ... order by ...
                   // Aucune raison de trouver order by ... group by ...
                   // !!!!
                   if (iIdxOrd != -1 && iIdxGrp != -1) {
                       if (iIdxOrd < iIdxGrp) {
                           iIdxOrdGrp = iIdxOrd;
                       }
                       else {
                           iIdxOrdGrp = iIdxGrp;
                       }
                   }
                   else {
                       if (iIdxOrd != -1) {
                           iIdxOrdGrp = iIdxOrd;
                       }
                       else if (iIdxGrp != -1) {
                           iIdxOrdGrp = iIdxGrp;
                       }
                       else {
                           iIdxOrdGrp = -1;
                       }
                   }
                   if (iIdxWhere == -1) {
                       sFilter = " " + SQLSyntax.CST_WHERE + " (" + essFilter + ") ";
                   }
                   else {
                       sbBuf.insert(iIdxWhere + 5, " (");
                       if (iIdxOrdGrp != -1) {
                           iIdxOrdGrp++;
                       }
                       sFilter = ") " + SQLSyntax.CST_AND + " (" + essFilter + ") ";
                   }
                   if (iIdxOrdGrp == -1) {
                       sbBuf.append(sFilter);
                   }
                   else {
                       sbBuf.insert(iIdxOrdGrp, sFilter);
                   }
               }
        	   System.out.println("ESASQL ----   tdesc.getTableName()  ---"+tdesc.getTableName()+"--  sSQLQuery -- "+sbBuf);
           }
           catch(Exception ew){
        	   ew.printStackTrace();
           }
        }
        finally {
        }
        String sReturn;
        sReturn = sbBuf.toString();
        if (objProfile != null) {
            sReturn = objProfile.joinCommand(tdesc.getDBName(), tdesc.getTableName(), sReturn, sContextPrf);
        }
        return sReturn;
    }

    /**
     * verify Filters and Profiles JOIN
     * 
     * @param params
     *            clsParams or null
     * @param tdesc
     *            Table description
     * @param sSQLQuery
     *            SQL Query
     * @param objProfile
     *            Profile or null
     * @param sContextPrf
     *            Profile context
     * @return SQL query
     */
    public static final String getFilteredSQLQuery( clsParams params, TableDesc tdesc, String sSQLQuery, prfProfileAPI objProfile, String sContextPrf) {
        return getFilteredSQLQuery(params, tdesc, CurrentESSession.getUserCode(), sSQLQuery, objProfile, sContextPrf);
    }

    private static final String quoteKeys(String strKeys) {
        StringTokenizer tokenizer;
        StringBuffer strBuff;

        strBuff = new StringBuffer("");
        tokenizer = new StringTokenizer(strKeys, ",");
        while (tokenizer.hasMoreElements()) {
            String strKey;

            strKey = (String) tokenizer.nextElement();
            strKey = strKey.trim();
            if (!strKey.startsWith("'")) {
                strKey = "'" + strKey + "'";
            }
            if (strBuff.length() > 0) {
                strBuff.append(",");
            }
            strBuff.append(strKey);
        }

        return strBuff.toString();
    }

    /**
     * Filters and keys list combinaison remove key from list if it doesn't
     * verify Filter paramter
     * 
     * @param params
     *            clsParams instance (or null)
     * @param strDBName
     *            Database Name
     * @param strTableName
     *            Table name
     * @param strKeys
     *            keys list
     * @param objProfile
     *            Profile instance or null
     * @param sContextPrf
     *            Context
     * @return keys list modified
     */
    public static String getFilteredKeys( clsParams params, String strDBName, String strTableName, String strKeys, prfProfileAPI objProfile, String sContextPrf) {
        String strFilteredKeys;
        if (strKeys == null || strKeys.length() == 0) {
            // Insert
            strFilteredKeys = strKeys;
        }
        else {
            DBUtil dbUtil;
            TableDesc tDesc;
            String ukField;
            String dBTable;
            String strFilteredCommand;
            StringBuffer strbFilteredKeys;
            CachedResultSet rs;

            dbUtil = null;
            rs = null;
            strbFilteredKeys = new StringBuffer("");
            try {
                dbUtil = new DBUtil(strDBName);
                tDesc = new TableDesc(strDBName, strTableName);
                ukField = tDesc.getUKField();
                dBTable = tDesc.getDBTable();

                boolean bIsUkFieldNum = tDesc.isNumeric(ukField);
                if (!bIsUkFieldNum) {
                    strKeys = quoteKeys(strKeys);
                }
                String sQueryIn = SQLSyntax.CST_SELECT + " " + ukField + " " + SQLSyntax.CST_FROM + " " + dBTable + " " + SQLSyntax.CST_WHERE + " " + ukField + " " + SQLSyntax.CST_IN + " (" + strKeys + ")";
                strFilteredCommand = getFilteredSQLQuery(params, strDBName, strTableName, sQueryIn, objProfile, sContextPrf);
                rs = dbUtil.execQueryIn(strFilteredCommand, tDesc, 100);

                while (rs.next()) {
                    if (strbFilteredKeys.length() > 0) {
                        strbFilteredKeys.append(",");
                    }
                    if (!bIsUkFieldNum) {
                        strbFilteredKeys.append("'");
                    }
                    strbFilteredKeys.append(rs.getString(ukField));
                    if (!bIsUkFieldNum) {
                        strbFilteredKeys.append("'");
                    }
                }
            }
            catch (Exception e) {
                es.cls.core.clsStaticData.tra.error(e.getMessage(), e);
            }
            finally {
                DBUtil.closeRS(rs);
                DBUtil.close(dbUtil);
            }
            strFilteredKeys = strbFilteredKeys.toString();
        }
        return strFilteredKeys;
    }

    public result SQL(TableDesc tdesc, String statement, List<Field> fields) throws Exception {
        return sql(null, tdesc, statement, fields, QueryModes.CST_QUERY, -1, -1, false);
    }

}
