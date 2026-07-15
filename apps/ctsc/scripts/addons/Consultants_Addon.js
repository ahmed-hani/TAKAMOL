/*
 * bea - this file was created to resolve issue m400
 * 
 */
var data = [];
data.push({"Function":"Add()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":"${tr.Add}"});
data.push({"Function":"Edit()","Image":"Edit.svg","FunctionType":"Javascript","Name":"Edit","Parameters":" ","ParentId":" ","Text":"${tr.Edit}"});
data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":"${tr.Delete}"});
data.push({"Id":"1","Function":"","Image":"","FunctionType":"Javascript","Name":"ConsultantTemplates","Parameters":" ","ParentId":" ","Text":"${tr.ConsultantTemplates}"});
data.push({"Id":"2", "Function":"CheckingTemplate()","Image":"","FunctionType":"Javascript","Name":"CheckingTemplate","Parameters":" ","ParentId":"1","Text":"${tr.CheckingTemplate}"});
data.push({"Id":"3","Function":"TransferTemplate()","Image":"","FunctionType":"Javascript","Name":"TransferTemplate","Parameters":" ","ParentId":"1","Text":"${tr.TransferTemplate}"});
//data.push({"Id":"4","Function":"ReturnTemplate()","Image":"","FunctionType":"Javascript","Name":"ReturnTemplate","Parameters":" ","ParentId":"1","Text":"${tr.ReturnTemplate}"});


//if (GetQueryString('ViewMode') != 'True' && GetQueryString('ViewMode') != 'true') {
	var rootUl = document.createElement("ul");
	rootUl.id = "site-toolbarId";
	rootUl.setAttribute("class", "site-toolbar");
	$("#tb_Actions").prepend($(rootUl));
	var viewMode = GetQueryString('ViewMode');
	CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

	var menus = [];

	for (var i = 0; i < data.length; i++) 
	{
		var image = data[i].Image;
		var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/css/Resources/Images/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
		menus.push(newContextMenu);
	}
//}

function Delete() 
{   	
	var selectedRow = table.rows('.selected').data();
	if (selectedRow.length > 0) {
		var Ids = [];
		for (var i = 0; i < selectedRow.length; i++)
		{
			Ids.push(selectedRow[i].DKEY);
		}
		window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
		{
			window.parent.ShowMask();
			var data = JSON.stringify({
				token: $("#TokenHidden").val(),
				Ids: Ids,
				dbName:"CTS",
				tableName:"CTS_CONSULTANTS_COMMENTS"
			});
			var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
			CallWebMethod(url, data, function (data) {
				window.parent.HideMask();
				RefreshGroup();
				//window.frames[window.name].RemoveSelectedRow();
			}, function (error) {
				
				window.parent.HideMask();
			},false);			
			RefreshGroup();
	   });
	}
	else 
	{
		window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
	}
}	

function Add()
{
	window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ConsultantForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name, 500, 400, "${tr.Add}", false, false,RefreshGroup);
	
}

function Edit()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.parent.Alert(resources_SelectOneRow);
	}
	else
	{
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', "GetRecords?UseFM=yes&Template=apps/ctsc/templates/Templates/ConsultantForm.html&DocumentId=" + $('#DocumentIdHidden').val() + "&parentFrame=" + window.name+  "&consultantFolderDkey=" + selectedRow[0].DKEY, 500, 400, "${tr.Edit}", false, false,RefreshGroup);
    }
}

function closeWindow()
{
	parent.closeWindow();
}

function RefreshGroup()
{
    totalDataTableRecords = "";
    var table = $('#MailDataTable').DataTable();
    table.destroy();
  	BuildDataTable();
}

