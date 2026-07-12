/*
 * Created on 3 mars 2005
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */

package es.cls.ais.svg;

import java.awt.Color;
import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.StringTokenizer;

import javax.xml.parsers.SAXParserFactory;

import org.apache.avalon.framework.configuration.Configuration;
import org.apache.avalon.framework.configuration.DefaultConfigurationBuilder;
import org.apache.batik.dom.svg.SAXSVGDocumentFactory;
import org.apache.batik.transcoder.SVGAbstractTranscoder;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.XMLAbstractTranscoder;
import org.apache.batik.transcoder.image.ImageTranscoder;
import org.apache.batik.transcoder.image.JPEGTranscoder;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.apache.batik.transcoder.image.TIFFTranscoder;
import org.apache.batik.util.XMLResourceDescriptor;
import org.apache.fop.svg.AbstractFOPTranscoder;
import org.apache.fop.svg.PDFTranscoder;
import org.w3c.dom.svg.SVGDocument;
import org.w3c.dom.svg.SVGSVGElement;

import es.cls.core.clsStaticData;
import es.cls.core.tools.MimeUtil;


public class aisSvg {

	public static final String JPEG = MimeUtil.IMAGE_JPEG;
	public static final String TIFF = MimeUtil.IMAGE_TIFF;
	public static final String PNG  = MimeUtil.IMAGE_PNG;
	public static final String PDF  = MimeUtil.APPLICATION_PDF;

	public static float 	  		 MM_PX =  0.3528f;
	//public static float 	  		 MM_PX = 0.2645833f;
	public static float 	   		 DPI   = 72.0f;
	private aisSvgConfig			_config;
	private SAXSVGDocumentFactory 	_docFactory;

	public aisSvg(aisSvgConfig config){
		String parserName = null;

		_config = config;

		try {
			// try the proper JAXP way
			parserName = SAXParserFactory.newInstance().newSAXParser().getXMLReader().getClass().getName();
		} catch (Exception e) {
			// fall back to Batik's hack
			parserName = XMLResourceDescriptor.getXMLParserClassName();
		}

		_docFactory = new SAXSVGDocumentFactory(parserName);

	}



	private int decodeInJPEG(SVGDocument doc,OutputStream out,float imgWidth,float imgHeight){
		int retour = 0;
		long start = System.currentTimeMillis();
		JPEGTranscoder transcoder = new JPEGTranscoder();
//		 create the transcoder input
		TranscoderInput input = new TranscoderInput(doc);

		// create the transcoder output
		TranscoderOutput output =
			new TranscoderOutput(out);

//		 area of interest
		Rectangle2D aoi =
		new Rectangle2D.Double(
				0,
				0,
				imgWidth,
				imgHeight);
		transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_AOI, aoi);

