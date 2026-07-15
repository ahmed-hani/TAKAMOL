	function editPage() {
		  var url = "apps/dms/templates/Properties/FolderProperties.html&NODEID=${NODEID}&DBName=DMS&Code=${Code}&CONTENTTYPE=${CONTENTTYPE}&TableName=DMSNODE_CTTYPE2&CSRFId=${CSRFId}&mode=Edit&isFolderProperties=true&formType=update";
//			var url = "apps/dms/templates/Properties/ViewFolderProperties.html&NODEID=" + node.id + "&UseFM=yes&DBName=DMS&Code="+recordKey+"&CONTENTTYPE="+contentTypeId+"&TableName=DMSFOLDER&CSRFId=${CSRFId}&NODE_NAME="+nodeName+"&contentTypeFolderName="+contentTypeFolderName;
		  window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '500', '550', "Edit Properties "+"${NODEName}",false,function(){/* close handler*/},true);

					}
		
	function CancelDialog() {
			window.parent.CloseDialog(0);
		
	}