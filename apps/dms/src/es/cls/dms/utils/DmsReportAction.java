/**
 * 
 */
package es.cls.dms.utils;

import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;

/**
 * @author ara
 *
 */
public class DmsReportAction {
	
	private String Function;
	private String FunctionType;
	private String Id;
	private String Image;
	private String Name;
	private String Parameters;
	private String ParentId;
	private String Text;

	public DmsReportAction(
			String function, 
			String functionType, 
			String id,
			String image,
			String name,
			String parameters,
			String parentId,
			String text	)
	{
		this.Function = function;
		this.FunctionType = functionType;
		this.Id = id;
		this.Image = image;
		this.Name = name;
		this.Parameters = parameters;
		this.ParentId = parentId;
		this.Text = clsStaticData.transKeyWord(text, CurrentESSession.getPreferedUserLanguage());
	}
	
	public static final JSONObject getJsonObjectData(Object clazz)
	{
		JSONObject jsonO = null;
		try {
			Gson gson = new GsonBuilder().serializeNulls().create();
			String json = gson.toJson(clazz);
			jsonO = new JSONObject(json);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonO;
		
	}

}
