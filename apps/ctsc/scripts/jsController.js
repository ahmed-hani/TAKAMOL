///Zone: Window///////////////////////////////////////////////////////////////////////////////////////////////////////////

function LoadWindowWithUrl(elementClicked, url, width, height) {

    if (elementClicked == 'addSignatureAnnotation') {
        CreateWindow("wnd_addSignatureAnnotation", "Add Signature Annotation", width, height, '../Modules/' + url);
    }
    else {
        switch ($(elementClicked).attr("id")) {
            case "btn_AddSummary":
                CreateWindow("wnd_" + $(elementClicked).attr("id"), "Add Summary", width, height, '../Modules/' + url);

                break;
            case "btn_EditSummary":
                CreateWindow("wnd_" + $(elementClicked).attr("id"), "Edit Summary", width, height, '../Modules/' + url);

                break;
            case "btn_SendTransfers":
                CreateWindow("wnd_" + $(elementClicked).attr("id"), "Multiple Transfer", width, height, '../Modules/' + url);

                break;
        }
    }
}

function LoadDynamicWindow(elementClicked, params) {
    var btnId;
    try {
        var id = $(elementClicked).attr("id").replace("btn_", "wnd_");
        btnId = $(elementClicked).attr("id");
    }
    catch (e) { id = elementClicked.replace("btn_", "wnd_"); btnId = elementClicked; }
    var url = "../Modules/";
    var title, width, height;
    params = "?WindowId=" + id + "&" + params;

    switch (btnId) {
        case "btn_OpenNewDoc":
            title = "";
            width = "95%";
            height = "90%";
            url += "Transfers.aspx";
            break;
        case "btn_OpenDraftDoc":
            title = "";
            width = "95%";
            height = "90%";
            url += "OpenDocument.aspx";
            break;
        case "btn_AddFromStructure":
            //title = "Add structure";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNewStructure.aspx";
            break;
        case "btn_AddToStructure":
            //title = "Add structure";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNewStructure.aspx";
            break;
        case "btn_AddClassification":
            //title = "Add classification plan";
            title = "";
            width = "40%";
            height = "30%";
            url += "AddClassificationPlan.aspx";
            break;
        case "btn_EditSigner":
            //title = "Edit signer";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNew.aspx";
            break;
        case "btn_AddSigner":
            //title = "Add signer";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNew.aspx";
            break;
        case "btn_EditDocumentRecipient":
            //title = "Edit recipient";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNew.aspx";
            break;
        case "btn_AddDocumentRecipient":
            //title = "Add recipient";
            title = "";
            width = "40%";
            height = "70%";
            url += "AddNew.aspx";
            break;
        case "btn_Delegate":
            //title = "Delegate";
            title = "";
            width = "70%";
            height = "80%";
            url += "Delegate.aspx";
            break;
        case "btn_Addkeyword":
            //title = "Add keyword";
            title = "";
            width = "40%";
            height = "20%";
            url += "AddNewTag.aspx";
            break;
        case "btn_AddFolder":
            //title = "Add folder";
            title = "";
            width = "40%";
            height = "30%";
            url += "NewFolder.aspx";
            break;
        case "btn_LinkDocuments":
            //title = "Link documents";
            title = "";
            width = "90%";
            height = "92%";
            url += "LinkDocuments.aspx";
            break;
        case "btn_GenerateDeliveryNote":
            //title = "Generate Delivery Note";
            title = "";
            width = "50%";
            height = "85%";
            url += "InitiationGrid.aspx";
            break;
        case "btn_AddOfficeBoy":
            //title = "Add Office Boy";
            title = "";
            width = "70%";
            height = "30%";
            url += "AddOfficeBoy.aspx";
            break;
        case "btn_EditOfficeBoy":
            //title = "Edit Office Boy";
            title = "";
            width = "70%";
            height = "30%";
            url += "AddOfficeBoy.aspx";
            break;
        case "btn_Authenticate":
            //title = "Authenticate";
            title = "";
            width = "50%";
            height = "40%";
            url += "Authenticate.aspx";
            break;
        case "btn_ChangePass":
            //title = "Change password";
            title = "";
            width = "50%";
            height = "40%";
            url += "ChangePassword.aspx";
            break;
        case "btn_ResetPassword":
            //title = "Reset password";
            title = "";
            width = "50%";
            height = "40%";
            url += "ResetPassword.aspx";
            break;
        case "btn_AddSummary":
            //title = "Add Summary";
            title = "";
            width = "50%";
            height = "60%";
            url += "NewSummary.aspx";
            break;
        case "btn_EditSummary":
            //title = "Edit Summary";
            title = "";
            width = "50%";
            height = "60%";
            url += "NewSummary.aspx";
            break;
        case "btn_NewExternalIncoming":
        case "btn_NewInternalIncoming":
        case "btn_ExtOutgoingManual":
        case "btn_IntOutgoingManual":
        case "btn_NewManual":
            title = "";
            width = "95%";
            height = "90%";
            url += "Capture.aspx";
            break;
        case "btn_ExtOutgoingTemp":
        case "btn_IntOutgoingTemp":
            title = "";
            width = "95%";
            height = "90%";
            url += "TemplateManagement.aspx";
            break;
        case "btn_OpenFollowUp":
            title = "";
            //title = "Follow up record";
            width = "95%";
            height = "90%";
            url += "FollowUpDetails.aspx";
            break;
        case "btn_Notification":
            title = "";
            //title = "Notification";
            width = "95%";
            height = "90%";
            url += "SendNotification.aspx";
            break;
        case "btn_EditTransfer":
            title = "";
            //title = "Edit Transfer";
            width = "75%";
            height = "60%";
            url += "MultipleTransfer.aspx";
            break;
        case "btn_SendTransfer":
            title = "";
            //title = "Send Transfer";
            width = "75%";
            height = "90%";
            url += "MultipleTransfer.aspx";
            break;
        case "btn_ScanMore":
        case "btn_Scan":
            title = "";
            //title = "Scan File";
            width = "95%";
            height = "90%";
            url += "Capture.aspx";
            break;
        case "btn_Rescan":
            title = "";
            //title = "Recan Scan File";
            width = "95%";
            height = "90%";
            url += "Capture.aspx";
            break;
        case "btn_Attach":
            title = "";
            //title = "Attach File";
            width = "95%";
            height = "90%";
            url += "Capture.aspx";
            break;
        case "btn_FollowUp":
            title = "";
            //title = "Add Follow Up";
            width = "55%";
            height = "62%";
            url += "AddFollowUp.aspx";
            break;
        case "btn_Delay":
            title = "";
            //title = "Delay Follow Up";
            width = "45%";
            height = "50%";
            url += "DelayFollowUp.aspx";
            break;
        case "btn_DuplicateDocumentNumber":
            title = "";
            //title = "Duplicate Document Number";
            width = "95%";
            height = "95%";
            url += "DuplicateDocumentNumbers.aspx";
            break;
        case "btn_EnvelopeLabel":
            title = "";
            width = "90%";
            height = "95%";
            url += "EnvelopeTemplates.aspx";
            break;
        case "btn_TemplateLabel":
            title = "";
            width = "90%";
            height = "95%";
            url += "LabelTemplate.aspx";
            break;
        case "btn_ModifyDocumentRequest":
            title = "";
            width = "40%";
            height = "40%";
            url += "ModifyDocumentRequest.aspx";
            break;
        case "btn_ResendDocument":
            title = "";
            width = "50%";
            height = "40%";
            url += "ResendDocument.aspx";
            break;
        case "btn_FollowUpTeam":
            title = "";
            width = "80%";
            height = "80%";
            url += "Owners.aspx";
            break;
        case "btn_FollowUpDirection":
        case "btn_FollowUpComment":
            title = "";
            width = "75%";
            height = "75%";
            url += "CommentHistory.aspx";
            break;
        case "btn_FollowUpEvents":
            title = "";
            width = "75%";
            height = "75%";
            url += "Events.aspx";
            break;
        case "btn_ManageExternalStructures":
            title = "";
            width = "50%";
            height = "60%";
            url += "ManageExternalStructures.aspx";
            break;
    }
    CreateWindow(id, title, width, height, url + params);
}

