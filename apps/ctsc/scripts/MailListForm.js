var Store = [];
var SelectedIndex;
var CurrentPage = 1;
var oldval = 500;

var CCedPurpose = 29;
var HighPriority = 3;
var showPage = "ShowPage?Template=apps/ctsc/templates/";


$("#NodeIdHidden").val(GetQueryString('NodeId'));
$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('CTSC?C='); 
$("#ContactGcIdHidden").val("${se.ctsUserId}");
$("#ContactNameHidden").val("${se.ctsUserFullName}");
$("#RecallNotificationHidden").val("True");

//$("ContactGcIdHidden").val(GetQueryString('ContactGcId'))

function FillHiddenValues()
{ 
if($("#NodeIdHidden").val()!=undefined){	
	$.ajax({
		url: "CTSC",
		data: {
	    	"C" : "fillhiddenvalues",
	    	"nodeId" : $("#NodeIdHidden").val(), 
			"token"  :  $("#TokenHidden").val()
    	},
        type: 'POST',
        cache: false,
	    success: function(data)
	    {
	    	var values = [];
	    	values = data; 
	    	$('#DocumentCatgeoryHidden').val(values[0].CategoryName);
	    	$('#StatusIdHidden').val(values[0].StatusName);
	    	 
	        BuildGrid();
	        ShowRecallNotification();
	        BuildMainMenu();
	        Search();   
    $('#tb_Actions .site-toolbar li ul li').click(function () {
        $('#tb_Actions .site-toolbar li.SelectedStatus').removeClass('SelectedStatus');
        $(this).addClass('SelectedStatus');
    });
    	},
    	failure: function(errMsg) 
    	{
    	}
	});
}
}

$(document).ready(function () {
    FillHiddenValues();
    $('#searchfield').on('keydown', function(e) {
	    if (e.which == 13) {
	    	e.preventDefault();
	    }
	});
});

$(window.parent).on('resize', function (event) {
    window.parent.ResizeDialog($(window.parent).width(), $(window.parent).height());
    var table = $("#MailDataTable").DataTable();
    table.columns.adjust().draw();
});

window.onresize = function (event) {
    //RefreshMainToolbar();
    ResizeRightPanelContent();
};

function ShowRecallNotification() {
    if ($('#RecallNotificationHidden').val() == 'True') {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'UserNotificationsCount&token=' + document.getElementById("TokenHidden").value
        }).then(function (count) {
            if (parseInt(count) > 0) {
                var text = resources_YouHave + " " + count + " " + resources_NotificationsClickToShow;
                $.notify(text,
                    {
                        className: 'info',
                        globalPosition: "bottom right",
                        hideAnimation: 'slideUp',
                        autoHideDelay: 5000,
                    });
                $(document).on('click', '.notifyjs-bootstrap-info', function () {
                    window.parent.OpenWindow('DialogIframe', 'DialogDiv', showPage + 'Templates/RecallNotificationForm.html&UseFM=yes', 500, 350, resources_Notifications, false, false);
                    $(this).trigger('notify-hide');
                });
            }
        });

    }
}

function BuildGrid() {

    Store = [];
    var methodName;

    var data;
    var records = parseInt(GetQueryString('Count')) + 1;
    $('#DelegatedUserGtIdHidden').val(GetQueryString("delegationGctId"));
    //var records = recordsCount;//parseInt($('#slider').attr('data-slider').split('.')[0]) + 1;
    if ($('#DelegatedUserGtIdHidden').val() !== '') {
        //methodName = 'DelegatedInboxNode?token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + $('#DelegatedUserGtIdHidden').val();
        methodName = document.getElementById("ActionsUrlHidden").value + "DelegatedInboxNode";
        data = JSON.stringify({
            token: $("#TokenHidden").val(),
            delegatedGctId: GetQueryString('delegationGctId'),
            nodeId: $("#NodeIdHidden").val(),
            recordNumber: 0,
            pageSize: records
        });
    } else {
        //methodName = 'InboxNode?token=' + document.getElementById("TokenHidden").value;
        methodName = document.getElementById("ActionsUrlHidden").value + "InboxNode";
        data = JSON.stringify({
            token: $("#TokenHidden").val(),
            nodeId: $("#NodeIdHidden").val(),
            recordNumber: 0,
            pageSize: records
        });
    }
    CallWebMethod(methodName, data, function (data) {
        var columns = []; // Get columns dynamically from data
        if(data.InboxNodeResult != undefined)
        	{
        	columns = GetColumns(data.InboxNodeResult);
        	BuildDataGrid(columns, data.InboxNodeResult, "MailDataTable");
        	}
        else
        	{
        	columns = GetColumns(data.DelegatedInboxNodeResult);
        	BuildDataGrid(columns, data.DelegatedInboxNodeResult, "MailDataTable");
        ReDrawGridColumns();
		}
        
    }, function (error) {
        window.parent.ShowAlert("error", resources_Error, resources_AnErrorOccured);
    });


}

