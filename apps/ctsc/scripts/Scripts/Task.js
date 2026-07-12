var PreviousStructureName;
var PreviousUserName;
var calendarLanguage = 'en';    
var calendarType = 'gregorian';  
var CurrentBaseDocument = [];
var transferId = GetQueryString('TransferId');
var isAccepted = GetQueryString('isAccepted');


function acceptTransferIn() {
	var transferIds = [];
	transferIds.push(transferId);
   	var data = JSON.stringify(transferIds);
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'accepttransfers&transferIds='+data,
        cache: false,
        type:"POST",
        success:function(data)
        {
        	//$("#isAccepted").val(1);
        	
        	var h=$(location).attr("href");
        	h=h.replace('isAccepted=', 'isAccepted=1');
        	h=h.replace('ViewMode=true', 'ViewMode=');
        	window.location.href=""+h;
        	 BuildMainMenu();
        	 $('#tb_Actions').show();
        	//refreshGrid();
        }
		}).fail(function (xhr) {
        Alert(resources_CallFailed);
    });
}

$(document).ready(function () {
	$('#DocumentIdHidden').val(GetQueryString('DocumentId'))
	$('#DocumentCatgeoryHidden').val(GetQueryString('DocumentCategoryId'))
	$('#StatusIdHidden').val(GetQueryString('StatusId'))
	$('#TransferIdHidden').val(GetQueryString('TransferId'))
	$('#ViewModeHidden').val(GetQueryString('ViewMode'))
	$("#DelegatedUserGtIdHidden").val(GetQueryString('delegationGctId'))
	$("#DelegatedUserStcGtIdHidden").val(GetQueryString('delegationDeptId'))
	$("#IsElectronicHidden").val(GetQueryString('Electronic')); 
    ShowMask();
	
	var userId= $('#TokenHidden').val();
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMainMenu();
    } else {
        $('#tb_Actions').hide();
    }
    if ( GetQueryString('isAccepted') != '1' && GetQueryString('DocumentCategoryId') == 'Incoming'){
  	  BuildMainMenuWithOnlyAcceptMenu();
  	 $('#tb_Actions_AcceptedButon').show();
  }else{
  	 $('#3234').show();
  }
    debugger;
    
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetTransferById&token=' + document.getElementById('TokenHidden').value + '&transferId=' + document.getElementById("TransferIdHidden").value + '&loadDocument=true' + '&delegateId='+ $('#DelegatedUserGtIdHidden').val() + '&documentId='+ $('#DocumentIdHidden').val() + '&documentCatgeory='+ $('#DocumentCatgeoryHidden').val()
    }).then(function (result) {    	
   	  $("#myTable").html("");
      var tr ="";
      
      var obj = result; 
      
      for (var i = 0; i < obj.length; i++) {
  		 for (var x = 0; x < obj[i].length; x++) {
  	 		  for (var index in obj[i][x]) {
  	 			  if ('FROM_USER' == index  ) {
  	 				PreviousUserName = obj[i][x][index];
  	 			  } else if ('FROM_DEPT' == index) {
  	 				PreviousStructureName = obj[i][x][index];
  	 			  } else {
 	 	 	 		 tr+="<tr>";
 	 	 	         tr+="<td style='font-weight: bold;'> <i>" + index + "</i></td>";
 	 	 	         tr+="<td style='word-break: break-word !important;'>" + obj[i][x][index] + "<div  class='clearfix'></div></td>";
 	 	 	         tr+="</tr>";
 	 			  }
 	 		  }
 		  }  
 	  }
 	 
 	  $("#myTable").append(tr);
 	  
 	  HideMask();
 	  $('#form1').show();
    });
    $('#tb_Actions > ul > li ul > li.has-children').hover(function () {
        if (($(this).closest('form')[0].clientWidth - ($(this).parent("ul")[0].clientWidth + $(this).parent().offset().left)) > $(this).children('ul')[0].clientWidth) {
            $(this).find('ul').css("right", "auto");
            $(this).find('ul').css("left", "calc(100%)");
        }
        else {
            $(this).find('ul').css("right", "calc(100%)");
        }
    });
    $('#2167').hide(); 
    $('#2168').hide();
    
	var prv = $('#OutHidden').val();;
	
	if(prv=='' || prv == "undefined" || prv == 'false'){
		$('#2166').hide();		
	}

    var categoryDoc = $('#DocumentCatgeoryHidden').val();
    if(categoryDoc == "Decision" || categoryDoc =="Circular")
	{
    	 $('#SingleReceivingEntity').hide();
    	 $('#TransferFromPos').hide();
    	 $('#TransferToTr').hide();
    	 $('#Tr3').hide();
    	 $('#DueDateTr').hide();
    	 $('#TransferDueDateTr').hide();
    	 $('#PurposeTr').hide();
    	 $('#InstrutionTr').hide();
	}
    
    if ($("#tb_Actions").is(':hidden')) {
        $("#TasksMainContainer").css("height", "calc(100% - 20px)");
    }
    });


function BuildMainMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'Tasks.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
}
/*Created by abdabughazaleh // to only show accepted button*/
function BuildMainMenuWithOnlyAcceptMenu() {
    BuildMenu(document.getElementById('TokenHidden').value, 'Tasks.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions_AcceptedButon');
}

// ???? ??? ?????? ??????
function ReplyPreviousUser() {
    window.parent.ReplyPreviousUser(PreviousUserName);
}


//  ???? ??? ????? ??????
function ReplyPreviousStructure() {
    window.parent.ReplyPreviousStructure(PreviousStructureName);
}

//  ???? ??? ??????
function ReplyAll() {
    window.parent.ReplyAll();
}

//?????
function Transfer() {
	var url = showPage + 'Templates/TransfersInlineForm.html&UseFM=yes&FrameName=' + GetQueryString('FrameName') + '&DocumentIds=' + $('#DocumentIdHidden').val() + '&TransferIds=' + $('#TransferIdHidden').val() + '&StatusId=' + +$('#StatusIdHidden').val() + '&CategoryId=' + $('#DocumentCatgeoryHidden').val() + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val() + "&delegationDeptId=" + $('#DelegatedUserStcGtIdHidden').val()+"&isElectronic="+$('#IsElectronicHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 1000, 520, resources_MultipleTransfer, false, false);
}

// ????? 
function Complete() {
    window.parent.CompleteDocumentOrTask();
}

//  ????? ???? ?? ???? ?? ????/ ?????? ??? --  ????????? ???????
function CreateOutgoingFromIncomingByFile() {
	sessionStorage.archiveConfirm="false";
	window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
		sessionStorage.archiveConfirm="true";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromWhere="+$("#DocumentCatgeoryHidden").val()+"&DocumentIdTask=fromInbox&nodeId="+$("#DelegatedUserGtIdHidden").val()+"&fromIncoming=1";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	}, function () {
		sessionStorage.archiveConfirm="false";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromWhere="+$("#DocumentCatgeoryHidden").val()+"&DocumentIdTask=fromInbox&nodeId="+$("#DelegatedUserGtIdHidden").val()+"&fromIncoming=1";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	});
}

//????? ???? ?? ???? ?????? ?????
function CreateOutgoingFromIncomingByTemplate() {
	var width = $(window.parent).width();
	var height = $(window.parent).height();
	var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=1";
	sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
}

// ????? ???? ????? - ????? ???????
function GenerateSingle() {
	if(window.parent.frames['ifr_AttachementsTab'].OriginalMailExists() == false)
		window.parent.ShowAlert('warning', resources_Warning, resources_NoOriginalMailFound);
	else
        PrepareForSignature(false);		
}

//????? ???? ??? ??? - ????? ???????
function GenerateMultiple() {
	if(window.parent.frames['ifr_AttachementsTab'].OriginalMailExists() == false)
		window.parent.ShowAlert('warning', resources_Warning, resources_NoOriginalMailFound);
	else
        PrepareForSignature(true);
}

// ??????? ?????? ??????
function RestoreOriginalMail() {
    window.parent.ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RestoreOriginalMail&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&categoryId=' + document.getElementById("DocumentCatgeoryHidden").value
    }).then(function (result) {
        if (result == 'true') {
            window.parent.LoadViewer();
            window.parent.RefreshAttachementTree();
        } else {
            Alert(resources_OriginalMailIsntPDF);
        }
        window.parent.HideMask();
    }).fail(function () {
        Alert(resources_OriginalMailIsntPDF);
        window.parent.HideMask();
    });
}

//????? ???? - ????????? ???????? 
function CreateOutgoing() {
     window.parent.ShowConfirmation(resources_Recall, resources_ArchiveIncomingCorrespondece, function () {
    	 createDirectOutGoing("true");
     }, function () {
    	 return true;
     });
}

