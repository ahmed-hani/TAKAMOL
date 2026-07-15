/*
 * Created on 4 juil. 2005
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais.pdf;

import javax.media.jai.PlanarImage;



public interface IaisPdfReader {

	public abstract String getPdfFileName();

	public abstract void closePdfFile();

	public abstract void setPdfFileName(String fileName);

	public abstract int getNumPage();

	public abstract PlanarImage getPdfThumbnail(int page,int nScale);

}