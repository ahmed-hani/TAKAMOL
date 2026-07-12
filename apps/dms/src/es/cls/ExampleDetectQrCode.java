package es.cls;

import java.awt.image.BufferedImage;
import java.util.Date;
import java.util.List;

import boofcv.abst.fiducial.QrCodeDetector;
import boofcv.alg.fiducial.qrcode.QrCode;
import boofcv.alg.fiducial.qrcode.QrCodeEncoder;
import boofcv.alg.fiducial.qrcode.QrCodeGeneratorImage;
import boofcv.factory.fiducial.ConfigQrCode;
import boofcv.factory.fiducial.FactoryFiducial;
import boofcv.io.UtilIO;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.io.image.UtilImageIO;
import boofcv.struct.image.GrayU8;

public class ExampleDetectQrCode {
	public static void main( String[] args ) {
		String imagePath = UtilIO.pathExample("D:\\workspaces\\BISHA-Workspace\\BISHA\\apps\\dms\\files\\TIFFScan\\SplitTemp\\_tmp_cf5ffb89-f66a-e1dd-9c27-19250f245eec\\PNGImages");
		List<String> images = UtilIO.listByPrefix(imagePath, null, ".jpg");
		
		BufferedImage input = null;
		GrayU8 gray = null;
		ConfigQrCode config = new ConfigQrCode();
		QrCodeDetector<GrayU8> detector = null;
		List<QrCode> detections = null;
		int count = 0;
		
		System.out.println("images.size() == "+images.size());
		System.out.println("start = "+new Date());
		
		for (int i = 0; i < images.size(); i++) {
			input = UtilImageIO.loadImage(UtilIO.pathExample(images.get(i)));
//			input = UtilImageIO.loadImageNotNull(UtilIO.pathExample(images.get(i)));
			gray = ConvertBufferedImage.convertFrom(input, (GrayU8)null);
			
			detector = FactoryFiducial.qrcode(config, GrayU8.class);
			detector.process(gray);
			detections = detector.getDetections();
			
			for (QrCode qr : detections) {
				if(qr.message.equals("intaliodms")) {
					count++;
				}
			}
		}
		System.out.println("end = "+new Date()+"====="+count);
//		generateQRCode("intaliodms");
	}
	
	public void generateQRCode(String valueStr){
		// Uses a flow pattern to specify the QR Code. You can control all aspects of the QR
		// like specifying the version, mask, and message types or let it select all of that for you.
		QrCode qr = new QrCodeEncoder().setError(QrCode.ErrorLevel.M).addAutomatic(valueStr).fixate();
		// NOTE: The final function you call must be fixate(), that's how it knows it's done

		// QrCodeGenerator is the base class with all the logic and the children tell it how to
		// write in a specific format. QrCodeGeneratorImage is included with BoofCV and is used
		// to create images
		QrCodeGeneratorImage render = new QrCodeGeneratorImage(/* pixel per module */ 20);
		render.render(qr);
		// Convert it to a BufferedImage for display purposes
		BufferedImage image = ConvertBufferedImage.convertTo(render.getGray(), null);
		// You can also save it to disk by uncommenting the line below
		UtilImageIO.saveImage(image, "D:\\workspaces\\BISHA-Workspace\\BISHA\\apps\\dms\\files\\TIFFScan\\SplitTemp\\_tmp_cf5ffb89-f66a-e1dd-9c27-19250f245eec\\PNGImages\\qrcode.jpg");
		System.out.println("done D:\\workspaces\\BISHA-Workspace\\BISHA\\apps\\dms\\files\\TIFFScan\\SplitTemp\\_tmp_cf5ffb89-f66a-e1dd-9c27-19250f245eec\\PNGImages\\qrcode.jpg");
		// Display the image
//		ShowImages.showWindow(image, "Rendered QR Code", true);
	}
}
