package es.cls.dms.dbo;

public class HdsNodeObject extends DMSObject
{
     public HdsNodeObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public HdsNodeObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME         = "HDSNODE";
          
          public static final String DKEY               = "DKEY";
          public static final String FATHER_ID          = "FATHER_ID";
          public static final String NAME_NODE          = "NAME";
          public static final String DFLTASSOCTYPE_NODE = "DFLTASSOCTYPE";
          public static final String NODE_TYPE          = "NODE_TYPE";
          public static final String DATA_URI           = "DATA_URI";
          public static final String SKELETON_NODE      = "SKELETON";
          public static final String TEMPLATE_NODE      = "TEMPLATE";
          public static final String VALUECODE_NODE     = "VALUECODE";
          public static final String NODEREFID          = "NODEREFID";
          
     }
     
     public void setFATHER_ID(String fATHER_ID)
     {
          this.setAttribute(TABLE.FATHER_ID , fATHER_ID);
          
     }
     
     public void setNAME_NODE(String nAME_NODE)
     {
          this.setAttribute(TABLE.NAME_NODE , nAME_NODE);
          
     }
     
     public void setDFLTASSOCTYPE_NODE(String dFLTASSOCTYPE_NODE)
     {
          this.setAttribute(TABLE.DFLTASSOCTYPE_NODE , dFLTASSOCTYPE_NODE);
          
     }
     
     public void setNODE_TYPE(String nODE_TYPE)
     {
          this.setAttribute(TABLE.NODE_TYPE , nODE_TYPE);
     }
     
     public void setDATA_URI(String dATA_URI)
     {
          this.setAttribute(TABLE.DATA_URI , dATA_URI);
          
     }
     
     public void setSKELETON_NODE(String sKELETON_NODE)
     {
          this.setAttribute(TABLE.SKELETON_NODE , sKELETON_NODE);
          
     }
     
     public void setTEMPLATE_NODE(String tEMPLATE_NODE)
     {
          this.setAttribute(TABLE.TEMPLATE_NODE , tEMPLATE_NODE);
          
     }
     
     public void setVALUECODE_NODE(String vALUECODE_NODE)
     {
          this.setAttribute(TABLE.VALUECODE_NODE , vALUECODE_NODE);
          
     }
     
     public void setNODEREFID(String nODEREFID)
     {
          this.setAttribute(TABLE.NODEREFID , nODEREFID);
          
     }
     
     // ---------------------------------
     
     public String getDkey()
     {
          return (String) this.getAttribute(TABLE.DKEY);
          
     }
     
     public String getFatherId()
     {
          return (String) this.getAttribute(TABLE.FATHER_ID);
          
     }
     
     public String getNameNode()
     {
          return (String) this.getAttribute(TABLE.NAME_NODE);
          
     }
     
     public String getDfltassoctypeNode()
     {
          return (String) this.getAttribute(TABLE.DFLTASSOCTYPE_NODE);
     }
     
     public String getNodeType()
     {
          return (String) this.getAttribute(TABLE.NODE_TYPE);
     }
     
     public String getDataUri()
     {
          return (String) this.getAttribute(TABLE.DATA_URI);
     }
     
     public String getSkeletonNode()
     {
          return (String) this.getAttribute(TABLE.SKELETON_NODE);
     }
     
     public String getTemplateNode()
     {
          return (String) this.getAttribute(TABLE.TEMPLATE_NODE);
     }
     
     public String getValuecodeNode()
     {
          return (String) this.getAttribute(TABLE.VALUECODE_NODE);
     }
     
     public String getNoderefid()
     {
          return (String) this.getAttribute(TABLE.NODEREFID);
     }
     
}
