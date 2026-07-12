/**
 * 
 */
package es.cls.dms.coreext.definitions;

/**
 * @author ara
 *
 */

import java.util.Hashtable;
import java.util.Iterator;

import org.jdom.Element;
import org.json.JSONObject;

import es.cls.dms.service.DMSService;

public class ViewObject
{
     private Hashtable<String, Object> _hshFields;
     
     private String                    _dbname;
     
     public ViewObject() throws Exception
     {
          init(DMSService.DBName);
     }
     
     public ViewObject(String dbName) throws Exception
     {
          init(dbName);
     }
     
     private void init(String dbName) throws Exception
     {
          
          this._dbname = dbName;
          this._hshFields = new Hashtable<String, Object>();
     }
     
     public void removeAttribute(String key)
     {
          if (_hshFields.containsKey(key))
          {
               _hshFields.remove(key);
          }
     }
     
     public String getDBName()
     {
          return _dbname;
     }
     
     protected void setDBAttribute(String fieldName, Object value)
     {
          if (value == null)
          {
               value = "";
          }
          _hshFields.put(fieldName , value);
          
     }
     
     public void setAttributes(Hashtable<String, Object> attrs)
     {
          this._hshFields.putAll(attrs);
     }
     
     public void setAttribute(String fieldName, Object value)
     {
          if (value == null)
          {
               value = "";
          }
          _hshFields.put(fieldName , value);
     }
     
     public Hashtable<String, Object> getAttributes()
     {
          return _hshFields;
     }
     
     public String getStringAttribute(String name, String defaultValue)
     {
          String ret = defaultValue;
          Object val = _hshFields.get(name);
          if (val != null && val.toString().length() > 0)
          {
               ret = val.toString();
          }
          return ret;
     }
     
     public long getLongAttribute(String name, long defaultValue)
     {
          long ret = Long.parseLong(getStringAttribute(name , String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public Boolean getBooleanAttribute(String name, String defaultValue)
     {
          String val = getStringAttribute(name , String.valueOf(defaultValue));
          Boolean ret = ((val == "1") ? true : false);
          // Boolean ret = Boolean.parseBoolean(getStringAttribute(name,
          // String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public int getIntAttribute(String name, int defaultValue)
     {
          int ret = Integer.parseInt(getStringAttribute(name , String.valueOf(defaultValue)));
          
          return ret;
     }
     
     public Object getAttribute(String name)
     {
          return _hshFields.get(name);
     }
     
     public Element toJdom(String name) throws Exception
     {
          Element eltAttributes = new Element(name);
          
          if (_hshFields.size() > 0)
          {
               Iterator<String> attNames = _hshFields.keySet().iterator();
               
               while (attNames.hasNext())
               {
                    String attName = attNames.next();
                    Object attValue = _hshFields.get(attName);
                    
                    Element eltAttribute = new Element(attName);
                    eltAttribute.setAttribute("name" , attName);
                    if (attValue == null)
                    {
                         attValue = "";
                    }
                    eltAttribute.addContent(attValue.toString().replaceAll("'" , "&apos"));
                    eltAttributes.addContent(eltAttribute);
               }
          }
          return eltAttributes;
     }
     
     public JSONObject getJson() throws Exception
     {
          JSONObject json = new JSONObject();
          
          for (String field : _hshFields.keySet())
          {
               String value = getStringAttribute(field , "");
               json.put(field , value);
          }
          return json;
     }
}
