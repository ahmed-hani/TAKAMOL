package es.esci.indexer;

import java.text.ParseException;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.Vector;

import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.SAXBuilder;

import es.cls.core.ClsReturn;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.sis.FTFactory;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.SisService;
import es.cls.sis.index.ExtIndexWriter;
import es.esci.connector.RepositoryDocument;
import es.esci.connector.SPConnector;
import es.nlp.NlpService;
import es.nlp.entityExtraction.Entity;
import es.nlp.entityExtraction.EntityExtractionFactory;
import es.nlp.langDetect.LangDetectorFactory;

public class SPIndexer {
    final String MOD_DATE_PARAM = "esci.sp.modDate";
    private Document spDoc;
    private static ESSimpleDateFormat dateFormat;
    private static NlpService nlpService;
    private int indexed;
    private boolean extractNamedEntities = clsStaticData.getParamString("esci.sp.extractNamedEntities", "yes").equals("yes");
    
    public SPIndexer() {
        init();
    }
    
    private void init() {
        if (dateFormat == null) {
            dateFormat = new ESSimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        }
        if (nlpService == null) {
            nlpService = (NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP);
        }
    }
    
    public void indexLibrary(String site, String realm, Element lib) {
        String library = lib.getChildText("name");
        String indexName = lib.getChildText("indexName");
        Element userAuth = lib.getChild("userAuth");
        String userCode = userAuth.getChildText("userCode");
        String passWord = userAuth.getChildText("passWord");
        String linksToResolve = lib.getChildText("linksToResolve");
        
        ExtIndexWriter indexWriter = null;
        FTFactory factory = ((SisService) clsStaticData._serviceManager.getService(serviceList.STR_SIS)).getFTFactory();
        try {
            indexWriter = factory.createWriter(indexName, false);

            SPConnector connector = new SPConnector(site, realm, null, null, userCode, passWord);
            connector.addParam("linksToResolve", linksToResolve);
            String firstDate = clsStaticData.getParamString(MOD_DATE_PARAM, "1970-01-01T00:00:00");
            Date date = null;
            try {
                if (!firstDate.equals("1970-01-01T00:00:00")) {
                    date = dateFormat.parse(firstDate);
                }
            }
            catch (ParseException e) {
                date = new Date(0);
            }
            
            int firstDoc = 0;
            while (true) {
                List<RepositoryDocument> docs = connector.getDocuments(library, date, null, 10, firstDoc);
                for (RepositoryDocument doc : docs) {
                    System.out.println("--> Indexing document : " + doc.getId());
                    // todo: add a FTIndex.CS_UID index field
                    org.apache.lucene.document.Document sisDoc = new org.apache.lucene.document.Document();
                    sisDoc.add(new StringField(FTPhysIndex.CS_TYPE, FTPhysIndex.DocType.sp.toString(), Field.Store.NO));
                    sisDoc.add(new StringField("cs_site", site, Field.Store.NO));
                    sisDoc.add(new StringField("cs_library", library, Field.Store.NO));
                    sisDoc.add(new StringField("cs_uid", doc.getId(), Field.Store.YES));
                    Set<Entry<String, String>> set = doc.getMetadata().entrySet();
                    Iterator<Entry<String, String>> it = set.iterator();
                    while (it.hasNext()) {
                        Entry<String, String> entry = it.next();
                        sisDoc.add(new TextField( entry.getKey(), entry.getValue(), Field.Store.YES));
                    }
                    
                    // process text
                    String text = doc.getText();
                    if (text != null) {
                        if (text.length() < 100) {
                            sisDoc.add(new StringField("cs_lang", "XX", Field.Store.YES));
                            sisDoc.add(new TextField("text", text, Field.Store.YES));
                        } else {
                            LangDetectorFactory ldf = nlpService.getLangDetectFact();
                            if (ldf != null) {
                                String lang = ldf.detect(text);
                                sisDoc.add(new StringField("cs_lang", lang, Field.Store.YES));
                                sisDoc.add(new TextField("text_" + lang, text, Field.Store.YES));
                                if (extractNamedEntities) {
                                    EntityExtractionFactory tf = nlpService.getExtractFact();
                                    if (tf != null) {
                                        List<Entity> ents = tf.extract(lang, doc.getText());
                                        if (!ents.isEmpty()) {
                                            for (Iterator<Entity> iterator = ents.iterator(); iterator.hasNext();) {
                                                Entity entity = iterator.next();
                                                entity.add2IndexDoc(sisDoc);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    indexWriter.addDocument(sisDoc);
                    indexed++;
                }
                if (docs.size() < 10) {
                    break;
                } else {
                    firstDoc += 10;
                }
            }
            indexWriter.close();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public Vector<ClsReturn> index(String indexName) {
        long startTime = System.currentTimeMillis();
        SAXBuilder builder = new SAXBuilder();
        try {
            spDoc = builder.build(clsStaticData.getContextPath() + "/apps/esci/conf/connector/sp.xml");
            Element root = spDoc.getRootElement();
            Element siteRoot = root.getChild("sites");
            List<Element> sites = siteRoot.getChildren();
            for (Element site : sites) {
                String siteURI = site.getChildText("uri");
                String realm = site.getChildText("realm");
                Element libRoot = site.getChild("libraries");
                if (libRoot != null) {
                    List<Element> libs = libRoot.getChildren("library");
                    for (Element lib : libs) {
                        if (indexName == null || lib.getChildTextTrim("indexName").equals(indexName)) {
                            indexLibrary(siteURI, realm, lib);
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
//        String lastDate = dateFormat.format(new Date());
//        clsStaticData.setParamString(MOD_DATE_PARAM, lastDate, false);
        long endTime = System.currentTimeMillis();
        String msg = indexed + " documents indexed in " + (endTime - startTime) + " ms";
        clsStaticData.tra.info(msg);
        Vector<ClsReturn> vector = new Vector<ClsReturn>();
        vector.add(new ClsReturn(ClsReturn.INFO_MESSAGE, msg));
        return vector;
    }
}
