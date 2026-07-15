package es.ux.stamp;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Hashtable;

import javax.imageio.ImageIO;

import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;

public class GenerateDocumentBarcode {
	
	public String process(ESDocAPI doc,HashMap map) 
	{
		TmpFile tmpfile = null;
		String docUrl= "";
		try
		{
			docUrl= doc.getURI();
			
			String nbPages = "0";
			if(map.get("ATTACHMENT_DESCRIPTION")!= null && !"".equals(map.get("ATTACHMENT_DESCRIPTION")))
			{
				nbPages = (String) map.get("ATTACHMENT_DESCRIPTION");
			}
			
			tmpfile = TmpFile.createNew(doc.getDocName(), ".pdf", true);
			String l1 = clsStaticData.transKeyWord("Page Count", "AR")    + ": " + nbPages;
			String l2 = clsStaticData.transKeyWord("Date", "AR") + ": "   + map.get("CREATION_DATE_HIJRI");
			String l3 = clsStaticData.transKeyWord("ReferenceNumber", "AR") + ": " + map.get("REFERENCE_NUMBER");
			String valueS = l1 + " " + l2 + " " + l3;
			TmpFile barcodeImageFile = TmpFile.createNew(doc.getDocName(),".gif", true);
			generateBarcodeImage(barcodeImageFile.getFileObject(), 350, 50,valueS);
			tmpfile = addBarcodeImageToPDF(tmpfile, doc.getFile(), barcodeImageFile,valueS);
			
	        ESDocParams docParamsNew = new ESDocParams(tmpfile.getFileObject().getAbsolutePath());
	        docParamsNew.setUser(CurrentESSession.getUserCode());
	        docParamsNew.setDocName(doc.getDocName());        
	        Hashtable<String, String> metadata = new Hashtable<String, String>();
	        metadata.put("BARCODE_ADDED", "true");
	        docParamsNew.setMetadata(metadata);
	        doc.lock();
	        doc.addRevision(docParamsNew);
	        doc.unlock();
	        docUrl = doc.getURI();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally 
		{
			if(tmpfile!=null)
				tmpfile.delete();
		}
		return docUrl;
	}

	public File getDocWithBarcode(ESDocAPI doc,HashMap map) 
	{
		File tmpFileWithBarcode = null;
		TmpFile tmpfile = null;
		try
		{
			String nbPages = "0";
			if(map.get("ATTACHMENT_DESCRIPTION")!= null && !"".equals(map.get("ATTACHMENT_DESCRIPTION")))
			{
				nbPages = (String) map.get("ATTACHMENT_DESCRIPTION");
			}
			
			tmpfile = TmpFile.createNew(doc.getDocName(), ".pdf", true);
			String l1 = clsStaticData.transKeyWord("Page Count", "AR")    + ": " + nbPages;
			String l2 = clsStaticData.transKeyWord("Date", "AR") + ": "   + map.get("CREATION_DATE_HIJRI");
			String l3 = clsStaticData.transKeyWord("ReferenceNumber", "AR") + ": " + map.get("REFERENCE_NUMBER");
			String valueS = l1 + " " + l2 + " " + l3;
			TmpFile barcodeImageFile = TmpFile.createNew(doc.getDocName(),".gif", true);
			generateBarcodeImage(barcodeImageFile.getFileObject(), 350, 50,valueS);
			tmpfile = addBarcodeImageToPDF(tmpfile, doc.getFile(), barcodeImageFile,valueS);
			
			tmpFileWithBarcode = tmpfile.getFileObject();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return tmpFileWithBarcode;
	}
	
	public TmpFile addBarcodeImageToPDF(TmpFile newPdfFile, File pdfFile, TmpFile barcodeImgFile,String barcodeStr) throws IOException {

		PdfReader reader = null;
		PdfStamper stamp = null;
		Rectangle rect = null;
		try {
			reader = new PdfReader(pdfFile.getAbsolutePath());
			int n = reader.getNumberOfPages();
			stamp = new PdfStamper(reader, new FileOutputStream(newPdfFile.getFileObject()));
			PdfContentByte over;
			Image img = Image.getInstance(barcodeImgFile.getPathName());

			int i = 0;
			String imagePosition = "TC";
			while (i < n) {
				i++;
				float x = 0f, y = 0f;
				over = stamp.getOverContent(i);
				if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
					img.scaleToFit(reader.getPageSize(i).getWidth(), img
							.getScaledHeight());
					// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
				}
				if ("TL".equals(imagePosition)) {
					y = reader.getPageSize(i).getHeight()
							- img.getScaledHeight();
				} else if ("TC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2)
							- (img.getScaledWidth() / 2);
					y = reader.getPageSize(i).getHeight()
							- img.getScaledHeight();
				} else if ("TR".equals(imagePosition)) {
					x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
					y = reader.getPageSize(i).getHeight()
							- img.getScaledHeight();
				} else if ("ML".equals(imagePosition)) {
					y = (reader.getPageSize(i).getHeight() / 2)
							- (img.getScaledHeight() / 2);
				} else if ("MC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2)
							- (img.getScaledWidth() / 2);
					y = (reader.getPageSize(i).getHeight() / 2)
							- (img.getScaledHeight() / 2);
				} else if ("MR".equals(imagePosition)) {
					x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
					y = (reader.getPageSize(i).getHeight() / 2)
							- (img.getScaledHeight() / 2);
				} else if ("BL".equals(imagePosition)) {
					y = img.getScaledHeight();
				} else if ("BC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2)
							- (img.getScaledWidth() / 2);
					y = img.getScaledHeight();
				} else if ("BR".equals(imagePosition)) {
					x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
					y = img.getScaledHeight();
				}
				img.setAbsolutePosition(x, y);
				over.addImage(img);
			}
			stamp.close();
			reader.close();
			reader = null;
			stamp = null;

		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
		return newPdfFile;
	}
	
	public void generateBarcodeImage(File barcodeImageFile, int imgWidth, int imgHeight, String barcodeStr)
			throws IOException {

		int barWidth = imgWidth, barHeight = 20;
		BufferedImage biBarcode = new BufferedImage(500, 20,BufferedImage.TYPE_INT_RGB);
		Graphics2D g2dBarcode = biBarcode.createGraphics();
		FontMetrics fm = g2dBarcode.getFontMetrics();
		int fontHeight = fm.getHeight();

		BufferedImage scaledImage = null;
		scaledImage = new BufferedImage(barWidth, barHeight/* + (fm.getHeight() * 2) + 5*/, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2d = scaledImage.createGraphics();
		g2d.setBackground(Color.white);
		g2d.fillRect(0, 0, scaledImage.getWidth(), scaledImage.getHeight());
		g2d.setColor(Color.black);

		g2d.drawImage(biBarcode, 0, (fm.getHeight() * 3) + 5, null);

		g2d.drawString(barcodeStr, scaledImage.getWidth() - fm.stringWidth(barcodeStr) - 30, fontHeight * 1);
		g2d.dispose();

		if (scaledImage != null) {
			ImageIO.write(scaledImage, "gif", barcodeImageFile);
		}
	}

		
}
