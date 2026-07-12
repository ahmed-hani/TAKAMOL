var followupId;
var documents;
var transferId;
var creatorGctId;
//Bug- Metadata JMS -- 2017-01-13_14-19-01 
var correspondenceType;
//Bug- Metadata JMS -- 2017-01-13_14-19-01
var commentId = 0;
var Store = [];

function LoadForm() {
    ShowMask();
    followupId = GetQueryString('FollowupId');
    //documents = FOLDER_ID -- [JMS]
    documents = GetQueryString('documents');
    transferId = GetQueryString('transferId');
  //Bug- Metadata JMS -- 2017-01-13_14-19-01
    $("#correspondenceTypeHidden").val(GetQueryString('correspondenceType'));
  //Bug- Metadata JMS -- 2017-01-13_14-19-01
    
    
    if (GetQueryString('ViewMode') == 'True') {
        $('#tbOwner, #tbComment, #tbCommentInput, #tb_Actions').hide();
        $(".home_MainContainer_Followup").addClass("ReadOnlyMode");
        $('#txtSubject').prop("disabled", true);
        $('#txtInstruction').prop("disabled", true);
    }

    FillCombos();
    if (documents != '' && documents != null && (followupId == null || followupId == '')) {
        InitializeDatePicker(calendarType, calendarLanguage, 1);
        $('.home_RightPanel').hide();
        $('.home_LeftPanel').hide();
        $('#PostPoneLi').hide();
        $('#CompleteLi').hide();
        $('#CancelLi').hide();
        $('#SendReminderLi').hide();
        $('#CloseLi').hide();
        $("#ClearLi").show();
        $('.home_centerPanel').css("width", "100%");
    } else {
    	 $('.home_centerPanel').css('width','60%');
        $("#FromDateField").prop("readonly", true);
        $("#ToDateField").prop("readonly", true);
    }
    FillForm();
    $("#FromDateField").bind('change', function () {
        //$("#ToDateField").val('');
        DatePickerMinDate(calendarType, calendarLanguage, "ToDateField", $(this).val());
    });

    $("#ToDateField").bind('change', function () {
        //$("#FromDateField").val('');
        DatePickerMaxDate(calendarType, calendarLanguage, "FromDateField", $(this).val());
    });
    
    //Bug 66 -- the following fields should be automatically filled from the Correspondence and the --[JMS]
    var subject = GetQueryString('subject');
    subject = decodeURIComponent(subject);
    $("#txtSubject").val(subject);
    //Bug 66 -- --[JMS]
}

function FillCombos() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'PrivacyList'
    }).then(function (data) {
        //var htmlPrivacy = "<option value='0'></option>";
        //for (var iPrivacy = 0; iPrivacy < data.length ; iPrivacy++) {
        //    var privacy = data[iPrivacy].Text;
        //    if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
        //        privacy = data[iPrivacy].TextAr;
        //    }
        //    htmlPrivacy += "<option value=" + data[iPrivacy].Value + ">" + privacy + "</option>";
        //}
        //$('#PrivacyInput').html(htmlPrivacy);
        var isDisabled;
        var privacies = [];
        privacies.push({ id: '0', text: " ", selected: true });
        for (var iPrivacy = 0; iPrivacy < data.length ; iPrivacy++) {
            var privacy = data[iPrivacy].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                privacy = data[iPrivacy].TextAr;
            }
            privacies.push({ id: data[iPrivacy].Value, text: privacy });
        }; 
        if (GetQueryString('ViewMode', "") == 'True') {
            isDisabled = true
        } else {
            isDisabled = false
        }
        $('#PrivacyInput').select2({
            data: privacies,
            disabled: isDisabled
        });
       //Bug 66 -- the following fields should be automatically filled from the Correspondence and the --[JMS]
 	   $("#PrivacyInput").select2().val(GetQueryString('privacy')).trigger('change');
 	   //Bug 66 --[JMS]
        
    }).fail(function () {
        Alert(resources_CallFailed);
    });
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetPriorties'
    }).then(function (data) {
        var isDisabled;
        var priorities = [];
        priorities.push({ id: '0', text: " ", selected: true });
        for (var iPriority = 0; iPriority < data.length ; iPriority++) {
            var priority = data[iPriority].Text;
            if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
                priority = data[iPriority].TextAr;
            }
            priorities.push({ id: data[iPriority].Value, text: priority });
        };
        if (GetQueryString('ViewMode', "") == 'True') {
            isDisabled = true;
        } else {
            isDisabled = false;
        }
        $('#PriorityInput').select2({
            data: priorities,
            disabled: isDisabled
        });
        //Bug 66 -- the following fields should be automatically filled from the Correspondence and the --[JMS]
  	   $("#PriorityInput").select2().val(GetQueryString('priority')).trigger('change');
  	    //Bug 66  --[JMS]
        
    }).fail(function () {
        Alert(resources_CallFailed);
    });
}

