package es.cls.dms.dbo;
public class DmsRecordExtManager {
	
	public void InsertTest(String lockedon, String lockedby, String currentversion, String firstversion, String modifiedby, String hds_datalst_key) throws Exception
	{
		DmsRecordExtDbObject RecordTest = new DmsRecordExtDbObject();
		RecordTest.setCURRENT_VERSION(currentversion);
		RecordTest.setFIRST_VERSION(firstversion);
		RecordTest.setLOCKED_BY(lockedby);
		RecordTest.setLOCKED_ON(lockedon);
		RecordTest.setMODIFIED_BY(modifiedby);
		RecordTest.setHDS_DATALST_KEY(hds_datalst_key);
		RecordTest.save();
	}
	public void UpdateTest(int dkey, String lockedon, String lockedby, String currentversion, String firstversion, String modifiedby, String hds_datalst_key) throws Exception
	{
		DmsRecordExtDbObject RecordTest = new DmsRecordExtDbObject(Integer.toString(dkey));
		RecordTest.setCURRENT_VERSION(currentversion);
		RecordTest.setFIRST_VERSION(firstversion);
		RecordTest.setLOCKED_BY(lockedby);
		RecordTest.setLOCKED_ON(lockedon);
		RecordTest.setMODIFIED_BY(modifiedby);
		RecordTest.setHDS_DATALST_KEY(hds_datalst_key);
		RecordTest.save();
	}
	public void DeleteTest(int dkey) throws Exception
	{
		DmsRecordExtDbObject RecordTest = new DmsRecordExtDbObject(Integer.toString(dkey));
		RecordTest.delete();
	}
	public String SelectTest(int dkey) throws Exception
	{
		String data="";
		DmsRecordExtDbObject RecordTest = new DmsRecordExtDbObject(Integer.toString(dkey));
		data=data+RecordTest.getCURRENT_VERSION();
		data=data+RecordTest.getFIRST_VERSION();
		data=data+RecordTest.getLOCKED_BY();
		data=data+RecordTest.getLOCKED_ON();
		data=data+RecordTest.getMODIFIED_BY();
		return data;
	}
	
}
