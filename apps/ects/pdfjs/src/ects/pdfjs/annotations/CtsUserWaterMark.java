package ects.pdfjs.annotations;

import java.util.List;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.doc.ESDocParams;


public class CtsUserWaterMark extends ACTSDBObject {
	public static final class Table {
		public static final String TableName = "CTS_USER_WATERMARKS";
		public static final String DKEY = "DKEY";
		public static final String USERCODE = "USERCODE";

		public static final String WATERMARK_WIDTH = "WATERMARK_WIDTH";
		public static final String WATERMARK_HEIGHT = "WATERMARK_HEIGHT";
		
		public static final String ATTACHMENT_NAME  = "ATTACHMENT_NAME";
	

		
	}

	public CtsUserWaterMark() throws Exception {
		super(Table.TableName);
	}

	public CtsUserWaterMark(String id) throws Exception {
		super(Table.TableName, id);
	}

	

	
	/*
	public List<CtsUserWaterMark> getAttachementByuserCode(String userCode) throws Exception {
		CTSObjectsFactory<CtsUserWaterMark> fct = new CTSObjectsFactory<>(CtsUserWaterMark.class, CtsUserWaterMark.Table.TableName);
		String sql = "select * from " + CtsUserWaterMark.Table.TableName + " where " + CtsUserWaterMark.Table.TRANSACTION_ID + " = '" + transactionId +"'";
		List<CtsUserWaterMark> att = fct.list(sql);
		return att;
	}
	
	
*/

	
	

	public void addFile(String usercode, int width,int height,String name,ESDocParams ESdocparams)
	{
		try 
		{
			
			setAttribute(CtsUserWaterMark.Table.USERCODE, usercode);
			
			setAttribute(CtsUserWaterMark.Table.WATERMARK_WIDTH, width);
			setAttribute(CtsUserWaterMark.Table.WATERMARK_HEIGHT, height);
			setAttribute(CtsUserWaterMark.Table.ATTACHMENT_NAME, name);
			
			ESdocparams.getDestURI().toString();
			CTSObjectsFactory<CtsUserWaterMark> fct = new CTSObjectsFactory<>(CtsUserWaterMark.class, CtsUserWaterMark.Table.TableName);
			String sql = "select * from " + CtsUserWaterMark.Table.TableName + " where " + CtsUserWaterMark.Table.USERCODE + " = '" + usercode +"' and "+CtsUserWaterMark.Table.ATTACHMENT_NAME+"='"+name+"'";
			List<CtsUserWaterMark> att = fct.list(sql);
			
			if(att.size()==0)
			{
				save();
				attach(ESdocparams);
			
			

			}
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
	} 


	
	
	

	
	
}