function CreateWindow(id, title, width, height, url) {

    var window = document.createElement("div");
    window.id = id;
    window.style["width"] = width;
    window.style["height"] = height;
    window.className = "window";

    var windowTitle = document.createElement("div");
    windowTitle.className = "window_title";
    var windowTitleText = document.createElement("span");
    windowTitleText.innerHTML = "";//title;
    windowTitle.appendChild(windowTitleText);

    var windowCloser = document.createElement("div");
    windowCloser.className = "window_close";
    var windowCloserImg = document.createElement("img");
    windowCloserImg.src = "../Images/Window_Close.png";
    windowCloser.appendChild(windowCloserImg);

    var windowContent = document.createElement("div");
    windowContent.className = "content";

    windowTitle.appendChild(windowCloser);
    windowContent.appendChild(windowTitle);
    window.appendChild(windowContent);

    document.getElementById("form1").appendChild(window);
    OpenIframeWindow(id, url);
}

function removeWindow(id) {
    //$('#' + id + ' content').empty();
    //$('#' + id).bPopup().close();
    $('.window_close').click();
    return false;
}

function OpenIframeWindow(id, url) {
    $('#' + id).bPopup({
        speed: 650,
        modalClose: false,
        transition: 'slideIn',
        transitionClose: 'slideBack',
        content: 'iframe', //'ajax', 'iframe' or 'image'
        contentContainer: '.content',
        loadUrl: url
    });
}

