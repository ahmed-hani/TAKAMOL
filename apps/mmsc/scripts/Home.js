var winWidth = $(window).width();
if (typeof (winWidth) == 'number') {
	if (winWidth < 769) {
		sessionStorage.setItem('isResponsive', '1');
	}else{
		sessionStorage.setItem('isResponsive', '0');
	}
}
var userSearchDepartment = "${se.ctsUserSearchDepart}";

$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('MMSC?C='); 
var defaultDepartment = "";
var delegateUsername = [];
var delegateIds = [];
var mmsTreeNodes = [];

$(document).ready(function(){
	$(".toggle-tree").click(function(){
		if($("#li_DashboardId").length > 0){
			$("#ifr_DashboardId")[0].contentWindow.getCalendarMeeting();
			$("#li_DashboardId").click();
		}
	});
});

function CreateMainMenu(data) {
    var rootUl = document.createElement("ul");
    rootUl.id = "site-toolbarId";
    rootUl.setAttribute("class", "site-toolbar");
    rootUl.setAttribute("parentId", "0");
    $("#ToolBarDiv1").append($(rootUl));
    var canCreateGroup = $("#CreateGroup").val();
/*	
//    var userRoles = "${se.cts_user_departments}";
    */
//    if(userRoles.indexOf('MMSGroupAdmin') > -1){    	
    if(canCreateGroup == "1"){
    	data.push({'Function': "ShowPage?Template=apps/mmsc/templates/ManageGroups.html&UseFM=yes",
    		'FunctionType': "URL",
    		'Id': "1701",
    		'Image': "",
    		'Name': "ManageGroups",
    		'Parameters': "",
    		'ParentId': "0",
    		'Text': "${tr.ManageGroups}"});
    }
    
    CreateMenu(data, 'apps/mmsc/images/Resources/', $(rootUl));
    if(sessionStorage.isResponsive=="1"){
        $(".site-toolbar").addClass("site-toolbar-responsive");
    }
}

function RefreshTree(resfreshSelectedTab) {
    var url = document.getElementById("ActionsUrlHidden").value + 'usernodes';
    var data = JSON.stringify({
        token: $("#TokenHidden").val()
    });
	try{
	    CallWebMethod(url, data, function (data) {
	        var arrayCollection = [];
	        var categories = [];
	        for (var i = 0; i < data.UserNodesResult.length; i++) {
	            if (!categories.contains(data.UserNodesResult[i].ParentName)) {
	                categories.push(data.UserNodesResult[i].ParentName);
	                var obj = { "id": data.UserNodesResult[i].ParentName, "parent": "#", "text": data.UserNodesResult[i].ParentName, "icon": data.UserNodesResult[i].ParentIcon };
	                arrayCollection.push(obj);
	            }
	            var newObj;
	            if(data.UserNodesResult[i].Count!="null"){
	                newObj = { "id": data.UserNodesResult[i].NodeId,"contextparams": data.UserNodesResult[i].ContextParams,"mode":data.UserNodesResult[i].Name, "parent": data.UserNodesResult[i].ParentName, "text": data.UserNodesResult[i].NodeText + ' (' + data.UserNodesResult[i].Count + ')', "icon": data.UserNodesResult[i].Icon, "data": data.UserNodesResult[i].AdditionalQueryStr ,"folderView" : data.UserNodesResult[i].folderView ,"orderBy":data.UserNodesResult[i].orderBy,"view": data.UserNodesResult[i].View,"filter": data.UserNodesResult[i].Filter,"addon": data.UserNodesResult[i].Addon};
	            }else{
	                newObj = { "id": data.UserNodesResult[i].NodeId,"contextparams": data.UserNodesResult[i].ContextParams,"mode":data.UserNodesResult[i].Name, "parent": data.UserNodesResult[i].ParentName, "text": data.UserNodesResult[i].NodeText, "icon": data.UserNodesResult[i].Icon, "data": data.UserNodesResult[i].AdditionalQueryStr ,"folderView" : data.UserNodesResult[i].folderView ,"orderBy":data.UserNodesResult[i].orderBy,"view": data.UserNodesResult[i].View,"filter": data.UserNodesResult[i].Filter,"addon": data.UserNodesResult[i].Addon};
	            }
	            arrayCollection.push(newObj);
	        }
	        $('#jstreeInbox').jstree(true).settings.core.data = arrayCollection;
	        if (resfreshSelectedTab != true) {
	            $('#jstreeInbox').jstree("deselect_all");
	        }
	        $('#jstreeInbox').jstree("refresh");
	    }, function (error) {
	    },false);
	}
	catch(err) 
	{
	    alert(err.message);
	}
	// PENDING
	try{
		var delegatedUserID = "000";
        $.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
	        cache: false
	    }).then(function (contacts) {
            for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
	        	var username = contacts[contactsIndex].UserDelegate.Code;
	        	if(delegatedUserID == "000"){
                	delegatedUserID = contacts[contactsIndex].UserDelegate.GctId;
                }
                var url = document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + contacts[contactsIndex].UserDelegate.GctId+ '&delegatedDepartment=' + contacts[contactsIndex].DelegatedDepartment;
	            $.ajax({
	                url: url
	            }).then(function (nodes) {
	                var arrayCollection = [];
	                var categories = [];
	                for (var i = 0; i < nodes.length; i++) {
                        if (!categories.contains(nodes[i].ParentName)) {
                            categories.push(nodes[i].ParentName);
                            var obj = { "id": nodes[i].ParentName, "parent": "#", "text": nodes[i].ParentName, "contextparams": nodes[i].ContextParams, "icon": nodes[i].ParentIcon };
                            arrayCollection.push(obj);
                        }
	                    var queryStrings = 'delegationGctId=' + username + '&' + nodes[i].AdditionalQueryString;
	                    var newObj;
                        if(nodes[i].Count!="null"){
                            newObj = { "id": nodes[i].NodeId,"contextparams": nodes[i].ContextParams,"mode":nodes[i].Name, "parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": nodes[i].AdditionalQueryStr ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy,"view": nodes[i].View,"filter": nodes[i].Filter,"addon": nodes[i].Addon};
                        }else{
	                       newObj = { "id": nodes[i].NodeId,"contextparams": nodes[i].ContextParams,"mode":nodes[i].Name, "parent": nodes[i].ParentName, "text": nodes[i].NodeText, "icon": nodes[i].Icon, "data": nodes[i].AdditionalQueryStr ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy,"view": nodes[i].View,"filter": nodes[i].Filter,"addon": nodes[i].Addon};
                        }
	                    arrayCollection.push(newObj);
	                }
	               	if($('#jstreeInbox_' + delegatedUserID).jstree(true) == true){
	                	$('#jstreeInbox_' + delegatedUserID).jstree(true).settings.core.data = arrayCollection;
	              	}
	                if (resfreshSelectedTab != true) {
	                    $('#jstreeInbox_' + delegatedUserID).jstree("deselect_all");
	                }
	                $('#jstreeInbox_' + delegatedUserID).jstree("refresh");
	            });
	        }
	    });
	}
	catch(err){
	    alert(err.message);
	}
}
function OpenNewWindow(id, title, url, width, height, fullscreen) {
    var newWidth = width;
    var newHeight = height;
    if (fullscreen) {
        newWidth = $(window).width();
        newHeight = $(window).height();
    }
    OpenWindow('DialogIframe', 'DialogDiv', url, newWidth, newHeight, title, false, false);
}