function Save() {
    if (IsValidForm()) {
        if (followupId != null && followupId != '') {
            Edit();
        } else {
            Add();
        }
    } /*else {
        Alert(resources_FillMandatoryFields);
    }*/
}

function Add() {
    ShowMask();
//    var docs = [];
//    if (GetQueryString('documents') != '' && GetQueryString('documents') != null) {
//        docs = GetQueryString('documents').split(',');
//    }
    
	//bea - issue m261 ->
	//BUG - 2017-01-19_1739 -- [JMS] 
	//var folderId = GetQueryString('documents');
	var folderIds = GetQueryString('documents');
	var transferIds = GetQueryString('transferId');
	//bea - issue m261 <-
    
    var delegationId = 0;
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegationId = $('#DelegatedUserGtIdHidden').val();
    }
    var gregorianStartDate = convertDates(calendarType, 'gregorian', $("#FromDateField").val().split("/")[2], $("#FromDateField").val().split("/")[1], $("#FromDateField").val().split("/")[0]);
    var gregorianEndDate = convertDates(calendarType, 'gregorian', $("#ToDateField").val().split("/")[2], $("#ToDateField").val().split("/")[1], $("#ToDateField").val().split("/")[0]);
    var startDate = new Date(gregorianStartDate.split("/")[2], gregorianStartDate.split("/")[1] - 1, gregorianStartDate.split("/")[0]);
    var endDate = new Date(gregorianEndDate.split("/")[2], gregorianEndDate.split("/")[1] - 1, gregorianEndDate.split("/")[0]);

    var instruction = '';
    if ($('#txtInstruction').val() != null && $('#txtInstruction').val() != undefined) {
        instruction = $('#txtInstruction').val();
    }

    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    
	//bea - issue m261 ->
	//BUG - 2017-01-19_1739 -- [JMS] 
	//params.folderId = folderId;
	//params.transferId = transferId;
	params.folderIds = folderIds;
	params.transferIds = transferIds;
	//bea - issue m261 <-
	
    params.startDate =new Date(startDate.setDate(startDate.getDate() )).toMSJSON();
    params.endDate = new Date(endDate.setDate(endDate.getDate() )).toMSJSON();
    params.priority = $('#PriorityInput').find(":selected").val();
    params.privacy = $('#PrivacyInput').find(":selected").val();
    params.subject = $('#txtSubject').val();
    params.instruction = instruction;
    params.delegationGctId = delegationId;
    
    //Bug- Metadata JMS -- 2017-01-13_14-19-01
    params.correspondenceType = $("#correspondenceTypeHidden").val();
   //Bug- Metadata JMS -- 2017-01-13_14-19-01
    
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'AddFollowup',
        type: "POST",
        data: postedData,
        processData: true
    }).then(function (result) {
        if (result.AddFollowupResult != 0) {
            window.parent.RefreshTree();
            followupId = result.AddFollowupResult;
            $('.home_centerPanel').css("width", "60%");
            $('.home_RightPanel').show();
            $('.home_LeftPanel').show();
            $('#PostPoneLi').show();
            $('#CompleteLi').show();
            $('#CancelLi').show();
            $('#SendReminderLi').show();
            $('#CloseLi').show();
            $("#FromDateField").prop("readonly", true);
            $("#ToDateField").prop("readonly", true);
            FillForm();
        } else {
            HideMask();
            Alert(resources_CallFailed);
        }
    }).fail(function () {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function Edit() {
    var instruction = '';
    if ($('#txtInstruction').val() != null && $('#txtInstruction').val() != undefined) {
        instruction = $('#txtInstruction').val();
    }
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    params.folderId = documents;
    params.priority = $('#PriorityInput').select2().val();
    params.privacy = $('#PrivacyInput').select2().val();
    params.subject = $('#txtSubject').val();
    params.instruction = instruction;
    var postedData = JSON.stringify(params);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'UpdateFollowup',
        type: "POST",
        data:JSON.parse(postedData),
        processData: true
    }).then(function (result) {
        HideMask();
        if (result.UpdateFollowupResult == true) {
            Alert(resources_SuccessfullySaved);
        } else {
            Alert(resources_CallFailed);
        }
    }).fail(function () {
        HideMask();
        Alert(resources_CallFailed);
    });

}

