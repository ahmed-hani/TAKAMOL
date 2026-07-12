package es.cls.ais.svg;

import java.awt.Canvas;
import java.awt.Font;
import java.awt.geom.Rectangle2D;
import java.io.File;
import org.apache.fop.svg.SVGUtilities;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;

import org.apache.commons.logging.LogFactory;

import org.apache.fop.fonts.apps.TTFReader;
import org.apache.fop.fonts.truetype.FontFileReader;
import org.apache.fop.fonts.truetype.TTFFile;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import es.cls.core.clsStaticData;

public class aisFopFonts extends Canvas  {
	
	/**
	 * Comment for <code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = 3257007665723749688L;
	public final static java.lang.String aisFopFonts_csRevision = "$Revision: 1.1 $";
	public final static java.lang.String aisFopFonts_csDate     = "$Date: 2017/06/21 08:08:59 $";

	private String _XMLEmbendedFontPath;
	private String _TTFFontPath;
	private String _FOPCFGFontPath;
	
	public aisFopFonts(String XMLEmbendedFontPath,String TTFFontPath,String FOPCFGFontPath){
		setXMLEmbendedFontPath(XMLEmbendedFontPath);
		setTTFFontPath(TTFFontPath);
		setFOPCFGFontPath(FOPCFGFontPath);
	}
	
	public void setXMLEmbendedFontPath(String XMLEmbendedFontPath) {
		_XMLEmbendedFontPath = XMLEmbendedFontPath;
	}

	public void setTTFFontPath(String TTFFontPath) {
		_TTFFontPath = TTFFontPath;
	}
	
	public String getFOPCFGFontPath() {
		return _FOPCFGFontPath;
	}
	
	public String getXMLEmbendedFontPath() {
		return _XMLEmbendedFontPath;
	}

	public String getTTFFontPath() {
		return _TTFFontPath;
	}
	
	public void setFOPCFGFontPath(String FOPCFGFontPath) {
		_FOPCFGFontPath = FOPCFGFontPath;
	}
	
	public boolean buildFopConfigFile() {
		boolean retour = false;
		Document doc;
	
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            doc = factory.newDocumentBuilder().newDocument();
        } catch (javax.xml.parsers.ParserConfigurationException e) {
            clsStaticData.tra.info(e.getMessage());
            return false;
        }
        
        Element root=doc.createElement("pdf-renderer");
        doc.appendChild(root);
		Element fonts = doc.createElement("fonts");
		root.appendChild(fonts);

		if ( ( _TTFFontPath != null) && (_FOPCFGFontPath !=null ) && (_XMLEmbendedFontPath!=null) ) {
			File f = new File(_TTFFontPath);
			
			if (f.exists() && f.isDirectory()) {
				File[] fileslist = f.listFiles();
				if(fileslist.length !=0){
					for (int i =0 ; i < fileslist.length;i++) {
						File file = fileslist[i];
						if ( file.getName().endsWith(".TTF")||file.getName().endsWith(".ttf")){
							aisFontInfo fontfamily=null;
							if ( (fontfamily = buildXmlMetricsFontForTTF(file.getAbsolutePath(),_XMLEmbendedFontPath))!=null){
									Element font  = doc.createElement("font");
									font.setAttribute("metrics-url","file:"+fontfamily.getfontXMLFileName());
									font.setAttribute("embed-url","file:"+fontfamily.getfontTTFFileName());
									font.setAttribute("kerning","no");
									fonts.appendChild(font);
									Element font_triplet = doc.createElement("font-triplet");
									font_triplet.setAttribute("name",fontfamily.getfontFamily());
									font_triplet.setAttribute("style",fontfamily.getfontStyle());
									font_triplet.setAttribute("weight","normal");
									font.appendChild(font_triplet);
									font_triplet = doc.createElement("font-triplet");
									font_triplet.setAttribute("name",fontfamily.getfontFamily());
									font_triplet.setAttribute("style",fontfamily.getfontStyle());
									font_triplet.setAttribute("weight","700");
									font.appendChild(font_triplet);
									font_triplet = doc.createElement("font-triplet");
									font_triplet.setAttribute("name",fontfamily.getfontFamily());
									font_triplet.setAttribute("style",fontfamily.getfontStyle());
									font_triplet.setAttribute("weight","900");
									font.appendChild(font_triplet);
									font_triplet = doc.createElement("font-triplet");
									font_triplet.setAttribute("name",fontfamily.getfontFamily());
									font_triplet.setAttribute("style",fontfamily.getfontStyle());
									font_triplet.setAttribute("weight","400");
									font.appendChild(font_triplet);
								}
							}
						}
					}
				}
					
				}
		try {
			writeFontXML(doc,_FOPCFGFontPath);
		}
		catch(Exception e){
			clsStaticData.tra.info(e.getMessage());
			retour =false;
		}
		return retour;
	}

	private void writeFontXML(org.w3c.dom.Document doc, String target) 
	    throws TransformerException {
		
		TransformerFactory factory = TransformerFactory.newInstance();
		Transformer transformer = factory.newTransformer();
		transformer.transform(
		    new javax.xml.transform.dom.DOMSource(doc),
		    new javax.xml.transform.stream.StreamResult(new File(target)));
	}
		
		public aisFontInfo buildXmlMetricsFontForTTF(String pathTTF, String pathXML){
			
			TTFReader ttf  = new TTFReader();
			TTFFile ttfFile = new TTFFile();
			FontFileReader reader = null;
			aisFontInfo fontInfo= null;
			LogFactory logFactory = LogFactory.getFactory();
	        if (System.getProperty("org.apache.commons.logging.Log") == null) {
	            logFactory.setAttribute("org.apache.commons.logging.Log", "org.apache.fop.util.CommandLineLogger");
	        }
	        LogFactory.getFactory().setAttribute("level", "off");
	        try {
	        	clsStaticData.tra.info(pathTTF);
	        	reader = new FontFileReader(pathTTF);
	        	ttfFile.readFont(reader, null);
	        	org.w3c.dom.Document o = ttf.constructFontXML(ttfFile,getFamilyName(ttfFile),null,null,pathTTF,true,null);
	        	
	        	ttf.writeFontXML(o,pathXML+"/"+getFamilyName(ttfFile)+".xml");
	        	//clsStaticData.tra.info("[build font] - ["+ttfFile.getFamilyName()+"]" );
	        }
	        catch(Exception e){
	        	e.getMessage();
	        	return fontInfo;
	        }
	        int pos = ttfFile.getPostScriptName().lastIndexOf(",");
	        String strWeight="";
	        if( (pos == -1) || (strWeight.equalsIgnoreCase("regular"))) {
	        	strWeight = "normal";
	        }
	        else
	        {
	        	strWeight = getWindowsName(ttfFile).substring(pos+1);
	        }
	        fontInfo = new aisFontInfo(getFamilyName(ttfFile),strWeight.toLowerCase(),pathXML+File.separator+getFamilyName(ttfFile)+".xml",pathTTF);
			return fontInfo;
	}	
		
		
	    /**
	     * Returns the Windows name of the font.
	     * 
	     * @return String The Windows name
	     */
	    public String getFamilyName(TTFFile f) {
	        return f.getFamilyNames().iterator().next().toString();
	    }

