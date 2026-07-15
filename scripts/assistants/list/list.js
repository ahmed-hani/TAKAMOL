

var FIELD = null

function doOnload() {
  FIELD = Assistants.getCurrentField(window);
  selectValues();
}






function fselect(obj, idx){
  var isMulti = FIELD.isMulti();
  
  if (isMulti) {
    var checkObj = document.getElementById("check_" + idx);
    if (checkObj) {
      checkObj.checked =  !checkObj.checked;
    }
  }
  else {
    var ret= new Object;
    ret.value=obj.getAttribute('csValue');
    ret.label=obj.getAttribute('csLabel');
    FIELD.setControlValue(ret);
    Assistants.closeAssistant(window);    
  }
}


function fUpdate(){
  var isMulti = FIELD.isMulti();
  if (isMulti) {
    var formItems = document.forms.Items;
    var selectedValues = new Array();
    var selectedLabels = new Array();
    var j=0;
    for (var i = 0, j=0; i < formItems.elements.length; i++) {
	      var elt = formItems.elements[i];

	      if (elt.tagName == 'INPUT' && elt.type == 'checkbox' && elt.checked) {
	       	selectedValues[j] = elt.value;
          	selectedLabels[j++]=elt.getAttribute('csLabel');
        }
    }
      var ret= new Object;
      ret.values=selectedValues;
      ret.labels=selectedLabels;
	  FIELD.setControlValue(ret);
  }
	Assistants.closeAssistant(window);    
}


function fNew(tableDesc, listName){
  var vQuery = prompt ("${tr.EnterANewValueForTheList} " + listName+". ${tr.Ex_idvalue}","");
  if (vQuery != '' && vQuery != null ) {
    vQuery=vQuery.replace(/^[\s]+/g,"");
    vQuery=vQuery.replace(/[\s]+$/g,"");
    
    
    var strRedirect = document.URL;
    strRedirect += "&Refresh=yes"
    strRedirect = strRedirect.replace (/&/g, ';');
    strRedirect = escape (strRedirect);
    
    var params = 'AddItemToList?DBName=${DBName}'
           + '&TableName=CSLISTS'
           + '&InsertTableName=CSLISTS'
           + '&ListName=' + listName
           + '&Item=' + vQuery
           + '&redirect=' + strRedirect
           
    new Ajax.Updater($("all"), "AddItemToList", {method: 'post', evalScripts: true, parameters: params});
    
    
    
    
    
  }
}
  
  

function selectValues(){
  var isMulti = FIELD.isMulti();
  if (isMulti) {
    var values = FIELD.getRealValues();
	  if (values){
	    var formItems = document.forms.Items;
	    for (var i = 0; i < formItems.elements.length; i++) {
	      var elt = formItems.elements[i];
	      if (elt.tagName == 'INPUT' && elt.type == 'checkbox') {
    			if (elt.value != undefined ){
      			var n = values.length;
      			for (var z = 0; z < n; z++) {
              if (elt.value == values[z]) {
                elt.checked = true ;
              }
      			}
          }
			  }
			}
	  }
	}
}
