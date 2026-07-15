package ects.pdfjs.annotations;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Hashtable;
import com.java4less.rbarcode.BarCode;
import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;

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

	public String process(HashMap map,String urll,String filePath,String newFilename) 
	{
		TmpFile tmpfile = null;
		String docUrl= "";
		
		try
		{
			docUrl= urll;//doc.getURI();
			File dsds=new File(docUrl);
			//String nbPages = "*";
			//if(map.get("ATTACHMENT_DESCRIPTION")!= null && !"".equals(map.get("ATTACHMENT_DESCRIPTION")))
			//{
			//	nbPages = (String) map.get("ATTACHMENT_DESCRIPTION");
			//}
			
			String dateHij = map.get("TRANSFER_DATE_HIJRI")+"";
			/*dateHij=dateHij.replace('-','/');
			String day = dateHij.substring(0, dateHij.indexOf("/"));
			if(day.length() == 1)
				day = "0"+ day;
						
			String month = dateHij.substring(dateHij.indexOf("/")+1, dateHij.lastIndexOf("/"));
			if(month.length() == 1)
				month = "0"+ month;*/
			
			tmpfile = TmpFile.createNew("barcodesasasasas", ".pdf", true);
		//	String l1 = clsStaticData.transKeyWord("PageCountTemp", "AR")    + ": " + replaceCharacters(nbPages);
//			String l2 = clsStaticData.transKeyWord("DateTemp", "AR") + ": "   + replaceCharacters(day +"/"+ month +"/"+ dateHij.substring(dateHij.lastIndexOf("/")+1));
			String l2 = clsStaticData.transKeyWord("TRANSFER_DATE", "AR") + ": "   + replaceCharacters(dateHij);
			String l3 = clsStaticData.transKeyWord("ReferenceNumber", "AR") + ": " + replaceCharacters(map.get("REFERENCE_NUMBER")+"");//PageTemp
			String valueS = l3 + " " + l2 ;
			String barcodeVar =  map.get("REFERENCE_NUMBER")+"";//map.get("BARCODE")+"";
			
		//	TmpFile barcodeImageFile = TmpFile.createNew("barcodesasasasas",".gif", true);
		//	generateBarcodeImage(barcodeImageFile.getFileObject(), 350, 50,valueS,barcodeVar);
			addBarcodeImageToPDF(filePath+"/"+newFilename, dsds,valueS,barcodeVar);
			
	      //  ESDocParams docParamsNew = new ESDocParams(tmpfile.getFileObject().getAbsolutePath());
	      //  docParamsNew.setUser(CurrentESSession.getUserCode());
	      //  docParamsNew.setDocName(doc.getDocName());        
	     //   Hashtable<String, String> metadata = new Hashtable<String, String>();
	      //  metadata.put("BARCODE_ADDED", "true");
	      //  docParamsNew.setMetadata(metadata);
	      //  doc.lock();
	      //  doc.addRevision(docParamsNew);
	      //  doc.unlock();
	      ///  docUrl = tmpfile.getFileObject().getName();
	        
	     //   File source=tmpfile.;
	        
	      
		     
			//File dest = new File(filePath,newFilename);
	        
	      //  try {
	      //      FileUtils.copyDirectory(source, dest);
	      //  } catch (IOException e) {
	      //      e.printStackTrace();
	      //  }
	        
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally 
		{
			//if(tmpfile!=null)
			//	tmpfile.delete();
		}
		return newFilename;
	}
	
	public void addBarcodeImageToPDF(String newPdfFile, File pdfFile,String barcodeStr,String barcodeVar) throws IOException {
	    FileOutputStream fout=new FileOutputStream(newPdfFile);    
		PdfReader reader = null;
		PdfStamper stamp = null;
		try {
			reader = new PdfReader(pdfFile.getAbsolutePath());
			int n = reader.getNumberOfPages();
			stamp = new PdfStamper(reader, fout);
			PdfContentByte over;

			int i = 0;
			String imagePosition = "TC";
			String finalVal = "";
			while (i < 1) {
				i++;
				finalVal = barcodeStr+ " " /*+ clsStaticData.transKeyWord("PageTemp", "AR") 
				                     + " " + replaceCharacters(i+"") + " - " + replaceCharacters(n+"")*/;
				
				Image img = Image.getInstance(this.generateBarcodeImage(barcodeVar,finalVal, 350, 50, n, i),null);
				
				float x = 0f, y = 0f;
				over = stamp.getOverContent(i);
				if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
					img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
					// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
				}
				if ("TL".equals(imagePosition)) {
					y = reader.getPageSize(i).getHeight() - img.getScaledHeight();
				} else if ("TC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2) - (img.getScaledWidth() / 2);
					y = reader.getPageSize(i).getHeight() - img.getScaledHeight();
				} else if ("TR".equals(imagePosition)) {
					x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
					y = reader.getPageSize(i).getHeight() - img.getScaledHeight();
				} else if ("ML".equals(imagePosition)) {
					y = (reader.getPageSize(i).getHeight() / 2) - (img.getScaledHeight() / 2);
				} else if ("MC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2) - (img.getScaledWidth() / 2);
					y = (reader.getPageSize(i).getHeight() / 2) - (img.getScaledHeight() / 2);
				} else if ("MR".equals(imagePosition)) {
					x = reader.getPageSize(i).getWidth() - img.getScaledWidth();
					y = (reader.getPageSize(i).getHeight() / 2) - (img.getScaledHeight() / 2);
				} else if ("BL".equals(imagePosition)) {
					y = img.getScaledHeight();
				} else if ("BC".equals(imagePosition)) {
					x = (reader.getPageSize(i).getWidth() / 2) - (img.getScaledWidth() / 2);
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
		//return newPdfFile;
	}
	
	public BufferedImage generateBarcodeImage(String barcodeValue,String barcodeStr, int imgWidth, int imgHeight,int totalPages,int currentPageNumber) throws IOException {

		int barWidth = imgWidth, barHeight = 20;
		BufferedImage biBarcode = new BufferedImage(500, 20,BufferedImage.TYPE_INT_RGB);
		Graphics2D g2dBarcode = biBarcode.createGraphics();

		FontMetrics fm = g2dBarcode.getFontMetrics();
		int fontHeight = fm.getHeight();

		BarCode bc = new BarCode();
		bc.setSize(500, barHeight);

		// work with pixels
		bc.X = 1;
		bc.resolution = 1;
		bc.code = barcodeValue;
		bc.checkCharacter = false;
		bc.topMarginCM = 0;
		bc.leftMarginCM = 0;
		bc.barHeightCM = barHeight;
		bc.barType = BarCode.BAR39;
		//bc.Code128Set = 'B';

		
		bc.paint(g2dBarcode);
		g2dBarcode.dispose();
		
//		String l4 = clsStaticData.transKeyWord("PageTemp", "AR") + " " + replaceCharacters(currentPageNumber+"") + " - " + replaceCharacters(totalPages+"");
		
		BufferedImage scaledImage = null;
		scaledImage = new BufferedImage(bc.getPaintedArea().width + fm.stringWidth(barcodeStr) + 35, barHeight, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2d = scaledImage.createGraphics();
		g2d.setBackground(Color.white);
		g2d.fillRect(0, 0, scaledImage.getWidth(), scaledImage.getHeight());
		g2d.setColor(Color.black);
		g2d.drawImage(biBarcode,5, 0, null);
		g2d.drawString(barcodeStr, scaledImage.getWidth() - fm.stringWidth(barcodeStr) - 30/*(scaledImage.getWidth() - fm.stringWidth(barcodeStr))/2*/ , fontHeight * 1);
		g2d.dispose();
		return scaledImage;
	}
	
	public void generateBarcodeImage(File barcodeImageFile, int imgWidth, int imgHeight, String barcodeStr,String barcodeVar)
			throws IOException {

		BufferedImage biBarcode = new BufferedImage(500, 20,BufferedImage.TYPE_INT_RGB);
		Graphics2D g2dBarcode = biBarcode.createGraphics();
		FontMetrics fm = g2dBarcode.getFontMetrics();
		int fontHeight = fm.getHeight();
		int barWidth = /*imgWidth*/fm.stringWidth(barcodeStr), barHeight = 20;

		BarCode bc = new BarCode();
		bc.setSize(500, barHeight);

		// work with pixels
		bc.X = 1;
		bc.resolution = 1;
		bc.code = barcodeVar;
		bc.checkCharacter = false;
		bc.topMarginCM = 0;
		bc.leftMarginCM = 0;
		bc.barHeightCM = barHeight;
		bc.barType = BarCode.BAR39;
		//bc.Code128Set = 'B';

		bc.paint(g2dBarcode);
		g2dBarcode.dispose();
		
		BufferedImage scaledImage = null;
		scaledImage = new BufferedImage(bc.getPaintedArea().width + fm.stringWidth(barcodeStr) + 35, barHeight, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2d = scaledImage.createGraphics();
		g2d.setBackground(Color.white);
		g2d.fillRect(0, 0, scaledImage.getWidth(), scaledImage.getHeight());
		g2d.setColor(Color.black);
		g2d.drawImage(biBarcode,5, 0, null);
		g2d.drawString(barcodeStr, scaledImage.getWidth() - fm.stringWidth(barcodeStr) - 30/*(scaledImage.getWidth() - fm.stringWidth(barcodeStr))/2*/ , fontHeight * 1);
		g2d.dispose();

		if (scaledImage != null) {
			ImageIO.write(scaledImage, "gif", barcodeImageFile);
		}
	}
	
	public String replaceCharacters(String param){
		return param.replaceAll("0","\\\u0660").replaceAll("1","\\\u0661").replaceAll("2","\\\u0662").replaceAll("3","\\\u0663").replaceAll("4","\\\u0664")
				.replaceAll("5","\\\u0665").replaceAll("6","\\\u0666").replaceAll("7","\\\u0667").replaceAll("8","\\\u0668").replaceAll("9","\\\u0669");
	}
	
}