function LoadTree(data, treeName, delegationGctId, delegationStructId) 
{
    var categories = []; 
    var mmsTreeNodes = []; 
    for (var i = 0; i < data.length; i++) {
        if (!categories.contains(data[i].ParentName)) {
            categories.push(data[i].ParentName);
            var obj = { "id": data[i].ParentName, "parent": "#", "text": data[i].ParentName, "icon": data[i].ParentIcon ,"folderView" : data[i].folderView, "orderBy":data[i].orderBy};
            mmsTreeNodes.push(obj);
        }
        var queryStrings;
        if (delegationGctId != null) {
            queryStrings = 'Count=' + data[i].Count + '&delegationGctId=' + delegationGctId + '&delegationDeptId=' + delegationStructId + '&' + data[i].AdditionalQueryString;
        } else {
            queryStrings = 'Count=' + data[i].Count + '&' + data[i].AdditionalQueryString;
        }
        var newObj;
        if(data[i].Count!="null"){
            newObj = { "id": data[i].NodeId,  "ContextParams": data[i].ContextParams,"parent": data[i].ParentName, "text": data[i].NodeText + ' (' + data[i].Count + ')', "icon": data[i].Icon, "data": queryStrings ,"folderView" : data[i].folderView ,"orderBy":data[i].orderBy, "view":data[i].View,"filter":data[i].Filter,"addon":data[i].Addon,"mode":data[i].Name};
        }else{
            newObj = { "id": data[i].NodeId,  "ContextParams": data[i].ContextParams,"parent": data[i].ParentName, "text": data[i].NodeText, "icon": data[i].Icon, "data": queryStrings ,"folderView" : data[i].folderView ,"orderBy":data[i].orderBy, "view":data[i].View,"filter":data[i].Filter,"addon":data[i].Addon,"mode":data[i].Name};
        }
        mmsTreeNodes.push(newObj);
    }
    if (treeName == null) {
        CreateTree("jstreeInbox", mmsTreeNodes);
    } else {
        CreateTree(treeName, mmsTreeNodes);
    }

}
var nodetext;
function CreateTree(id, data) {
	$clickCount = 0;
    var delegationTreeNodeHeight = ($("#home_LeftPanel > .accordions > ul.ul_accordion > li.li_accordion").length*27)+61;
    var $treeview = $("#inbox #jstreeInbox");
    $treeview.parent().css("height","calc(100% - "+delegationTreeNodeHeight+"px)");
    $(".myCorr > .tree-toggle").click(function() {
        if($clickCount==0){
            if($(this).hasClass("opened")){
                $(this).removeClass("opened");
                $(this).addClass("closed");
                $(".TreeDiv").slideUp();
            }else{
                $(this).removeClass("closed");
                $(this).addClass("opened");
                $(".TreeDiv").slideDown();
            }
			$(".accordions .ul_accordion .li_accordion div.accordion").slideUp();
            $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").removeClass("opened");
            $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").addClass("closed");
		}
        $clickCount++;
        if($clickCount == $(".tree-toggle").length){$clickCount =0;}
	});	
    $('#' + id).jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(data),
                'strings': { 'Loading ...': resources_Loading }
            }
    }).bind("loaded.jstree", function (event, data) {
        $('#' + id).jstree("open_all");
        $(".jstree-container-ul > .jstree-node > a > i").hide();
    }).bind("refresh.jstree", function (event, data) {
        $('#' + id).jstree("open_all");
        $(".jstree-container-ul > .jstree-node > a > i").hide();
    }).bind("select_node.jstree", function (event, data) {
        if (data.node.parent != '#') {
            var text = data.node.text;
            if(text.indexOf('(')!="-1"){
                text = text.substr(0, text.indexOf('('));
            }
            nodetext = text;
            CreateMailTab(data.node.parent + ' - ' + text, data.node.id, data.node.data + "&nodeText=" + text,data.node.original.view+"&ContextParams="+data.node.original.ContextParams+"&mode="+data.node.original.mode+"&Where="+data.node.original.filter,data.node.original.addon,data.node.original.folderView,data.node.original.orderBy);
        }
    }).bind("after_open.jstree", function (event, data) {
    	var readCaseDecision = "${se.READ_CASE_DECISION}";
    	if(readCaseDecision != "true")
    		$("#81").parent().parent().hide();		
    });
    setTimeout(function () {
        $('#' + id).jstree("open_all");
    }, 500);
}
function LoadWindow(elementClicked) {
    switch ($(elementClicked).attr("id")) {
        case "a_ExternalIncoming":
            OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width() - 200, $(window).height() - 100, resources_Test, false, false);
            break;
    }
}