///Zone: Tabs///////////////////////////////////////////////////////////////////////////////////////////////////////////

//STH: create tab

function CreateTab(title, id, url) {
    var tab = document.createElement("li");
    tab.id = "li_" + id;

    var href = document.createElement("a");
    href.innerHTML = title;
    href.href = "#";

    var img = document.createElement("img");
    img.src = "../Images/CloseGrey.png";
    img.style["padding"] = "0.3em";
    $(img).click(function () {
        var id = $(this).parent()[0].id.replace("li_", "ifr_");
        $("#" + id).remove();
        SetTheTabsDesignsOnClose($(this).parent());
    });

    tab.appendChild(href);
    tab.appendChild(img);

    var iframe = document.createElement("iframe");
    iframe.id = "ifr_" + id;
    iframe.src = url;
    iframe.height = "100%";
    iframe.className = "rightPanelFrame";
    $(".rightPanelFrame").css("display", "none");
    $(iframe).css("display", "block");
    $("#div_TabsIframes").append(iframe);

    $(".tab-container").css("display", "block");
    $(tab).click(function () {
        $(".rightPanelFrame").css("display", "none");
        $("#ifr_" + this.id.split("_")[1]).css("display", "block");
        $(tab).siblings().removeClass("active");
        $(tab).addClass("active");
    });

    $(".tab-container ul").append(tab);
    $(tab).siblings().removeClass("active");
    $(tab).addClass("active");
}

function SetTheTabsDesignsOnClose(tab) {
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    $(tab).remove();
    $(nextTab).click();
}

function CloseTab(img) {
    alert(2);
    var id = $(img).parent()[0].id.replace("li_", "ifr_");
    $("#" + id).remove();
    $(img).parent().remove();
}

function GetActivePage() {
    var homePage = GetDesignParent("Home.aspx");
    var activeTab = homePage.$(".active")[0];
    if (activeTab != undefined) {
        var activeTabId = activeTab.id;
        var activeIFrameId = activeTabId.replace("li_", "ifr_");
        var activeIFrame = homePage.$("#" + activeIFrameId)[0];
        return activeIFrame.contentWindow;
    } else {
        return null;
    }
}
///Zone: Alerts///////////////////////////////////////////////////////////////////////////////////////////////////////////

