package es.cls.dms.index;

import java.io.File;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Vector;

import org.apache.lucene.document.Field;
import org.apache.lucene.document.Field.Store;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.solr.client.solrj.util.ClientUtils;

import es.cls.bam.bamTools;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.ocr.IOcr;
import es.cls.core.ocr.api.OcrAPI;
import es.cls.core.service.Service;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.dcs.ADcsGeneric;
import es.cls.dcs.dcsAOffice;
import es.cls.dcs.dcsConvertResult;
import es.cls.dcs.dcsParams;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ext.ExtractorFactory;
import es.cls.doc.ext.TextExtractor;
import es.cls.sis.BamActionsSIS;
import es.cls.sis.FTIndex;
import es.cls.sis.index.TableIndexer;
import es.cls.sis.index.TableIndexerImpl;
import es.cls.sis.tools.FieldSpecs;
import es.cls.uri.URISolver;
import es.cls.uri.driver.GETDOCS;
import es.nlp.NlpService;
import es.nlp.entityExtraction.Entity;
import es.nlp.entityExtraction.EntityExtractionFactory;
import es.nlp.langDetect.LangDetectorFactory;

/**
 * This class can be used for indexing tables having records with attached
 * documents (using CSDOCS). For each indexed record, it will read related
 * documents to index them unless their extension is found in the indexing
 * exclusion global parameter
 * 
 * <br/>
 * $Revision$
 * <br/>
 * $Date$
 */
public class DMSTableIndex extends TableIndexerImpl {

    /**
     * Constructor
     * 
     * @param dbName
     *            The database name
     * @param tbName
     *            The table name
     */
    public DMSTableIndex(String dbName, String tbName) {
        super(dbName, tbName, TableIndexer.INDEX_DMS_TYPE);
    }

    /**
     * Constructor
     */
    public DMSTableIndex() {
        super(TableIndexer.INDEX_DMS_TYPE);
    }