function GetColumnsFromDb(data) {
    var columns = [];
    columns.push({
        "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });

    columns.push({
        "title": '',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });
    for (var i = 0; i < data.length; i++) {
        columns.push({
            title: eval(data[i].Text),
            data: data[i].Name,
            searchable: data[i].Searchable,
            type: data[i].Type,
            visible: data[i].ShowColumn
        });
    }
    return columns;
}
function GetColumns() { // this function is temporary until we retrieve the columns from the view
    var columns = [];
    columns.push({
        "title": '<input name="select_all" id="SelectAllCheckBox" value="1" type="checkbox" style="border: 0px;">',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });

    columns.push({
        "title": '',
        "data": '',
        "type": "text",
        "searchable": false,
        "visible": true
    });

    columns.push({
        "title": resources_ReferenceNumber,
        "data": 'BaseDocument.ReferenceNumber',
        "type": "text",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_Subject,
        "data": 'BaseDocument.Subject',
        "type": "text",
        "searchable": true,
        "visible": true
    });

    columns.push({
        "title": resources_From,
        "data": 'TransferSentByStructure.FullName',
        "searchable": true,
        "type": "correspondenceFrom",
        "visible": true
    });

    columns.push({
        "title": resources_To,
        "data": 'TransferReceivedByStructure.FullName',
        "searchable": true,
        "type": "correspondenceTo",
        "visible": true
    });

    columns.push({
        "title": resources_Purpose,
        "data": 'Purpose.Text',
        "searchable": true,
        "type": "text",
        "visible": true
    });

    columns.push({
        "title": resources_Privacy,
        "data": 'BaseDocument.PrivacyState.Text',
        "searchable": true,
        "type": "text",
        "visible": true
    });

    columns.push({
        "title": resources_Instructions,
        "data": 'TransferDescription',
        "searchable": true,
        "type": "text",
        "visible": true
    });

    columns.push({
        "title": resources_TransferDueDate,
        "data": 'TransferDueDate',
        "searchable": true,
        "type": "text",
        "visible": true

    });
    columns.push({
        "title": resources_TransferDate,
        "data": 'TransferDate',
        "searchable": true,
        "type": "text",
        "visible": true

    });
    columns.push({
        "title": resources_RegisterDate,
        "data": 'BaseDocument.RegisterDate',
        "searchable": true,
        "type": "text",
        "visible": true

    });
    return columns;
}

function BuildMainMenu() {
	
    //BuildMenu(document.getElementById('TokenHidden').value, 'MailListForm.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
	alert("BuildMainMenu + MailListFrom");
	alert(document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + document.getElementById('TokenHidden').value + '&viewName=MailListForm.html&categoryId=' + document.getElementById('DocumentCatgeoryHidden').value + '&statusId=' + document.getElementById('StatusIdHidden').value);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ViewActions&token=' + document.getElementById('TokenHidden').value + '&viewName=MailListForm.html&categoryId=' + document.getElementById('DocumentCatgeoryHidden').value + '&statusId=' + document.getElementById('StatusIdHidden').value,
        async: false
    }).then(function (data) {
        var rootUl = document.createElement("ul");
        rootUl.id = "site-toolbarId";
        rootUl.setAttribute("class", "site-toolbar");
        $("#tb_Actions").prepend($(rootUl));
        CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

        var menus = [];

        for (var i = 0; i < data.length; i++) {
        	if(data[i].Name == 'CreateOutgoingByFile')
        		data[i].Text = 'Outgoing By File';
        	if(data[i].Name == 'CreateOutgoingByTemplate')
        		data[i].Text = 'Outgoing By Template';
            if (data[i].Name != 'CreateOutgoing' && data[i].Function != '' && data[i].Name != 'ShowAll' && data[i].Name != 'SendFax' && data[i].Name != 'Export Correspondence' && data[i].Name != 'ShowRead' && data[i].Name != 'ShowCced'
                && data[i].Name != 'ShowNew' && data[i].Name != 'ShowOverdue' && (document.getElementById('StatusIdHidden').value == "Inbox" || (data[i].Name != 'MultipleNote' && data[i].Name != 'MultipleTransfer'))) {
                var image = data[i].Image;
                if (image == '') {
                    image = 'SearchSmall.png';
                }
                var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/images/Resources/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
                menus.push(newContextMenu);
            }
        }
        $(document).contextmenu({
            delegate: ".dataTable td",
            menu: menus,
            select: function (event, ui) {
                eval(ui.cmd);
            },
            beforeOpen: function (event, ui) {
                var $menu = ui.menu,
                    $target = ui.target,
                    extraData = ui.extraData;
                ui.menu.zIndex(9999);
            }
        });

    });

}

