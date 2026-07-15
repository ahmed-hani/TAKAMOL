package es.cls.ais.universalviewer.annotation.impl;

import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import com.aspose.barcode.Alignment;
import com.aspose.barcode.BarCodeBuilder;
import com.aspose.barcode.Caption;
import com.aspose.barcode.Symbology;
import com.aspose.pdf.facades.FontStyle;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.aspose.AsposeLicence;
import es.cls.core.clsStaticData;
import es.cls.core.barcode.BarcodeProviderImpl.BarcodeTypes;

public class BarcodeAnnotation extends GenericAnnotation implements IAnnotation {
    
    protected String type;
 
    protected String value , captionBelowText , captionAboveText;
    
    protected boolean showLabel;
   
    public byte[] render() throws Exception {
        try {
        	//jean
              // AsposeLicence.LoadBarCodeLicense();
        	 AsposeLicence.loadBarCodeLicense();
        } catch (Exception e) {
               e.printStackTrace();
               clsStaticData.tra.error(e.getMessage());
        }
        BufferedImage image = null;
        Font font    = null;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        BarCodeBuilder barcodeBuilder = new BarCodeBuilder();
        if(getExtraParams()!=null)
        {
        	
	        int xres           = getExtraParams().getInt("xres");
	        int yres           = getExtraParams().getInt("yres");
	        int xdimension     = getExtraParams().getInt("xdimension");
	        int ydimension     = getExtraParams().getInt("ydimension");
	        String barcodeText = getExtraParams().getString("barcodeText");
	        font = new Font(getExtraParams().getString("codeTextFontCombo"), Font.PLAIN, getExtraParams().getInt("codeTextFontSize"));
	        barcodeBuilder.setBarHeight(xres);
	        barcodeBuilder.setBorderWidth(yres);
	        barcodeBuilder.setxDimension(xdimension);
	        barcodeBuilder.setyDimension(ydimension);
	        barcodeBuilder.setCodeText(barcodeText);
        }
        
    	barcodeBuilder.setCodeTextFont(font);
        barcodeBuilder.setSymbologyType(Symbology.Code128);
        barcodeBuilder.setCodeTextColor(Color.BLACK);
        barcodeBuilder.setWideNarrowRatio(2);
        barcodeBuilder.setBorderVisible(false);
        
        if(getExtraParams()!=null && getExtraParams().getBoolean("captionAbovevisible"))
        {
        	String captionAboveText = getExtraParams().getString("captionAboveText");
        	Caption text= new Caption(captionAboveText);
        	
        	if(getExtraParams().getString("captionAboveAlignCombo").equals("center"))
        	{
                text.setTextAlign(Alignment.Left);
        	}
        	else if(getExtraParams().getString("captionAboveAlignCombo").equals("far"))
        	{
        		text.setTextAlign(Alignment.Right);
        	}
        	else
        	{
        		text.setTextAlign(Alignment.Middle);
        	}
        	barcodeBuilder.setCaptionAbove(text);
        }
        if(getExtraParams()!=null && getExtraParams().getBoolean("captionBelowvisible"))
        {
        	String captionBelowText = getExtraParams().getString("captionBelowText");
        	Caption text= new Caption(captionBelowText);
        	
        	if(getExtraParams().getString("captionBelowAlignCombo").equals("center"))
        	{
                text.setTextAlign(Alignment.Left);
        	}
        	else if(getExtraParams().getString("captionBelowAlignCombo").equals("far"))
        	{
        		text.setTextAlign(Alignment.Right);
        	}
        	else
        	{
        		text.setTextAlign(Alignment.Middle);
        	}
        	barcodeBuilder.setCaptionBelow(text);
        }
        
        image = barcodeBuilder.generateBarCodeImage();
        ImageIO.write(image, "png", baos);
        baos.flush();
        image.flush();

        byte[] imageInByte = baos.toByteArray();
        baos.close();
        return imageInByte;

       

}
 
    @Override
    protected void loadAnnotationData(JSONObject json) throws Exception {
        if (json.has("ANNOTATION_DATA"))
        {
            JSONObject jsonData = jsonObj.getJSONObject("ANNOTATION_DATA");
            this.type = jsonData.has("type")?jsonData.getString("type"):BarcodeTypes.CODE128.toString();
            htAnnotData.put("type", getType());
            this.value = jsonData.has("value")?jsonData.getString("value"):"Barcode";
            htAnnotData.put("value", getValue());
            this.showLabel = jsonData.has("showLabel")?jsonData.getBoolean("showLabel"):false;
            htAnnotData.put("showLabel", getShowLabel());
            JSONObject extraparams = json.has("extraParams")? json.getJSONObject("extraParams"):null;
            if(null != extraparams)
            {
            	this.captionAboveText = extraparams.has("captionAboveText")?extraparams.getString("captionAboveText"):null;
            	if(null != captionAboveText)
            	{
            		htAnnotData.put("captionAboveText",captionAboveText);
            	}
            	this.captionBelowText = extraparams.has("captionBelowText")?extraparams.getString("captionBelowText"):null;
            	if(null != captionBelowText)
            	{
            		htAnnotData.put("captionBelowText",captionBelowText);
            	}
            	this.value = extraparams.has("barcodeText")?extraparams.getString("barcodeText"):null;
            	if(null != value)
            	{
            		htAnnotData.put("value", value);
            	}
            }
        }
        
    }

    protected String getType() {
        return type;
    }

    protected String getValue() {
        return value;
    }

    protected boolean getShowLabel() {
        return showLabel;
    }

	public String getCaptionBelowText() {
		return captionBelowText;
	}

	public void setCaptionBelowText(String captionBelowText) {
		this.captionBelowText = captionBelowText;
	}

	public String getCaptionAboveText() {
		return captionAboveText;
	}

	public void setCaptionAboveText(String captionAboveText) {
		this.captionAboveText = captionAboveText;
	}

	public void setType(String type) {
		this.type = type;
	}


	public void setValue(String value) {
		this.value = value;
	}


	public void setShowLabel(boolean showLabel) {
		this.showLabel = showLabel;
	}
    
}