function CreateMailTab(title, id, additionalQueryString,view,addon,folderView,orderBy) {
    if (title.toString().contains("${tr.Follow Up}")) {
        CreateTab(title, id,"GetMMSRecords?Template=apps/mmsc/templates/genericDataTable.html&DBName=CTS&TableName="+view+"&NodeId="+ id + "&" +encodeURIComponent(additionalQueryString) +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+ encodeURIComponent(orderBy) +"&UseFM=yes&folderView="+ folderView + "&DocCount=no&disableHeaderWhere=true&JSADDON="+addon, false,"apps/ctsc/images/Resources/CloseTab.svg");
    } else {
    	CreateTab(title, id,"GetMMSRecords?Template=apps/mmsc/templates/genericDataTable.html&DBName=CTS&TableName="+view+"&NodeId=" + id + "&" + encodeURIComponent(additionalQueryString) +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+encodeURIComponent(orderBy)+"&UseFM=yes&folderView="+folderView+"&DocCount=no&disableHeaderWhere=true&JSADDON="+addon, false, "apps/ctsc/images/Resources/CloseTab.svg");
    }
}
// PENDING
function CreateDocumentWihtoutFile(id, title, category, status) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateDocumentWithOutFile&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category,
        cache: false
    }).then(function (data) {
        RefreshTree(true);
        var url = 'ShowPage?Template=apps/mmsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + data.FolderId + '&TransferId=' + data.TransferId + '&DocumentCategoryId=' + category + '&StatusId=' + status;
        	url+= '&FolderView=' + data.FolderView
        HideMask();
        OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false, RefreshCalendar, null, null, null, data.FolderId);
    });
} 
function CreateDocumentWihtoutFileWithReceiveDate(id, title, category, status,date) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateDocumentWithOutFileWithReceiveDate&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category + '&receiveDate=' + date,
        cache: false
    }).then(function (data) {
        RefreshTree(true);
        var url = 'ShowPage?Template=apps/mmsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + data.FolderId + '&TransferId=' + data.TransferId + '&DocumentCategoryId=' + category + '&StatusId=' + status;
        	url+= '&FolderView=' + data.FolderView
        HideMask();
        OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false, RefreshCalendar, null, null, null, data.FolderId);
    });
} 
// PENDING
function checkToDeleteFolder(folderId){
	var url = document.getElementById("ActionsUrlHidden").value + 'deleteunsaveddraftcorr&folderId=' + folderId;
    $.ajax({
        type: "POST",
        async: false,
        url: url,
        success: function(retVal) 
        {RefreshTree();},  
        error: function(fail) {window.parent.ShowAlert('error', resources_Warning, fixedError);}
    });
}
// PENDING
function DeleteCorrespondence(documentId, frameName) {
    ShowMask();
    var data = JSON.stringify({
        token: $("#TokenHidden").val(),
        documentIds: documentId
    });
    var url = document.getElementById("ActionsUrlHidden").value + 'DeleteMultipleCorrespondences';
    CallWebMethod(url, data, function (data) {
        HideMask();
        RefreshTree();
        window.frames[frameName].RemoveSelectedRow();
    }, function (error) {
        HideMask();
    },false);
}
// PENDING
function LockUnlock(documentId, transferId, statusId, categoryId, categoryName, transferto, lock, readonly, frameName, purposeId, delegateGctId,delegateDeptId, referenceNum, folderView,mode) {
	
	if (delegateGctId == null) {
        delegateGctId = '';
    }
    var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + delegateGctId + "&delegationDeptId=" + delegateDeptId;
    url+="&ReferenceNumber=" +  referenceNum +"&FolderView=" +  folderView+"&mode="+mode;
    if (readonly || purposeId == 29) {
        url += "&ViewMode=true";
        //window.CreateWindow('OpenDocument', categoryName, url, 1300, 580, true);
        OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), categoryName, false, false);
    } else {
        if (!lock && transferto != document.getElementById('ContactGcIdHidden').value && transferto != 0 && transferto != null) {
            setTimeout(function () {
                ShowAlert(resources_InfoText, resources_Unlock, resources_YouCantUnlockTransfer);
            }, 300);
        } else {
            ShowMask();
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'LockUnlockTransfer&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&lockTransfer=' + lock+'&FolderView='+folderView+"&mode="+mode + "&delegatedUserGctId=" + delegateGctId
            }).then(function () {
                HideMask();
                if (frameName != '' && frameName != null) {
                    //window.frames[frameName].location = window.frames[frameName].location;
                    var mainFrame = window.document.getElementById(frameName);
                    mainFrame.src = mainFrame.src;
                }
                
                if (lock) 
                {
                    OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), categoryName, false, false);
                    //window.CreateWindow('OpenDocument', categoryName, url, 1300, 580, true);
                }
                else 
                {
                    url += "&ViewMode=true";
                    OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), categoryName, false, false);
                    //window.CreateWindow('OpenDocument', categoryName, url, 1300, 580, true);
                }
            }).fail(function () {
                HideMask();
            });
        }
    }
}