function createDirectOutGoing(archiveConfirm){
	
    var xhr = new XMLHttpRequest();
    var fd = new FormData();
    fd.append("token", $("#TokenHidden").val());
    fd.append("documentId", $('#DocumentIdHidden').val());
    fd.append("fromWhere", GetQueryString('DocumentCategoryId'));
    fd.append(document.getElementById("ActionsUrlHidden").value , "CreateDirectOutGoing");
    fd.append("DocumentIdTask", "fromInbox");
    fd.append("TransferId", GetQueryString('TransferId'));
    fd.append("delegatedUserGctId", "0");
    fd.append("archiveConfirm", archiveConfirm);
   
    xhr.open("POST", document.getElementById("ActionsUrlHidden").value+"CreateDirectOutGoing");
    xhr.onreadystatechange = function() {
	  if (xhr.readyState == 4 && xhr.status == 200) {
		  var response = jQuery.parseJSON(xhr.responseText);
		  
		  var width = $(window.parent).width();
  		  var height = $(window.parent).height();
		  var urlTemp = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId='+response.documentID+'&TransferId='+response.TransferId+'&FolderView='+response.FolderView+'&DocumentCategoryId=Outgoing&StatusId=Created';
    	  window.parent.parent.OpenWindow("DialogIframe","DialogDiv", urlTemp, width, height,window["resources_NewOutgoingCorrespondence"], false, false);
    	  window.parent.parent.parent.parent.RefreshTree();
	  }
    }
    xhr.send(fd);
}

//????? ???? ?? ????? ?????? ???  - ????????? ????????
function CreateOutgoingFromInternalByFile() {
	sessionStorage.archiveConfirm="false";
	window.parent.ShowConfirmation(resources_Recall, resources_ArchiveInternalCorrespondece, function () {
		sessionStorage.archiveConfirm="true";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	}, function () {
		sessionStorage.archiveConfirm="false";
		var width = $(window.parent).width();
		var height = $(window.parent.parent).height();
		var url = showPage + "Templates/Capture.html&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
		window.top.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	});
}

// ????? ???? ?? ????? ?????? ?????  - ????????? ????????
function CreateOutgoingFromInternalByTemplate() {
	 var width = $(window.parent).width();
	 var height = $(window.parent).height();
	 var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=0";
	 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
}

// ????????? ???????
function PrintReceipt() {
    var url = 'ReportViewer.html&UseFM=yes&ReportName=ReceiptReport&ShowParameter=False&Params=DocumentId=' + $('#DocumentIdHidden').val() + '$ContactGctId=' + $('#ContactGcIdHidden').val() + '$StructureGctId=' + $('#StructureGcIdHidden').val();
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 580, resources_ReceiptForm, false, false);
}



//---------------------------------//Noted//-----------------------------------------------//

// ????? ???? ?? ???? 
function CreateInternalFromIncoming() {
    var width = $(window.parent).width();
    var height = $(window.parent).height();
    sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(CurrentBaseDocument));
    var url = showPage + "Templates/TemplatesForm.html&UseFM=yes&documentCategory=Internal&TemplateFolderEntryName=InternalTemplatesPath&HeaderText=" + resources_NewInternalCorrespondence + "&NodeRootText=Internal&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&TransferId=" + $('#TransferIdHidden').val() + "&fromIncoming=1";
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewInternalCorrespondence, false, false);
}

// ????? ???? ?? ????
function CreateOutgoingFromIncoming() {
    ShowMask();
    var category = $('#DocumentCatgeoryHidden').val();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateCorrespondenceByTemplate&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category + '&transferID=' + $('#TransferIdHidden').val() ,
        cache: false
    }).then(function (data) {
        HideMask();
        var url = showPage + 'Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + data + '&DocumentCategoryId=' + category + '&StatusId=46';
        window.location = url;

    }).fail(function (xhr) {
        HideMask();
    });
}

function PrepareForSignature(generateMultiple) {

    window.parent.ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrepareForSignature&token=' + document.getElementById("TokenHidden").value + '&documentId=' + document.getElementById("DocumentIdHidden").value + '&generateMultiple=' + generateMultiple,
    }).then(function () {
        window.parent.HideMask();
        window.parent.LoadViewer();
        window.parent.RefreshAttachementTree();
    });

}

function Proceed() {
    window.parent.Proceed($('#TransferIdHidden').val());
}