function BuildMoreButton(ulMenu) {
    var mainLi = document.createElement("li");
    mainLi.setAttribute("id", "MoreDropdown");
    mainLi.setAttribute("class", "dialog-input-button SeparatorBorder");
    var mainAnchor = document.createElement('a');
    $(mainAnchor).text(resources_More);
    var mainIcon = document.createElement('i');
    mainIcon.setAttribute("class", "mainGridMenuIcons fa fa-lg MoreIcon");
    mainIcon.setAttribute("title", resources_More);
    var ulSubMenu = document.createElement('ul');
    ulSubMenu.setAttribute("id", "MoreOptionsList");
    $(ulSubMenu).addClass("ui-menu MoreOptionsList");
    $(mainLi).append($(mainIcon));
    $(mainLi).append($(mainAnchor));
    $(mainLi).append($(ulSubMenu));
    $(ulMenu).append($(mainLi));
}

function Delete() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length > 0) {
        var documentIds = [];
        for (var i = 0; i < selectedRow.length; i++) {
            documentIds.push(selectedRow[i].BaseDocument.DocumentId);
        }
        window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function () {
            window.parent.DeleteCorrespondence(documentIds, window.name);
            //table.rows('.selected').remove();
        });
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function LockUnlock() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = selectedRow[0];
     if (data.Purpose.Value != 29 && data.TransferType != 'CC') {
        if (data.TransferredToContact=="false") {
            if (data.IsLocked=='true') {
                var gctId = '';
                var receiverName = '';
                if (data.TransferReceivedByUser != null) {
                    gctId = data.TransferReceivedByUser.GctId;
                    if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                        receiverName = data.TransferReceivedByUser.FullNameAr;
                    } else {
                        receiverName = data.TransferReceivedByUser.FullName;
                    }
                }
                if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                          window.parent.ShowConfirmation(resources_Unlock, resources_UnlockTransferConfirmation, function () { window.parent.Lock(data.TransferId, false, window.name, $('#DelegatedUserGtIdHidden').val()); }, null);
       		    }
                else {
                    Alert(resources_LockedBy + receiverName);
                }
            }
            else {
                    window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                        window.parent.Lock(data.TransferId, true, window.name, $('#DelegatedUserGtIdHidden').val());
                    }, null);
                }
            }
            else {
                Alert(resources_TransferSentDirectly);
            }
        } else {
            Alert(resources_CantLockCCedTransfer);
        }
    }
    else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function OpenDocument(documentId, transferId, statusId, categoryId, categoryName, transferto, locked, transferToContact, purposeId, isRead, transferType) {
	var url = showPage + "Templates/DocumentMainPage.html&CSRFId=${se.CSRFId}&UseFM=yes&FrameName=" + window.name + "&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();   
 //  var url = "Templates/DocumentMainPage.html?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + $('#DelegatedUserGtIdHidden').val();
    var viewMode = document.getElementById('ViewModeHidden').value;
    if(transferToContact == "false" && statusId == "Sent"){
    	viewMode = 'True';
    	url += "&ViewMode=" + viewMode;
    	window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), categoryName, false, false);
    }
    else{
    	
    if ((transferToContact =="true" || statusId == "Created" || ($('#DelegatedUserGtIdHidden').val() == transferto && transferto !== '' && transferto != null) || transferto == document.getElementById('ContactGcIdHidden').value)) {
        if (purposeId == 29 || transferType == "CC") {
            viewMode = 'True';
        }
        url += "&ViewMode=" + viewMode;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), categoryName, false, false);
    } else {
        if ((locked == "true" && transferto != document.getElementById('ContactGcIdHidden').value && transferto !== '') || viewMode == 'True' || purposeId == 29) {
            window.parent.ShowConfirmation(resources_ViewMode, resources_OpenInViewModeConfirmation, function () {
                url += "&ViewMode=true";
                window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), categoryName, false, false);
            }, null, true);
        } else if (locked == "true" && (transferto == document.getElementById('ContactGcIdHidden').value || transferto === '' || transferto == null)) {
            url += "&ViewMode=" + viewMode;
            window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), categoryName, false, false);
        } else {
            window.parent.ShowConfirmation(resources_Lock, resources_LockTransferConfirmation, function () {
                window.parent.LockUnlock(documentId,
                    transferId,
                    statusId,
                    categoryId,
                    categoryName,
                    transferto, true, false, window.name, purposeId, $('#DelegatedUserGtIdHidden').val());
            },
                    function () {
                        window.parent.LockUnlock(documentId,
                        transferId,
                        statusId,
                        categoryId,
                        categoryName,
                        transferto, true, true, window.name, purposeId, $('#DelegatedUserGtIdHidden').val());
                    });
        }
    }
    }
    /*if (isRead != "true") {
        if ((transferto === '' || transferto == parseInt(document.getElementById('ContactGcIdHidden').value)) && statusId == "Inbox") {
            var methodName = document.getElementById("ActionsUrlHidden").value + "OpenTransfer";
            var data = JSON.stringify({
                token: $("#TokenHidden").val(),
                transferId: transferId
            });
            CallWebMethod(methodName, data, function (data) {
                ChangeStatusIcon(true);
            }, function (error) {
                window.parent.ShowAlert("error", resources_Error, resources_AnErrorOccured);
            });
        }
    }*/
}

