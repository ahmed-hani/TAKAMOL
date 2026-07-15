package es.cls.ais.tiff;

import es.cls.ais.pdf.aisPdfReader;
import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager;
import es.cls.dcs.Converter;
import es.cls.dcs.dcsConvertResult;
import es.cls.dcs.dcsParams;
import es.cls.dcs.dcsService;
import es.cls.uri.ESURI;

public class officeFile extends pdfFile {

    public static MultipageFile getInstance(ESURI esuri, String luri, aisTiffMerger merger) {
        officeFile f = new officeFile();
        f.setOrigUri(esuri);
        f.setMerger(merger);
        f.setUri(luri);
        return f;
    }

    @Override
    public void setUri(String uri) {
        String newuri = convertOfficeFileToPDF(uri);
        pdf = new aisPdfReader(newuri);
        super.setUri(newuri);
    }
    
    private String  convertOfficeFileToPDF(String filePath) {
        String fileConverted = null;

        try {
            dcsService service = (dcsService) clsStaticData._serviceManager
            .getService(ServiceManager.serviceList.STR_DCS);
            dcsParams dcsparams = new dcsParams();
            dcsparams.setConnectString(service.getParamValue(
                    dcsParams.CSPARAM_DCS_CONNECT_OPENOFFICE, ""));
            dcsparams.setProcessor(service.getParamValue(dcsParams.CSPARAM_DCS_PROCESSOR,"AOffice"));

            dcsparams.setConverter(dcsParams.CMD_OFFICE2PDF);
            dcsparams.setLocation(filePath);
            // Convertion processing
            dcsConvertResult result = Converter.proccesConvert(dcsparams);
            if (result.getStatus() == 0) {
                // srcURI changed to the convertion folder
                fileConverted = result.getFilePath();
            }
        }
        catch (Exception e) {
            es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
        }
        return fileConverted;
    }



}
