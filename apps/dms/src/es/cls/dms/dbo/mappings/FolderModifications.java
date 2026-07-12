package es.cls.dms.dbo.mappings;

public class FolderModifications
{
     private String uniqueKey;
     private String nodeId;
     private String action;
     private String userCode;
     private String documentId;
     private String documentTable;
     
     public String getDocumentTable()
     {
          return documentTable;
     }
     
     public void setDocumentTable(String documentTable)
     {
          this.documentTable = documentTable;
     }
     
     public String getDocumentId()
     {
          return documentId;
     }
     
     public void setDocumentId(String documentId)
     {
          this.documentId = documentId;
     }
     
     private String sent;
     
     public String getUniqueKey()
     {
          return uniqueKey;
     }
     
     public void setUniqueKey(String uniqueKey)
     {
          this.uniqueKey = uniqueKey;
     }
     
     public String getNodeId()
     {
          return nodeId;
     }
     
     public void setNodeId(String nodeId)
     {
          this.nodeId = nodeId;
     }
     
     public String getAction()
     {
          return action;
     }
     
     public void setAction(String action)
     {
          this.action = action;
     }
     
     public String getUserCode()
     {
          return userCode;
     }
     
     public void setUserCode(String userCode)
     {
          this.userCode = userCode;
     }
     
     public String getSent()
     {
          return sent;
     }
     
     public void setSent(String sent)
     {
          this.sent = sent;
     }
}