	    /**
	     * Returns the Windows name of the font.
	     * 
	     * @return String The Windows name
	     */
	    public String getWindowsName(TTFFile f) {
	        return getFamilyName(f) + "," + f.getSubFamilyName();
	    }

    /**
     * Returns the PostScript name of the font.
     * 
     * @return String The PostScript name
     */
    public String getPostScriptName(TTFFile f) {
        if ("Regular".equals(f.getSubFamilyName()) || "Roman".equals(f.getSubFamilyName())) {
            return getFamilyName(f);
        }
        else {
            return getFamilyName(f) + "," + f.getSubFamilyName();
        }
    }
    
	    		
		
	public double getStringWidth(String strToMetrics,String fontFamily,int FontSize) {

		Font font = new Font(fontFamily,Font.TRUETYPE_FONT ,FontSize);
		Rectangle2D rect = SVGUtilities.getStringBounds(strToMetrics,font);
		return rect.getWidth();
	}

	
		
	public static void main(String[] args) {
		aisFopFonts font = new aisFopFonts("","","");
		double space = 96.0/72.0;
		System.out.println(font.getStringWidth("¦  Votre Réf de Centre analytique : A01050","Courier New",30));
		

		System.out.println(space);
		System.out.println(font.getStringWidth("                    ","Courier New",30));
		System.out.println(font.getStringWidth("¦","Courier New",30));
		System.out.println(font.getStringWidth("¦                                                             ¦","Courier New",30));
		System.out.println(font.getStringWidth("+-------------------------------------------------------------¦","Courier New",30));
	}
}