		// destination image dimensions
			Float quality = new Float(_config.getJpegQuality());
			transcoder.addTranscodingHint(JPEGTranscoder.KEY_QUALITY,quality);
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH,new Float(imgWidth/_config.getRatioForRaster()));
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT,new Float(imgHeight/_config.getRatioForRaster()));

            transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER,new Float(aisSvg.MM_PX / _config.getDPI()*DPI));
			/*
			 * transcode
			 */
	        try {
	        	transcoder.transcode(input, output);
	        }
	        catch (Exception e){
	        	es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	        	retour = -1;
	        }

			long end = System.currentTimeMillis();
			clsStaticData.tra.debug("decodeInJPEG :" + (end-start));
	        return retour;
	}

	private int decodeInTIFF(SVGDocument doc,OutputStream out,float imgWidth,float imgHeight){
		int retour = 0;
		TIFFTranscoder transcoder = new TIFFTranscoder();
		// create the transcoder input
		TranscoderInput input = new TranscoderInput(doc);
		// create the transcoder output
		TranscoderOutput output =
			new TranscoderOutput(out);

//		 area of interest
		Rectangle2D aoi =
		new Rectangle2D.Double(
				0,
				0,
				imgWidth,
				imgHeight);
		transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_AOI, aoi);


		// destination image dimensions

			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH,new Float(imgWidth/_config.getRatioForRaster()));
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT,new Float(imgHeight/_config.getRatioForRaster()));
			transcoder.addTranscodingHint(ImageTranscoder.KEY_FORCE_TRANSPARENT_WHITE,new Boolean(false));
			transcoder.addTranscodingHint(ImageTranscoder.KEY_BACKGROUND_COLOR,Color.white);
            transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER,new Float(aisSvg.MM_PX / _config.getDPI()*DPI));
			/*
			 * transcode
			 */
	        try {
	        	transcoder.transcode(input, output);
	        }
	        catch (Exception e){
	        	es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	        	retour = -1;
	        }
	        return retour;
	}



	private int decodeInPNG(SVGDocument doc,OutputStream out,float imgWidth,float imgHeight){
		long start = System.currentTimeMillis();
		int retour = 0;
		// create a PNG transcoder
		PNGTranscoder transcoder = new PNGTranscoder();
		// create the transcoder input
		TranscoderInput input = new TranscoderInput(doc);
		// create the transcoder output
		TranscoderOutput output =
			new TranscoderOutput(out);

//		 area of interest
		Rectangle2D aoi =
		new Rectangle2D.Double(
				0,
				0,
				imgWidth,
				imgHeight);
		transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_AOI, aoi);

		// destination image dimensions

			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH,new Float(imgWidth/_config.getRatioForRaster()));
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT,new Float(imgHeight/_config.getRatioForRaster()));
			transcoder.addTranscodingHint(ImageTranscoder.KEY_FORCE_TRANSPARENT_WHITE,new Boolean(false));
			transcoder.addTranscodingHint(ImageTranscoder.KEY_BACKGROUND_COLOR,Color.white);
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER,new Float(aisSvg.MM_PX / _config.getDPI()*DPI));

			/*
			 * transcode
			 */
	        try {
	        	transcoder.transcode(input, output);
	        }
	        catch (Exception e){
	        	es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	        	retour = -1;
	        }
			long end = System.currentTimeMillis();
			clsStaticData.tra.debug("decodeInPNG :" + (end-start));
	        return retour;
	}

	private int decodeInPDF(SVGDocument doc,OutputStream out,float imgWidth,float imgHeight){

		long start = System.currentTimeMillis();

		int retour = 0;

		PDFTranscoder transcoder = new PDFTranscoder();

	    try {
	         DefaultConfigurationBuilder cfgBuilder = new DefaultConfigurationBuilder();
	         Configuration cfg = cfgBuilder.buildFromFile(new File(_config.getCFGFontFilePath())+"pdf-renderer-cfg.xml");
	         transcoder.configure(cfg);
	       }
	    	catch (Exception e) {
	        	es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	        	}




		// create the transcoder input
		TranscoderInput input = new TranscoderInput(doc);
		// create the transcoder output
		TranscoderOutput output =
			new TranscoderOutput(out);
		Rectangle2D aoi =
			new Rectangle2D.Double(
					0,
					0,
					imgWidth,
					imgHeight);
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_AOI, aoi);//
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH,new Float(imgWidth));
			transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT,new Float(imgHeight));
            transcoder.addTranscodingHint(SVGAbstractTranscoder.KEY_PIXEL_UNIT_TO_MILLIMETER,new Float(aisSvg.MM_PX / _config.getDPI()*DPI));
			transcoder.addTranscodingHint(AbstractFOPTranscoder.KEY_STROKE_TEXT, Boolean.FALSE);
			transcoder.addTranscodingHint(XMLAbstractTranscoder.KEY_XML_PARSER_VALIDATING, Boolean.FALSE);


			try {
	        	transcoder.transcode(input, output);
	        }
	        catch (Exception e){
	        	es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
	        	retour = -1;
	        }
			long end = System.currentTimeMillis();
			clsStaticData.tra.info("decodeInPDF :" + (end-start));
	        return retour;
    }


    public int decodeAndTransformSVG(InputStream in,OutputStream out){
        return decodeAndTransformSVG( in, out, null, true);
    }


    public int decodeAndTransformSVG(InputStream in,OutputStream out, String strWantedWidth, boolean autoCloseOutput){
		int retour = 0;
		SVGDocument doc=null;
		SVGSVGElement svgroot=null;
		String strViewBox = null;
			try {
				if  (in ==null){
						doc =_docFactory.createSVGDocument(_config.getURI());
				}
				else {
					doc =_docFactory.createSVGDocument(_config.getURI(),in);
				}
            	// read the document
            	// extract the SVG root
				svgroot = doc.getRootElement();
                // get document width and height
	            strViewBox = svgroot.getAttribute("viewBox");

	            int coord[]={-1,-1,-1,-1};
	            int i=0;
	            if ( strViewBox != null){
	                StringTokenizer stk = new StringTokenizer(strViewBox, " ");
	                while ( stk.hasMoreElements()){
	                    coord[i] = new Integer(stk.nextToken()).intValue();
	                    i++;
	                }
	            }

	            float imgWidth;
	            float imgHeight;
	            String str_imgWidth = svgroot.getWidth().getBaseVal().getValueAsString();
	            String str_imgHeight = svgroot.getHeight().getBaseVal().getValueAsString();


	            if (strWantedWidth != null) {
	                str_imgWidth = strWantedWidth;
	            }

	            int pos = -1;
	            double factorw = 1.0;
	            double factorh = 1.0;
	            double factorDPI = 1.0;
	            if ((pos=str_imgWidth.indexOf("cm"))!=-1){
	                str_imgWidth = str_imgWidth.substring(0,pos);
	                factorw = 10.0;
	                factorDPI = 1.0;
	            }
	            else
	                if ((pos=str_imgWidth.indexOf("mm"))!=-1){
	                    factorw = 1.0;
	                    factorDPI =10.0;
	                    str_imgWidth = str_imgWidth.substring(0,pos);
	                }

	            imgWidth =  new Float(str_imgWidth).floatValue();
	            //
	            /// Détection de la resolution
	            ///

	            if ( coord[0]!=-1){
	                double resolution = coord[2]/((imgWidth/factorDPI)/2.54);
	                if ( resolution !=0.0 ){
	                    _config.setDPI((int)resolution);
	                }
	            }

	            imgWidth = ((imgWidth *(float)factorw)/MM_PX)*(_config.getDPI()/DPI);



	            if ((pos=str_imgHeight.indexOf("cm"))!=-1){
	                str_imgHeight = str_imgHeight.substring(0,pos);
	                factorh = 10.0;
	            }
	            else
	                if ((pos=str_imgHeight.indexOf("mm"))!=-1){
	                    factorh = 1.0;
	                    str_imgHeight = str_imgHeight.substring(0,pos);
	                }

	            imgHeight =  new Float(str_imgHeight).floatValue();
	            imgHeight = ((imgHeight *(float)factorh)/MM_PX)*(_config.getDPI()/DPI);
	            /*
	             * set up the transcoder
	             */


	            if ( _config.getFormat().equalsIgnoreCase(PNG)){
	                retour = decodeInPNG(doc,out,imgWidth,imgHeight);
	            }
	            else if (_config.getFormat().equalsIgnoreCase(JPEG)){
	                retour = decodeInJPEG(doc,out,imgWidth,imgHeight);
	            }
	            else if (_config.getFormat().equalsIgnoreCase(TIFF)){
	                retour = decodeInTIFF(doc,out,imgWidth,imgHeight);
	            }
	            else if (_config.getFormat().equalsIgnoreCase(PDF)){
	                retour = decodeInPDF(doc,out,imgWidth,imgHeight);
	            }

				out.flush();
                if (autoCloseOutput) {
                    out.close();
                }
			}
			catch(Exception e){
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				retour = -1;
			}
		return retour;
	}

	public  Point  getSize(InputStream in){
		Point pt = null;
		SVGDocument doc=null;
		SVGSVGElement svgroot=null;
			try {
				if  (in ==null){
						doc =_docFactory.createSVGDocument(_config.getURI());
				}
				else {
					doc =_docFactory.createSVGDocument(_config.getURI(),in);
				}
			}
			catch(Exception e){
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				return pt;
			}
			try {
				 svgroot = doc.getRootElement();
			}
			catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
				return pt;
			}

			String strViewBox = svgroot.getAttribute("viewBox");
			int coord[]={-1,-1,-1,-1};
			int i=0;
			if ( strViewBox != null){
				StringTokenizer stk = new StringTokenizer(strViewBox, " ");
				while ( stk.hasMoreElements()){
					coord[i] = new Integer(stk.nextToken()).intValue();
					i++;
				}
			}

			float imgWidth;
			float imgHeight;
			String str_imgWidth = svgroot.getWidth().getBaseVal().getValueAsString();
			String str_imgHeight = svgroot.getHeight().getBaseVal().getValueAsString();

			int pos = -1;
			double factorw = 1.0;
			double factorh = 1.0;
			if ((pos=str_imgWidth.indexOf("cm"))!=-1){
				str_imgWidth = str_imgWidth.substring(0,pos);
				factorw = 10.0;
			}
			else
				if ((pos=str_imgWidth.indexOf("mm"))!=-1){
					factorw = 1.0;
					str_imgWidth = str_imgWidth.substring(0,pos);
				}

			imgWidth =  new Float(str_imgWidth).floatValue();

			imgWidth = ((imgWidth *(float)factorw)/MM_PX)*(_config.getDPI()/DPI);

			if ((pos=str_imgHeight.indexOf("cm"))!=-1){
				str_imgHeight = str_imgHeight.substring(0,pos);
				factorh = 10.0;
			}
			else
				if ((pos=str_imgHeight.indexOf("mm"))!=-1){
					factorh = 1.0;
					str_imgHeight = str_imgHeight.substring(0,pos);
				}

			imgHeight =  new Float(str_imgHeight).floatValue();
			imgHeight = ((imgHeight *(float)factorh)/MM_PX)*(_config.getDPI()/DPI);


		pt = new Point((int) imgWidth,(int) imgHeight);
		return pt;
	}

	public static void main(String[] args) {

			es.cls.ais.svg.aisSvgConfig config = new aisSvgConfig();

			config.setCFGFontFilePath("D:/dev/workspace/es_3_7/apps/ais/conf/fonts/cfg/pdf-renderer-cfg.xml");
			config.setTTFFontPath("c:/windows/fonts");
			config.setXMLEmbendedFontPath("D:/dev/workspace/es_3_7/apps/ais/conf/fonts");
			config.setFormat(MimeUtil.IMAGE_TIFF);
			config.setURI("file:///D:/tmp/testFRB.svg");
			config.setDPI(96);
			config.setJpegQuality("0.5");
			aisSvg test = new aisSvg(config);

		long start = System.currentTimeMillis();
		try{

			//config.initConfigFile();
			File f = new File("d:/tmp/test.tiff");
			FileOutputStream o = new FileOutputStream(f) ;
			FileInputStream in = new FileInputStream("d:/tmp/testFRB.svg");
			test.decodeAndTransformSVG(in,o);
			long end = System.currentTimeMillis();
			System.out.println("Build in :" + (end-start));
			o.flush();
			o.close();
			end = System.currentTimeMillis();
			System.out.println("Build in :" + (end-start));
		}
		catch ( Exception e){
			es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			System.out.println(e.getMessage());
		}

	}
}

