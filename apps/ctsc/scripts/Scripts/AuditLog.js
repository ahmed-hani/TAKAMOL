$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'));
$('#StatusIdHidden').val(GetQueryString('StatusId'));
$('#ViewModeHidden').val(GetQueryString('ViewMode'));
var language = document.getElementById("LanguageIdHidden").value;
var currentDataObj = [];
$(document).ready(function () { 
	 var url = document.getElementById("ActionsUrlHidden").value + 'viewfolderauditlog';
     var data = JSON.stringify({
         token: $("#TokenHidden").val(),
         folderId: GetQueryString('folderId')
     });
     CallWebMethod(url, data, function (returnedData) {
         LoadTable(returnedData);
         HideMask();
     }, function (error) {
    	 alert("error" + error);
     });
});

function buildTable(tableData) {
	var table = new Tabulator("#AuditLogMainContainer", {
		data:tableData,           
		layout:"fitColumns",      
		responsiveLayout:"hide",  
		tooltips:true,            
		addRowPos:"top",          
		history:true,             
		pagination:"local",       
		paginationSize:10,        
		movableColumns:true,     
		resizableRows:true,      
		initialSort:[             
			{column:"actionDate", dir:"desc"},
		],
		columns:[                 //define the table columns
			{title:resources_ModifiedBy, field:"userCode"},
			{title:resources_FirstName, field:"firstName"},
			{title:resources_ModifiedDate, field:"actionDate", align:"center"},
		],
		rowFormatter:function(rowData) {
			 //create and style holder elements
		       var holderEl = document.createElement("div");
		       var tableEl = document.createElement("div");

		       holderEl.style.boxSizing = "border-box";
		       holderEl.style.padding = "10px 30px 10px 10px";
		       holderEl.style.borderTop = "1px solid #333";
		       holderEl.style.borderBotom = "1px solid #333";
		       holderEl.style.background = "#ddd";

		       tableEl.style.border = "1px solid #333";

		       holderEl.appendChild(tableEl);

		       rowData.getElement().appendChild(holderEl);

		       var subTable = new Tabulator(tableEl, {
		           layout:"fitColumns",
		           data:rowData.getData().modifiedFields,
		           columns:[
		           {title:resources_ModifiedField, field:"modifiedField"},
		           {title:resources_From, field:"modifiedFrom"},
		           {title:resources_To, field:"modifiedTo"},
		           ]
		       })
		}

	});
}

function LoadTable(data) {
	currentDataObj = data;
	buildTable(currentDataObj);
	//buildTableManually(currentDataObj)
}

function buildTableManually(data) {
    currentDataObj = data;
    
    var table = document.createElement("table");
    var thead = table.createTHead();
    var headerTR = thead.insertRow(0);
    
	var modifiedByTH = headerTR.insertCell(-1);
	modifiedByTH.innerHTML = "Modified By";
	headerTR.appendChild(modifiedByTH);
	
	var firstNameTH = headerTR.insertCell(-1);
	firstNameTH.innerHTML = "First Name";
	headerTR.appendChild(firstNameTH);
	
	
	var modifiedOnTH = headerTR.insertCell(-1);
	modifiedOnTH.innerHTML = "Modified On";
	headerTR.appendChild(modifiedOnTH);
	
	var modifiedFieldsTH = headerTR.insertCell(-1);
	modifiedFieldsTH.innerHTML = "Modified Field(s)";
	headerTR.appendChild(modifiedFieldsTH);
    
    for (var i = 0; i < currentDataObj.length; i++) {
    	var record = currentDataObj[i];
    	
    	var tr = table.insertRow(-1);
    	
    	var modifiedByTD = tr.insertCell(-1);
    	modifiedByTD.innerHTML = record["userCode"];
    	
    	var firstNameTD = tr.insertCell(-1);
    	firstNameTD.innerHTML = record["firstName"];
    	
    	var modifiedOn = tr.insertCell(-1);
    	modifiedOn.innerHTML = record["actionDate"];    	

    	var modifiedFieldsCell = tr.insertCell(-1);
    	
    	var fieldsTBL = document.createElement("table");
    	var fieldsTHead = fieldsTBL.createTHead();
    	var fieldsHeaderTR = fieldsTHead.insertRow(0);
    	
    	var modifiedFieldTH = fieldsHeaderTR.insertCell(-1);
    	modifiedFieldTH.innrHTML = "Modified Field";
    	fieldsHeaderTR.appendChild(modifiedFieldTH);
    	
    	var fromTH = fieldsHeaderTR.insertCell(-1);
    	fromTH.innerHTML = "From";
    	fieldsHeaderTR.appendChild(fromTH);
    	
    	var toTH = fieldsHeaderTR.insertCell(-1);
    	toTH.innerHTML = "To";
    	fieldsHeaderTR.appendChild(toTH);
    	
    	var modifiedFieldsArray = record["modifiedFields"];
    	for (var j = 0; j < modifiedFieldsArray.length; j++) {
    		var fieldTR = fieldsTBL.insertRow(-1);
    		
    		var modifiedFieldTD = fieldTR.insertCell(-1);
    		modifiedFieldTD.innerHTML = modifiedFieldsArray[j].modifiedField;
    		
    		var fromTD = fieldTR.insertCell(-1);
    		fromTD.innerHTML = modifiedFieldsArray[j].modifiedFrom;
    		
    		var toTD = fieldTR.insertCell(-1);
    		toTD.innerHTML = modifiedFieldsArray[j].modifiedTo;
    	}
    	
    	modifiedFieldsCell.append(fieldsTBL);
    	
    }
    
    document.getElementById("AuditLogMainContainer").append(table);
}