function DissmissCopy() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
//        var isValid = false;
//        if (data.IsLocked=='true') {
//            var receiverName = '';
//            if (data.TransferReceivedByUser != null) {
//                var gctId = data.TransferReceivedByUser.GctId;
//                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
//                    receiverName = data.TransferReceivedByUser.FullNameAr;
//                } else {
//                    receiverName = data.TransferReceivedByUser.FullName;
//                }
//                if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
//                    isValid = true;
//                }
//                else {
//                    Alert(resources_LockedBy + receiverName);
//                }
//            }
//        } else {
            isValid = true;
//        }
        if (isValid) {
            if (data.Purpose.Value == CCedPurpose || data.TransferType == "CC") {
            	 window.parent.ShowConfirmation(resources_DismissLetter, resources_DismissTransferConfirmation, function () {
                     window.parent.DissmissCopy(data.TransferId, window.name);
                 });
            } else {
            	Alert(resources_CantDismissTransfer);
            }
        }
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function VisualTrack() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var url = showPage +"Templates/TransferVisualTracking.html&UseFM=yes&DKey=" + data.BaseDocument.DocumentId;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_VisualTracking, false, false);
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function DispatchLetter() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var url = showPage +"Templates/DispatchLetter.html&UseFM=yes&TransferId="+data.TransferId+"&DocumentId=" + data.BaseDocument.DocumentId + '&Subject=' + data.BaseDocument.Subject;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 800, 560, resources_DispatchLetter, false, false);
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function SendFax() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var url = showPage +"Templates/SendFaxForm.html&UseFM=yes&DocumentId=" + data.BaseDocument.DocumentId;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 400, 200, resources_SendFax, false, false);
    } else {
        Alert(resources_SelectOnlyOneRow);
    }
}