function FillForm() {
    if (followupId != null && followupId != '') {
        var params = {};
		//bea - issue m261 ->
		//params.folderId = documents;
		params.folderIds = documents;
		//bea - issue m261 <-
        params.token = document.getElementById("TokenHidden").value;
        params.followupId = followupId;
        var postedData = JSON.stringify(params);
        postedData = JSON.parse(postedData);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetFollowup',//document.getElementById("ActionsUrlHidden").value + methodName + '&nodeId=' + document.getElementById("NodeIdHidden").value + '&recordNumber=0&pageSize=' + records
            type: "POST",
            data: postedData,
            processData: true
        }).then(function (result) {
            var data = result.GetFollowupResult;
            //JMS: Retrieving and filling the transferId global variable
            transferId= data.TransferId;
            FillInputs(data);
            BuildTaskTree(data.Documents);
            BuildOwnserTree(data.Owners);
            BuildCommentsGrid(data.Comments);
            HideMask();
        }).fail(function () {
            HideMask();
            Alert(resources_CallFailed);
        });
    } else {
        HideMask();
    }
}

function FillInputs(data) {
    creatorGctId = data.CreatorGctId;
    if (creatorGctId != $('#ContactGcIdHidden').val()) {
        $('#SaveLi').hide();
        $('#PostPoneLi').hide();
        $('#CancelLi').hide();
        $('#Close').hide();
        $('#tbOwner').hide();
    }

    $('#txtSubject').val(data.Subject);
    $('#txtInstruction').val(data.Instruction);
    if (data.StartDate != null) {
        var start = new Date(data.StartDate.replace(/-/g, "/"));
        $('#FromDateField').val(convertDates('gregorian', calendarType, start.getFullYear(), start.getMonth() + 1, start.getDate()));
    }
    if (data.EndDate != null) {
        var end = new Date(data.EndDate.replace(/-/g, "/"));
        $('#ToDateField').val(convertDates('gregorian', calendarType, end.getFullYear(), end.getMonth() + 1, end.getDate()));
    }

    if (data.Priority != null) {
        $("#PriorityInput").select2().val(data.Priority.Value).trigger("change");
    }
    if (data.Privacy != null) {
        $("#PrivacyInput").select2().val(data.Privacy.Value).trigger("change");
    }
}