//Alert that shows a confirmation message with the option to do action after
function ShowConfirmation(title, text, yesFunctionName, noFunctionName, executionWindow) {
    swal({
        title: title,
        text: text,
        type: "warning",
        animation: "slide-from-top",
        showCancelButton: true,
        confirmButtonColor: '#4cd807',
        confirmButtonText: 'Yes',
        cancelButtonColor: "#ff001e",
        cancelButtonText: "No",
        closeOnConfirm: false,
        closeOnCancel: false
    },
    function (isConfirm) {
        if (isConfirm) {
            if (yesFunctionName != '')
                eval(yesFunctionName);
        } else {
            if (noFunctionName != '' && typeof noFunctionName != "function")
                eval(noFunctionName);
            else if (typeof noFunctionName === "function") {
                noFunctionName();
            }
        }
        swal.close();

    });
}

//Alert that takes type as "success" or "error"
function ShowAlert(type, title, text) {
    swal({
        title: title,
        text: text,
        type: type,
        animation: "slide-from-top",
        confirmButtonColor: '#559dff'
    });
}

function GetDesignParent(destinationFrame) {
    if (window.top.location.pathname.indexOf(destinationFrame) != -1)
        return window.top;
    else
        return LoopFrames(window.top, destinationFrame);
}

var returnWin;
function LoopFrames(window, match) {
    var subWindows = window.frames;
    for (var i = 0 ; i < subWindows.length ; i++) {
        if (subWindows[i].location.pathname.indexOf(match) != -1) {
            returnWin = subWindows[i];
            break;
        }
        else
            if (subWindows[i].frames.length > 0)
                LoopFrames(subWindows[i], match);
    }
    return returnWin;
}

///Zone: Tree///////////////////////////////////////////////////////////////////////////////////////////////////////////

function CreateTree(id, data) {
    $('#' + id).jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(data)
            }
    })
   .bind("loaded.jstree", function (event, data) {
       $(this).jstree("open_all");
   })
   .bind("select_node.jstree", function (event, data) {
       if ($("#li_" + data.node.id).length == 0) {

           HomeActions(true, false, false);

           var queryString = data.node['data']['queryString'];

           if (data.node.id.indexOf('All') > -1)//all
           {
               CreateTab(data.node.data.fullname, data.node.id, "AdvancedSearch.aspx?DSNAME=appdb&" + queryString + "\"");
           }
           else if (data.node.id.indexOf("FollowUp") > -1) {
               CreateTab(data.node.data.fullname, data.node.id, "FollowUp.aspx?DSNAME=appdb&" + queryString);
           }
           else if (data.node.id == "DeliveryNoteOutgoing") {
               CreateTab(data.node.data.fullname, data.node.id, "OutgoingDocuments.aspx?" + queryString);
           }
           else if (data.node.id == "DeliveryNoteNew" || data.node.id == "DeliveryNoteComplete") {
               CreateTab(data.node.data.fullname, data.node.id, "DeliveryNotes.aspx?" + queryString);
           }
           else if (data.node.id == "SysMessageNew" || data.node.id == "ReminderNew" || data.node.id == "NotificationsScheduled" || data.node.id == "NotificationsSent") {
               CreateTab(data.node.data.fullname, data.node.id, "Notifications.aspx?" + queryString);
           }
           else {
               CreateTab(data.node.data.fullname, data.node.id, "Grid.aspx?" + queryString + "\"");
           }
       }
   });
}

function RefreshTree(id, data) {
    $('#' + id).jstree(true).deselect_all();
    $('#' + id).jstree(true).settings.core.data = eval(data);
    $('#' + id).jstree(true).refresh();
}
////Zone: AutoComplete//////////////////////////////////////////////////////////////////////////////////////////////////

