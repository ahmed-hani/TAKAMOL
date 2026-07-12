package ects.pdfjs.annotations;

import java.io.FileInputStream;
import java.io.FileNotFoundException;

import com.aspose.cad.Color;
import com.aspose.cad.imageoptions.CadRasterizationOptions;
import com.aspose.cad.imageoptions.PdfOptions;

import es.cls.core.clsStaticData;
import es.cls.services.CTSCService;

public class AutoCadFilesConversion {

	private static void initLicence() throws FileNotFoundException {
		String rootDirectoryUrl = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
    	// Create a stream object containing the license file
    	FileInputStream fstream = new FileInputStream(rootDirectoryUrl+"WEB-INF/" + "Aspose.Total.Product.Family.lic");
    	com.aspose.cad.License licenceCad=new com.aspose.cad.License();
    	licenceCad.setLicense(fstream);
	}
	
	public static String dwgToPdf(String srcFile) throws FileNotFoundException {
		
		initLicence();
		 com.aspose.cad.Image objImage = com.aspose.cad.Image.load(srcFile);
		
                // Create an instance of CadRasterizationOptions and set its various properties
		CadRasterizationOptions rasterizationOptions = new CadRasterizationOptions();
                rasterizationOptions.setBackgroundColor(Color.getWhite());
                rasterizationOptions.setPageWidth(1600);
                rasterizationOptions.setPageHeight(1600);

                // Create an instance of PdfOptions
                PdfOptions pdfOptions = new PdfOptions();
                // Set the VectorRasterizationOptions property
                pdfOptions.setVectorRasterizationOptions(rasterizationOptions);

                // Export the DWG to PDF
                objImage.save(srcFile.replace(".dwg", ".pdf"), pdfOptions);
                //ExEnd:ConvertDWGFileToPDF
                
                return srcFile.replace(".dwg", ".pdf");
	}

	public static String dwfToPdf(String srcFile) throws FileNotFoundException {
		initLicence();
		com.aspose.cad.Image image = com.aspose.cad.Image.load(srcFile);

     	CadRasterizationOptions rasterizationOptions = new CadRasterizationOptions();
        rasterizationOptions.setBackgroundColor(Color.getWhite());
        rasterizationOptions.setPageWidth(1600);
        rasterizationOptions.setPageHeight(1600);

        PdfOptions pdfOptions = new PdfOptions();
        pdfOptions.setVectorRasterizationOptions(rasterizationOptions);

        image.save(srcFile.replace(".dwf", ".pdf"), pdfOptions);

     return srcFile.replace(".dwf", ".pdf");
	}

}