function ChangeLanguage(lang) {
	if($("#LanguageHidden").val()!=lang){
	var user =$("#UserCodeHidden").val();
    var data = { language: lang, loginName: user };
    $.ajax({
        url: "CoreMng?Category=User&Action=SetLanguage&UserCode="+user+"&UserLanguage="+lang,
        data:data
    }).then(function () {}).fail(function () {});
    
    $.ajax({
    	url: document.getElementById("ActionsUrlHidden").value+"changelanguage&UserLanguage="+lang,
    	data:data
    }).then(function () {
    	location.reload();
    	}).fail(function () {});
	}
}
// PENDING
function Lock(transferId, lock, lockedBy, frameName, delegatedUserGctId, documentId) {
	ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'LockUnlockTransfer&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&lockTransfer=' + lock +'&lockedBy=' +lockedBy +"&delegatedUserGctId=" + (delegatedUserGctId === '' ? 0 : delegatedUserGctId)  + '&documentId=' + documentId,
        cache: false
    }).then(function () {
		HideMask();
        if (frameName != '' && frameName != null) {
        }
    }).fail(function () {
        HideMask();
    });
}
// PENDING
function DissmissCopy(transferId,frameName,folderId) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DismissCopy&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&documentId=' + folderId
    }).then(function (result) {
        HideMask();
        if (result) {
            RefreshTree();
            window.frames[frameName].refreshGrid();
        } else {
            setTimeout(function () {
                ShowAlert(resources_InfoText, resources_DismissLetter, resources_CantDismissTransfer);
            }, 300);
        }
    }).fail(function () {
        HideMask();
    });
}
// PENDING
function CompleteDocumentOrTaskFunction(transferId, delegateGctId, transferTo, frameName) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CompleteDocumentOrTask&token=' + document.getElementById('TokenHidden').value + '&transferId=' + transferId + '&delegatedUserGctId=' + delegateGctId
    }).then(function (result) {
        HideMask();
        RefreshTree();
        window.frames[frameName].RebuildGrid();
    }).fail(function () {
        HideMask();
    });
}
// PENDING
function CreateDelegationTrees() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
        cache: false 
    }).then(function (contacts) {
    	var id = [];
        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
            var tab = document.createElement("li");
            tab.className = 'li_accordion';
            var toggleDelegationTree = document.createElement("i");
            var header = document.createElement("a");
            header.className = 'a_accordion';
            header.setAttribute("data-href",'#inbox_' +contacts[contactsIndex].DelegatedDepartment+"_"+ contacts[contactsIndex].UserDelegate.GctId); 
            toggleDelegationTree.className = 'tree-toggle closed';
            header.appendChild(toggleDelegationTree);
            if ($('#LanguageHidden').val() == 'AR') {
                header.innerHTML += '<span>' + contacts[contactsIndex].UserDelegate.FullNameAr + '</span>';
            } else {
                header.innerHTML += '<span>' + contacts[contactsIndex].UserDelegate.FullName + '</span>';
            }
            tab.appendChild(header);
             
            var accordingDiv = document.createElement("div");
            accordingDiv.id = 'inbox_' +contacts[contactsIndex].DelegatedDepartment+"_"+contacts[contactsIndex].UserDelegate.GctId;
            accordingDiv.className = 'accordion';
            
            var delegatedId = contacts[contactsIndex].UserDelegate.GctId;
            delegateUsername.push(contacts[contactsIndex].UserDelegate.Code);
            delegateIds.push(contacts[contactsIndex].UserDelegate.GctId);
        	    
            var treeDiv = document.createElement("div");
            treeDiv.id = 'jstreeInbox_'+contacts[contactsIndex].DelegatedDepartment+"_"+ delegatedId;
            treeDiv.innerHTML = 'a';
            
    	    accordingDiv.appendChild(treeDiv);
            tab.appendChild(accordingDiv);
            
            $('.ul_accordion').append(tab);
            id.push(contacts[contactsIndex].DelegatedDepartment+"_"+delegatedId);
            var j = 0;
          
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + delegatedId+ '&delegatedDepartment='+contacts[contactsIndex].DelegatedDepartment,
                cache: false 
            }).then(function (nodes) {
                LoadTree(nodes, 'jstreeInbox_' + id[j], delegateUsername[j], defaultDepartment);
                RefreshDelegationTree(id[j], contacts[j].DelegatedDepartment);
                j++;
            });
        }
        $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").click(function (event) {
            event.preventDefault();
            if($(this).hasClass("closed")){
                $(this).removeClass("closed");
                $(this).addClass("opened");
                $($(this).parent().attr("data-href")).slideDown();
            }else{
                $(this).removeClass("opened");
                $(this).addClass("closed");
                $($(this).parent().attr("data-href")).slideUp();
            }
            $(".TreeDiv").slideUp();
            $(".myCorr .tree-toggle").removeClass("opened");
            $(".myCorr .tree-toggle").addClass("closed");
        }); 
		RefreshTree(true);
    });
}
// PENDING
function LoadSavedQueries() {
    var tab = document.createElement("li");
    tab.className = 'li_accordion';
    var header = document.createElement("a");
    header.className = 'a_accordion';
    header.href = '#SavedQueryTree';

    var inboxIcon = document.createElement("img");
    inboxIcon.src = 'apps/mmsc/images/Resources/Inbox.svg';
    header.appendChild(inboxIcon);

    header.innerHTML += '<span>' + resources_SaveSearchCriteria + '</span>';

    var refreshIcon = document.createElement("i");

    refreshIcon.setAttribute("class", "icon icon-refresh");
    refreshIcon.setAttribute("title", resources_Refresh);
    refreshIcon.setAttribute("onclick", "RefreshTree()");
    header.appendChild(refreshIcon);


    tab.appendChild(header);
    var accordingDiv = document.createElement("div");
    accordingDiv.id = 'SavedQueryTree';
    accordingDiv.className = 'accordion';

    var treeDiv = document.createElement("div");
    treeDiv.id = 'jstreeInbox_SavedQueryTree';
    treeDiv.innerHTML = 'a';
    accordingDiv.appendChild(treeDiv);
    tab.appendChild(accordingDiv);
    $('.ul_accordion').append(tab);

    var postedData = JSON.stringify({
        token: $("#TokenHidden").val()
    });
    CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'SavedQueries', postedData, function (result) {
        LoadQueryTree(result.SavedQueriesResult);
        resizeLeftTree();
        $(".accordions .ul_accordion .li_accordion .a_accordion").click(function (event) {
            event.preventDefault();
            if (!$($(this).attr("href")).is(":visible")) {
                $("." + $(this).next().attr("class")).slideUp();
                $($(this).attr("href")).slideDown();
                $(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "url('apps/ctsc/images/Resources/Maximize.png') 5% no-repeat right");
                $(this).css("background", "url('apps/ctsc/images/Resources/Minimize.png') 5% no-repeat right");
            }
        });
    }, function () {
    },false);

}
// PENDING
function LoadQueryTree(result) {
    var arrayCollection = [];
    for (var i = 0; i < result.length; i++) {
        var obj = { "id": result[i].Id, "parent": "#", "text": result[i].Name, "icon": "apps/ctsc/images/Resources/FolderTree.svg"/*result[i].ParentIcon*/ };
        arrayCollection.push(obj);
    }

    $('#jstreeInbox_SavedQueryTree').jstree({
        plugins:
            ["contextmenu"],

        'core':
            {
                data: eval(arrayCollection),
                'strings': { 'Loading ...': resources_Loading },
                'check_callback': true
            },
        'contextmenu':
            {
                select_node: false,
                items: customMenu
            }

    })
        .bind("loaded.jstree", function (event, data) {
            $('#jstreeInbox_SavedQueryTree').jstree("open_all");
        })
        .bind("select_node.jstree", function (event, data) {
            CreateTab(resources_AdvancedSearch, 'GenericTab1821', showPage + "Templates/AdvancedSearch.html&UseFM=yes&NodeId=" + data.node.id, false, "apps/ctsc/images/Resources/CloseTab.svg");
        });
}