/*
 * Rechercher la présence de la trame de fond dans le fichier
 */
/*	NodeList nodeList = doc.getRootElement().getChildNodes();

	String trame="";
	float width_trame=0;
	float height_trame=0;
	float xpos_trame=0;
	float ypos_trame=0;

	for (int j=0; j < nodeList.getLength();j++){
		clsStaticData.tra.debug(nodeList.item(j).getNodeName());
		clsStaticData.tra.debug(nodeList.item(j).getNodeValue());
		if (nodeList.item(j).getNodeName().equalsIgnoreCase("image")){
			// premier bloc image = trame de fond
			NamedNodeMap attrib=nodeList.item(j).getAttributes();
			trame = attrib.getNamedItemNS("http://www.w3.org/1999/xlink","href").getNodeValue();
			clsStaticData.tra.debug(attrib.getNamedItem("href"));
			width_trame = new Float(attrib.getNamedItem("width").getNodeValue()).floatValue();
			height_trame = new Float(attrib.getNamedItem("height").getNodeValue()).floatValue();
			xpos_trame = new Float(attrib.getNamedItem("x").getNodeValue()).floatValue();
			ypos_trame = new Float(attrib.getNamedItem("y").getNodeValue()).floatValue();
			attrib.removeNamedItemNS("http://www.w3.org/1999/xlink","href");
			doc.getRootElement().removeChild(nodeList.item(j));
			break;
		}
	}

	ByteArrayOutputStream outb= new ByteArrayOutputStream();
	retour = decodeInPDF(doc,outb,imgWidth,imgHeight);
	ByteArrayInputStream inStream = new ByteArrayInputStream(outb.toByteArray());
	PDFStamper stamper = new PDFStamper(inStream);
	clsStaticData.tra.debug("posx "+xpos_trame+" posy"+java.lang.Math.ceil(ypos_trame));

	stamper.vImageStamps.add(PDFStamper.addImageStamp(PDFImageStamp.POSITION_UNDER,(int)java.lang.Math.ceil(xpos_trame),(int)java.lang.Math.ceil(ypos_trame),trame, 0, width_trame, height_trame));
	stamper.doStamp();
	outb = stamper.toStream();*/
	/*try {
		out.write(out.toByteArray());
	}
	catch( Exception e){
		clsStaticData.tra.debug(e.getMessage());
	}*/
		///////////////////
	//Placer l'image en ressoure
	/////////////////

