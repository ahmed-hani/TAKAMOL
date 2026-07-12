


var REQUESTS = new Array();
var REQUESTINDEX = 0;
var RECORD = null;

function doOnload() {
  RECORD = new Record();
  queryMode = Record.MODE_SEARCH_SQL;
  RECORD.init('R1', queryMode);	
  
  //RS = new RecordSet("RS1");
  if("${searchVal}"!=""){
  	sendQueryToServer("${searchVal}");
  	document.getElementById('Request').value = "${searchVal}";
  }
  document.getElementById('Request').focus();
}
function sendQuery(e){

  var obj = e.srcElement;
  if (!obj) {
    obj = e.target;
  }
  var criteria = obj.value;
  var query=criteria.replace(/^\s+|\s+$/g, '');
    if (criteria.length >0) {
    REQUESTS.push(query);
    setTimeout('sendLastestQuery()', 500);
  }
}



function sendLastestQuery() {

  if(REQUESTINDEX==REQUESTS.length-1) {
    window.open("ShowPage?Template=Records/wait.htm", "frmAssistantLink_result"),
    sendQueryToServerAndClean();
  }
  else {
    REQUESTINDEX++;
  }

}


function sendQueryToServerAndClean() {
   sendQueryToServer(REQUESTS[REQUESTINDEX]);
   REQUESTS = new Array();
   REQUESTINDEX=0;
}



function sendQueryToServer(criteria){
  var ids="${ids}";
  var sWhere="";
  if( ids != "" ){  
  	sWhere = "${DKEY} not in("+ids+")";
  }
  
   form = document.forms.sqlForm;
  if(criteria!="%"){  
  if(criteria.lastIndexOf('%') != criteria.length-1) {
        criteria += '%';
      }
   sWhere = (sWhere!="")?sWhere+" AND ":"";
   	var fields = RECORD.getAllFields();
    for (var i=0; i<fields.length; i++) {
      var field = fields[i];
      field.setRealValue(criteria);
    }
    sWhere = RECORD.getSearchQuery("OR", "OR");
  }
  form.Where.value = sWhere;
  form.submit();
  
}

function setTxtVal(usercode, dkey){
	var objID ='${objId}';
	parent.window.opener.document.getElementById(objID).value=usercode;
	parent.window.opener.document.getElementById(objID).setAttribute('dkey', dkey);
	if(objID.indexOf('topTxtU')!=-1){
		parent.window.opener.setAllUsers(usercode, dkey);
	}
	parent.window.close();
}

function setToAllUsers(){
	parent.window.opener.document.getElementById('${objId}').value="${tr.All}";
	parent.window.opener.document.getElementById('${objId}').setAttribute('dkey', "");
	
	parent.window.close();
}

	

