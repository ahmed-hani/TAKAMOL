/*
 * Created on 4 avr. 2005
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais.svg;

import es.cls.core.tools.MimeUtil;

public class aisSvgConfig {
	
	public final static java.lang.String aisSvgConfig_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String aisSvgConfig_csDate     = "$Date: 2017/06/21 08:08:59 $";

	private String _aisXMLEmbendedFontPath;
	private String _aisTTFFontPath;
	private String _aisCFGFilePath;
	private String _uri;
	private String _format;
	private String _jpegQuality;
	private int	   _DPI;
	private int    _ratio;

	public aisSvgConfig() {
		_aisXMLEmbendedFontPath="";
		_aisTTFFontPath="";
		_aisCFGFilePath="";
		_format = MimeUtil.IMAGE_PNG;
		_uri = null;
		_jpegQuality="0.75";
		_DPI= 72;
		_ratio = 1;
	}
	
	public void setRatioForRaster(int ratio ){
		_ratio = ratio;
	}
	
	public int getRatioForRaster(){
		return _ratio;
	}
	
	public void setDPI(int DPI){
		_DPI = DPI;
	}

	public void setXMLEmbendedFontPath(String XMLEmbendedFontPath){
		_aisXMLEmbendedFontPath = XMLEmbendedFontPath;
	}
	
	public void setTTFFontPath(String TTFFontPath){
		_aisTTFFontPath = TTFFontPath;
	}
	
	
	 public String getXMLEmbendedFontPath(){
		return _aisXMLEmbendedFontPath ;
	}
	
	public String getTTFFontPath(){
		return _aisTTFFontPath;
	}
	
	public int getDPI(){
		return _DPI;
	}
	

	public void setJpegQuality(String quality){
		_jpegQuality = quality;
	}
	
	public String getJpegQuality(){
		return (_jpegQuality);
	}

	public void setURI(String uri){
		_uri = uri;
	}
	
	public void setCFGFontFilePath(String path){
		_aisCFGFilePath = path;
	}
	
	public String getCFGFontFilePath() {
		return _aisCFGFilePath;
	}
	
	public String getURI() {
		if ( _uri.startsWith("http://") ){
			return _uri;
		}
		else
		return "file://"+_uri;
	}
	
	public String getFormat(){
		return _format;
	}
	
	public void setFormat(String format){
		_format = format;
	}
	
	public boolean initConfigFile() {
		aisFopFonts aisFont = new aisFopFonts(this.getXMLEmbendedFontPath(),this.getTTFFontPath(),this.getCFGFontFilePath());
		return (aisFont.buildFopConfigFile());
	}
	public static void main(String[] args) {
	}
}
