/*
 * Created on 30 mars 2005
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package es.cls.ais.svg;

public class aisFontInfo {
	
	public final static java.lang.String aisFontInfo_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String aisFontInfo_csDate     = "$Date: 2017/06/21 08:08:59 $";

	
		private String _fontFamily;
		private String _fontStyle;
		private String _fontXMLFileName;
		private String _fontTTFFileName;
		
		public aisFontInfo(String fontFamily,String fontStyle,String fontXMLFileName,String fontTTFFileName){
			_fontFamily= fontFamily;
			_fontXMLFileName = fontXMLFileName;
			_fontTTFFileName = fontTTFFileName;
			_fontStyle = fontStyle;
		}
		
		public String getfontFamily(){
			return _fontFamily;
		}
		
		public String getfontStyle(){
			return _fontStyle;
		}
		
		public String getfontXMLFileName(){
			return _fontXMLFileName;
		}

		public String getfontTTFFileName(){
			return _fontTTFFileName;
		}

	}