// PENDING
function customMenu(node) {
    var items = {
        deleteItem: {
            label: resources_Delete,
            action: function () {
                window.parent.ShowConfirmation(resources_DeleteQuery, resources_DeleteQueryConfirmation, function () {
	                var data = {
	                    token: document.getElementById("TokenHidden").value,
	                    id: node.id
	                };
	                var postedData = JSON.stringify(data);
	                $.ajax({
	                    type: "POST",
	                    url: document.getElementById("ActionsUrlHidden").value + 'DeleteQuery',
						data : JSON.parse(postedData),
	                    processData: true,
	                    error: function (xhr) {
	                    }
						}).then(function () {
							RefreshQueriesTree();
	                }).fail(function (xhr) {
	                    alert(xhr);
	                });
                }); 
            }
        }
    };
    return items;
}


// PENDING
function RefreshQueriesTree() {
    var postedData = JSON.stringify({
        token: $("#TokenHidden").val()
    });
    CallWebMethod(document.getElementById("ActionsUrlHidden").value + 'SavedQueries', postedData, function (result) {
        var arrayCollection = [];
        for (var i = 0; i < result.SavedQueriesResult.length; i++) {
            var obj = { "id": result.SavedQueriesResult[i].Id, "parent": "#", "text": result.SavedQueriesResult[i].Name };
            arrayCollection.push(obj);
        }
        $('#jstreeInbox_SavedQueryTree').jstree(true).settings.core.data = arrayCollection;
        $('#jstreeInbox_SavedQueryTree').jstree("deselect_all");
        $('#jstreeInbox_SavedQueryTree').jstree("refresh");
    }, function () {
    },false);
}
// PENDING
function SimpleSearch() {
    if ($('#searchfield').val() != '') {
        CreateTab(resources_SimpleSearch, 'SimpleSearch',getRecords + "Templates/SimpleSearch.html&UseFM=yes&filter=" + $('#searchfield').val(), false, "apps/ctsc/images/Resources/CloseTab.svg");
    } else {
        Alert(resources_FillSearchCriteria);
    }
}
// PENDING
function Recall(documentId, transferId, frameName, referenceNumber) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'RecallTransfer&token=' + document.getElementById("TokenHidden").value
            + '&documentId=' + documentId
            + '&transferId=' + transferId
            + '&referenceNumber=' + referenceNumber
    }).then(function (result) {
        if (result == "true") {
            HideMask();
            RefreshTree();
            window.frames[frameName].refreshGrid();
        } else {
            HideMask();
            setTimeout(function () {
                ShowAlert(resources_InfoText, resources_Recall, resources_CantRecallTransfer);
            }, 300);
        }
    }).fail(function () {
        HideMask();
    });
}
// PENDING
function OpenUserProfile() {
    OpenWindow('DialogIframe', 'DialogDiv',showPage + 'Templates/UserProfile.html&UseFM=yes', 600, 580, resources_UserProfile, false, false);
}

