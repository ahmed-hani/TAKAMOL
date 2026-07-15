package es.cls.dms.baseclass;


import org.json.JSONObject;


import es.cls.dms.constants.DmsQueries;

/**
 * 
 * @author ajd
 *
 */
public class DmsFolderObjectsExt
{
     String hdsDataListTable;
     String connectorTable;
     String dmsAttachmentTable;
     
     public DmsFolderObjectsExt(String hdsDataListTable, String connectorTable, String attachmentTable)
     {
          this.hdsDataListTable = hdsDataListTable;
          this.connectorTable = connectorTable;
          this.dmsAttachmentTable = attachmentTable;
     }
     
     public JSONObject getNodeTableNames(String nodeId) throws Exception
     {
          
          StringBuffer nodeTables = new StringBuffer();
          
          // List<Object> availableContentTypes = .... ;
          
          JSONObject retVal = new JSONObject();
          /*
           * for(Object nodeContent:availableContentTypes) { nodeTables.append(nodeContent.getContentTypeTable());
           * 
           * nodeTables.append(DmsQueries.COMMA);
           * 
           * 
           * }
           */
          
          nodeTables.append(this.hdsDataListTable);
          nodeTables.append(DmsQueries.COMMA);
          nodeTables.append(this.connectorTable);
          nodeTables.append(DmsQueries.COMMA);
          nodeTables.append(this.dmsAttachmentTable);
          
          retVal.put("d" , this.hdsDataListTable);
          retVal.put("tableParams" , nodeTables);
          retVal.put("command" , nodeTables);
          
          return retVal;
     }
     
}
