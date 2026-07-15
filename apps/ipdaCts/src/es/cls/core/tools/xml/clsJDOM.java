/*
 * clsJDOM.java
 *
 * Created on 16 janvier 2003, 18:23
 */

package es.cls.core.tools.xml;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;

import org.jdom.CDATA;
import org.jdom.DocType;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;
import org.jdom.input.SAXBuilder;
import org.jdom.output.DOMOutputter;
import org.jdom.output.Format;
import org.jdom.output.XMLOutputter;

import es.cls.core.clsStaticData;
import es.cls.core.fs.FileUtil;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.XMLString;

/**
 * </br>
 * $Revision: 1.24 $
 * </br>
 * $Date: 2016/01/11 12:30:56 $
 */
public class clsJDOM {

    Document doc;

    /** Contructeur par défaut. */
    public clsJDOM() {
    }

    /**
     * Creates a new instance of clsJDOM
     * 
     * @param doc
     */
    public clsJDOM(Document doc) {
        this.doc = doc;
    }

    /**
     * Construit l'objet JDOM à partir d'une chaîne XML
     * 
     * @param strXML
     *            : Chaîne XML représentant le document
     */
    public clsJDOM(String strXML) {
        buildFromString(strXML, false);
    }

    public clsJDOM(String strXML, boolean bValidate) {
        buildFromString(strXML, bValidate);
    }

    public clsJDOM(XMLString xml) {
        buildFromString(xml.toString(), false);
    }

    public clsJDOM(XMLString xml, boolean bValidate) {
        buildFromString(xml.toString(), bValidate);
    }

    public clsJDOM(StringBuffer strXML) {
        buildFromString(strXML.toString(), false);
    }
    