function Complete() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        var isValid = false;
        if (data.IsLocked=="true") {
            var receiverName = '';
            if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
                if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
                    receiverName = data.TransferReceivedByUser.FullNameAr;
                } else {
                    receiverName = data.TransferReceivedByUser.FullName;
                }
                if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                    isValid = true;
                }
                else {
                    Alert(resources_LockedBy + receiverName);
                }
            }
        } else {
            isValid = true;
        }
        if (isValid) {
            var gctId = '';
            if (data.TransferReceivedByUser != null) {
                gctId = data.TransferReceivedByUser.GctId;
            }
            if (data.Purpose.Value != 29 && data.TransferType != 'CC') {
                var delegate = '';
                if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                    delegate = document.getElementById("DelegatedUserGtIdHidden").value;
                } else {
                    delegate = 0;
                }
                //window.parent.ShowConfirmation(resources_Complete, resources_CompleteConfirmation, function () { window.parent.CompleteDocumentOrTaskFunction(data.TransferId, delegate, gctId, window.name); }, null);


                var referenceNumber = data.BaseDocument.ReferenceNumber;
                if (referenceNumber == null) {
                    Alert('Register before complete');
                }
                else {
                    //LoadViewer();
                    window.parent.messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
                        if (inputValue !== false) {
                            CompeletDraftCorrespondence(inputValue, data);
                        }
                    });
                }


            } else {
                Alert(resources_CcedAlert);
            }
        }
    }
    else{
    	var count = selectedRow.length;
    	if (selectedRow.length > 1) {
    		 var data = table.rows('.selected').data();
    	        var canComplete = true;
    	        for(var i=0 ; i<data.length ; i++){
    	        	if ((data[i].IsLocked=="true" && (data[i].TransferReceivedByUser.GctId!=$('#ContactGcIdHidden').val() && data[i].TransferReceivedByUser.GctId!=$('#DelegatedUserGtIdHidden').val())) || data[i].Purpose.Value == 29 || data[i].TransferType == 'CC' || data[i].BaseDocument.ReferenceNumber == null) {
    	        		canComplete = false;
    	        	}
    	        }
    	        if (canComplete) {
    	            window.parent.messagePrompt(resources_Alert, resources_CompleteConfirmation, "", function (inputValue) {
    	                if (inputValue !== false) {
    	                	for(var i=0 ; i<data.length ; i++){
    	                		CompeletDraftCorrespondence(inputValue, data[i],count);
    	                		count=count-1;
    	                	}
    	                }
    	            });
    	        }
    	        else{
    	        	window.parent.ShowAlert('error', resources_Warning, resources_CannotCompletePleaseCheckTheLockedCorrespondences);
    	        }
    	}
    	else{
    		window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    	}
    }
}
var filterText = "";
function Search() {
    $('#searchfield').on('input', function () {
        if ($("#MailDataTable tbody tr").length > 0) {
            filterText = this.value;
            $("#MailDataTable").DataTable().draw();
        }
    });
}

function CompeletDraftCorrespondence(text, data,count) {
    var delegate;
    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
    } else {
        delegate = 0;
    }
    var data = {
        token: document.getElementById("TokenHidden").value,
        documentId: data.BaseDocument.DocumentId,
        note: text,
        transferId: data.TransferId ,
        delegatedUserGctId: delegate
    };
    var postedData = JSON.stringify(data);
    $.ajax({
        type: "POST",
        url: document.getElementById("ActionsUrlHidden").value + 'CompeletDraftCorrespondence',
        data: JSON.parse(postedData),
        processData: true,
    }).then(function () {
        window.parent.sweetAlert.close();
        if(count==1){
        	window.parent.RefreshTree();
        	RebuildGrid();
        }
    });
}


function FilterByStatus(isAll, isOverdue, isCced, isNew, isRead) {
    overDueFilter = isOverdue;
    CCedFilter = isCced;
    newFilter = isNew;
    readFilter = isRead;
    allFilter = isAll;
    $("#MailDataTable").DataTable().draw();
}
var allFilter = true;
function ShowAll() {
    FilterByStatus(true, false, false, false, false);
}
var readFilter = false;
function ShowRead() {
    FilterByStatus(false, false, false, false, true);
}
var newFilter = false;
function ShowNew() {
    FilterByStatus(false, false, false, true, false);
}
var CCedFilter = false;
function ShowCced() {
    FilterByStatus(false, false, true, false, false);
}
var overDueFilter = false;
function ShowOverdue() {
    FilterByStatus(false, true, false, false, false);
}

