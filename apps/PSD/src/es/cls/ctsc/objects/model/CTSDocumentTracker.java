package es.cls.ctsc.objects.model;

import org.json.JSONObject;

import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Transfer;

public class CTSDocumentTracker {
	private String folderID;

	public CTSDocumentTracker(String folderID) {
		this.folderID = folderID;

	}

	public JSONObject getJsonData() throws Exception {

		// Folder folder = new Folder(folderID);
		// folder.getAttributes() to get attributes of folder
		// Item[] items = folder.getItems();

		CTSObjectsFactory<Transfer> fct = new CTSObjectsFactory<Transfer>(Transfer.class, Transfer.Table.TableName);
		String Query = "select * from " + Transfer.Table.TableName + " where " + Transfer.Table.FOLD_ID + "=" + this.folderID + " order by "
				+ Transfer.Table.DKEY;
		ObjectList<Transfer> allTransfers = fct.list(Query);
		if (allTransfers.size() == 0) {
			throw new Exception("No transfers for this folder");
		}
		TransferNode mainNode = new TransferNode(allTransfers.get(0), allTransfers);

		JSONObject ret= mainNode.toJson();
		//ret.put("COUNT", allTransfers.size()-1);
		//ret.put("LEVEL", mainNode.getRowCount());
		return ret;
	}
}
