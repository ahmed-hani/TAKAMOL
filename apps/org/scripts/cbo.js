function deleteFolder(){
		if(confirm('${tr.deletethisfolder?}')){
			var form         = document.forms.deletefolder;
			form.folderDKEY.value  = document.getElementById('firstfielddkey').value;
			alert("delted folder dkey " + form.folderDKEY.value );
			form.submit();
		}
	}
	
function editFolder(){
	var code = document.getElementById('firstfielddkey').value;
   vURL = "ShowPage?Template=/apps/org/templates/Records/frmUpdate.htm&TableName=CSCONTACTSFOLDER&DBName=dPortal&UseFM=yes&Code="+code;
   window.open(vURL, "cboList");
	}
	
	
function openFolder(criteria , orderDirection){
		if(criteria == "all"){
			criteria = '%';
		}
		var form               = document.forms.openFolder;
		form.folderDKEY.value  = document.getElementById('firstfielddkey').value;
		criteria +="( DISPLAYNAME :( " + criteria+"%" + ")) AND ( FOLDERID :( "+ document.getElementById('firstfielddkey').value+ "))" ;		
		form.criteria.value    = criteria;
		form.orderDirection.value    =  orderDirection;
		form.pageNb.value    =  pageNb;
		//form.submit();
		alert("query " +query);
	}

