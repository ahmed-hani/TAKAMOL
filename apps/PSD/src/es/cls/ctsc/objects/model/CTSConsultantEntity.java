package es.cls.ctsc.objects.model;

import java.text.SimpleDateFormat;
import java.util.Date;

import es.cls.ctsc.definitions.ACTSDBObject;

public class CTSConsultantEntity extends ACTSDBObject{
	
	public static final class Table {
		public static final String TableName = "CTS_CONSULTANTS_COMMENTS";
		public static final String DKEY = "DKEY";
		public static final String FOLDER_ID = "FOLDER_ID";
		public static final String CONSULTANT_ID = "CONSULTANT_ID";
		public static final String CONSULTANT_ID_2 = "CONSULTANT_UD";
		public static final String CONSULTANT_COMMENT = "CONSULTANT_COMMENT";
		public static final String CREATION_DATE = "CREATION_DATE";
		public static final String SUBJECT_NEW = "SUBJECT";
		public static final String TRANSFERTYPE = "TRANSFERTYPE";
	}
	public CTSConsultantEntity() throws Exception {
		super(Table.TableName);
	}
	public CTSConsultantEntity(String id) throws Exception {
		super(Table.TableName,id);
	}
	
	public boolean addConsultant(String folderId, String consultantId, String consultantId2, String comment,String transferType)
	{
		boolean result = true;
		try {
			
			CTSConsultantEntity consultantEntity = new CTSConsultantEntity();
			consultantEntity.setAttribute(CTSConsultantEntity.Table.FOLDER_ID, folderId);
			consultantEntity.setAttribute(CTSConsultantEntity.Table.CONSULTANT_ID, consultantId);
			consultantEntity.setAttribute(CTSConsultantEntity.Table.CONSULTANT_ID_2, consultantId2);
			consultantEntity.setAttribute(CTSConsultantEntity.Table.TRANSFERTYPE, transferType);
			consultantEntity.setAttribute(CTSConsultantEntity.Table.CONSULTANT_COMMENT, comment);
			
			
			SimpleDateFormat format = new SimpleDateFormat("dd/MM/YYYY");
			consultantEntity.setAttribute(CTSConsultantEntity.Table.CREATION_DATE, format.format(new Date()));

			consultantEntity.save();
			
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		
		return result;
	}
	
	public boolean editConsultant( int consultantDkey, String comment)
	{
		boolean result = true;
		try {
			
			CTSConsultantEntity consultantEntity = new CTSConsultantEntity(
					String.valueOf(consultantDkey));
			consultantEntity.setAttribute(CTSConsultantEntity.Table.CONSULTANT_COMMENT,
					comment);
			consultantEntity.save();
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		return result;
	}
	
	public boolean editConsultantSubject( int consultantDkey, String subject)
	{
		boolean result = true;
		try {
			
			CTSConsultantEntity consultantEntity = new CTSConsultantEntity(
					String.valueOf(consultantDkey));
			consultantEntity.setAttribute(CTSConsultantEntity.Table.SUBJECT_NEW,
					subject);
			consultantEntity.save();
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		return result;
	}
	
}
