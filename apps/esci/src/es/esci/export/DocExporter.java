/*
 * Created on 1 avr. 2012
 */
package es.esci.export;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.request.QueryRequest;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.util.NamedList;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.XMLOutputter;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.dynapi.annot.Description;
import es.cls.dynapi.annot.Module;
import es.cls.dynapi.annot.ModuleObject;
import es.cls.dynapi.annot.Required;
import es.cls.sis.FTPhysIndex;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
import es.cls.uri.URISolver;
import es.esci.tools.SolrClientFactory;
import es.esci.tools.SolrClientFactory.ROLES;
import es.srv.core.stdservlet.GetPart;

@Module(name = "esca", title = "Content Analytics")
@ModuleObject(name = "escaExport", desc = "ES-CA Export", module = "esca")
@Path("/esca")
public class DocExporter {
    private String           rootPath;

    private int              maxRows;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HHmmss");


    public DocExporter() {
        rootPath = clsStaticData.getParamString("esci.export.rootPath", "/tmp/esca/export");
        String maxRowsString = clsStaticData.getParamString("esci.export.docExport.maxRows", "1000");
        maxRows = Integer.parseInt(maxRowsString);
    }

    @GET
    @Path("export")
    @Produces(MediaType.TEXT_PLAIN)
    // @Consumes("application/x-www-form-urlencoded")
    @Description("Export a selection of documents")
    public String exportByGet(
                            @Required @Description("Index Name") @QueryParam("indexName") String indexName,
                            @Required @Description("Identifiers") @QueryParam("ids") String idsParam,
                            @Description("Supported URIs") @QueryParam("uris") String uriCodes) throws Exception {
        return export(indexName, idsParam, uriCodes);
    }

    @POST
    @Path("export")
    @Produces(MediaType.TEXT_PLAIN)
    @Consumes("application/x-www-form-urlencoded")
    @Description("Export a selection of documents")
    public String exportByPost(
                             @Required @Description("Index Name") @FormParam("indexName") String indexName,
                             @Required @Description("Identifiers") @FormParam("ids") String idsParam,
                             @Description("Supported URIs") @FormParam("uris") String uriCodes) throws Exception {
        return export(indexName, idsParam, uriCodes);
    }

    private String export(String indexName, String idsParam, String uriCodes) throws Exception {
        List<String> uriList = new ArrayList<String>();
        if (uriCodes != null) {
            String[] codes = uriCodes.split(",");
            for (String code : codes) {
                uriList.add(code);
            }
        }

        if (indexName == null || idsParam == null) {
            throw new Exception("Both [indexName] and [ids] parameters are mandatory");
        }

        String userCode = CurrentESSession.getUserCode();
        String date = dateFormat.format(new Date());
        String dirPath = rootPath + "/" + userCode + "/" + date;
        File dir = new File(dirPath);
        if (!dir.mkdirs()) {
            throw new Exception("Unable to create directory : " + dirPath);
        }
        String q = FTPhysIndex.CS_UID + ":(" + idsParam.replaceAll(",", " OR ") + ")";
        SolrQuery query = new SolrQuery(q).setRows(maxRows);

        int ctr = 0;
        Document document = new Document();
        Element root = new Element("EXPORT");
        document.setRootElement(root);
        SolrClient client = SolrClientFactory.getClient();
        try {
            QueryRequest request = new QueryRequest(query);
            SolrClientFactory.setBasicAuthCredentials(request, ROLES.ReadOnly);
            NamedList<?> nl = client.request(request, indexName);
            SolrDocumentList docs = (SolrDocumentList) nl.get("response");
            for (SolrDocument doc : docs) {
                Element itemElt = new Element("doc");
                root.addContent(itemElt);
                ctr++;
                itemElt.setAttribute("docNum", String.valueOf(ctr));
                Collection<String> fieldNames = doc.getFieldNames();
                for (String fieldName : fieldNames) {
                    if (!fieldName.startsWith("cs_") && !fieldName.startsWith("_")) {
                        Object obj = doc.getFieldValue(fieldName);
                        Element field = getFieldElt(fieldName, obj, dir, uriList, ctr);
                        itemElt.addContent(field);
                    }
                }
            }
        }
        catch (SolrServerException e) {
            e.printStackTrace();
        } finally {
            client.close();
        }
        XMLOutputter outputter = clsJDOM.getXMLOutPutter("  ", true, "utf-8");
        File expFile = new File(dirPath + "/export.xml");
        outputter.output(document, new FileOutputStream(expFile));
        
        String zipPath = date + ".zip";
        File zipFile = new File(rootPath + "/" + userCode, zipPath);
        MiscTool.zipFolderto(dir, zipFile);
        return GetPart.getTempUrl(zipFile);
    }

    private Element getFieldElt(String fieldName, Object obj, File dir, List<String> uriList, int ctr) throws ESURIException, IOException {
        Element field = new Element(fieldName);
            if (obj instanceof ArrayList) {
            List<Object> list = (ArrayList<Object>) obj;
            for (Object val : list) {
                Element valElt = new Element("value");
                valElt.setText(val.toString());
                field.addContent(valElt);
                if (isURI(val.toString(), uriList)) {
                    valElt.setAttribute("esuri", "true");
                    putFile(val.toString(), dir, ctr, valElt);
                }
            }
        }
        else {
            field.setText(obj.toString());
            if (isURI(obj.toString(), uriList)) {
                field.setAttribute("esuri", "true");
                putFile(obj.toString(), dir, ctr, field);
            }
        }
        return field;
    }

    private boolean isURI(String value, List<String> uriList) {
        boolean resp = false;
        int p = value.indexOf("://");
        if (p > -1) {
            String code = value.substring(0, p);
            if (uriList.contains(code)) {
                resp = true;
            }
        }
        return resp;
    }
    
    private void putFile(String uri, File dir, int ctr, Element elt) throws ESURIException, IOException {
        String subdirName = StringUtils.leftPad(String.valueOf(ctr), 4, '0');
        ESURI esuri = URISolver.resolve(uri);
//        String content = esuri.getContent();
        File file = esuri.getFileObject();
        File subdir = new File(dir, subdirName);
        subdir.mkdirs();
        FileUtils.copyFileToDirectory(file, subdir, true);
        elt.setAttribute("path", subdirName + "/" + file.getName());
//        FileUtils.writeStringToFile(file, content, "utf-8");
    }

}