function CreateAutoCompleteField(id, type, hiddenFieldId, divSelectionHolderId) {

    var textfield = document.getElementById(id);
    var suggestions = GetSuggestions(type);

    suggestions.success(function (data) {
        var jsonArray = new Array();


        switch (type) {
            case "childstructures":
                for (var index = 0; index < data.length; index++) {
                    jsonArray.push({ value: data[index].STC_NAME, data: data[index].STC_ID });
                }
                break;
            case "keywords":
                for (var index = 0; index < data.length; index++) {
                    jsonArray.push({ value: data[index].Keyword, data: data[index].Id });
                }
                break;
            default:
                for (var index = 0; index < data.length; index++) {
                    jsonArray.push({ value: data[index].FULLNAME, data: data[index].GCT_ID });
                }
                break;
        }


        $('#' + id).autocomplete({
            lookup: jsonArray,
            onSelect: function (s) {
                if (divSelectionHolderId != "") {
                    if ($("#" + divSelectionHolderId).html().indexOf("div_" + s.data) == -1)
                        $("#" + divSelectionHolderId).append("<div class='comboBox-div' id='div_" + s.data + "'><label class='comboBox-label'>" + s.value + "</label><img src='../Images/CloseGrey.png' class='autocompleteClose' id='img_" + s.data + "' onclick='RemoveItem(this);' /></div>");

                    var that = this;
                    setTimeout(function () {
                        $(that).val("");
                        var press = jQuery.Event("keyup");
                        press.ctrlKey = false;
                        press.which = 40;
                        $(that).trigger(press);
                    }, 300);
                    if (hiddenFieldId != "") {
                        $("#" + hiddenFieldId).val(s.data);
                    }
                }
                else
                    $("#" + hiddenFieldId).val(s.data);
            },
            lookupFilter: function (suggestion, query, queryLowerCase) {
                if (query == "*") {
                    return true;
                }
                return -1 !== suggestion.value.toLowerCase().indexOf(queryLowerCase);
            },
            minChars: 0
        });
    });
}

function GetSuggestions(type) {
    var urlString = "";

    switch (type) {
        case "privacy":
            urlString = "../Handlers/AutocompleteCombos.ashx?Privacy=true";
            break;
        case "priority":
            urlString = "../Handlers/AutocompleteCombos.ashx?Priority=true";
            break;
        case "to":
        case "from":
            urlString = "../Handlers/UsersDepartmentsHandler.ashx?ShowUsersAndInternalAndExternal=true&query=all";
            break;
        case "users":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowUsers=true&FromSearch=true";
            break;
        case "contacts":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowUsers=true";
            break;
        case "randomcontacts":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowRandomContacts=true";
            break;
        case "departmentcontacts":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowUsers=true&DepartmentId=" + $('#hd_StructureId').val();
            break;
        case "internalstructures":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowInternalStructures=true";
            break;
        case "externalstructures":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowExternalStructures=true";
            break;
        case "structures":
            urlString = "../Handlers/StructureAndContactList.ashx?ShowUsers=false&FromSearch=true";
            break;
        case "childstructures":
            urlString = "../Handlers/StructureList.ashx?StructureGCTID=" + $('#wizarat').val();
            break;
        case "childstructurenames":
            urlString = "../Handlers/StructureList.ashx?StructureGCTID=" + $('#StructureId').val();
            break;
        case "structuresections":
            urlString = "../Handlers/StructureAndContactList.ashx?SectionsPerDepartment=true&ShowDepartmentUsers=true&DepartmentId=" + $('#hd_StructureId').val();
            //urlString = "../../Templates/Case/Modules/Addressbook/StructureAndContactList.ashx?SectionsPerDepartment=true&ShowDepartmentUsers=true&DepartmentId=" + $('#hd_StructureId').val();
            break;
        case "keywords":
            urlString = "../Handlers/TagList.ashx";
            break;
    }

    if (urlString != "") {
        return $.ajax({
            url: urlString,
            dataType: "json",
            //async: false,
            success: function (result) {
            },
            error: function (x, y, z) {
            }
        });
    }
}

function RemoveItem(a) {
    a.parentElement.parentElement.removeChild(a.parentElement);
}