function BuildTaskTree(data) {
    var arrayCollection = [];
    var followupObj = { "id": 'Followup', "parent": "#", "text": resources_FollowUp, "icon": 'apps/ctsc/images/Resources/FlagCompleted.svg' };
    arrayCollection.push(followupObj);
    var taskObj = { "id": 'task', "parent": "Followup", "text": resources_Tasks, "icon": 'apps/ctsc/images/Resources/Tasks.svg', 'data': '' };
    arrayCollection.push(taskObj);
    var docObj = { "id": 'Correspondences', "parent": "Followup", "text": resources_Correspondences + ' (' + data.length + ')', "icon": 'apps/ctsc/images/Resources/New.svg' };
    arrayCollection.push(docObj);

    for (var i = 0; i < data.length; i++) {
        var doc = { "id": data[i].Value.DocumentId, "parent": "Correspondences", "text": data[i].Value.ReferenceNumber, "icon": 'apps/ctsc/images/Resources/OpenTransfer.svg' };
        arrayCollection.push(doc);
    }
    var commentObj = { "id": 'comment', "parent": "Followup", "text": resources_Comments, "icon": 'apps/ctsc/images/Resources/Comments.svg' };
    arrayCollection.push(commentObj);
    //Bug- Metadata JMS -- 2017-01-13_14-19-01
    var corrsPondType = $("#correspondenceTypeHidden").val();
    var folderView = "CSFOLDER_"+corrsPondType.toUpperCase()+"_"+$('#LanguageHidden').val().toUpperCase();
  //Bug- Metadata JMS -- 2017-01-13_14-19-01 
    
    $('#jstreetasks').jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(arrayCollection)
            }
    })
       .bind("loaded.jstree", function (event, data) {
           $('#jstreetasks').jstree("open_all");
       })
       .bind("select_node.jstree", function (event, data) {
           if (data.node.parent != '#') {
               var docId = parseInt(data.node.id);
               if (!isNaN(docId)) {
            	 //myo -m267,260
                   var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + docId +"&TransferId=" + transferId + "&ViewMode=True&FolderView="+folderView +"&StatusId=Inbox&DocumentCategoryId=" +corrsPondType;
                   OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), resources_OpenDocument, false, false);
               } else if (data.node.id == 'task') {
                   $('#FollowUpForm').show();
                   $('#CommentDiv').hide();
               } else if (data.node.id == 'comment') {
                   $('#CommentDiv').show();
                   $('#FollowUpForm').hide();
               }
           }
       });

    setTimeout(function () {
        $('#jstreetasks').jstree("open_all");
    }, 1000);
}

function BuildOwnserTree(data) {
    var arrayCollection = [];
    var ownsersObj = { "id": 'Owners', "parent": "#", "text": resources_Owners + '(' + data.length + ')', "icon": 'apps/ctsc/images/Resources/OwnerGroup.svg' };
    arrayCollection.push(ownsersObj);
    for (var i = 0; i < data.length; i++) {
        var name = data[i].Value.FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            name = data[i].Value.FullNameAr;
        }
        var doc = { "id": data[i].Value.GctId, "parent": "Owners", "text": name, "icon": 'apps/ctsc/images/Resources/Owner.svg', "data": data[i].Key };
        arrayCollection.push(doc);
    }

    $('#jstreeowner').jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(arrayCollection)
            }
    })
       .bind("loaded.jstree", function (event, data) {
           $('#jstreeowner').jstree("open_all");
       })
       .bind("select_node.jstree", function (event, data) {

       });

    setTimeout(function () {
        $('#jstreeowner').jstree("open_all");
    }, 1000);

}
function Complete() {
    ShowConfirmation(resources_Confirm, resources_CompleteFollowUpConfirmation, function () { CompleteConfirmation(); }, null, true);
}

