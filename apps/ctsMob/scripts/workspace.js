$(document).ready(function () {
	debugger
	$("#workspace_container").css("height",($(window).height() - $("#div_menulist").height()));
	$("#maindiv_record").css("height",($(window).height() - $("#div_menulist").height()));
	var workspaceTitle = "";
	if(mode == 'Created'){
		type = "${tr.NewCorrespondence}" + " " + type;
	}
	else
	{
		type="";
	}
	var workspaceTitle = "<span class='workspace-title'>"+ type;
	if(refNb != "") workspaceTitle += " | "+refNb;
	if(label != "") workspaceTitle += " | "+label;
	workspaceTitle += "</span>";
	
	parent.fillLinkText(workspaceTitle,parent.document.getElementById("oldTypeClicked").value);
	
    $.ajax({
        url: 'CTSMOB?C=settransopened&transferId=' + transferId,
        cache: false,
        success: function(data) {}
    });
	
	buildBottomMenu();
	if(mode == 'Created') {fillDivsOnLoad();}
	else { fillContainer($("#Tasks")[0]);}
});

function buildBottomMenu(){
	if(mode == 'Created')
	{
		var buttons ='<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Attachments" title="'+resources_AttachmentsM+'">'
		+'<i class="glyphicon glyphicon-paperclip workButtons"></i><span class="workButtons">'+resources_AttachmentsM+'</span></span>'
		+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="AttributesCreation" link="" title="'+resources_Attributes+'">'
		+'<i class="glyphicon glyphicon-folder-open workButtons"></i><span class="workButtons">'+resources_Attributes+'</span></span>';
	}
	else{
		if(mode == 'Inbox' || mode == 'PresonalInbox')
		{
			var buttons ='<span name="menu" class="btn btn-default custombox"  role="button" onclick="fillContainer(this)" id="Tasks" title="'+resources_myTransfer+'">'
			+'<i class="glyphicon glyphicon-info-sign workButtons"></i><span class="workButtons">'+resources_myTransfer+'</span></span>'
			+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Attributes" link="" title="'+resources_Attributes+'">'
			+'<i class="glyphicon glyphicon-folder-open workButtons"></i><span class="workButtons">'+resources_Attributes+'</span></span>';
			
			buttons+='<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Send" title="'+resources_Send+'">'
			+'<i class="glyphicon glyphicon-send workButtons"></i><span class="workButtons">'+resources_Send+'</span></span>'
			+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Return" title="'+resources_reply+'">'
			+'<i class="glyphicon glyphicon-retweet workButtons"></i><span class="workButtons">'+resources_reply+'</span></span>';
			
			
			buttons+='<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Attachments" title="'+resources_AttachmentsM+'">'
			+'<i class="glyphicon glyphicon-paperclip workButtons"></i><span class="workButtons">'+resources_AttachmentsM+'</span></span>'
			+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Tracking" title="'+resources_Tracking+'">'
			+'<i class="glyphicon glyphicon-dashboard workButtons"></i><span class="workButtons">'+resources_Tracking+'</span></span>';
		}
		else
		{
			if(mode == 'Sent' || mode == 'Closed')
			{
				var buttons ='<span name="menu" class="btn btn-default custombox"  role="button" onclick="fillContainer(this)" id="Tasks" title="'+resources_myTransfer+'">'
				+'<i class="glyphicon glyphicon-info-sign workButtons"></i><span class="workButtons">'+resources_myTransfer+'</span></span>'
				+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Attributes" link="" title="'+resources_Attributes+'">'
				+'<i class="glyphicon glyphicon-folder-open workButtons"></i><span class="workButtons">'+resources_Attributes+'</span></span>';
				buttons+='<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Attachments" title="'+resources_AttachmentsM+'">'
				+'<i class="glyphicon glyphicon-paperclip workButtons"></i><span class="workButtons">'+resources_AttachmentsM+'</span></span>'
				+'<span name="menu" class="btn btn-default custombox" role="button" onclick="fillContainer(this)" id="Tracking" title="'+resources_Tracking+'">'
				+'<i class="glyphicon glyphicon-dashboard workButtons"></i><span class="workButtons">'+resources_Tracking+'</span></span>';
				
				
			}
		}
	}
	$("#div_menulist").html(buttons);
}