// PENDING
function OpenUserManual() {
	var win = window.open("DownloadStaticFilesServlet?filePath=/apps/ctsc/user-manual.docx", '_blank');
	  win.focus();
}

function CloseTreePanel() {
    $(".home_LeftPanel").hide();
    $(".home_RightPanel").show();
    $(".home_RightPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "left");
    $(".MainPanelsToggle").css("border-right", "2px solid #030640");
    $(".MainPanelsToggle").css("border-left", "none");
    $(".MainPanelsToggle").attr("onclick", "ShowTreePanel();");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/OpenPanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "ShowTreePanel();");
    $(".MainPanelsToggle").find("img").css("left", "2px");
    $(".MainPanelsToggle").find("img").css("right", "auto");
    ResizeRightPanelContent();
}

function ShowTreePanel() {
	$(".jstree-container-ul > .jstree-node > a > i").hide();
    $(".home_RightPanel").hide();
    $(".home_LeftPanel").show();
    $(".home_LeftPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "right");
    $(".MainPanelsToggle").css("border-left", "2px solid #030640");
    $(".MainPanelsToggle").css("border-right", "none");
    $(".MainPanelsToggle").attr("onclick", "CloseTreePanel();");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/ClosePanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "CloseTreePanel();");
    $(".MainPanelsToggle").find("img").css("right", "12px");
    $(".MainPanelsToggle").find("img").css("left", "auto");
    ResizeRightPanelContent();
}

function OpenDocument(documentId, transferId, category, title, FolderView) {
	var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&FolderView="+FolderView+"&DocumentId=" + documentId + "&DocumentCategoryId=" + category + "&TransferId=" + transferId+"&StatusId=Created"; 
	OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false);
}

function LogOut() {
    ShowConfirmation(resources_Title, resources_LogoutConfirmation, function () { LogoutConfirmation(); }, null, true);
}

function LogoutConfirmation() {
    window.open("logout?redirect=start","_self");
}
function CloseTreePanel() {
    $(".home_LeftPanel").hide();
    $(".home_RightPanel").show();
    $(".home_RightPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "left");
    $(".MainPanelsToggle").css("border-right", "2px solid #030640");
    $(".MainPanelsToggle").css("border-left", "none");
    $(".MainPanelsToggle").attr("onclick", "ShowTreePanel();");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/OpenPanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "ShowTreePanel();");
    $(".MainPanelsToggle").find("img").css("left", "2px");
    $(".MainPanelsToggle").find("img").css("right", "auto");
    ResizeRightPanelContent();
}

function ShowTreePanel() {
    $(".home_RightPanel").hide();
    $(".home_LeftPanel").show();
    $(".home_LeftPanel").css("width", "calc(100% - 8px)");
    $(".MainPanelsToggle").css("float", "right");
    $(".MainPanelsToggle").css("border-left", "2px solid #030640");
    $(".MainPanelsToggle").css("border-right", "none");
    $(".MainPanelsToggle").attr("onclick", "CloseTreePanel();");
    $(".MainPanelsToggle").find("img").attr("src", "apps/ctsc/images/Resources/ClosePanel.png");
    $(".MainPanelsToggle").find("img").attr("onclick", "CloseTreePanel();");
    $(".MainPanelsToggle").find("img").css("right", "12px");
    $(".MainPanelsToggle").find("img").css("left", "auto");
    ResizeRightPanelContent();
}

function resizeLeftTree() {
    var leftPanelHeight = document.getElementById("home_LeftPanel").clientHeight;
    var calculatedHeight = 0;
    $('.home_LeftPanel .li_accordion .a_accordion').each(function (i, items_list) {
        calculatedHeight += items_list.clientHeight ;
    });
    var delegationTreeNodeHeight = ($("#home_LeftPanel > .accordions > ul.ul_accordion > li.li_accordion").length*27)+61;
    $("#jstreeInbox").parent().css("height","calc(100% - "+delegationTreeNodeHeight+"px)");
}