function CompleteConfirmation() {
    ShowMask();
    var delegationId = 0;
    if ($('#DelegatedUserGtIdHidden').val() != '') {
        delegationId = $('#DelegatedUserGtIdHidden').val();
    }
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    params.delegationGctId = delegationId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'Complete',
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        HideMask();
        if (result.CompleteResult == true) {
            window.parent.RefreshTree();
            window.parent.ReBuildGridInActiveTab();
            window.parent.CloseDialog();
        } else {
            Alert(resources_CallFailed);
        }
    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function Cancel() {
    ShowConfirmation(resources_Confirm, resources_CancelFollowUpConfirmation, function () { CancelConfirmation(); }, null, true);
}

function CancelConfirmation() {
    ShowMask();
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'Cancel',
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        HideMask();
        if (result.CancelResult == true) {
            window.parent.RefreshTree();
            window.parent.ReBuildGridInActiveTab();
            window.parent.CloseDialog();
        } else {
            Alert(resources_CallFailed);
        }
    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function Close() {
    ShowConfirmation(resources_Confirm, resources_SendNotificationToOwnersConfirmation, function () { CloseConfirmation(); }, function () { window.parent.CloseDialog(); }, true);
}

function CloseConfirmation() {
    ShowMask();
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'SendNotificationToOwners',
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        HideMask();
        window.parent.CloseDialog();

    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function IsValidForm() {
    if ($('#FromDateField').val() != '' && $('#ToDateField').val() != '' && $('#PriorityInput').select2().val() != '' && $('#PriorityInput').select2().val() != 0 && $('#PrivacyInput').select2().val() != '' && $('#PrivacyInput').select2().val() != 0 && $('#txtSubject').val() != '') {
        var splitedFromDate = $('#FromDateField').val().split("/");
        var fromDate = new Date(splitedFromDate[2], splitedFromDate[1] - 1, splitedFromDate[0], 0, 0, 0, 0);

        var splitedToDate = $('#ToDateField').val().split("/");
        var toDate = new Date(splitedToDate[2], splitedToDate[1] - 1, splitedToDate[0], 0, 0, 0, 0);
        if (fromDate >= toDate) {
            Alert(resources_FromDateLessThanToDate);
            return false;
        }
        return true;
    }
    Alert(resources_FillMandatoryFields);
    return false;
}

function RefreshOwnserTree(data) {
    var arrayCollection = [];
    var ownsersObj = { "id": 'Owners', "parent": "#", "text": resources_Owners + ' (' + data.length + ')', "icon": 'apps/ctsc/images/Resources/OwnerGroup.svg' };
    arrayCollection.push(ownsersObj);
    for (var i = 0; i < data.length; i++) {
        var name = data[i].Value.FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            name = data[i].Value.FullNameAr;
        }
        var doc = { "id": data[i].Value.GctId, "parent": "Owners", "text": name, "icon": 'apps/ctsc/images/Resources/Owner.svg', "data": data[i].Key };
        arrayCollection.push(doc);
    }

    $('#jstreeowner').jstree(true).settings.core.data = arrayCollection;
    $('#jstreeowner').jstree(true).refresh();
    $('#jstreeowner').jstree("open_all");
}

function PostPone() {
    var url = showPage + 'Templates/PostPone.html&UseFM=yes&FollowupId=' + followupId;
    OpenWindow('DialogIframe', 'DialogDiv', url, 400, 400, resources_PostPone, false, false);
}

function SendReminder() {
    var url = showPage + 'Templates/ReminderForm.html&UseFM=yes&FollowupId=' + followupId + '&folderId=' + documents;
    OpenWindow('DialogIframe', 'DialogDiv', url, 600, 500, resources_SendReminder, false, false);
}

function RemoveOwners() {
    if ($('#jstreeowner').jstree().get_selected(true).length > 0) {

        if (creatorGctId != $('#jstreeowner').jstree().get_selected(true)[0].id) {
            ShowConfirmation(resources_Confirm, resources_RemoveOwnerConfirmation, function () { RemoveOwnerConfirmation(); }, null, true);
        } else {
            Alert(resources_YouCantRemoveCreator);
        }
    } else {
        Alert(resources_SelectOwner);
    }
}

function RemoveOwnerConfirmation() {
    ShowMask();
    var params = {};
    params.token = document.getElementById("TokenHidden").value;
    params.followupId = followupId;
    params.folderId = documents;
    params.ownerId = $('#jstreeowner').jstree().get_selected(true)[0].id;
    var postedData = JSON.stringify(params);
    postedData = JSON.parse(postedData);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RemoveOwner',
        type: "POST",
        data: postedData,
        processData: true,
    }).then(function (result) {
        HideMask();
        RefreshOwnserTree(result.RemoveOwnerResult);

    }).fail(function (xhr) {
        HideMask();
        Alert(resources_CallFailed);
    });
}

function SaveComment() {
    if ($('#txtComment').val() != '') {
        ShowMask();
        var delegationId = 0;
        if ($('#DelegatedUserGtIdHidden').val() != '') {
            delegationId = $('#DelegatedUserGtIdHidden').val();
        }
        var params = {};
        params.folderId = documents;
        params.token = document.getElementById("TokenHidden").value;
        params.followupId = followupId;
        params.commentId = commentId;
        params.comment = $('#txtComment').val();
        params.delegatedUserGctId = delegationId;
        var postedData = JSON.stringify(params);
        postedData = JSON.parse(postedData);
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'SaveComment',
            type: "POST",
            data: postedData,
            processData: true,
        }).then(function (result) {
            commentId = 0;
            $('#txtComment').val('');
            HideMask();
            if (result.SaveCommentResult != null) {
                BuildCommentsGrid(result.SaveCommentResult);
            } else {
                Alert(resources_CallFailed);
            }
        }).fail(function (xhr) {
            HideMask();
            Alert(resources_CallFailed);
        });
    } else {
        Alert(resources_FillMandatoryFields);
    }
}