    /**
     * merge files into document : create a new JDOM document based on files
     * all files must have the same structure
     * First file found in list will be used as reference: all content from first file will be
     * cloned into new JDOM document
     * EXAMPLE  : params.xml config file
     * 
     * @param files
     *            files to merge
     * @param rootTagName
     *            : name of root tag (From example : 'params')
     * @param dtdName
     *            optional : name of DTD to insert into document . Set null if not required
     * @param elementsTagName
     *            : name of children (or elements) tags to browse for each files (From example :
     *            'param')
     * @param subElementTagName
     *            : each elements has a sub child tag used in order to identify each elements(From example : 'PARAMSEQ')
     * @param keepDuplicatedElements
     *            : if false, merging won't insert elements, where sub-child tag name is not equals
     *            to mentioned sub child tag, into new JDOM document
     * @return JDOM document which represents new xml document
     */
    public static Document mergeXMLFiles(
                                         List<File> files,
                                         String rootTagName,
                                         String dtdName,
                                         String elementsTagName,
                                         String subElementTagName,
                                         boolean keepDuplicatedElements) {

        SAXBuilder builder = new SAXBuilder();
        Document masterDoc = null;

        try {
            
            // first file is used as reference. Must exist to process merging
            File masterFile = files.get(0);
            
            if (masterFile.exists()) {

                Element root = new Element(rootTagName);

                // firstly, set root and dtd features
                if (dtdName != null) {
                    DocType docType = new DocType(rootTagName, dtdName + ".dtd");
                    masterDoc = new Document(root, docType);
                    builder.setValidation(true);
                }
                else {
                    masterDoc = new Document(root);
                    builder.setValidation(false);
                }

                // remove file used as master
                files.remove(0);

                // copy elements from master file into document
                masterDoc.getRootElement().addContent(builder.build(masterFile).getRootElement().cloneContent());

                // browse files
                Document fileDoc;
                List<Element> fileElements;

                for (File file : files) {
                    
                    if (file.exists()) {

                        fileDoc = builder.build(file);
                        if (!keepDuplicatedElements) {

                            boolean hasFoundSearchedElement;
                            String searchedElementId;
                            Element fileElement;

                            Element masterDocElement;
                            List<Element> masterDocElements;

                            fileElements = fileDoc.getRootElement().getChildren(elementsTagName);

                            // browse each elements from file
                            for (int i = 0; i < fileElements.size(); i++) {
                                fileElement = fileElements.get(i);

                                masterDocElements = masterDoc.getRootElement().getChildren(elementsTagName);

                                hasFoundSearchedElement = false;
                                searchedElementId = fileElement.getChildText(subElementTagName);

                                // check if document as already element searched or not
                                for (int j = 0; j < masterDocElements.size(); j++) {
                                    masterDocElement = masterDocElements.get(j);
                                    
                                    if (masterDocElement.getChildText(subElementTagName).equalsIgnoreCase(searchedElementId)) {
                                        hasFoundSearchedElement = true;
                                        break;
                                    }
                                }
                                
                                
                                if (!hasFoundSearchedElement) {
                                    masterDoc.getRootElement().getChildren().add(fileElement.clone());
                                }
                            }
                        }
                        else {
                            masterDoc.getRootElement().addContent(fileDoc.getRootElement().cloneContent());
                        }

                    }
                    else {
                        clsStaticData.tra.error("XML merging error : file" + file.getName() + " does not found. Check next file");
                    }
                }
            }
            else {
                throw new Exception(
                        "XML merging error : The first file in array is used as reference and must exist !");
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return masterDoc;
    }

    public clsJDOM(InputStream ins, boolean bValidate) {
        SAXBuilder builder;

        builder = new SAXBuilder();
        try {
            if (bValidate) {
                builder.setValidation(true);
            }
            this.doc = builder.build(ins);
        }
        catch (JDOMException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
        }
        catch (IOException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
        }
    }
    

    public clsJDOM(FileUtil file) throws ESException, Exception {
        String strXml;

        strXml = file.getContent();
        buildFromString(strXml, false);
    }

    public clsJDOM(File file) throws Exception {
        this(false, file);
    }

    public clsJDOM(boolean bThrowJDOMException, File file) throws Exception {
        SAXBuilder builder;

        builder = new SAXBuilder();
        try {
            this.doc = builder.build(file);
        }
        catch (JDOMException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
            if (bThrowJDOMException) {
                throw e;
            }
        }
    }

    public clsJDOM(File file, boolean bValidate) throws Exception {
        this(file, bValidate, false);
    }

    public clsJDOM(File file, boolean bValidate, boolean bThrow) throws Exception {
        SAXBuilder builder;

        builder = new SAXBuilder();
        try {
            if (bValidate) {
                builder.setValidation(true);
            }
            this.doc = builder.build(file);
        }
        catch (JDOMException e) {
            if (bThrow) {
                throw e;
            }
            else {
                es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
            }
        }
    }

    public Element[] getAllLeaves() {
        Vector<Element> vtLeaves = new Vector<Element>();

        Element root = doc.getRootElement();

        getLeaves(root, vtLeaves);

        return vtLeaves.toArray(new Element[vtLeaves.size()]);
    }

    private void getLeaves(Element elt, Vector<Element> vtLeaves) {
        if (!(elt.getChildren().size() > 0)) {
            vtLeaves.add(elt);
        }
        else {
            List<Element> l = elt.getChildren();
            for (int i = 0; i < l.size(); i++) {
                Element eltc = l.get(i);
                getLeaves(eltc, vtLeaves);
            }
        }
    }

    private void buildFromString(String strXML, boolean bValidate) {
        SAXBuilder builder;

        builder = new SAXBuilder();
        try {
            if (bValidate) {
                builder.setValidation(true);
            }
            this.doc = builder.build(new StringReader(strXML));
        }
        catch (JDOMException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
        }
        catch (IOException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
        }
    }

    public Document getDocument() {
        return doc;
    }

    public Element getRootElement() {
        return doc.getRootElement();
    }

    public clsJDOM(Element node) {
        doc = new Document((Element) node.detach());
    }

    public static XMLOutputter getXMLOutPutter(String indent, boolean newlines, String encoding) {
        XMLOutputter out;
        Format format;

        format = Format.getPrettyFormat();
        format.setEncoding(encoding);
        format.setIndent(indent);
        if (newlines) {
            format.setLineSeparator("\n");
        }

        out = new XMLOutputter(format);

        return out;
    }

    public static XMLOutputter getXMLOutPutter() {
        return new XMLOutputter();
    }

    public static XMLOutputter getXMLOutPutter(String indent, boolean newlines) {
        return getXMLOutPutter(indent,
                               newlines,
                               clsStaticData.getParamString("Def_Encoding", "UTF-8"));
    }

    public Element getElement(String[] aURI, Element eltStart) {
        Element eltCurr;
        Element eltToReturn;

        eltToReturn = null;
        eltCurr = eltStart;

        for (int i = 0; i < aURI.length && eltCurr != null; i++) {
            eltCurr = eltCurr.getChild(aURI[i]);
        }

        // Au cas ou on ne serait pas rentre dans le while et que la premiere initialisation de
        // eltCurr soit prise en compte
        if (eltCurr == null) {
            eltToReturn = null;
        }
        else {
            eltToReturn = eltCurr;
        }
        return eltToReturn;
    }

    public Element getElement(String[] aURI) {
        return getElement(aURI, doc.getRootElement());
    }

    /*
    * Le separateur est le slash
    * 
    * 
    * 
    */
    public Element getElement(String strURIDes, Element eltStart) {
        String[] aURI;
        StringTokenizer tkURIDes;
        int i;

        tkURIDes = new StringTokenizer(strURIDes, "/");
        i = 0;
        aURI = new String[tkURIDes.countTokens()];
        while (tkURIDes.hasMoreElements()) {
            aURI[i] = tkURIDes.nextToken();
            i++;
        }

        return getElement(aURI, eltStart);
    }

    /*
    * "Actions/readable" recuperera neoud Actions->readable
    */
    public Element getElement(String strURIDes) {
        return getElement(strURIDes, doc.getRootElement());
    }

    public String toStringNewLine(boolean newline) {
        String xml;

        try {
            org.jdom.output.XMLOutputter outerDOM;
            StringWriter output;

            outerDOM = clsJDOM.getXMLOutPutter();
            // Since jdom 1.0 the returned Format of getFormat() is a clone of the
            // internal format, so it needs to be set after modified
            Format format = outerDOM.getFormat();
            if (newline) {
                format.setIndent("");
                format.setLineSeparator("\n");
            }
            else {
                format.setLineSeparator("");
            }
            // Set the modified clone as the new current format
            outerDOM.setFormat(format);

            output = new StringWriter();
            outerDOM.output(doc, output);
            xml = output.toString();
        }
        catch (IOException e) {
            es.cls.core.clsStaticData.tra.error( e.getMessage(), e);
            return e.toString();
        }
        return xml;
    }

    public String toString() {
        return toStringNewLine(false);
    }

    private static SimpleDateFormat getSimpleDateFormat() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    private static String sDateToString(Date date) {
        return (date == null) ? "" : getSimpleDateFormat().format(date);
    }

    public static Date getElementDate(org.jdom.Element elt) throws ParseException {
        return getSimpleDateFormat().parse(elt.getTextTrim());
    }

    public static org.jdom.Element addContent(org.jdom.Element parent, String tagname) {
        return addContent(parent, tagname, (org.jdom.Element) null);
    }

    public static org.jdom.Element addContent(
                                              org.jdom.Element parent,
                                              String tagname,
                                              Date tagvalue) {
        return addContent(parent, tagname, sDateToString(tagvalue));
    }

    public static org.jdom.Element addContent(
                                              org.jdom.Element parent,
                                              String tagname,
                                              boolean tagvalue) {
        return addContent(parent, tagname, String.valueOf(tagvalue));
    }

    public static org.jdom.Element addContent(
                                              org.jdom.Element parent,
                                              String tagname,
                                              long tagvalue) {
        return addContent(parent, tagname, String.valueOf(tagvalue));
    }

    public static org.jdom.Element addContent(
                                              org.jdom.Element parent,
                                              String tagname,
                                              int tagvalue) {
        return addContent(parent, tagname, String.valueOf(tagvalue));
    }

    public static org.jdom.Element addReplace(
                                              org.jdom.Element parent,
                                              String tagname,
                                              Object tagvalue) {
        org.jdom.Element node = parent.getChild(tagname);
        if (node != null) {
            setValue(node, tagvalue);
        }
        else {
            node = addContent(parent, tagname, tagvalue);
        }
        return node;
    }

    public static org.jdom.Element addContent(
                                              org.jdom.Element parent,
                                              String tagname,
                                              Object tagvalue) {
        org.jdom.Element node = new org.jdom.Element(tagname);
        setValue(node, tagvalue);
        return addContent(parent, node);
    }

    public static org.jdom.Element addContent(org.jdom.Element parent, org.jdom.Element node) {
        if (node != null && parent != null) {
            parent.addContent(node);
        }
        return node;
    }

    public static org.jdom.Element setValue(org.jdom.Element node, Object tagvalue) {
        if (node != null && tagvalue != null) {
            if (tagvalue instanceof CDATA) {
                node.addContent((CDATA) tagvalue);
            }
            else {
                node.setText(tagvalue.toString());
            }
        }
        return node;
    }

    public static void sortChildren(org.jdom.Element parent, Comparator<org.jdom.Element> cmp) {
        // In JDOM 2, there is a method Element.sortContent().
        // For JDOM 1, because one node has 2 parents during sort,
        // one have to remove children before sort and add them back after.
        List<org.jdom.Element> list = parent.removeContent();
        Collections.sort(list, cmp);
        parent.addContent(list);
    }

    public static void sortChildrenInt(org.jdom.Element parent, String sorttag) {
        sortChildren(parent, new CmpInt(sorttag));
    }

    public static class CmpInt implements Comparator<org.jdom.Element> {
        String sortTag;

        CmpInt(String sorttag) {
            sortTag = sorttag;
        }

        public int compare(org.jdom.Element eg1, org.jdom.Element eg2) {

            int v1 = Integer.parseInt(eg1.getChildTextTrim(sortTag));
            int v2 = Integer.parseInt(eg2.getChildTextTrim(sortTag));
            return (v1 == v2) ? 0 : (v1 > v2) ? 1 : -1;
        }
    }

    public void replaceESBasicVariablesInLeavesText() {
        if (doc != null) {
            Element[] elts = getAllLeaves();
            for (int i = 0; i < elts.length; i++) {
                String text = elts[i].getText();
                if ((text != null) && (text.length() > 0)) {
                    try {
                        String text2 = MiscTool.replaceESBasicVariables(text);
                        if (!text2.equals(text)) {
                            elts[i].setText(text2);
                        }
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error(e.getMessage(),e);
                    }
                }
            }
        }
    }

    /**
     * Renvoie un objet de traitement d'erreur.
     * 
     * @param pBuilder
     *            Objet builder
     * @param psId
     *            Identificateur
     * @return Objet de traitement d'erreur
     */
    public ESErrorHandler newESErrorHandler(org.jdom.input.SAXBuilder pBuilder, String psId) {
        return new ESErrorHandler(pBuilder, psId);
    }

    /** */
    protected class ESErrorHandler implements org.xml.sax.ErrorHandler {

        protected org.jdom.input.SAXBuilder msabi     = null;

        protected String                    msFeature = "http://apache.org/xml/features/continue-after-fatal-error";

        protected String                    msPrefix  = "An invalid XML character";

        protected String                    msId      = null;

        /** */
        public ESErrorHandler() {
        }

        /* */
        public ESErrorHandler(org.jdom.input.SAXBuilder pSabi, String pSId) {
            msId = pSId;
            msabi = pSabi;
            msabi.setFeature(msFeature, true);
        }

        /* */
        public void warning(org.xml.sax.SAXParseException ex) {
            clsStaticData.tra.error("(W) Warning while parsing " + msId + " - '" + ex.getMessage() + "'",ex);
        }

        /* */
        public void error(org.xml.sax.SAXParseException ex) {
            clsStaticData.tra.error("(E) Error while parsing " + msId + " - '" + ex.getMessage() + "'",ex);
        }

        /* */
        public void fatalError(
                               org.xml.sax.SAXParseException ex)
                                                                 throws org.xml.sax.SAXParseException {
            String sMsg = ex.getMessage();
            if (sMsg.startsWith(msPrefix)) {
                clsStaticData.tra.error("(E) Continue after fatal error occurred while parsing " + msId + " - '" + sMsg + "'",ex);
            }
            else {
                clsStaticData.tra.error("(E) Stop on fatal error occurred while parsing " + msId + " - '" + sMsg + "'",ex);
                throw ex; // m_sabi.setFeature(m_sFeature, false);
            }
        }
    }// class

    public static void main(String[] args) throws IOException {
        clsJDOM jd = new clsJDOM(
                MiscTool.getFileContent("D:/DEV/workspace/HEAD/apps/sae/conf/DOCRouterMapping.xml"));
        Element[] elts = jd.getAllLeaves();
        for (int i = 0; i < elts.length; i++) {
            System.out.println(elts[i].getName() + " : " + elts[i].getText());
            elts[i].setText("###" + elts[i].getText());
            System.out.println(elts[i].getName() + " : " + elts[i].getText());
        }

    }

    public org.w3c.dom.Document getDOMDocument() throws JDOMException {
        DOMOutputter outputter = new DOMOutputter();
        return outputter.output(doc);
    }
}