function fillContainer(obj){
	debugger
	if(mode=='PresonalInbox' || mode =='Closed')
	{
		mode='Inbox';
	}
	var link = "";
	if(obj.id == "Tasks")
		link = "ShowPageCustom?Template=apps/ctsMob/templates/Tasks.html&UseFM=yes&TransferId="+transferId+"&DocumentId=" +documentId+"&NodeName="+GetQueryString('NodeName')+"&documentCatgeory="+GetQueryString('documentCatgeory');
	else if(obj.id == "Attributes")
		link = "ShowPageDF?UseFM=yes&DBName=CTS&TableName="+folderView+"_MOB&Code="+documentId+"&Template=Records/frmRecord.htm&IsUKFieldAlpha=false&DisplayToolbar=false";
	else if(obj.id == "Attachments")
		link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/Attachements.html&UseFM=yes&DocumentId=" +documentId+"&TransferId="+transferId+"&mode="+mode;
	else if(obj.id == "Tracking")
		link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/transferTrackingTable.htm&DocumentId=" +documentId;
	else if(obj.id == "Send")
		link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/TransferForm.htm&TransferId="+transferId+"&DocumentId=" +documentId+"&action="+resources_Send;
	else if(obj.id == "Return")
		link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/ReplyForm.htm&TransferId="+transferId+"&DocumentId=" +documentId+"&action="+resources_ReplyToPreviousStructure
		      +"&transferFromDept="+ encodeURI(transferFromDept);
	else if(obj.id == "AttributesCreation")
		link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/CreateForm.htm&TransferId="+transferId+"&DocumentId=" +documentId+"&action="+resources_Send;
	if(mode == 'Created')
	{
		if(obj.id == "Attachments")
		{
			$("#AttachmentsDiv").css("display","block");
			$("#AttributesCreationDiv").css("display","none");
		}
		else if(obj.id == "AttributesCreation")
		{
			$("#AttachmentsDiv").css("display","none");
			$("#AttributesCreationDiv").css("display","block");
		}
	}
	else if( mode == 'Inbox' || 
	(mode == 'Sent' && ((obj.id == "Tasks") || (obj.id == "Attributes") || (obj.id == "Tracking") || (obj.id == "Attachments")))){
		$("#workspace_container").html('<iframe id="'+obj.id+'Iframe" class="mobIframe" src="'+link+'">');
		$(".mobIframe").css("height",($(window).height() - $("#div_menulist").height()));
	}
}

function fillDivsOnLoad(){
	var link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/CreateForm.htm&TransferId="+transferId+"&DocumentId=" +documentId+"&action="+resources_Send;
	$("#AttributesCreationDiv").html('<iframe id="AttributesCreationIframe" class="mobIframe" src="'+link+'">');

	var link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/Attachements.html&UseFM=yes&DocumentId=" +documentId+"&TransferId="+transferId+"&mode="+mode;
	$("#AttachmentsDiv").html('<iframe id="AttachmentsIframe" class="mobIframe" src="'+link+'">');
	$(".mobIframe").css("height",($(window).height() - $("#div_menulist").height()));
	$("#AttributesCreationDiv").css("display","block");
}

function refreshCreatedAttach(){
	var link = "GetRecords?UseFM=yes&Template=apps/ctsMob/templates/Templates/Attachements.html&UseFM=yes&DocumentId=" +documentId+"&TransferId="+transferId+"&mode="+mode;
	$("#AttachmentsDiv").html('<iframe id="AttachmentsIframe" class="mobIframe" src="'+link+'">');
	$(".mobIframe").css("height",($(window).height() - $("#div_menulist").height()));
}
