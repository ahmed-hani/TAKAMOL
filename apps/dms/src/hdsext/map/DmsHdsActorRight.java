package hdsext.map;

import java.util.HashMap;
import java.util.Map;

public class DmsHdsActorRight
{
     
     private long        ActorType;
     private String      ActorName;
     private long        ActorId;
     
     Map<String, String> Rights;
     
     public DmsHdsActorRight()
     {
          Rights = new HashMap<>();
     }
     
     DmsHdsActorRight(long ActorType, String ActorName, long ActorId, Map<String, String> Rights)
     {
          this.ActorType = ActorType;
          this.ActorName = ActorName;
          this.ActorId = ActorId;
          this.Rights = Rights;
          
     }
     
     public long getActorType()
     {
          return ActorType;
     }
     
     public void setActorType(long lActorId)
     {
          ActorType = lActorId;
     }
     
     public String getActorName()
     {
          return ActorName;
     }
     
     public void setActorName(String actorName)
     {
          ActorName = actorName;
     }
     
     public long getActorId()
     {
          return ActorId;
     }
     
     public void setActorId(long lActorId)
     {
          ActorId = lActorId;
     }
     
     public Map<String, String> getRights()
     {
          return Rights;
     }
     
     public void setRights(Map<String, String> rights)
     {
          Rights = rights;
     }
     
}
