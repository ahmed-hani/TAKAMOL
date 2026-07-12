package es.cls.viewerc.annotations;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.sql.ResultSet;

import javax.imageio.ImageIO;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.core.clsStaticData;
import es.cls.core.barcode.BarcodeProviderImpl;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.services.CTSCService;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRevisionRights;

public class BarcodeAnnotation
  extends GenericAnnotation
  implements IAnnotation
{
  protected boolean showLabel;
  protected String barCodeText = "123456789";
  protected String captionAboveText = "asdasd";
  protected String captionBelowText = "asdasdsa";
  protected String value;
  protected String type;
  
  public byte[] render()
    throws Exception
  {
	  DBUtil dbUtil = null;
  	ResultSet rs = null;
  	try
  	{
  		CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
  		
  		service = (CTSCService) clsStaticData.getService("ctsc");
  		String schema = service.getParam("DPORTALSCHEMANAME").getValue();
  		dbUtil = new DBUtil(service.getDBName());
  		// Use the dkey of the current attachment to get the folder id of the correspondence and hence get its barcode.
  		String[] splittedUri = super.docUri.toString().split("/");
      	String csdocsKey = splittedUri[splittedUri.length - 1];
  		String sql = "select b.dkey from CTS_BARCODE b join csfolder f on b.folder_id = f.dkey join cts_attachment a on a.folder_id = f.dkey join "+schema+".csdocs docs on docs.recordkey = a.dkey where docs.dkey = " + csdocsKey + " order by b.dkey desc";
      	rs = dbUtil.execQuery(sql);
      	String barcodeKey = "";
      	while(rs.next())
      	{
      		barcodeKey = rs.getString("dkey");
      		break;
      	}
      	
      	 ESDocAPI[] attachments = ESDocAPI.fromRecord(service.getDBName(), "CTS_BARCODE", barcodeKey, ESDocRevisionRights.RIGHT_VIEW);
      	 
      	 String imgPath = "";
      	 for (ESDocAPI item : attachments) {
               imgPath = item.getLatestRevision().getFile().getPath();
               break;
           }
      	 
          BufferedImage img = ImageIO.read(new File(imgPath));
          BufferedImage bufferedImg = new BufferedImage(300, 200, BufferedImage.TYPE_INT_ARGB);
          Graphics2D graphics = (Graphics2D) bufferedImg.getGraphics();
          graphics.drawImage(img, 0, 0, 300, 200, null);
          graphics.dispose();
          
          ByteArrayOutputStream baos = new ByteArrayOutputStream();
          ImageIO.write( bufferedImg, "png", baos );
          baos.flush();
          
          byte[] imageInByte = baos.toByteArray();
          baos.close();
          
          return imageInByte;
  	}
  	finally
  	{
  		DBUtil.closeRS(rs);
  		DBUtil.close(dbUtil);
  	}
  }
  
  protected void loadAnnotationData(JSONObject json)
    throws Exception
  {
    if (json.has("ANNOTATION_DATA"))
    {
      JSONObject jsonData = this.jsonObj.getJSONObject("ANNOTATION_DATA");
      this.type = (jsonData.has("type") ? jsonData.getString("type") : BarcodeProviderImpl.BarcodeTypes.CODE128.toString());
      this.htAnnotData.put("type", getType());
      this.value = (jsonData.has("value") ? jsonData.getString("value") : "Barcode");
      this.htAnnotData.put("value", getValue());
      this.showLabel = (jsonData.has("showLabel") ? jsonData.getBoolean("showLabel") : false);
      this.htAnnotData.put("showLabel", Boolean.valueOf(getShowLabel()));
      JSONObject extraparams = json.has("extraParams") ? json.getJSONObject("extraParams") : null;
      if (extraparams != null)
      {
        this.captionAboveText = (extraparams.has("captionAboveText") ? extraparams.getString("captionAboveText") : null);
        if (this.captionAboveText != null) {
          this.htAnnotData.put("captionAboveText", this.captionAboveText);
        }
        this.captionBelowText = (extraparams.has("captionBelowText") ? extraparams.getString("captionBelowText") : null);
        if (this.captionBelowText != null) {
          this.htAnnotData.put("captionBelowText", this.captionBelowText);
        }
        this.value = (extraparams.has("barcodeText") ? extraparams.getString("barcodeText") : null);
        if (this.value != null) {
          this.htAnnotData.put("value", this.value);
        }
      }
      if (this.extraparams == null) {
        this.extraparams = new JSONObject();
      }
      if (jsonData.has("barCodeText"))
      {
        this.barCodeText = jsonData.getString("barCodeText");
        this.htAnnotData.put("barCodeText", this.barCodeText);
      }
      if (jsonData.has("captionAboveText"))
      {
        this.captionAboveText = jsonData.getString("captionAboveText");
        this.htAnnotData.put("captionAboveText", this.captionAboveText);
        
        this.extraparams.put("captionAbovevisible", true);
        this.extraparams.put("captionAboveText", this.captionAboveText);
      }
      if (jsonData.has("captionBelowText"))
      {
        this.captionBelowText = jsonData.getString("captionBelowText");
        this.htAnnotData.put("captionBelowText", this.captionBelowText);
        
        this.extraparams.put("captionBelowvisible", true);
        this.extraparams.put("captionBelowText", this.captionBelowText);
      }
    }
    if (json.has("barCodeText"))
    {
      if (this.extraparams == null) {
        this.extraparams = new JSONObject();
      }
      this.barCodeText = json.getString("barCodeText");
      this.htAnnotData.put("barCodeText", this.barCodeText);
    }
    if (json.has("captionAboveText"))
    {
      this.captionAboveText = json.getString("captionAboveText");
      this.htAnnotData.put("captionAboveText", this.captionAboveText);
      
      this.extraparams.put("captionAbovevisible", true);
      this.extraparams.put("captionAboveText", this.captionAboveText);
    }
    if (json.has("captionBelowText"))
    {
      this.captionBelowText = json.getString("captionBelowText");
      this.htAnnotData.put("captionBelowText", this.captionBelowText);
      
      this.extraparams.put("captionBelowvisible", true);
      this.extraparams.put("captionBelowText", this.captionBelowText);
    }
  }
  
  protected String getType()
  {
    return this.type;
  }
  
  protected String getValue()
  {
    return this.value;
  }
  
  protected boolean getShowLabel()
  {
    return this.showLabel;
  }
  
  public String getCaptionBelowText()
  {
    return this.captionBelowText;
  }
  
  public void setCaptionBelowText(String captionBelowText)
  {
    this.captionBelowText = captionBelowText;
  }
  
  public String getCaptionAboveText()
  {
    return this.captionAboveText;
  }
  
  public void setCaptionAboveText(String captionAboveText)
  {
    this.captionAboveText = captionAboveText;
  }
  
  public void setType(String type)
  {
    this.type = type;
  }
  
  public void setValue(String value)
  {
    this.value = value;
  }
  
  public void setShowLabel(boolean showLabel)
  {
    this.showLabel = showLabel;
  }
}
