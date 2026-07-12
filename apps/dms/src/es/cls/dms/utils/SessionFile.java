/**
 * 
 */
package es.cls.dms.utils;

import org.apache.commons.lang.StringUtils;

/**
 * @author ara
 *
 */
public class SessionFile {

	private String fileName = StringUtils.EMPTY;
	private int nbPages = 0;
	
	
	public SessionFile(String fileName, int nbPages) {
		super();
		this.fileName = fileName;
		this.nbPages = nbPages;
	}


	public String getFileName() {
		return fileName;
	}


	public void setFileName(String fileName) {
		this.fileName = fileName;
	}


	public int getNbPages() {
		return nbPages;
	}


	public void setNbPages(int nbPages) {
		this.nbPages = nbPages;
	}
	
}
