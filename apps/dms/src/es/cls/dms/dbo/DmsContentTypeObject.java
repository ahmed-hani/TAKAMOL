package es.cls.dms.dbo;

/**
 * 
 * @author mka
 *
 */
public class DmsContentTypeObject extends DMSObject
{
     
     public DmsContentTypeObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public DmsContentTypeObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME  = "DMS_CTTYPE2";
          
          public static final String DKEY        = "DKEY";
          public static final String NAME        = "CT_NAME";
          public static final String DESCRIPTION = "CT_DESCRIPTION";
          public static final String TABLE_ID    = "TABLE_ID";
          public static final String HDSProfile  = "HDSPROFILE";
          public static final String CREATEDBY   = "CERATEDBY";
          public static final String TYPE        = "TYPE";
          public static final String ATTACHMENT_MANDATORY        = "ATTACHMENT_MANDATORY";
          
     }
     
     public String getDkey()
     {
          return (String) this.getAttribute(TABLE.DKEY);
     }
     public String getType()
     {
          return (String) this.getAttribute(TABLE.TYPE);
     }
     
     public String getName()
     {
          return (String) this.getAttribute(TABLE.NAME);
     }
     
     public String getDescription()
     {
          return (String) this.getAttribute(TABLE.DESCRIPTION);
     }
     
     public String getTableId()
     {
          return (String) this.getAttribute(TABLE.TABLE_ID);
     }
     
     public String getHdsprofile()
     {
          return (String) this.getAttribute(TABLE.HDSProfile);
     }
     
     public String getCreatedby()
     {
          return (String) this.getAttribute(TABLE.CREATEDBY);
     }
     public String getMandatoryAttachment()
     {
    	 return (String) this.getAttribute(TABLE.ATTACHMENT_MANDATORY );
     }        
     public void setDKEY(String dkey)
     {
          this.setAttribute(TABLE.DKEY , dkey);
     }
  
     public void setNAME(String name)
     {
          this.setAttribute(TABLE.NAME , name);
     }
     public void setType(String type)
     {
          this.setAttribute(TABLE.TYPE , type);
     }
     
     public void setDESCRIPTION(String dESCRIPTION)
     {
          this.setAttribute(TABLE.DESCRIPTION , dESCRIPTION);
     }
     
     public void setTABLE_ID(String tABLE_ID)
     {
          this.setAttribute(TABLE.TABLE_ID , tABLE_ID);
     }
     
     public void setHDSProfile(String hDSProfile)
     {
          this.setAttribute(TABLE.HDSProfile , hDSProfile);
     }
     
     public void setCREATEDBY(String cREATEDBY)
     {
          this.setAttribute(TABLE.CREATEDBY , cREATEDBY);
     }
     
     public void setMandatoryAttachment(String mandatoryAttachment)
     {
          this.setAttribute(TABLE.ATTACHMENT_MANDATORY , mandatoryAttachment);
     }     
}
