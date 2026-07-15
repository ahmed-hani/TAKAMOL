function openDataRoom(drKey){
	var formSend = document.forms.send;
	formSend.DRKey.value = drKey;
	formSend.submit();  		
}

function removeDRM(drKey){
	var formDelete = document.forms.deleteDR;
	formDelete.DRKey.value = drKey;
	formDelete.submit();  		

}

function openOneRecordFrame(dbname, tbname, dkey){
   	var left = (screen.width/2)-(710/2);
	var top = (screen.height/2)-(550/2);
	var url = "GetRecords?Template=Records/frmOneRecord.htm&Mode=SHOW&DBName="+dbname+"&TableName="+tbname+"&Code="+dkey;
	window.open(url , "","toolbar=no, location=no,width=710,height=550,scrollbars=yes,top="+top+",left="+left);
  }
  
if (!String.prototype.trim) {
	String.prototype.trim = function() {
  		return this.replace(/^\s+|\s+$/g,'');
 	}
}

  