function CheckingTemplate()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length == 0 || selectedRow.length > 1)
	{
		window.parent.Alert(resources_SelectOneRow);
	}
	else
	{
		// Check if document is currently at Minister Office
		var folderId = selectedRow[0].FOLDER_ID;
		var url = document.getElementById("ActionsUrlHidden").value + 'isdocumentinsideministeroffice&documentId='+folderId;
		$.ajax({
	        type: "POST",
	        url: url,
	        dataType: "json",
	        processData: true,
	        success: function (retVal) {
	        	
	        	if(retVal.Response != true)
	        	{
	        		Alert(resources_documentOutsideMinisterOffice);
	        		return false;
	        	}
	        	else
	        	{
	        		var newSubject = selectedRow[0].SUBJECT;
	        		if(newSubject == undefined)
	        		{
	        			newSubject = selectedRow[0].LABEL;
	        		}
	        		
		       		 var mainSubject = GetQueryString('subject');
		       		 var transSubject;
		       		 var data = JSON.stringify(table.rows('.selected').data()[0]);
		       		 var cons1 = selectedRow[0].CONSULTANT_ID;
		       		 var cons2 = selectedRow[0].CONSULTANT_UD;
		       		 var transType = selectedRow[0].TRANSFERTYPE;
		       		 
		       		 if (newSubject.length > 0)
		       		 {
		       			 transSubject = newSubject;
		       		 }
		       		 else
		       		 {
		       			 transSubject = mainSubject;
		       		 }
		       		 
		       		window.parent.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=apps/ctsc/templates/Templates/ConsultantCheckingTemplate.html&TransferId=" + GetQueryString('TransferId') + "&FolderId="+GetQueryString('DocumentId')+"&subject=" + transSubject+"&transType="+transType + "&consultantCommentId=" + selectedRow[0].DKEY + "&parentFrame=" + window.name + "&cons1=" + cons1 + "&cons2=" + cons2, 400, 300, "${tr.CheckingTemplate}", false, false,RefreshGroup);
	        	}
	        }
		});
		
		 
    }
}

function TransferTemplate()
{
	var transId = GetQueryString('TransferId');
	var selectedRow = table.rows('.selected').data();
	var consultantComment;
	var mainSubject = GetQueryString('subject');
	var link = "${sd.core-contextpath}/apps/PSD/images";
	 var transSubject;

    if (selectedRow.length == 1) 
    {	
    	
    	var newSubject = selectedRow[0].SUBJECT;
    
    	if(newSubject == undefined)
    	{
    		newSubject = selectedRow[0].LABEL;
    	}

  		 if (newSubject.length > 0)
   		 {
   			 transSubject = newSubject;
   		 }
   		 else
   		 {
   			 transSubject = mainSubject;
   		 }

    	// Check if document is currently at Minister Office
		var folderId = selectedRow[0].FOLDER_ID;
		var url = document.getElementById("ActionsUrlHidden").value + 'isdocumentinsideministeroffice&documentId='+folderId;
		$.ajax({
	        type: "POST",
	        url: url,
	        dataType: "json",
	        processData: true,
	        success: function (retVal) {
	        	
	        	if(retVal.Response != true)
	        	{
	        		Alert(resources_documentOutsideMinisterOffice);
	        		return false;
	        	}
	        	else
	        	{
	        		var data = table.rows('.selected').data()[0];
		            consultantComment = data.CONSULTANT_COMMENT;
		            var sessionUser = "${se.ctsUserFullName}";
		        	var paramNames = "transferId,consComment,subject,link,fullname";
		        	var paramValues = transId+","+consultantComment+","+transSubject+","+link + "," + sessionUser;
		        	var url = "CTSC?C=showreport&UseFM=yes&output=Pdf&SignatureInfo=false&UserInfo=false&code=transferReport&paramNames="+paramNames+"&paramValues="+paramValues;
		            window.open(url);
	        	}
	        }
		});
        
    }else
    {
    	window.parent.Alert(resources_SelectOneRow);
    }
}

function ReturnTemplate()
{
	{
		var selectedRow = table.rows('.selected').data();
		
		if(selectedRow.length == 0 || selectedRow.length > 1)
		{
			window.parent.Alert(resources_SelectOneRow);
		}
		else
		{
			window.parent.OpenWindow('DialogIframe', 'DialogDiv', "ShowPage?UseFM=yes&Template=apps/ctsc/templates/Templates/ConsultantReturnTemplate.html&TransferId=" + GetQueryString('TransferId') + "&subject=" + GetQueryString('subject') + "&consultantCommentId=" + selectedRow[0].DKEY + "&parentFrame=" + window.name, 400, 300, "${tr.CheckingTemplate}", false, false,RefreshGroup);
	    }
	}
	
}