    public void indexRecord(DBUtil dbData, ResultSet rsData, ResultSetMetaData rsmd, TableDesc tdesc, boolean isMainRecord) throws Exception {
        boolean indexDocs = true;
        IOcr ocr = OcrAPI.getOrcEngine();
        
        String key = null;
        try {
            key = dbData.getFieldValue(rsData, tdesc.getUKField());
            super.indexRecord(dbData, rsData, rsmd, tdesc, isMainRecord);
            bamTools.logActionSrv(BamActionsSIS.INDEX_RECORD,
                                  ServiceManager.serviceList.STR_SIS,
                                  "DmsTableIndexerImpl",
                                  "Table record: " + tdesc.getDBName() + "." + tdesc.getTableName() + "." + key,
                                  null,
                                  "IndexRecord",
                                  null,
                                  null,
                                  0,
                                  "1",
                                  null);
        }
        catch (Exception e) {
            bamTools.logActionSrv(BamActionsSIS.ERR_INDEX_RECORD,
                                  ServiceManager.serviceList.STR_SIS,
                                  "DmsTableIndexerImpl",
                                  "Table record: " + tdesc.getDBName() + "." + tdesc.getTableName() + "." + key,
                                  null,
                                  "IndexRecord",
                                  null,
                                  null,
                                  0,
                                  "1",
                                  null);
            indexDocs = false;
        }

        if (indexDocs) {
            String tableName = tdesc.getDBName() + "." + tdesc.getTableName();
            String keyField = tdesc.getUKField();
            String keyValue = rsData.getString(keyField);
            boolean extractEntities = tdesc.extractEntities();
            int ctr = 0;

            ESDoc[] docs = null;
            try {
                String cvTable = tdesc.getCompViewTableName();
                String tb = cvTable.length() == 0 ? tdesc.getTableName() : cvTable;
                docs = ESDoc.fromRecord(new ESDocRecord(tdesc.getDBName(), tb, keyValue, false));
            }
            catch (Exception e1) {
                es.cls.core.clsStaticData.tra.error(e1.getMessage(), e1);
            }
            if (docs != null) {
                boolean nlpServStarted = false;
                NlpService nlpSrv = (NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP);
                LangDetectorFactory ldftmp = null;
                if (nlpServ.getStatus().getCode() == Service.Status.ACTIVE_STARTED) {
                    nlpServStarted = true;
                    ldftmp = nlpSrv.getLangDetectFact();
                }

                boolean isLucene = ftIndex.getType() == FTIndex.IndexType.Lucene;

                for (int i = 0; i < docs.length; i++) {
                    ESDoc esdoc = docs[i];
                    GETDOCS getdocs = (GETDOCS) URISolver.resolve(esdoc.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
                    if(!ocr.canDoOcr(getdocs))
                    {
						File file = null;
						try {

							file = esdoc.getFile();
							TextExtractor textExtr = new ExtractorFactory().getExtractor(file.getPath());

							String lang = null;
							try {
								String docText = textExtr.getString();
								docText = new String((docText).getBytes(CurrentESSession.getEncoding()), CurrentESSession.getEncoding());
								doc.add(new TextField("cs_docs", docText, Store.NO));
								if (ldftmp != null) {
									lang = ldftmp.detect(docText);
									if (lang != null) {
										lang = lang.toUpperCase();
										if (isLucene && FieldSpecs.getFieldProperties("cs_docs_" + lang) == null) {
											Properties props = (Properties) analyzerProps.clone();
											props.setProperty("Lang", lang);
											FieldSpecs.setFieldProperties("cs_docs_" + lang, props);
											// the analyzer EsMlAnalyzer (at
											// least this one) will take this
											// lang value
											// into account
										}
										doc.add(new TextField("cs_docs_" + lang, docText, Store.NO));
									}
								}
								ctr++;
								clsStaticData.tra.debug("Indexing record : " + tableName + ":" + keyValue
										+ ", attached doc " + file.getPath() + " has been indexed");

							} catch (Exception e) {
								String docName = esdoc.getDocName();
								if (docName.endsWith(".doc")) {
									textExtr = altExtract(esdoc);
									if (textExtr != null) {
										String docText = textExtr.getString();
										doc.add(new TextField("cs_docs", docText, Store.NO));
										if (ldftmp != null) {
											lang = ldftmp.detect(docText);
											if (lang != null) {
												lang = lang.toUpperCase();
												if (isLucene
														&& FieldSpecs.getFieldProperties("cs_docs_" + lang) == null) {
													Properties props = (Properties) analyzerProps.clone();
													props.setProperty("Lang", lang);
													FieldSpecs.setFieldProperties("cs_docs_" + lang, props);
													// the analyzer EsMlAnalyzer
													// (at least this one) will
													// take this lang value
													// into account
												}
												doc.add(new TextField("cs_docs_" + lang, docText, Store.NO));
											}
										}
										ctr++;
										clsStaticData.tra.debug(
												"Indexing record : " + tableName + ":" + keyValue + ", attached doc "
														+ file.getPath() + " has been indexed thru Ooo conversion");
									} else {
										bamTools.logActionSrv(BamActionsSIS.ERR_INDEX_RECORD_DOC,
												ServiceManager.serviceList.STR_SIS, "DmsTableIndexerImpl",
												"Table record: " + dbName + "." + tableName + "." + keyValue
														+ " Attached doc " + esdoc.getDocName(),
												e.toString(), "IndexRecordDocAltTextExtraction", null, null, 0, "1",
												null);
									}
								} else {
									bamTools.logActionSrv(BamActionsSIS.ERR_INDEX_RECORD_DOC,
											ServiceManager.serviceList.STR_SIS, "DmsTableIndexerImpl",
											"Table record: " + dbName + "." + tableName + "." + keyValue
													+ " Attached doc " + esdoc.getDocName(),
											e.toString(), "IndexRecordDocTextExtraction", null, null, 0, "1", null);
									clsStaticData.tra.error("DmsTableIndexerImpl, on table record: " + dbName + "."
											+ tableName + "." + keyValue + ", Attached doc " + esdoc.getDocName()
											+ " caused a text-extraction problem (thus not indexed)\n" + e.toString());
									textExtr = null;
								}
							}

							if (extractEntities && textExtr != null && nlpServStarted && lang != null) {
								// get the field lang param value or detect lang
								// of document
								try {
									String str = textExtr.getString();

									EntityExtractionFactory tf = nlpSrv.getExtractFact();
									List<Entity> ents = tf.extract(lang, str);
									if (!ents.isEmpty()) {
										for (Iterator<Entity> iterator = ents.iterator(); iterator.hasNext();) {
											Entity entity = iterator.next();
											entity.add2IndexDoc(doc);
										}
									}
								} catch (Exception e) {
									bamTools.logActionSrv(BamActionsSIS.ERR_INDEX_RECORD_DOC,
											ServiceManager.serviceList.STR_SIS, "DmsTableIndexerImpl",
											"Table record: " + dbName + "." + tableName + "." + keyValue
													+ " Attached doc " + esdoc.getDocName(),
											e.toString(), "IndexRecordDocEntitiesExtraction", null, null, 0, "1", null);
								}
							}
						} catch (Exception t) {
							bamTools.logActionSrv(BamActionsSIS.ERR_INDEX_RECORD_DOC,
									ServiceManager.serviceList.STR_SIS, "DmsTableIndexerImpl",
									"Table record: " + dbName + "." + tableName + "." + keyValue + " Attached doc "
											+ esdoc.getDocName(),
									t.toString(), "IndexRecordDoc", null, null, 0, "1", null);
						} finally {
							URISolver.clearThreadUriCache();
						}
					}
                }

                if (ctr > 0) {
                    doc.add(new StringField("cs_docsnbr_i", String.valueOf(ctr), Field.Store.YES));
                }
            
            }
        }
    }

    private TextExtractor altExtract(ESDoc esdoc) {
        dcsParams params = new dcsParams();
        params.setConnectString(clsStaticData.getParamString("DcsConnectOpenOffice"));
        params.setUserCode("admin");
        params.setRightMode(false);
        ADcsGeneric conv = null;
        TextExtractor textExtract = null;
        try {
            conv = new dcsAOffice(params);
            String filePath = esdoc.getFile().getPath();
            dcsConvertResult f = conv.office2Word(filePath);
            System.out.println(f.getMessage());
            String fp = f.getFilePath();
            if (!"".equals(fp)) {
                textExtract = new ExtractorFactory().getExtractor(fp);
            }
        }
        catch (Exception e) {
            textExtract = null;
        }
        finally {
            if (conv != null) {
                ADcsGeneric.closeIt(conv);
            }
        }
        return textExtract;

    }

    /**
     * Initialize the indexer with its properties the list of the indexer types
     * is defined in the interface TableIndexer.<br/>
     * If necessary, add a type of
     * indexer in the interface.<br/>
     * Each property is defined by:<br/>
     * - param1: property
     * name (for doc defined by TableIndexer.DOC_NAME)<br/>
     * - param2: property
     * defaiultValue<br/>
     * - param3: list of possible values for this property<br/>
     * - param4:
     * the property type defines the type of interface obtained for this
     * property: TableIndexer.DEFINED_PROP for a ' select',
     * TableIndexer.UNDEFINED_PROP for a zone of data entry and
     * TableIndexer.BOOLEAN_PROP for a check box
     */
    protected HashMap<String, Property> getIndexerProperties() {
        HashMap<String, Property> hProperty = new HashMap<String, Property>();
        Property property = null;
        Vector<String> vlistPossibleValues = new Vector<String>();
        // initialisation du type d'indexeur
        vlistPossibleValues.add(TableIndexer.DOC_VALUENO);
        vlistPossibleValues.add(TableIndexer.DOC_VALUEYES);
        // property = new Property(TableIndexer.DOC_NAME,
        // TableIndexer.DOC_VALUEYES, TableIndexer.DEFINED_PROP,
        // vlistPossibleValues);
        property = new Property(TableIndexer.DOC_NAME, "yes", TableIndexer.BOOLEAN_PROP, null);
        hProperty.put(TableIndexer.DOC_NAME, property);
        return hProperty;
    }
}
