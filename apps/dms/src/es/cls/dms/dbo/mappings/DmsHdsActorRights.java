package es.cls.dms.dbo.mappings;

import java.util.List;

import org.jdom.Element;

import hdsext.map.DmsHdsActorRight;

public class DmsHdsActorRights
{
     
     private List<DmsHdsActorRight> actorRightsList;
     private Element                xmlRightsElt;
     
     public DmsHdsActorRights(List<DmsHdsActorRight> actorRightsList, Element xmlRightsElt)
     {
          this.actorRightsList = actorRightsList;
          this.xmlRightsElt = xmlRightsElt;
     }
     
     public List<DmsHdsActorRight> getActorRightsList()
     {
          return actorRightsList;
     }
     
     public void setActorRightsList(List<DmsHdsActorRight> actorRightsList)
     {
          this.actorRightsList = actorRightsList;
     }
     
     public Element getXmlRightsElt()
     {
          return xmlRightsElt;
     }
     
     public void setXmlRightsElt(Element xmlRightsElt)
     {
          this.xmlRightsElt = xmlRightsElt;
     }
     
}
