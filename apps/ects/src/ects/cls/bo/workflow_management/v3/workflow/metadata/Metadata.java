package ects.cls.bo.workflow_management.v3.workflow.metadata;

import java.util.HashMap;
import java.util.Map;

import es.cls.core.tools.SqlTool;

public class Metadata {

	public boolean handleCondition(String condition, String folderId, String transferId) {
		Map<String, Object> symbolTable = generateSymbolTable(folderId, transferId);
		return Expression.eval(condition, symbolTable).asBoolean();
	}

	private Map<String, Object> generateSymbolTable(String folderId, String transferId) {
		Map<String, Object> allData = new HashMap<>();
		Map<String, String> folderData = new HashMap<>();
		Map<String, String> transferData = new HashMap<>();
		Map<String, String> ceoDelegateData = new HashMap<>();
		SqlTool.selectOneRecordToMap("CTS", "SELECT * FROM CSFOLDER WHERE DKEY = " + folderId, folderData);
		SqlTool.selectOneRecordToMap("CTS", "SELECT * FROM CTS_TRANSFER WHERE DKEY = " + transferId, transferData);
		SqlTool.selectOneRecordToMap("CTS", "SELECT [dbo].[fn_ceo_delegate]() AS CEO_DELEGATE", ceoDelegateData);
		allData.putAll(folderData);
		allData.putAll(transferData);

		// CEO Delegate
		String isCeoDelegate = ceoDelegateData.get("CEO_DELEGATE");
		if (isCeoDelegate != null) {
			ceoDelegateData.put("IS_CEO_DELEGATE", "1");
		} else {
			ceoDelegateData.put("IS_CEO_DELEGATE", "0");
		}
		allData.putAll(ceoDelegateData);

		allData.entrySet().stream().forEach(
				entry -> System.out.println(String.format("Key: %s, Value: %s", entry.getKey(), entry.getValue())));

		return allData;
	}

}