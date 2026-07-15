package es.cls.dms.coreext.definitions;

import java.util.ArrayList;

import org.jdom.Element;

public class ObjectList<T extends DBObject> extends ArrayList<T>
{
     
     public Element toJdom() throws Exception
     {
          Element elt = new Element("RESULTS");
          for (T t : this)
          {
               elt.addContent(t.toJdom());
          }
          return elt;
     }
     
}
