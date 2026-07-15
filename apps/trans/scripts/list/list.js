var isMulti ='${Multi}';

function doOnload() {
  selectValues();
}

function fselect(obj, idx){
    var ret= new Object;
    ret.value=obj.getAttribute('csValue');
    window.parent.opener.document.getElementById("${id}").value=ret.value;
    window.close();
}


function fUpdate(){
    var formItems = document.forms.Items;
    var ret = "";
    for (var i = 0; i < formItems.elements.length; i++) {
	      var elt = formItems.elements[i];

	      if (elt.tagName == 'INPUT' && elt.type == 'checkbox' && elt.checked) {
	    	  if(ret.length>0){
	    		  ret +="/";
	    	  }
	    	  ret+= elt.value;
        }
    }
    window.parent.opener.document.getElementById("${id}").value=ret;
    window.close();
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
  if (isMulti) {
    var values = window.parent.opener.document.getElementById("${id}").value;
    var val = values.split("/");
	  if (values){
	    var formItems = document.forms.Items;
	    for (var i = 0; i < formItems.elements.length; i++) {
	      var elt = formItems.elements[i];
	      if (elt.tagName == 'INPUT' && elt.type == 'checkbox') {
    			if (elt.value != undefined ){
      			var n = values.length;
      			for (var z = 0; z < val.length; z++) {
              if (elt.value == val[z]) {
                elt.checked = true ;
              }
      			}
          }
			  }
			}
	  }
	}
}
