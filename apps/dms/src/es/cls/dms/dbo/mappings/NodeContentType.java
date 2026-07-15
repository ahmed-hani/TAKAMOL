package es.cls.dms.dbo.mappings;

public class NodeContentType
{
     private String id;
     private String nodeId;
     private String order;
     
     public NodeContentType(String id, String order, String nodeId)
     {
          this.id = id;
          this.order = order;
          this.nodeId = nodeId;
     }
     
     public String getId()
     {
          return id;
     }
     
     public void setId(String id)
     {
          this.id = id;
     }
     
     public String getNodeId()
     {
          return nodeId;
     }
     
     public void setNodeId(String nodeId)
     {
          this.nodeId = nodeId;
     }
     
     public String getOrder()
     {
          return order;
     }
     
     public void setOrder(String order)
     {
          this.order = order;
     }
     
}