$.fn.dataTable.ext.search.push(
    function (settings, data, dataIndex) {
//    	console.log(settings.aoData[dataIndex]._aData)
//    	console.log(settings.aoData[dataIndex]._aData.BaseDocument.DueDate)
        var transferDueDate = new Date(2017, 1, 1);
        if (settings.aoData[dataIndex]._aData.BaseDocument.DueDate != '' && settings.aoData[dataIndex]._aData.BaseDocument.DueDate != null) {
//            transferDueDate = new Date(settings.aoData[dataIndex]._aData.TransferDueDate.replace(/-/g, "/"));
            transferDueDate = new Date(settings.aoData[dataIndex]._aData.BaseDocument.DueDate.replace(/-/g, "/"));
        }
        var currentDate = new Date();
        if( settings.aoData[dataIndex]._aData.Purpose.Value == 29  ||  settings.aoData[dataIndex]._aData.TransferType == "CC" )
        	var isCced = true;
        
        var isRead = settings.aoData[dataIndex]._aData.IsRead;

        var isValidFilter = false;

        if (transferDueDate.setHours(0, 0, 0) < currentDate.setHours(0, 0, 0) && overDueFilter) {
            isValidFilter = true;
        }
        if (isCced && CCedFilter) {
            isValidFilter = true;
        }
        if (isRead=="true" && readFilter) {
            isValidFilter = true;
        }
        if (isRead=="false" && newFilter) {
            isValidFilter = true;
        }
        if (allFilter) {
            isValidFilter = true;
        }
        if (isValidFilter) {
            if (filterText != '') {
                isValidFilter = false;
                for (var i = 0; i < generalSearchIndexes.length; i++) {
                    if (data[generalSearchIndexes[i]].toLowerCase().indexOf(filterText.toLowerCase()) > -1) {
                        isValidFilter = true;
                    }
                }
            } else {
                isValidFilter = true;
            }
        }
        return isValidFilter;
    }
);

function Recall() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        var data = table.rows('.selected').data()[0];
        if ((data.IsRead == "false" && data.IsLocked =="false") || (data.TransferredToContact == "true" &&  data.IsRead == "false")) {
            window.parent.ShowConfirmation(resources_Recall, resources_RecallTransferConfirmation, function () {
                window.parent.Recall(data.BaseDocument.DocumentId, data.TransferId, window.name);
                //RebuildGrid();
            }, null);
        } else {
            window.parent.ShowAlert('info', resources_Alert, resources_CantRecallTransfer);
        }
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function ChangeLockIcon(lock) {
    if (lock) {
        var data = table.rows('.selected').data()[0];
        data.IsLocked = "true";
        if (data.TransferReceivedByUser != null) {
            data.TransferReceivedByUser.FullName = $('#ContactNameHidden').val();
            data.TransferReceivedByUser.GctId = $('#ContactGcIdHidden').val();
        }

        var row = table.row('.selected').node();
        row.cells[5].innerHTML = data.TransferReceivedByStructure.FullName;
        $(row).find('img[id^="lockImage"]').attr('title', resources_LockedBy + $('#ContactNameHidden').val());
        $(row).find('img[id^="lockImage"]').show();
    } else {
        var data = table.rows('.selected').data()[0];
        data.IsLocked = "false";
        if (data.TransferReceivedByUser != null) {
            data.TransferReceivedByUser.FullName = '';
            data.TransferReceivedByUser.GctId = '';
            data.TransferReceivedByUser = null;
        }
        var row = table.row('.selected').node();
        row.cells[5].innerHTML = data.TransferReceivedByStructure.FullName;
        $(row).find('img[id^="lockImage"]').hide();
    }
}

function ChangeStatusIcon(isRead) {
    if (isRead == "true") {
        var row = table.row('.selected').node();
        $(row).find('img.docStatus')[0].src = 'Resources/Images/Opened-document.png';
    } else {
        var row = table.row('.selected').node();
        $(row).find('img.docStatus')[0].src = 'Resources/Images/New-genericgrid.png';
    }
}

function CreateFollowup() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
	    var data = table.rows('.selected').data()[0];
	    var url = showPage +'Templates/FollowupForm.html&UseFM=yes&documents=' + data.BaseDocument.DocumentId+'&transferId=' + data.TransferId+"&prio="+data.BaseDocument.Priority.Value+"&priv="+data.BaseDocument.PrivacyState.Value+"&subj="+data.BaseDocument.Subject;
	    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_CreateFollowUp, false, false);
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

