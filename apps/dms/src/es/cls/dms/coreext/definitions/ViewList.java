/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.util.ArrayList;

import org.jdom.Element;

public class ViewList<T extends ViewObject> extends ArrayList<T>
{
     
     public Element toJdom() throws Exception
     {
          Element elt = new Element("RESULTS");
          int i = 0;
          for (T t : this)
          {
               
               elt.addContent(t.toJdom(new Integer(i).toString()));
               i++;
          }
          return elt;
     }
     
}