function GetItemIds(mainDiv) {
    var children = mainDiv.children;
    var id = new Array;
    for (var i = 0; i < children.length; i++) {
        id.push(children[i].id.split('div_')[1]);
    }
    return id.join(',');
}

function GetItemValues(mainDiv) {
    var children = mainDiv.children;
    var names = new Array;
    for (var i = 0; i < children.length; i++) {
        names.push($(children[i].children[0]).text());
    }
    return names.join(',');
}


////Zone: DateField//////////////////////////////////////////////////////////////////////////////////////////////////

////Zone: DatePicker/////////////////////////////////////////////////////////////////////////////////////////////////

function CreateDatePicker(id, selectedDate, minDate, maxDate, periodInDays, dateFormat, isDateTime) {

    var today = new Date();
    var yyyy = today.getFullYear();

    var absoluteMinDate = new Date(yyyy - 5, 0, 01);
    var absoluteMaxDate = new Date(yyyy + 5, 0, 01);


    if (periodInDays > 0) {
        if (minDate != null) {

            maxDate = new Date(minDate);
            maxDate.setDate(minDate.getDate() + periodInDays);
        }
        else if (maxDate != null) {
            minDate = new Date(maxDate);
            minDate.setDate(maxDate.getDate() - periodInDays);
        }
    }

    if (minDate == null) {
        minDate = absoluteMinDate;
    }

    if (maxDate == null) {
        maxDate = absoluteMaxDate;
    }

    if (isDateTime == true) {
        $('#' + id).datetimepicker({
            controlType: 'select',
            oneLine: true,
            minDate: minDate,
            maxDate: maxDate,
            timeFormat: 'hh:mm tt'
        });
    } else {
        $('#' + id).datepicker({
            changeMonth: true,
            changeYear: true,
            minDate: minDate,
            maxDate: maxDate
        });
        $('#' + id).datepicker("option", "showAnim", "slideDown");
        $('#' + id).datepicker("option", "dateFormat", dateFormat);
    }
}

////Zone: Addressbook picker /////////////////////////////////////////////////////////////////////////////////////////////////

//Mouse click on sub menu
$(".combo_div_submenu").mouseup(function () {
    return false
});

//Mouse click on my account link
$(".combo_div_button label").mouseup(function () {
    return false
});

//Document Click
$(document).mouseup(function () {
    $(".combo_div_submenu").hide();
    $(".combo_div_button label").attr('id', '');
});

function DropTheMenu(menu) {
    var submenu = $(menu).siblings(".combo_div_submenu");
    var X = $(menu).attr('id');
    $(submenu).show();
}


// Check Mandatory Fields
function Validate() {
    var isValid = true;
    $('.mandatory').each(function (i, item) {
        //if ($(this).is(':empty')) {
        if ($(this).val() == "") {
            isValid = false;
        }
    });
    return isValid;
}


// Validate Email
function ValidateEmail(email) {
    var re = /^([\w-]+(?:\.[\w-]+)*)@((?:[\w-]+\.)*\w[\w-]{0,66})\.([a-z]{2,6}(?:\.[a-z]{2})?)$/i;
    return re.test(email);
}


//Show toast notification
function showToast(title, message) {
    toastr8.info({
        message: message,
        title: title,
        imgURI: ["../Images/notificationImage.png"]
    });
};



//-- ajdust menu width
function adjustMenu($els, width) {
    $els.each(function () {
        var w = $(this).width();
        if (w > width) {
            width = w;
        }
    });
    $els.each(function () {
        var $el = $(this);
        var padding = parseFloat($el.css('padding-left'), 100) + parseFloat($el.css('padding-right'), 100);
        $el.width(width - padding);
    });
}

//Do the home actions
function HomeActions(showMask, hideMask, refreshTree) {
    var home = GetDesignParent("Home.aspx");
    if (showMask)
        home.ShowMask();
    if (hideMask)
        home.HideMask();
    if (refreshTree)
        home.RefreshTreeNodes();
}