//daf
function CreateOutgoingByFile() {
	 var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) {
		 var data = table.rows('.selected').data()[0];
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var url = showPage + "Templates/Capture.html&CSRFID=${se.CSRFID}&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + data.BaseDocument.DocumentId + "&TransferId=" + data.TransferId + "&fromIncoming=1";
		 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	 } else {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}


//daf
function CreateOutgoingByTemplate() {
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) {
		 var data = table.rows('.selected').data()[0];
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var url = showPage + "Templates/TemplatesForm.html&CSRFID=${CSRFID}&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + data.BaseDocument.DocumentId + "&TransferId=" + data.TransferId + "&fromIncoming=1";
		 sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(data.BaseDocument));
		 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	 } else {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}

//daf
function CreateInternal() {
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) {
		 var data = table.rows('.selected').data()[0];
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(data.BaseDocument));
		 var url = showPage + "Templates/TemplatesForm.html&CSRFID=${CSRFID}&UseFM=yes&documentCategory=Internal&TemplateFolderEntryName=InternalTemplatesPath&HeaderText=" + resources_NewInternalCorrespondence + "&NodeRootText=Internal&DocumentId=" + data.BaseDocument.DocumentId + "&TransferId=" + data.TransferId + "&fromIncoming=1";
		 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewInternalCorrespondence, false, false);
	 } else {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}


//daf
function CreateOutgoingFromInternalByFile() {
	 var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) {
		 var data = table.rows('.selected').data()[0];
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var url = showPage + "Templates/Capture.html&CSRFID=${se.CSRFID}&UseFM=yes&DSNAME=appdb&documentCategory=Outgoing&objectname=DocumentInboxDraft&ViewName=DocumentInboxDraft&FromScanOrEfiles=True&DocumentIdTask=" + data.BaseDocument.DocumentId + "&TransferId=" + data.TransferId + "&fromIncoming=0";
		 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	 } else {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}


//daf
function CreateOutgoingFromInternalByTemplate() {
	var selectedRow = table.rows('.selected').data();
	 if (selectedRow.length == 1) {
		 var data = table.rows('.selected').data()[0];
		 var width = $(window.parent).width();
		 var height = $(window.parent).height();
		 var url = showPage + "Templates/TemplatesForm.html&CSRFID=${CSRFID}&UseFM=yes&documentCategory=Outgoing&TemplateFolderEntryName=OutgoingTemplatesPath&HeaderText=" + resources_NewIncomingCorrespondence + "&NodeRootText=Outgoing&DocumentId=" + data.BaseDocument.DocumentId + "&TransferId=" + data.TransferId + "&fromIncoming=0";
		 sessionStorage.setItem("IncomingBaseDocument", JSON.stringify(data.BaseDocument));
		 window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, width, height, resources_NewOutgoingCorrespondence, false, false);
	 } else {
	        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
	    }
}

function RebuildGrid() {
    if ($('#MailDataTable tbody tr').length > 0) {
        var table = $('#MailDataTable').DataTable();
        table.destroy();
        $('#MailDataTable').empty();
    }
    BuildGrid();
    table.columns.adjust().draw();
}

function RemoveSelectedRow() {
    table.rows('.selected').remove();
    table.columns.adjust().draw();
}

function MultiTransfer() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0) {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
    else {
        var delegate = '';
        var transferIds = [];
        var documentIds = [];
        var categoryIds = [];
        var statusIds = [];
        for (var i = 0; true; i++) {
            if (typeof selectedRow[i] != 'object')
                break;
            var data = selectedRow[i];
            var isValid = false;
            if (data.IsLocked == "true") {
                var receiverName = '';
                if (data.TransferReceivedByUser != null) {
                    gctId = data.TransferReceivedByUser.GctId;
                    receiverName = data.TransferReceivedByUser.FullName;
                    if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                        isValid = true;
                    }
                    else {
                        Alert(resources_LockedBy + receiverName);
                        return;
                    }
                }
            } else {
                isValid = true;
            }
            if (isValid) {
                var gctId = '';
                if (data.TransferReceivedByUser != null) {
                    gctId = data.TransferReceivedByUser.GctId;
                }
                if (data.Purpose.Value != 29 && data.TransferType != 'CC') {
                    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
                    }
                    //console.log('complete');
                    transferIds.push(data.TransferId);
                    var documentId = data.BaseDocument.DocumentId;
                    documentIds.push(documentId);
                    statusIds.push(data.TransferStatusId)
                    var categoryId = data.BaseDocument.Category;
                    categoryIds.push(categoryId);
                    //console.log(delegate);
                } else {
                    Alert(resources_CannotTransferCcedAlert);
                    return;
                }
            }

        }
        var url = showPage + 'Templates/TranfersForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&DocumentCategoryId=' + categoryIds[0] + "&delegationGctId=" + delegate;
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_MultipleTransfer, false, false);
    }
}