function OpenUserMenu() {
	$("#userMenu").slideDown("medium");
}

function LoadMenuLanguages() {
    $("#langs").slideDown("Medium");
}

$(document).mouseup(function(e) {
	if( e.target.id != "Language" && $(e.target).parent().attr("id")!= "Language"){
       $("#userMenu").slideUp("medium");    
       $("#NotificationsList").slideUp("Medium");    
    }
});
function OpenBAMChart() {
    CreateTab(resources_BAM, "BAMTab", document.getElementById("BAMReportsUrl").value + "?UserLanguage=" + document.getElementById("LanguageHidden").value + "&LoggedInUser=" + document.getElementById("TokenHidden").value + "&StructureGctId=" + document.getElementById("StructureGcIdHidden").value + "&time=" + new Date().toTimeString(), false, "Resources/Images/CloseTab.svg");
}
function OpenDMSSite() {
    var url = document.getElementById("ActionsUrlHidden").value + "GetDMSSiteUrl";
    var postedData = JSON.stringify({
        token: document.getElementById("TokenHidden").value
    });
    CallWebMethod(url, postedData, function (retVal) {
        if (retVal.GetDMSSiteUrlResult != "") {
            window.open(retVal.GetDMSSiteUrlResult, "_blank");
        }
    }, function (fail) {

    },false);
}


function AdministrationUserClick(){
	location.href = 'ShowPage?Template=frmMainClassic&UseFM=yes';
}

// PENDING
function createDepartmentCombo(userDelegatedId)
{
    var selectList = document.createElement("select");
    selectList.id = "departmentForDelegation"; 
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'GetAllDelegatedDepartments&userDelegatedId='+ userDelegatedId,
        cache: false 
    }).then(function (result) {
    	var htmlDepartment = "";
	    for (var iDepartment = 0; iDepartment < result.Departments.length ; iDepartment++)
	    {
	        var department = result.Departments[iDepartment].Text;
    	        if ($('#LanguageHidden').val().toLowerCase() == 'ar') {
    	        	department = result.Departments[iDepartment].TextAr;
    	        }
    	        if(iDepartment==0)
	        	{
    	        	defaultDepartment = result.Departments[iDepartment].Value;
	        	}
    	        htmlDepartment += "<option value='" + result.Departments[iDepartment].Value + "'>" + department + "</option>";
	    }
	    $('#departmentForDelegation').html(htmlDepartment);
	    $('#departmentForDelegation').change(function(){
	    	RefreshDelegationTree(userDelegatedId,$('#departmentForDelegation').find(":selected").val());
	    });
    });
	return selectList;
}

// PENDING
var delegatesCount=0;
function RefreshDelegationTree(delegatedId, departmentId){
    var delegatedUserId = delegatedId.split("_")[1];
     $.ajax({
         url: document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + delegatedUserId +'&delegatedDepartment='+ departmentId
     }).then(function (nodes) {
         var arrayCollection = [];
         var categories = [];
         for (var i = 0; i < nodes.length; i++) {
     //  mha   //   if (nodes[i].NodeText.toLowerCase() != resources_Draft) {
                 if (!categories.contains(nodes[i].ParentName)) {
                     categories.push(nodes[i].ParentName);
                     var obj = { "id": nodes[i].ParentName, "parent": "#", "text": nodes[i].ParentName, "contextparams": nodes[i].ContextParams, "icon": nodes[i].ParentIcon };
                     arrayCollection.push(obj);
                 }
             // mhd - issue m301
             //var queryStrings = 'delegationGctId=' + delegateUsername + '&delegationDeptId=' + departmentId + nodes[i].AdditionalQueryString;
             var queryStrings = 'delegationGctId=' + delegateUsername[delegatesCount] + '&delegationDeptId=' + departmentId + nodes[i].AdditionalQueryString;
             // 14-11-2018 Count
             var newObj
             if(nodes[i].Count!="null"){
                newObj = { "id": nodes[i].NodeId,  "ContextParams": nodes[i].ContextParams,"parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": queryStrings ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy, "view":nodes[i].View,"filter":nodes[i].Filter,"addon":nodes[i].Addon,"mode":nodes[i].Name};
             }else{
                newObj = { "id": nodes[i].NodeId,  "ContextParams": nodes[i].ContextParams,"parent": nodes[i].ParentName, "text": nodes[i].NodeText , "icon": nodes[i].Icon, "data": queryStrings ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy, "view":nodes[i].View,"filter":nodes[i].Filter,"addon":nodes[i].Addon,"mode":nodes[i].Name};
             }
             arrayCollection.push(newObj);
          //   }
         }
         // mhd - issue m301
         delegatesCount = delegatesCount +1 ;
         $('#jstreeInbox_' + delegatedId).jstree(true).settings.core.data = arrayCollection;
         $('#jstreeInbox_' + delegatedId).jstree("refresh");
     });

}

