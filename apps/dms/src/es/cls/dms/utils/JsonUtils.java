/**
 * 
 */
package es.cls.dms.utils;

import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;

/**
 * @author ara
 *
 */
public class JsonUtils
{
     
     public static String getContentAsString(JSONObject jsonObject, String key) throws JSONException
     {
          String content = StringUtils.EMPTY;
          
          if (jsonObject.has(key) && jsonObject.getJSONObject(key).has("content"))
          {
               content = jsonObject.getJSONObject(key).getString("content");
          }
          
          return content;
     }
     
     public static boolean hasContent(JSONObject jobject) throws JSONException
     {
          if (jobject.has("content"))
          {
               return true;
          }
          else
          {
               return false;
          }
          
     }
     
     public static JSONObject translateLabel(String language, JSONObject jobject, String key) throws JSONException
     {
          if (jobject.has("label"))
          {
               jobject.put("label" , clsStaticData.transKeyWord(key , language));
          }
          // if(joArray.getJSONObject(i).);
          return jobject;
     }
     
     public static JSONObject fillFieldValue(String field, String value) throws JSONException
     {
          JSONObject object = new JSONObject();
          object.put("Field" , field);
          object.put("value" , value);
          return object;
     }
     
     public static JSONObject fillHeadValue(String head, String value) throws JSONException
     {
          JSONObject object = new JSONObject();
          object.put("head" , head);
          object.put("value" , value);
          return object;
     }
     
}
