package es.cls.ctsc.objects;

import java.util.List;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class CTSWorkflow extends ACTSDBObject {
	public CTSWorkflow() throws Exception {
		super(Table.TableName);
	}

	public CTSWorkflow(String id) throws Exception {
		super(Table.TableName, id);
	}

	public static List<CTSWorkflow> getAllWorkflows() throws Exception {
		CTSObjectsFactory<CTSWorkflow> fct = new CTSObjectsFactory(CTSWorkflow.class, Table.TableName);
		return fct.list("select * from CTS_WORKFLOW");
	}

	public static final class Table {
		public static final String TableName = "CTS_WORKFLOW";
		public static final String DKEY = "DKEY";
		public static final String NAME = "NAME";
		public static final String DATA = "DATA";
		public static final String CREATED_BY = "CREATED_BY";
	}

}