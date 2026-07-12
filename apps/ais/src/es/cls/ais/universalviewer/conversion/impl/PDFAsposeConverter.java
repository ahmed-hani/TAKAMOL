package es.cls.ais.universalviewer.conversion.impl;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Date;
import java.util.Map;
import java.util.Vector;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import com.aspose.pdf.Document;
import com.aspose.pdf.Page;
import com.aspose.pdf.PageCoordinateType;
import com.aspose.pdf.PageSize;
import com.aspose.pdf.Rotation;
import com.aspose.pdf.devices.PngDevice;
import com.aspose.pdf.devices.TiffDevice;
import com.sybase.jdbc2.jdbc.Convert;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.IFileConverterImpl;

public class PDFAsposeConverter extends IFileConverterImpl implements
		IFileConverter {

	private File filepath = null;

	private Document pdfDocument = null;

	public boolean isEditable() {
		return true;
	}

	public boolean isReviewable() {
		return true;
	}

	@Override
	public boolean isShowThumbnails() {
		// TODO Auto-generated method stub
		return true;
	}

	public void loadFile(File file) throws Exception {
		filepath = file;
		pdfDocument = new Document(file.getPath());
	}

	public int getNumberofPages() throws Exception {
		return pdfDocument.getPages().size();
	}

	private byte[] getImageBytes(int pageIndex) throws Exception {
		Page pdfPage = pdfDocument.getPages().get_Item(pageIndex);
		return getImageBytes(pdfPage);
	}

	private byte[] getImageBytes(Page pdfPage) throws Exception {
		byte[] array = null;
		ByteArrayOutputStream imageStream = null;

		try {
			// create stream object
			imageStream = new ByteArrayOutputStream();

			// create JPEG device with specified attributes
			// Quality [0-100], 100 is Maximum
			// create Resolution object
			com.aspose.pdf.devices.Resolution resolution = new com.aspose.pdf.devices.Resolution(
					70);
			// create JpegDevice object where second argument indicates the
			// quality of resultant
			// image
			//com.aspose.pdf.devices.JpegDevice jpegDevice = new com.aspose.pdf.devices.JpegDevice(
			//		resolution, 100);
			//jpegDevice.process(pdfPage, imageStream);
			PngDevice pngDevice = new PngDevice(resolution);
			if(!pdfPage.getCropBox().equals(pdfPage.getMediaBox())) {
				pngDevice.setCoordinateType(PageCoordinateType.MediaBox);
			}

			pngDevice.process(pdfPage, imageStream);
			
			
			
			array = imageStream.toByteArray();
			
		} finally {
			if (imageStream != null) {
				imageStream.close();
			}
		}
		return array;
	}

	public es.cls.ais.universalviewer.cache.Page createPageCache(int index,
			Vector<IAnnotation> vForcedAnnots) throws Exception {
		byte[] array = getImageBytes(index);
		return buildimages(filepath, array, index, vForcedAnnots);
	}

	public es.cls.ais.universalviewer.cache.Page rotate(int pageIndex,
			int rotation, Vector<IAnnotation> vForcedAnnots) throws Exception {

		int rotateValue = 0;
		boolean changeSize = false;
		rotation += 360;
		Page page = pdfDocument.getPages().get_Item(pageIndex);
		switch (page.getRotate()) {
		case Rotation.None:
			break;
		case Rotation.on90:
			rotation += 90;
			break;
		case Rotation.on180:
			rotation += 180;
			break;
		case Rotation.on270:
			rotation += 270;
			break;
		default:
			break;
		}

		switch (rotation % 360) {
		case 90:
			rotateValue = Rotation.on90;
			break;
		case 180:
			rotateValue = Rotation.on180;
			break;
		case 270:
			rotateValue = Rotation.on270;
			changeSize = true;
			break;
		default:
			rotateValue = Rotation.None;
			break;
		}

		page.setRotate(rotateValue);

		pdfDocument.save(filepath.getPath());
		return createPageCache(pageIndex, vForcedAnnots);
	}

	@Override
	public es.cls.ais.universalviewer.cache.Page insertPhisicalPageAtIndex(
			int index, byte[] arrBytes) {
		try {
			if (null == arrBytes) {
				int width = 2480, height = 3508;
				File file = File.createTempFile(
						index + "_1" + new Date().getTime(), ".png");
				BufferedImage bi = new BufferedImage(width, height,
						BufferedImage.TYPE_INT_ARGB);
				Graphics2D g = bi.createGraphics();
				g.setColor(Color.WHITE);
				g.fillRect(0, 0, bi.getWidth(), bi.getHeight());
				// draw other things on g
				g.dispose();
				ImageIO.write(bi, "PNG", file);
				arrBytes = Files.readAllBytes(file.toPath());
				pdfDocument.getPages().insert(index);
			} else {

				com.aspose.pdf.ImageStamp imageStamp = new com.aspose.pdf.ImageStamp(
						new ByteArrayInputStream(arrBytes));
				imageStamp.setBackground(true);
				pdfDocument.getPages().insert(index);

				// imageStamp.setXIndent(10);
				// imageStamp.setYIndent(10);
				imageStamp.setQuality(100);
				// BufferedImage buf = ImageIO.read(new
				// ByteArrayInputStream(arrBytes));
				// int height = buf.getHeight();
				// int width = buf.getHeight();
				// imageStamp.setHeight(height);
				// imageStamp.setWidth(width);
				// pdfDocument.getPages().get_Item(index).addStamp(imageStamp);

				imageStamp.setXIndent(0);
				imageStamp.setYIndent(0);
				imageStamp.setHeight(840);
				imageStamp.setWidth(596);// 575
				// System.out.println("**************************"+String.valueOf(imageStamp.getOutlineWidth()));
				pdfDocument.getPages().get_Item(index).addStamp(imageStamp);
			}
			// pdfDocument.save(filepath.getPath());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public es.cls.ais.universalviewer.cache.Page insertpage(int index,
			byte[] arrBytes) {
		es.cls.ais.universalviewer.cache.Page result = null;
		long name = new Date().getTime();
		try {
			if (null == arrBytes) {
				int width = 2480, height = 3508;
				File file = File.createTempFile(
						index + "_1" + new Date().getTime(), ".png");
				BufferedImage bi = new BufferedImage(width, height,
						BufferedImage.TYPE_INT_ARGB);
				Graphics2D g = bi.createGraphics();
				g.setColor(Color.WHITE);
				g.fillRect(0, 0, bi.getWidth(), bi.getHeight());
				// draw other things on g
				g.dispose();
				ImageIO.write(bi, "PNG", file);
				arrBytes = Files.readAllBytes(file.toPath());
			}
			result = buildimages(filepath, String.valueOf(name), arrBytes,
					index, new Vector<IAnnotation>());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	public boolean reorder(int oldIndex, int newIndex) {
		boolean bReturn = true;
		try {
			if (oldIndex < newIndex) {
				newIndex++;
			} else if (oldIndex == newIndex) {
				bReturn = false;
			}

			if (bReturn) {
				Page page = pdfDocument.getPages().get_Item(oldIndex);
				pdfDocument.getPages().insert(newIndex, page);
				if (oldIndex > newIndex) {
					oldIndex++;
				}
				pdfDocument.getPages().delete(oldIndex);

			}
		} catch (Exception e) {
			e.printStackTrace();
			bReturn = false;
		}
		return bReturn;
	}

	@Override
	public Map<String, Object> doOcr(JSONObject jsonObj, int index)
			throws Exception {
		Map<String, Object> res = null;
		byte[] imageBytes = getImageBytes(index);
		return res;
	}

	@Override
	public boolean delete(int index) {
		try {
			pdfDocument.getPages().delete(index);
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	public void dispose() throws Exception {
		if (pdfDocument != null) {
			pdfDocument.dispose();
		}

	}

	@Override
	public void save() throws Exception {
		pdfDocument.save();
	}

	@Override
	public byte[] getImageInBytes(int pageIndex) throws Exception {
		// TODO Auto-generated method stub
		byte[] array = getImageBytes(pageIndex);
		return array;
	}
}