var isShown = false;
function ShowBarcode() {
    if (isShown) {
        $("#BarCodeTr").hide();
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/down.png");
        $("#ResultsText").text(resources_ShowBarcode);
        isShown = false;
    } else {
        $("#BarCodeTr").show();
        $("#ResultsIcon").attr("src", "apps/ctsc/images/Resources/up.png");
        $("#ResultsText").text(resources_HideBarcode);
        isShown = true;
    }
}

function CompleteAndArchive() {
        var url = showPage + "Templates/ArchiveToDMSPage.html&UseFM=yes&DocumentId=" + document.getElementById("DocumentIdHidden").value + "&DocumentCategoryId=" + document.getElementById("DocumentCatgeoryHidden").value + "&TransferId=" + $('#TransferIdHidden').val();
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 600, resources_CompleteAndArchive, false, false);
}

function ChooseFillingPlan(){
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage
				+ 'Templates/FillingPlanForm.html&UseFM=yes&DocumentCategoryId=' + GetQueryString('DocumentCategoryId') + '&StatusId=' + $('#StatusIdHidden').val(), 500, 500,
				resources_ChooseFilingPlan, false, false);
}


function FillFilingPlanFromControl(id, name) {	
	
	var storeObj = {};
	storeObj.id="FILING_PLAN_ID"
		store.push(storeObj);
	document.getElementById("FILING_PLAN_ID").value = id;
	var mainId=	document.getElementById("filingPlan").value;
	$('#'+mainId).val(name.replace(/#/gi, "/"));
}

function ClearFillingPlan(obj)
{
	document.getElementById(obj.getAttribute("mainColumn")).value ="";
}

function respondToOriginalFolderRequest(action) {
	var requestId = $("#DocumentIdHidden").val();
	var formData = {};
	formData.DKEY = requestId;
	var confirmMessage;
	if (action === "approve") {
		formData.userLanguage = document.getElementById("LanguageHidden").value;
		
		triggerCheck(formData);
		window.originalRequestApproveDialog(
				formData,
				function(formData){
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value + 'approveoriginalfolderrequest&data=' + JSON.stringify(formData),
						cache: false,
						type:"POST",
						success:function(formData) {
							window.parent.RefreshTree();
						}
					});
				},
    			function (xhr) {
					//Alert(resources_CallFailed);
				}					
		)
	} else if (action === "reject") {
		window.originalRequestReject(
				formData,
				function(formData){
					$.ajax({
						url: document.getElementById("ActionsUrlHidden").value + 'rejectoriginalfolderrequest&data=' + JSON.stringify(formData),
						cache: false,
						type:"POST",
						success:function(formData) {
							window.top.RefreshTree();
						}
					});
				},
    			function (xhr) {
					//Alert(resources_CallFailed);
				}
			)
	} else if (action === "close") {
		window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage
				+ 'Templates/FillingPlanForm.html&UseFM=yes&requestId=' + requestId, 500, 500,
				resources_ChooseFilingPlan, false, false);
	}
}

function requestOriginalFolder() {
	var iselectronic = window.parent.document.getElementById("Electronic").value;
	if(iselectronic != 'true'){    		
		window.parent.ShowAlert('error', resources_Warning, resources_SelectedMustElectronic);
	}else{
		var jsonData = {};
		jsonData.token = document.getElementById("TokenHidden").value;
		jsonData.delegateUserGctId = document.getElementById("DelegatedUserGtIdHidden").value;
		jsonData.delegateStructureGctId = document.getElementById("DelegatedUserStcGtIdHidden").value;
		jsonData.documentId = document.getElementById("DocumentIdHidden").value;
		jsonData.transfers = document.getElementById("TransferIdHidden").value;
		jsonData.fromWhere = GetQueryString('fromWhere')!=null?GetQueryString('fromWhere'):"";  
		jsonData.userLanguage = document.getElementById("LanguageHidden").value;
		window.parent.originalFolderRequestDialog(
			jsonData,    	
			function(data) {
				$.ajax({
					url: document.getElementById("ActionsUrlHidden").value + 'originalfolderrequest&data=' + JSON.stringify(data),
					cache: false,
					type:"POST",
					success:function(data) {
						window.top.RefreshTree();
					},
					fail: function(ex) {
						console.log("Failed to submit Original Folder Request: " + ex);
					}
				});
			},
			function (xhr) {
				// canceled ..
			}
		);
	}
}