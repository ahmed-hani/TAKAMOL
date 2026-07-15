	var RECORD = null;
	var RECORDTO = null;
	var RECORDSETS = null;
		
	var searchMode = "SQL";
	var searchType = "SIMPLE";
	var imgSrcOn;
	
	function selectSearch(obj){
		if(!imgSrcOn){
			imgSrcOn = document.getElementById("SIMPLE_SQL");
		}
		searchMode = obj.getAttribute("csMode");
		searchType = obj.getAttribute("csType");
		imgSrcOn.src = imgSrcOn.src.substr(0,(imgSrcOn.src.length-8)) + '_off.gif';
		obj.src = obj.src.substr(0,(obj.src.length-8)) + '__on.gif';
		imgSrcOn = obj;
		if(searchType == "SIMPLE"){
			document.getElementById("tbl_QBE").style.display = "none";
			document.getElementById("tbl_EXPERT").style.display = "none";
			document.getElementById("tbl_SIMPLE").style.display = "block";
			document.getElementById("tbl_srchBtn").style.display = "none";
			document.getElementById("SearchOnDocuments_Container").style.display = "none";
		} else if(searchType == "QBE") {
			document.getElementById("tbl_SIMPLE").style.display = "none";
			document.getElementById("tbl_EXPERT").style.display = "none";
			document.getElementById("tbl_QBE").style.display = "block";
			document.getElementById("tbl_srchBtn").style.display = "block";
			if(searchMode == "FT"){
				document.getElementById("SearchOnDocuments_Container").style.display = "block";
			}else{
				document.getElementById("SearchOnDocuments_Container").style.display = "none";
			}
		} else if(searchType == "EXPERT") {
			changeSelectOptions();
			document.getElementById("tbl_SIMPLE").style.display = "none";
			document.getElementById("tbl_QBE").style.display = "none";
			document.getElementById("tbl_EXPERT").style.display = "block";
			document.getElementById("tbl_srchBtn").style.display = "block";
			if(searchMode == "FT"){
				document.getElementById("SearchOnDocuments_Container").style.display = "block";
			}else{
				document.getElementById("SearchOnDocuments_Container").style.display = "none";
			}
		}
		clearFields();
		doOnloadSearch();
	}

	function doOnloadSearch(){
		RECORD = new Record();
		var queryMode;
  		if (searchMode == "FT") {
    		queryMode = Record.MODE_SEARCH_FT;
  		}
  		else {
    		queryMode = Record.MODE_SEARCH_SQL;
  		}
  		RECORD.init('R1', queryMode);
  		
  		if(searchType == "QBE" || searchType == "EXPERT"){
  			RECORDTO = new Record(); 
  			RECORDTO.init('R2', queryMode);
  		}
  		
  		if(searchType == "EXPERT"){
  			RECORDSETS = new Array();
  			RECORDSETS['RS1'] = new RecordSet('RS1');
  			RECORDSETS['RS2'] = new RecordSet('RS2');
  			RECORDSETS['RS1'].setMode(queryMode);
  			RECORDSETS['RS2'].setMode(queryMode);
  			removeAll();
  			addCriteria();
  		}
	}
	
	function getSearchQuery() {
		var query = "";
		if(searchType == "SIMPLE"){
		  	var criteria = document.getElementById("SearchCriteria").value;
		  	if (RECORD.getMode() == Record.MODE_SEARCH_FT){
		  		if(!criteria){
		  			criteria = "*";
		  		}
		    	query = "cs_contents:(" + criteria + ")";
		    	query += " OR cs_docs:(" + criteria + ")";
		    	query += " OR cs_annots:(" + criteria + ")";
		  	}
		  	else {
		    	var fields = RECORD.getAllFields();
		    	for (var i=0; i<fields.length; i++) {
		      		var field = fields[i];
		      		field.setRealValue(criteria);
		    	}
		    	query = RECORD.getSearchQuery("OR", "OR");
		  	}
		}else if(searchType == "QBE"){
			var operator = "=";
		  	var fields = RECORD.getAllFields();
		  	if (searchMode == "FT") {
		  		operator = ":";
		  	}
		  	for (var i=0; i<fields.length; i++) {
		      	var field = fields[i];
		      	var fieldTo = RECORDTO.getField(field.getName());
		      	var criteria =  RECORD.getSearchCriteria("OR", operator, field, fieldTo, false);
		      	query += (query && criteria)?"AND":"";
		      	query += criteria;
		  	}
		  	if (RECORD.getMode() == Record.MODE_SEARCH_FT){
			    var docsSearchObj = document.getElementById("DocsSearch");
			    var docsSearchValue = docsSearchObj.value;
			    var docsAnnotsObj = document.getElementById("AnnotsSearch");
			    var docsAnnotsValue = docsAnnotsObj.value;
			    if (docsSearchValue) {
			      	if (query) {
			        	query = "(" + query + ") AND ";
			      	}
			      	query += "(cs_docs:(" + docsSearchValue + "))";
			    }
			    if(docsAnnotsValue){
			      	if (query) {
			        	query += " AND" ;
			      	}
			      	query += " (cs_annots:(" + docsAnnotsValue + "))";
			    }
			}
		}else if(searchType == "EXPERT"){
			var mode = RECORD.getMode();
  			var isGroup =  RECORD.getAttribute ("isGroup");
  			var intraOperator = document.getElementById("IntraOperator").value;
  			var record = RECORDSETS['RS1'].getNextRecordFromStartRecord(null, false);
  			while (record) {
    			var fieldsContainerId = record.getId() + ".FieldsContainer";
    			var fieldName = document.getElementById(fieldsContainerId).value;
    			var field = record.getField(fieldName);
    			var fieldTo = getFieldTo(record, fieldName);
    			var fieldOperatorId = record.getId() + ".Operator";
			    var operator = document.getElementById(fieldOperatorId).value;
			    var searchCriterion = record.getSearchCriteria(intraOperator, operator,  field, fieldTo, isGroup);
			    if (searchCriterion) {
			        searchCriterion = "(" + searchCriterion + ")";
			    }
			    
			    if (query) {
			      	var previousRecord = RECORDSETS['RS1'].getPrevRecordFromStartRecord(record, false);
			      	var interOperator = document.getElementById(previousRecord.getId() + ".InterOperator").value;
			      	query += (query && searchCriterion)?" " + interOperator + " ":"";
			    }
    			query+=searchCriterion;

    			record = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
  			}
  
		  	if (RECORD.getMode() == Record.MODE_SEARCH_FT){
		    	var docsSearchObj = document.getElementById("DocsSearch");
		    	var docsSearchValue = docsSearchObj.value;
		    	var docsAnnotsObj = document.getElementById("AnnotsSearch");
		    	var docsAnnotsValue = docsAnnotsObj.value;
		    	if (docsSearchValue) {
		      		if (query) {
		        		query = "(" + query + ") OR ";
		      		}
		      		query += "(cs_docs:(" + docsSearchValue + "))"
		    	}
		    	if(docsAnnotsValue){
			      	if (query) {
			        	query += " OR ";
			      	}
			      	query += " (cs_annots:(" + docsAnnotsValue + "))";
		    	}
		  	}
		}
		return query;
	}
	
	function changeSelectOptions(){
		var select = document.getElementById("Record.R1.Operator");
		select.options.length = 0;
		if(searchMode == "FT"){
			select.options[select.options.length] = new Option(':', ':');
			select.options[select.options.length] = new Option('[]', '[]');
			select.options[select.options.length] = new Option('{}', '{}');
		} else {
			select.options[select.options.length] = new Option('=', '=');
			select.options[select.options.length] = new Option('>', '>');
			select.options[select.options.length] = new Option('<', '<');
			select.options[select.options.length] = new Option('>=', '>=');
			select.options[select.options.length] = new Option('<=', '<=');
			select.options[select.options.length] = new Option('!=', '!=');
			select.options[select.options.length] = new Option('IS NULL', 'IS NULL');
			select.options[select.options.length] = new Option('IS NOT NULL', 'IS NOT NULL');
		}
	}
	
	function getRecord(recordId) {
	  	if (recordId == "R1") {
	      	return RECORD;
	  	}
	  	else return RECORDTO;
	}
	
	function getRecordSet(rsId) {
  		return RECORDSETS[rsId];
	}
	
	function addCriteria() {
  		var lastRecordIndex = RECORDSETS['RS1'].getLastRecordIndex(true)+1;
  
  		var criteria = RECORD.getObj().cloneNode(true);
  		changeCriteriaIds(criteria, lastRecordIndex);
  		RECORDSETS['RS1'].getObj().tBodies[0].appendChild(criteria);
  		var record = RECORDSETS['RS1'].getRecord(lastRecordIndex);
  
  		changeFieldFromRecord(record);
  
  		var prevRecord = RECORDSETS['RS1'].getPrevRecordFromStartRecord(record, false);
  		if (prevRecord) {
    		var interOperatorObj = document.getElementById(prevRecord.getId()+".InterOperator");
    		interOperatorObj.disabled = false;
  		}
  
  		var nextRecord = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
  		//var removeCriteriaObj = document.getElementById(record.getId()+".RemoveCriteria");
  		if (!prevRecord && !nextRecord) {
    		RECORDSETS['RS1'].setFirstRecordIndex(record.getIndex());
    		//removeCriteriaObj.style.display="none";
  		}
  		else {
    		//removeCriteriaObj.style.display="block";
  		}
  		return record;
	}

	function removeCriteria(obj) {
  		var objId = obj.id;
  		var idx = objId.lastIndexOf('.');
  		var recordId = objId.substr(0, idx);
		var record = Record.getFromId(recordId);
  		if (record.getIndex() == RECORDSETS['RS1'].getFirstRecordIndex()) {
			var nextRecord = RECORDSETS['RS1'].getNextRecordFromStartRecord(record, false);
			if (nextRecord) {
	  			RECORDSETS['RS1'].setFirstRecordIndex(nextRecord.getIndex());
			}
  		}
  		var tbody = record.getObj().parentNode;
  		tbody.removeChild(record.getObj());

  		var lastRecord = RECORDSETS['RS1'].getLastRecord(true);
  		if (lastRecord) {
    		var interOperatorId = lastRecord.getId()+".InterOperator";
    		var interOperatorObj = document.getElementById(interOperatorId);
    		interOperatorObj.disabled = true;
  		}
	}

	function removeAll() {
		if(RECORDSETS['RS1']){
	  		var tbody = RECORDSETS['RS1'].getObj().tBodies[0];
	  		var childs = tbody.childNodes;
	  		for (var i=childs.length-1; i>=0; i--) {
	    		tbody.removeChild(childs[i]);
	  		}
	  	}	
	}
	
	function changeCriteriaIds(obj, recordIndex) {
  		if (obj.id) {
      		obj.id = obj.id.replace("Record.R1", "RecordSet.RS1.R" + recordIndex);
      		obj.id = obj.id.replace("Record.R2", "RecordSet.RS2.R" + recordIndex);
  		}
  		var child = obj.firstChild;
  		while (child) {
    		changeCriteriaIds(child, recordIndex);
    		child = child.nextSibling;
  		}
	}
	
	function changeFieldFromRecord(record) {
  		var fieldsContainerId = record.getId() + ".FieldsContainer";
  		var obj = document.getElementById(fieldsContainerId);
  		changeField(obj, record);
	}

	function changeField(obj, record) {
  		var fieldName = obj.value;
  		if(!record) {
    		record = Record.getFromObj(obj);
  		}
  		var oldFieldName = record.getAttribute("currentFieldName");
  		
  		if (oldFieldName) {
    		record.getField(oldFieldName).getObj().style.display = "none";
    		var fieldTo = getFieldTo(record, oldFieldName);
    		fieldTo.getObj().style.display = "none";
  		}
  		
  		record.setAttribute("currentFieldName", fieldName);
  		record.getField(fieldName).getObj().style.display = "block";
  		
  		changeOperatorFromRecord(record);
  		
	}

	function changeOperatorFromRecord(record) {
  		var fieldsOperatorId = record.getId() + ".Operator";
  		var obj = document.getElementById(fieldsOperatorId);
  		changeOperator(obj, record);
	}

	function changeOperator(obj, record) {
  		var operator = obj.value;
  
  		if(!record) {
    		record = Record.getFromObj(obj);
  		}
  		var fieldName = record.getAttribute("currentFieldName");
  		var fieldTo = getFieldTo(record, fieldName);
  		if (operator == "[]" || operator == "{}") {
    		fieldTo.getObj().style.display = "block";
  		} 
  		else {
    		fieldTo.getObj().style.display = "none";
  		}
  
  		var fieldFrom = record.getField(fieldName)
  		if (operator == "IS NULL" || operator == "IS NOT NULL") {
     		fieldFrom.getObj().style.display = "none";
  		}
  		else {
     		fieldFrom.getObj().style.display = "block";
  		}
  
  		if (record.getMode() == Record.MODE_SEARCH_SQL) {
    		if (fieldTo.isMulti()) {
      			removeOptions(obj);
    		} else {
      			addOptions(obj)
    		}
  		}
  
	}

	function getFieldTo(record, fieldName) {
  		var fieldTo = null;
  		var recordIndex = record.getIndex();
  		var recordTo = RECORDSETS['RS2'].getRecord(recordIndex);
  		fieldTo = recordTo.getField(fieldName);
  		return fieldTo; 
	}

	function addOptions(obj, insertIndex)
	{
  		if (obj.options.length < 8) {
    		var o =new Option("<=","<=");
    		addOption(obj, o, 1)
    
    		o =new Option(">=",">=");
    		addOption(obj, o, 1)
    
    		o =new Option("<","<");
    		addOption(obj, o, 1)
    
    		o =new Option(">",">");
    		addOption(obj, o, 1)
  		} 
	}

	function addOption(obj, option, insertIndex) {
		obj.options.length++;
		for (var i=obj.options.length-1;i>insertIndex;i--) {
			var p=new Option(obj.options[i-1].text,obj.options[i-1].value);
			obj.options[i]=p;
		}
		obj.options[insertIndex]=option;
	}

	function removeOptions(obj)
	{
  		if (obj.options.length >= 8) {
    		for (var i=4; i>0; i--)
      			obj.options[i]=null;
  			}		
	}
	
	function clearFields(){
		document.getElementById("SearchCriteria").value = "";
		var fields = RECORD.getNonEmptyFields(false);
		for (var i=0; i<fields.length; i++) 
		{
			fields[i].clear();
		}
	}
	
	function doSearch(){
		window.parent.ManageSection('search');
		window.open("ShowPage?UseFM=yes&Template=apps/fld/templates/pli/frmList.htm","list");
	}
	
	function KeyCheck(e){
		var KeyID = (window.event) ? event.keyCode : e.keyCode;
		if(KeyID == "13"){
			doSearch();
		}
	}