function BuildCommentsGrid(data) {

    Store = [];
    var html = '';
    html += "<thead><tr class='Header'>";
    html += "<th >" + resources_Comment + "</th>";
    html += "<th width='100px'>" + resources_User + "</th>";
    html += "<th width='100px'>" + resources_Date + "</th>";
    html += "<th width='40px'></th>";
    html += "</tr></thead><tbody>";
    for (var i = 0; i < data.length; i++) {

        var date = '';
        if (data[i].Date != null && data[i].Date != "") {
            date = new Date(data[i].Date.replace(/-/g, "/"));
        }

        var name = data[i].Creator.FullName;
        if ($('#LanguageHidden').val().toLocaleLowerCase() == 'ar') {
            name = data[i].Creator.FullNameAr;
        }
        var newDate = convertDates('gregorian', calendarType, date.getFullYear(), date.getMonth() + 1, date.getDate());
        Store.push({
            Date: newDate, Comment: data[i].Comment, Id: data[i].Id, CreateUserGctId: data[i].Creator.GctId, CreateUserName: name
        });

        html += "<tr class='body' id='trbody_" + i + "'>";
        html += "<td class='body'  title='" + data[i].Comment + "'>" + data[i].Comment + '</td>';
        html += "<td class='body'  title='" + name + "'>" + name + '</td>';
        html += "<td class='body'  title='" + newDate + "'>" + newDate + '</td>';
        html += "<td class='body'><img src='apps/ctsc/images/Resources/EditPin.png' onclick='EditComment(" + i + ")'  id='editimage_" + i + "'/></td>";

        html += "<td class='body'><img src='apps/ctsc/images/Resources/remove.png' onclick='DeleteComment(" + i + ")'  id='deleteImage_" + i + "'/></td>";

        html += '</tr>';
    }

    html += '</tbody>';
    $('#table').html(html);

    $('#table').find('tr').click(function () {
        if (this.className != 'Header' && this.className != 'footer') {
            $('#table tbody tr').removeClass("active");
            $(this).addClass("active");
        }
    });
}
function EditComment(index) {
    if (Store[index].CreateUserGctId == $('#ContactGcIdHidden').val()) {
        $('#txtComment').val(Store[index].Comment);
        commentId = Store[index].Id;
    }
}

function DeleteComment(index) {

    if (Store[index].CreateUserGctId == $('#ContactGcIdHidden').val()) {
        window.parent.ShowConfirmation(resources_DeleteComment, resources_DeleteCommentConfirmation, function () {
            var params = {};
            params.token = document.getElementById("TokenHidden").value;
            params.followupId = followupId;
            params.commentId = Store[index].Id;
            params.delegatedUserGctId = Store[index].CreateUserGctId;

            var postedData = JSON.stringify(params);
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'DeleteComment',
                type: "POST",
                data: JSON.parse(postedData),
                processData: true,
            }).then(function (result) {
                BuildCommentsGrid(result.DeleteCommentResult);
            }).fail(function (xhr) {
                Alert(resources_CallFailed);
            });
        });// else {
        //    window.parent.Alert(resources_DeleteComment);
        //}
    }
}

function ManageOwners() {
    var url = showPage + 'Templates/ManageOwnersForm.html&UseFM=yes&FollowupId=' + followupId + '&folderId=' + documents;
    OpenWindow('DialogIframe', 'DialogDiv', url, 400, 270, resources_AddOwner, false, false);
}

function ClearForm() {
    $('#FromDateField').val('');
    $('#ToDateField').val('');
    $("#PriorityInput").select2().val(0).trigger("change");
    $("#PrivacyInput").select2().val(0).trigger("change");
    $("#txtSubject").val('');
    $("#txtInstruction").val('');

}