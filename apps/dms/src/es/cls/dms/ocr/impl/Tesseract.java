/**
 * 
 */
package es.cls.dms.ocr.impl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.poi.util.IOUtils;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.ocr.IOcr;
import es.cls.core.ocr.IOcr.OcrLang;
import es.cls.core.tools.ESException;
import es.cls.pool.TmpFile;
import es.cls.services.IHMService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.FILE;

/**
 * <br/>$Revision: 1.3.2.1 $
 * <br/>$Date: 2016/02/24 09:32:00 $
 */
public class Tesseract implements IOcr {
    private static String[] _possibleExtensions = { "gif", "png", "jpg", "jpeg", "tiff", "tif" };

    /* (non-Javadoc)
     * @see es.cls.core.ocr.IOcr#Ocr(es.cls.uri.ESURI, es.cls.core.ocr.IOcr.OcrLang)
     */
    public ESURI ocr(ESURI uri, OcrLang lang) throws Exception {
        String strlang = "";
        if (lang != null) {
            switch (lang) {
            case AR:
                strlang = "ara";
                break;
            case EN:
                strlang = "eng";
                break;
            case FR:
                strlang = "fra";
                break;
            case AUTO:
                strlang = "test_osd  -psm 0";
            }
            if (!strlang.equals("test_osd  -psm 0")) {
                strlang = strlang.length() > 0 ? " -l " + strlang : "";
            }
        }
        String strOcr = IHMService.getInstance().getParamValue("OCRParam", "");
        Element eltOcr = ESATools.xmlStringToJDOM(strOcr, true);
        Element elArgs = eltOcr.getChild("args");
        List<Element> arg = elArgs.getChildren("arg");
        TmpFile tmp = null;
        String cmd = null;
        for (Element elt : arg) {
            String argname = elt.getAttributeValue("name");
            if(argname.equalsIgnoreCase("installpath")){
                String ocrExe = elt.getText();
                File fileocrExe = new File(ocrExe);
                if (!fileocrExe.exists()) {
                    throw new ESException("path does not exists for OCR EXE: " + ocrExe, null);
                }
                tmp = TmpFile.createNew("out", "", false);
                cmd = ocrExe + " -c segment_nonalphabetic_script=1 " + " \"" + uri.getFileObject().getPath() + "\" \"" + tmp.getFileObject().getPath() + "\" " + strlang;
            }
        }
        String ret = execCmd(cmd);
        if (ret != null) {
            throw new Exception(
                    "TESSARACT return error code= " + ret + " for file " + uri.getFileObject().getPath());
        }
        return URISolver.resolve(FILE.toURI(tmp.getFileObject().getPath() + ".txt"));
    }

    private String execCmd(String cmd) throws IOException, InterruptedException {
        clsStaticData.tra.debug("calling ocr with following command:" + cmd);
        Runtime rt = Runtime.getRuntime();
        Process child = rt.exec(cmd);
        child.waitFor();
        clsStaticData.tra.debug("OCR completed with exit value=" + child.exitValue());
        String ret = null;
        if(child.exitValue()!=0){
            InputStream errorStream = child.getErrorStream();
            if (errorStream != null){
                byte[] errorString = IOUtils.toByteArray(errorStream);
                ret = new String(errorString);
            }
        }
        return ret;
    }

    /* (non-Javadoc)
     * @see es.cls.core.ocr.IOcr#canDoOcr(es.cls.uri.ESURI)
     */
    public boolean canDoOcr(ESURI uri) throws Exception {
        boolean bret = false;

        String file = uri.getFileObject().getPath();
        int idxp = file.lastIndexOf(".");
        String extension = file.substring(idxp + 1);

        for (String ext : _possibleExtensions) {
            bret = ext.equalsIgnoreCase(extension);
            if (bret) {
                break;
            }
        }

        return bret;
    }
}