function ctsFillNotificationPanel(notificationObject) {
	var notificationCount = notificationObject[0].NotificationCount;
	$("#CounterSpan").text(notificationCount);
	for(var i = 0;i<notificationObject.length;i++){
		notifType = notificationObject[i].Type;
		notification = notificationObject[i];
		notificationId = notificationObject[i].Id;
		folderId = notificationObject[i].FolderId;
		transferId = notificationObject[i].TransferId;
		subject =  notificationObject[i].Subject;
		category =  notificationObject[i].Category;
		referenceNumber = notificationObject[i].ReferenceNumber;
		transferFrom = notificationObject[i].TranferFrom;
		fullNameEn = notificationObject[i].FullNameEn;
		notificationDate=notificationObject[i].Date;
		liId = "notification_li_" + i;
		
		var liElement = $("<li id='" + liId + "' style='clear:both'></li>");
		liElement.addClass("ui-menu-item");
		
		var closeButton = "<div class='notification_close_button'><a onclick=\"ctsClearNotificationById(" 
			+notificationId + ",'" + liId + "')\">X</a></div>";
		var message = "<div class='notification_message'>";
		
		if (notifType == "delegation")
		{
			notifType = "delegation";
			message += fullNameEn + " ${tr.notification_delegated_you} ";
		}else{
			notifType = "transfer";
			var openCorrespondenceClick =  "openNotificationCorrespondence("+'\''+folderId+'\''+','+'\''+transferId+'\''+','+'\''+referenceNumber+'\''+','+'\''+subject+'\''+','+'\''+category+'\''+")";
			message += "<span href='#' onclick=\"" + openCorrespondenceClick+ "\"> " + fullNameEn + " ${tr.notification_new_transfer} " + referenceNumber +"<p style='color:#696969'>"+notificationDate+""+"</span>";
		}
		message += "</div>" + closeButton;
		liElement.append(message);
		$("#NotificatioUl").prepend(liElement);
	}	
}

// PENDING
function openNotificationCorrespondence(folderId, transferId, referenceNumber, subject, category)
{ 
	var notifObj = new Object();
	
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"getdocumentinfofornotifications" + '&documentId=' + folderId + '&transferId=' + transferId
    }).then(function (data) {
        notifObj.FOLDER_ID = folderId
        notifObj.TRANSFER_ID =  transferId
		notifObj.REFERENCE_NUMBER = referenceNumber;
		notifObj.LABEL = subject;
		notifObj.TYPE = category;
    	notifObj.TRANSFER_STATUS = data.transferStatus;
    	notifObj.TRANSFER_TO = data.transferTo;
    	notifObj.LOCKEDBY = data.lockedBy;
    	notifObj.TRANSFER_PURPOSE_ID = data.purposeId;
    	notifObj.TRANSFER_PURPOSE = data.transferPurpose;
    	notifObj.IS_NEW = data.isRead;
    	notifObj.TRANSFER_TYPE = data.transferType;
    	notifObj.FolderView = "CSFOLDER_" + category.toUpperCase() + "_" + ($("#LanguageHidden").val()).toUpperCase()
    	transferFrom = data.transferFrom
		notifObj.NOTIFICATION_DATE = data.Date;
    	OpenSelected(notifObj);
    });

}

// PENDING
function ctsClearAllNotifications()
{
	$.ajax({
		url : document.getElementById("ActionsUrlHidden").value+ 'clearallnotifications'
	}).then(function(result) {
		$("#NotificatioUl").empty();
		$("#CounterSpan").text("");
	});
}
function OpenNotifMenu() 
{
	if ($('#NotificationsList').is(':visible')){
		$("#NotificationsList").slideUp("Medium");
	}else{
		$("#NotificationsList").slideDown("Medium");
	}
}
// PENDING
function ctsClearNotificationById(notificationId, liId){
	var loc = document.getElementById("ActionsUrlHidden").value + 'clearnotificationbyid&notificationId='+notificationId;
	$('#' + liId).remove();
	$.ajax({
		url : loc
	}).then(function(result) {
		$('#' + liId).remove();
		var notificationCount = parseInt($("#CounterSpan").text());
		$("#CounterSpan").text(notificationCount-1);
	});
}
function RefreshDelegationTreeByCode(delegationCode){
    var index = delegateUsername.indexOf(delegationCode);
    RefreshDelegationTree(delegateIds[index],"${se.ctsDepartment}");
}
$(function(){
    $(".toggle-tree-mobile").click(function(){
        toggleMenu("#site-toolbarId");
        $("#home_LeftPanel").slideUp();
    });
    $('.menu-overlay').click(function() {
        toggleMenu("#site-toolbarId");
    });
});
function toggleMenu(element){
    var toggleMenu = $(element).width();
    toggleMenu -= toggleMenu*2;
    if($(element).hasClass("opened")){
        $(element).removeClass("opened");
        if("${se.language}"=="AR"){
            $(element).animate({right: toggleMenu});
        }else{
            $(element).animate({left: toggleMenu});
        }
        $('.menu-overlay').fadeOut();
    }else{
        $(element).addClass("opened");
        if("${se.language}"=="AR"){
            $(element).animate({right: '0%'});
        }else{
            $(element).animate({left: '0%'});
        }
        $('.menu-overlay').fadeIn();
    }
}
function backToCore() {
//    if("${se.usercode}" == 'admin'){
        window.open("GlobalMenu?Template=apps/core/templates/frameset/index.html&UseFM=yes","_self");
//    }
}
function RefreshCalendar(){
    var calendar = document.getElementById("ifr_DashboardId");
    var c = calendar.contentWindow.getCalendarMeeting();
}