function MultiNote() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 0) {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
    else {
        var delegate = '';
        var transferIds = [];
        var documentIds = [];
        var categoryIds = [];
        var statusIds = [];
        for (var i = 0; true; i++) {
            if (typeof selectedRow[i] != 'object')
                break;
            var data = selectedRow[i];
            var isValid = false;
            if (data.IsLocked == "true") {
                var receiverName = '';
                if (data.TransferReceivedByUser != null) {
                    gctId = data.TransferReceivedByUser.GctId;
                    receiverName = data.TransferReceivedByUser.FullName;
                    if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                        isValid = true;
                    }
                    else {
                        Alert(resources_LockedBy + receiverName);
                        return;
                    }
                }
            } else {
                isValid = true;
            }
            if (isValid) {
                var gctId = '';
                if (data.TransferReceivedByUser != null) {
                    gctId = data.TransferReceivedByUser.GctId;
                }
                console.log(data)
                if (data.Purpose.Value != 29 && data.TransferType != 'CC') {
                    if (document.getElementById("DelegatedUserGtIdHidden").value != '') {
                        delegate = document.getElementById("DelegatedUserGtIdHidden").value;
                        delegate = $('#DelegatedUserGtIdHidden').val()
                    }
                    transferIds.push(data.TransferId);
                    var documentId = data.BaseDocument.DocumentId;
                    documentIds.push(documentId);
                    statusIds.push(data.TransferStatusId)
                    var categoryId = data.BaseDocument.Category;
                    categoryIds.push(categoryId);
                } else {
                    Alert(resources_CannotAddNoteCcedAlert);
                    return;
                }
            }

        }
        var url = showPage + 'Templates/NotesForm.html&UseFM=yes&DocumentIds=' + documentIds.join(",") + '&TransferIds=' + transferIds.join(",") + '&StatusIds=' + statusIds + '&CategoryIds=' + categoryIds + "&delegationGctId=" + delegate + "&isMulti=1";
        window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, resources_Notes, false, false);
    }
}

function ExportCorrepondenceToPdf() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
        window.open(encodeURI(showPage + "Templates/PreviewFile.html&FilePath=&DocumentId=" + selectedRow.data()[0].BaseDocument.DocumentId + "&DocumentCategoryId=" + selectedRow.data()[0].BaseDocument.Category), "_blank");
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}

function CompleteAndArchive() {
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length == 1) {
//        if (isAdUser == "true") {
            var data = selectedRow[0]
            if (data.Purpose.Value != 29 && data.TransferType != "CC") {
                var isValid = false;
                if (data.IsLocked == "true") {
                    var receiverName = '';
                    if (data.TransferReceivedByUser.GctId != null) {
                        gctId = data.TransferReceivedByUser.GctId;
                        receiverName = data.TransferReceivedByUser.FullName;
                        if (gctId == $('#ContactGcIdHidden').val() || gctId == $('#DelegatedUserGtIdHidden').val()) {
                            isValid = true;
                        }
                        else {
                            Alert(resources_LockedBy + receiverName);
                            return;
                        }
                    }
                } else {
                    isValid = true;
                }
                if (isValid) {
                    var url = showPage + "Templates/ArchiveToDMSPage.html&UseFM=yes&DocumentId=" + data.BaseDocument.DocumentId + "&DocumentCategoryId=" + data.BaseDocument.Category + "&TransferId=" + data.TransferId;
                    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, 900, 600, resources_CompleteAndArchive, false, false);
                }
            } else {
                Alert(resources_CcedAlert);
            }
//        } else {
//            Alert(resources_NotActiveDirectoryUser);
//        }
    } else {
        window.parent.ShowAlert('error', resources_Warning, resources_SelectOnlyOneRow);
    }
}