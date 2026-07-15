var enableMinorVersion = "true";
var canDeleteVersion = "true";

function innerDone(innerTable)
{
	window.parent.hideLoading();
}

$(document).ready(function ()
{});

function ReBuildGrid()
{
	window.location.href = window.location.href;
}
var table;

function BuildGrid(dataSource)
{}

function DeleteAllVersions() {
	
	window.parent.parent.confirmMessage(resources_Confirm,
			resources_DeleteQuestion, resources_Yes, false, function() {
				var url = j2eServerConnector;
				var data = {
					"docID" : getQuerystring("fileId", ""),
					"nodeId" : getQuerystring("folderId", ""),
					"s_cmd" : "deleteallversions"
				};
				
				CallWebMethod(url, data, function(retVal) {
					if (retVal.d == 1) {
						GetMainParentWindow(window).alertMessage("${tr.Finish}", "${tr.OperationSuccess}","${tr.Ok}");
						window.location.href = window.location.href;
					} else {
						GetMainParentWindow(window).alertMessage("${tr.Warning}", "${tr.OperationFailure}","${tr.Ok}");
					}
				}, function(fail) {
					GetMainParentWindow(window).alertMessage("${tr.Warning}","${tr.OperationFailure}".fail, "${tr.Ok}");
				});
			});
}


function DeleteMinorsVersions()
{
	window.parent.parent.confirmMessage(resources_Confirm, resources_DeleteQuestion, resources_Yes, false, function ()
	{
		var url = j2eServerConnector;
		var data = {
			"docID": getQuerystring("fileId", ""),
			"nodeId": getQuerystring("folderId", ""),
			"s_cmd": "deleteminorversions"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == 1)
			{
				GetMainParentWindow(window).alertMessage("${tr.Finish}", "${tr.OperationSuccess}","${tr.Ok}");
				window.location.href = window.location.href;
			}
			else
			{
				GetMainParentWindow(window).alertMessage("${tr.Warning}","${tr.NoMinorVersionsToDelete}", "${tr.Ok}");
				
			}
		}, function (fail) {
			GetMainParentWindow(window).alertMessage("${tr.Warning}","${tr.NoMinorVersionsToDelete}".fail, "${tr.Ok}");
			
		});
	});
}

function OpenVersionDocument(a, event, versionId)
{
	var url = "ManageVersions.aspx/GetVerionPath";
	CallWebMethod(url, JSON.stringify(
	{
		versionId: versionId,
		fileId: fileId
	}), function (retVal)
	{
		var result = JSON.parse(retVal.d);
		if (IsImage(result[0]) || result[0].toLowerCase() == "pdf" || result[0].toLowerCase() == "txt")
		{
			window.open(siteUrl + "/" + result[1]);
		}
		else
		{
			a.href = siteUrl + "/" + result[1];
			DispDocItemExWithServerRedirect(a, event, "FALSE", "FALSE", "FALSE", "SharePoint.OpenDocuments", "1", "");
		}
	}, function (response)
	{
		window.parent.alertMessage(resources_Warning, response.error.toString(), resources_Ok);
	});
}

function IsImage(ext)
{
	ext = ext.toLowerCase();
	if (ext == "jpg" || ext == "anim" || ext == "apng" || ext == "bmp" || ext == "gif" || ext == "hdri" || ext == "hevc" || ext == "icer" || ext == "icns" || ext == "jng" || ext == "jpeg" || ext == "png" || ext == "xpm")
	{
		return true;
	}
	else
	{
		return false;
	}
}

function ViewVersionProperties(ObjTableName, ContentTypeDKEY ,DocumentInfosLabel,ICON,DataCreat,CreaatedBy,ContentTypeTableID ,LastModified,CheckedOutLabel,ContentTypeRecordID ,HDSDATALSTID, LastModifiedBy )
{


   var url = "apps/dms/templates/Properties/NewViewItemProperties.html&DBName=DMS&TableName=" +ObjTableName
    +"&choosenContent="+ContentTypeDKEY
    
    +"&DocumentTitleLabel="+DocumentInfosLabel
    +"&icon="+ICON
    +"&DocumentInfosLabel="+DocumentInfosLabel
    +"&CreatedBy="+CreaatedBy
    +"&CreatedOn="+DataCreat
    +"&LastModifiedBy="
    +"&LastModifiedOn="+LastModified
    +"&CheckedOutLabel="+CheckedOutLabel
 
    +"&NODEID="+getQuerystring("folderId", "")
    +"&Code="+ContentTypeRecordID
    +"&hdsListRecord="+HDSDATALSTID;
 
   window.parent.OpenDialog('DialogIframe', 'DialogDiv', url, '1000', '600', '${tr.ViewProperties}', false,function(){/* close handler*/},true);
  
  
 

}

function DeleteVersion(versionId,connectorContentTypeDKEY,fileId)
{
	
	window.parent.parent.confirmMessage("${tr.Confirm}", "${tr.AreYouSureYouWantToDelete?}", "${tr.Ok}", false, function ()
	{
		var url = j2eServerConnector;
		var data = {
			versionId: versionId,
			connectorContentTypeId:connectorContentTypeDKEY,
			"record":fileId,
			"s_cmd": "deleteversion"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1")
			{
				window.parent.parent.alertMessage(resources_Finish, "${tr.OperationSucceeded}", resources_Ok);
				window.location.href = window.location.href;
			}
			else
			{
				window.parent.parent.alertMessage(resources_Warning, "${tr.OperationFailure}", resources_Ok);
			}
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);

		});
	});
}

function RestoreVersion(versionId,contentTypeDKEY,fileId)
{
	window.parent.parent.confirmMessage("${tr.Confirm}", "${tr.SureRestore}", "${tr.Ok}", false, function ()
	{
		
		var url = j2eServerConnector;
		var data = {
			versionId: versionId,
			"record":fileId,
			contentTypeDKEY:contentTypeDKEY,
			"s_cmd": "restoreversion"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1")
			{
				window.parent.parent.alertMessage(resources_Finish, "${tr.OperationSuccess}", resources_Ok);
				window.location.href = window.location.href;
			}
			else
			{
				if (retVal.d == "2") window.parent.parent.alertMessage(resources_Warning, "${tr.CheckedOutFirst}", resources_Ok);
				else window.parent.parent.alertMessage(resources_Warning, "${tr.OperationFailure}", resources_Ok);
			}
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);

		});
	});
}


function RestoreRecordVersion(hdsDataLst,versionMaj,versionMin,versionMdf)
{
	window.parent.parent.confirmMessage("${tr.Confirm}", "${tr.SureRestore}", "${tr.Ok}", false, function ()
	{
		
		var url = j2eServerConnector;
		var data = {
				hdsDataLst:hdsDataLst,
				versionMaj:versionMaj,
				versionMin:versionMin,
				versionMdf:versionMdf,
			"s_cmd": "restorerecordversion"
		};
		CallWebMethod(url, data, function (retVal)
		{
			if (retVal.d == "1")
			{
				window.parent.parent.alertMessage(resources_Finish, "${tr.OperationSuccess}", resources_Ok);
				window.location.href = window.location.href;
			}
			else
			{
				if (retVal.d == "2") window.parent.parent.alertMessage(resources_Warning, "${tr.CheckedOutFirst}", resources_Ok);
				else window.parent.parent.alertMessage(resources_Warning, "${tr.OperationFailure}", resources_Ok);
			}
		}, function (fail) {
			 alertMessage(resources_Warning, fail.responseText, resources_Ok);

		});
	});
}




