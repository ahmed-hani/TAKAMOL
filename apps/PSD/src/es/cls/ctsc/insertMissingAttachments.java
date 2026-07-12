package es.cls.ctsc;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.sql.ResultSet;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.RandomAccessFileOrArray;
import com.itextpdf.text.pdf.codec.TiffImage;

import es.cls.core.db.DBUtil;
import es.cls.core.schedule.ITask;
import es.cls.ctsc.objects.Attachment;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;

public class insertMissingAttachments implements ITask  {

	@Override
	public void callFromScheduler(String[] arg0) {
		File folder = new File(arg0[0]);
		try
		{
			BufferedWriter writer = new BufferedWriter(new FileWriter("C:\\Users\\ctsadmin\\Desktop\\missing-attachments.txt"));
			for (final File fileEntry : folder.listFiles()) {
				String fileNameWithOutExt = FilenameUtils.removeExtension(fileEntry.getName());
				String year = fileNameWithOutExt.substring(0,4);
				String number = fileNameWithOutExt.substring(4);
				number = number.replaceFirst("^0+(?!$)", "");
				
				String referenceNumber = year + "/" + number;
				
				DBUtil dbUtil = null;
				ResultSet rs = null;
				try
				{
					dbUtil = new DBUtil("CTS");
					String query = "select dkey from csfolder where reference_number = '" + referenceNumber + "' and type = (select document_type from missing_attachments where reference_number = '" + referenceNumber + "')";
					rs = dbUtil.execQuery(query);
					if(rs.next())
					{
						String folderId = rs.getString("dkey");

						TmpFile pdfFile = TmpFile.createNew("Original Image ", "pdf", true);
						// Read the Tiff File
						RandomAccessFileOrArray myTiffFile = new RandomAccessFileOrArray(fileEntry.getCanonicalPath());
						// Find number of images in Tiff file
						int numberOfPages = TiffImage.getNumberOfPages(myTiffFile);
						Document TifftoPDF = new Document();
						PdfWriter pdfWriter = PdfWriter.getInstance(TifftoPDF, new FileOutputStream(pdfFile.getFileObject()));
						pdfWriter.setStrictImageSequence(true);
						TifftoPDF.open();
						Image tempImage;
						// Run a for loop to extract images from Tiff file
						// into a Image object and add to PDF recursively
						for (int i = 1; i <= numberOfPages; i++) {

							tempImage = TiffImage.getTiffImage(myTiffFile, i);
							Rectangle pageSize = new Rectangle(tempImage.getWidth(), tempImage.getHeight());
							TifftoPDF.setPageSize(pageSize);
							TifftoPDF.newPage();
							TifftoPDF.add(tempImage);
						}
						TifftoPDF.close();
					
						ESDocParams esParams = new ESDocParams(pdfFile.getFileObject());
						Attachment attach = new Attachment();
						attach.addFile("admin", "2S", fileEntry.getName(), folderId, esParams, "A", Boolean.valueOf(false));
					}
					else
					{
						writer.write(referenceNumber);
						writer.newLine();
					}
				}
				catch(Exception ex)
				{
					writer.write(referenceNumber);
					writer.newLine();
					ex.printStackTrace();
				}
				finally
				{
					DBUtil.closeRS(rs);
					DBUtil.close(dbUtil);
				}
		    }
			writer.close();
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
	}

	@Override
	public void cancel() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getIdentity() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getResult() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setArguments(String[] arg0) {
		// TODO Auto-generated method stub
		
	}
	
	public static void main(String[] args) throws Exception{
		
		File folder = new File("C:\\Users\\user\\Desktop\\missinggg-to-be-deployed");
		for (final File fileEntry : folder.listFiles()) {
			File pdfFile = new File("C:\\Users\\user\\\\Desktop\\missinggg-to-be-deployed-pdf\\" + FilenameUtils.getBaseName(fileEntry.getName()) + ".pdf");
			RandomAccessFileOrArray myTiffFile = new RandomAccessFileOrArray(fileEntry.getCanonicalPath());
			// Find number of images in Tiff file
			int numberOfPages = TiffImage.getNumberOfPages(myTiffFile);
			Document TifftoPDF = new Document();
			PdfWriter pdfWriter = PdfWriter.getInstance(TifftoPDF, new FileOutputStream(pdfFile));
			pdfWriter.setStrictImageSequence(true);
			TifftoPDF.open();
			Image tempImage;
			// Run a for loop to extract images from Tiff file
			// into a Image object and add to PDF recursively
			for (int i = 1; i <= numberOfPages; i++) {

				tempImage = TiffImage.getTiffImage(myTiffFile, i);
				Rectangle pageSize = new Rectangle(tempImage.getWidth(), tempImage.getHeight());
				TifftoPDF.setPageSize(pageSize);
				TifftoPDF.newPage();
				TifftoPDF.add(tempImage);
			}
			TifftoPDF.close();
		}
		
	}


}
