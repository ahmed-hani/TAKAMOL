//bea - issue m347 ->
var winWidth = $(window).width();//screen.width;//
if (typeof (winWidth) == 'number') {
	if (winWidth < 769) {
		sessionStorage.setItem('isResponsive', '1');
	}else{
		sessionStorage.setItem('isResponsive', '0');
	}
}
//bea - issue m347 <-
// mfd - issue m365 ->
//window.addEventListener('resize', function () {
//    setTimeout(function(){ location.reload(); }, 1000);
//});
// mfd - issue m365 <-
$("#TokenHidden").val("${se.ctsUserId}"); 
$("#ActionsUrlHidden").val('CTSC?C='); 
var defaultDepartment = "";
// mfd - issue m271
//var delegateUsername = "";
var delegateUsername = [];
// mfd - issue m257
var delegateIds = [];
var ctsTreeNodes = [];
function CreateMainMenu(data) {
    //CreateMenu(data, 'apps/ctsc/images/Resources/', 'dropdown');    
    var rootUl = document.createElement("ul");
    rootUl.id = "site-toolbarId";
    rootUl.setAttribute("class", "site-toolbar");
    rootUl.setAttribute("parentId", "0");
    $("#ToolBarDiv1").append($(rootUl));
    //$("#ToolBarDiv1").append(' <a class="logoutIcon"><i class="icon icon-logout" onclick="LogOut();" resourceattribute="title" resourcekey="resources_LogOut" title="Log Out"></i></a>');
    CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl));
    ////CreateMoreButton();
    // mfd - issue m415 ->
    if(sessionStorage.isResponsive=="1"){
        $(".site-toolbar").addClass("site-toolbar-responsive");
    }
    // mfd - issue m415 <-
}

function AddMultiple() {
	debugger
	// mfd - PI
	showGeneralMask();
    OpenAddressBook("${tr.TransferToAddressBook}", true, true, false, true, 'TransferToNameHidden', 'TransferToHidden', '', '', false);
    
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + documentId + '&transferId=' + transferId + '&fromWhere=multipleTransfer'
    }).then(function () {
    }).fail(function () {
    });
}
function OpenAddressBook(title, showContact, multi, showCustomStructure, internal, textField, valueField, divName, prefix, isCarbon) 
{
	
	var DelegatedUserGtIdHidden   = "";
	var DelegatedDeptIdHidden = "";
	if($('#DelegatedUserGtIdHidden').val() != "")
	{
		DelegatedUserGtIdHidden   = $('#DelegatedUserGtIdHidden').val();
		DelegatedDeptIdHidden = $('#DelegatedDeptIdHidden').val();
	}
	
    var url = showPage + 'Templates/AddressbookTreeTransfer.html&UseFM=yes&FrameName=home&ShowContact=' + showContact +'&DelegatedUserGtIdHidden='+DelegatedUserGtIdHidden+'&DelegatedDeptIdHidden='+DelegatedDeptIdHidden+ '&Multi=' + multi + '&ShowCustomStructure=' + showCustomStructure + '&Internal=' + internal + '&TextField=' + textField + '&ValueField=' + valueField + '&DivName=' + divName + '&Prefix=' + prefix + '&isCarbon=' + isCarbon + '&transferForm=true&DocumentCategoryId=' + GetQueryString("CategoryId", "") + '&isTransferMultipleForm=true';
    OpenWindow('DialogIframe', 'DialogDiv', url, 750, 520, "${tr.AddressBook}", false, false);
}

function RefreshTree(resfreshSelectedTab) {
    var url = document.getElementById("ActionsUrlHidden").value + 'usernodes';
    var data = JSON.stringify({
        token: $("#TokenHidden").val()
    });
    
	try
	{
				    CallWebMethod(url, data, function (data) {
				        var arrayCollection = [];
				        var categories = [];
				        var newObj = "";
				        for (var i = 0; i < data.UserNodesResult.length; i++) {
				            if (!categories.contains(data.UserNodesResult[i].ParentName)) {
				                categories.push(data.UserNodesResult[i].ParentName);
				                var obj = { "id": data.UserNodesResult[i].ParentName, "parent": "#", "text": data.UserNodesResult[i].ParentName, "icon": data.UserNodesResult[i].ParentIcon };
				                arrayCollection.push(obj);
				            }
				            
				            if(data.UserNodesResult[i].Count != "" )
				            {
				            	newObj = { "id": data.UserNodesResult[i].NodeId,"contextparams": data.UserNodesResult[i].ContextParams,"mode":data.UserNodesResult[i].Name, "parent": data.UserNodesResult[i].ParentName, "text": data.UserNodesResult[i].NodeText + ' (' + data.UserNodesResult[i].Count + ')', "icon": data.UserNodesResult[i].Icon, "data": data.UserNodesResult[i].AdditionalQueryStr ,"folderView" : data.UserNodesResult[i].folderView ,"orderBy":data.UserNodesResult[i].orderBy,"view": data.UserNodesResult[i].View,"filter": data.UserNodesResult[i].Filter,"addon": data.UserNodesResult[i].Addon};
				            }
				            else
				            {
				            	newObj = { "id": data.UserNodesResult[i].NodeId,"contextparams": data.UserNodesResult[i].ContextParams,"mode":data.UserNodesResult[i].Name, "parent": data.UserNodesResult[i].ParentName, "text": data.UserNodesResult[i].NodeText, "icon": data.UserNodesResult[i].Icon, "data": data.UserNodesResult[i].AdditionalQueryStr ,"folderView" : data.UserNodesResult[i].folderView ,"orderBy":data.UserNodesResult[i].orderBy,"view": data.UserNodesResult[i].View,"filter": data.UserNodesResult[i].Filter,"addon": data.UserNodesResult[i].Addon};
				            }
				//            var newObj = { "id": data.UserNodesResult[i].NodeId,"contextparams": data.UserNodesResult[i].ContextParams,"mode":data.UserNodesResult[i].Name, "parent": data.UserNodesResult[i].ParentName, "text": data.UserNodesResult[i].NodeText + ' (' + data.UserNodesResult[i].Count + ')', "icon": data.UserNodesResult[i].Icon, "data": data.UserNodesResult[i].AdditionalQueryStr,"view": data.UserNodesResult[i].View,"filter": data.UserNodesResult[i].Filter,"addon": data.UserNodesResult[i].Addon};
				            arrayCollection.push(newObj);
				        }
				
				        $('#jstreeInbox').jstree(true).settings.core.data = arrayCollection;
				        if (resfreshSelectedTab != true) {
				            $('#jstreeInbox').jstree("deselect_all");
				        }
				        $('#jstreeInbox').jstree("refresh");
				
				        //$("#jstreeInbox").jstree("open_all");
				    }, function (error) {
				        //Handle exceptions
				    },false);
	}
	catch(err) 
	{
	    alert(err.message);
	}
	
	try
	{
		var delegatedUserID = "000";
	    $.ajax({
	        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
	        cache: false
	        
	    }).then(function (contacts) {
	        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
	        	
	        	var username = contacts[contactsIndex].Code;
	        	if(delegatedUserID == "000")
	        		delegatedUserID = contacts[contactsIndex].GctId;
	            $.ajax({
	                url: document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + contacts[contactsIndex].GctId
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
	                    var queryStrings = 'delegationGctId=' + username + '&' + nodes[i].AdditionalQueryString;
	                    //var newObj = { "id": nodes[i].NodeId, "parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": queryStrings,"mode":nodes[i].Name,"contextparams":nodes[i].contextParams };
	                  //  var newObj = { "id": nodes[i].NodeId, "parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": 'delegationGctId=' + username + '&' + nodes[i].AdditionalQueryString,"mode":nodes[i].Name,"contextparams":nodes[i].contextParams,"folderView" : nodes[i].folderView };
	                   // alert(nodes[i].NodeId+"\n"+nodes[i].ContextParams+"\n"+nodes[i].Name+"\n"+nodes[i].ParentName+"\n"+nodes[i].NodeText+"\n"+nodes[i].Count+"\n"+nodes[i].Icon+"\n"+nodes[i].AdditionalQueryStr+"\n"+nodes[i].folderView+"\n"+nodes[i].orderBy+"\n"+nodes[i].View+"\n"+nodes[i].Filter+"\n"+nodes[i].Addon);
	                    var newObj = { "id": nodes[i].NodeId,"contextparams": nodes[i].ContextParams,"mode":nodes[i].Name, "parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": nodes[i].AdditionalQueryStr ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy,"view": nodes[i].View,"filter": nodes[i].Filter,"addon": nodes[i].Addon};
	                    arrayCollection.push(newObj);
	                 //   }
	                }
	               if($('#jstreeInbox_' + delegatedUserID).jstree(true) == true){
	                $('#jstreeInbox_' + delegatedUserID).jstree(true).settings.core.data = arrayCollection;
	               }
	                if (resfreshSelectedTab != true) {
	                    $('#jstreeInbox_' + delegatedUserID).jstree("deselect_all");
	                }
	                $('#jstreeInbox_' + delegatedUserID).jstree("refresh");
	                
	                //CreateTree("jstreeInbox", arrayCollection);
			        //$(".jstree-container-ul > .jstree-node > a > i").hide();

	                //$('#jstreeInbox_' + id).jstree("open_all");
	
	            });
	
	        }
	    });
	    
	   
	}
	catch(err) 
	{
	    alert(err.message);
	}

}

function OpenNewWindow(id, title, url, width, height, fullscreen) {
	alert(url);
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
	//debugger;
    //var arrayCollection = [];
    var categories = []; 
    for (var i = 0; i < data.length; i++) {
            if (!categories.contains(data[i].ParentName)) {
                categories.push(data[i].ParentName);
                var obj = { "id": data[i].ParentName, "parent": "#", "text": data[i].ParentName, "icon": data[i].ParentIcon ,"folderView" : data[i].folderView, "orderBy":data[i].orderBy};
                ctsTreeNodes.push(obj);
            }
            var queryStrings;
            if (delegationGctId != null) {
                queryStrings = 'Count=' + data[i].Count + '&delegationGctId=' + delegationGctId + '&delegationDeptId=' + delegationStructId + '&' + data[i].AdditionalQueryString;
            } else {
                queryStrings = 'Count=' + data[i].Count + '&' + data[i].AdditionalQueryString;
            }

            if(data[i].Count != "" )
            {
            	var newObj = { "id": data[i].NodeId,  "ContextParams": data[i].ContextParams,"parent": data[i].ParentName, "text": data[i].NodeText + ' (' + data[i].Count + ')', "icon": data[i].Icon, "data": queryStrings ,"folderView" : data[i].folderView ,"orderBy":data[i].orderBy, "view":data[i].View,"filter":data[i].Filter,"addon":data[i].Addon,"mode":data[i].Name};
            }
            else
            {
            	var newObj = { "id": data[i].NodeId,  "ContextParams": data[i].ContextParams,"parent": data[i].ParentName, "text": data[i].NodeText , "icon": data[i].Icon, "data": queryStrings ,"folderView" : data[i].folderView ,"orderBy":data[i].orderBy, "view":data[i].View,"filter":data[i].Filter,"addon":data[i].Addon,"mode":data[i].Name};            	
            }	
            ctsTreeNodes.push(newObj);
    }
    if (treeName == null) {
        CreateTree("jstreeInbox", ctsTreeNodes);
    } else {
        CreateTree(treeName, ctsTreeNodes);
    }

}
var nodetext;
function CreateTree(id, data) {
	//mfd - m216 ->
//	$(".myCorr").click(function() {
//		$clickCount = 0;
//		if($clickCount==0){
//			var $treeview = $("#inbox #jstreeInbox");
//			$treeview.slideToggle();
//			$(".accordions .ul_accordion .li_accordion div.accordion").slideUp();
//			clickCount++;
//		}
//	});	
	//mfd - m216 <-
	// mfd - issue m254 ->
	$(".myCorr .tree-toggle").click(function() {
		$clickCount = 0;
		// mfd - issue m510
		var $treeview = $("#inbox #jstreeInbox");
		if($clickCount==0){
			if($(this).hasClass("opened")){
                $(this).removeClass("opened");
                $(this).addClass("closed");
                // mfd - issue m510
                $treeview.parent().css("height","0");
            }else{
                $(this).removeClass("closed");
                $(this).addClass("opened");
                $treeview.parent().css("height","calc(100% - 70px)");
                $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").removeClass("opened");
                $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").addClass("closed");
            }
            // mfd - issue m510
			//var $treeview = $("#inbox #jstreeInbox");
            $treeview.slideToggle();
			$(".accordions .ul_accordion .li_accordion div.accordion").slideUp();
			clickCount++;
		}
	});	
	// mfd - issue m254 <-
    $('#' + id).jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(data),
                'strings': { 'Loading ...': resources_Loading }
            }
    })
        .bind("loaded.jstree", function (event, data) {
            //$(this).jstree("open_all");
            $('#' + id).jstree("open_all");
            $(".jstree-container-ul > .jstree-node > a > i").hide();
        })
        .bind("refresh.jstree", function (event, data) {
            //$(this).jstree("open_all");
            $('#' + id).jstree("open_all");
            $(".jstree-container-ul > .jstree-node > a > i").hide();
        })
        .bind("select_node.jstree", function (event, data) {
            if (data.node.parent != '#') {
                //if ($("#li_" + data.node.id).length == 0) {
                var text = data.node.text;
                substring = "(";
                debugger;
                
                 if(text.indexOf(substring) !== -1 ){
                	
                	text = text.substr(0, text.indexOf('('));
                	nodetext = text;
                    CreateMailTab(data.node.parent + ' - ' + text, data.node.id, data.node.data + "&nodeText=" + text,data.node.original.view+"&ContextParams="+data.node.original.ContextParams+"&Mode="+data.node.original.mode+"&Where=customInput="+data.node.id,data.node.original.addon,data.node.original.folderView,data.node.original.orderBy ,data.node.original.mode);
                   
                }else{
                	
                	nodetext = text;
                    CreateMailTab(data.node.parent + ' - ' + text, data.node.id, data.node.data + "&nodeText=" + text,data.node.original.view+"&ContextParams="+data.node.original.ContextParams+"&Mode="+data.node.original.mode+"&Where=customInput="+data.node.id,data.node.original.addon,data.node.original.folderView,data.node.original.orderBy, data.node.original.mode);
                   
                }
                nodetext = text;
                CreateMailTab(data.node.parent + ' - ' + text, data.node.id, data.node.data + "&nodeText=" + text,data.node.original.view+"&ContextParams="+data.node.original.ContextParams+"&Mode="+data.node.original.mode+"&Where=customInput="+data.node.id,data.node.original.addon,data.node.original.folderView,data.node.original.orderBy, data.node.original.mode);
                //}
                debugger;
            }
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

/**
 * JMS
 * Adding Follow Up Menus
 * @param title
 * @param id
 * @param additionalQueryString
 * @param view
 * @param addon
 * @param folderView
 * @param orderBy
 */
function CreateMailTab(title, id, additionalQueryString,view,addon,folderView,orderBy,Mode) {
	debugger
//	alert("title :"+title);
//	alert("${tr.correspondence}");
//	
//	//jsm if from Follow Up menu
//	if(orderBy == "" && title.toString().contains("${tr.Follow Up}"))
//	{
//		orderBy = "to_date(FU_CREATIONDATE,'dd/mm/yyyy')desc";
//	}
//	
//	if(orderBy == "")
//	{
//		orderBy = "to_date(creation_date,'dd/mm/yyyy')desc";
//	}

	
	var oneInbox = "${se.one_inbox}";
	//Follow Up icons
    if (title.toString().contains("${tr.Follow Up}")) {
//        CreateTab(title, id, showPage + "Templates/FollowupList.html&UseFM=yes&NodeId=" + id + "&" + additionalQueryString, false, "apps/ctsc/images/Resources/CloseTab.svg");
        CreateTab(title, id,"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName="+view+"&NodeId="+ id + "&" +additionalQueryString +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+ orderBy +"&UseFM=yes&folderView="+ folderView + "&DocCount=no&disableHeaderWhere=true&oneInbox="+oneInbox+"&JSADDON="+addon, false,"apps/ctsc/images/Resources/CloseTab.svg");
    } else {
    	CreateTab(title, id,"ShowPageCustom?Template=apps/ctsc/templates/genericDataTable.html&NodeId="+id+"&Mode="+Mode+"&Where=customInput="+id+"&" + additionalQueryString +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+orderBy+"&UseFM=yes&folderView="+folderView+"&DocCount=no&disableHeaderWhere=true&oneInbox="+oneInbox+"&JSADDON="+addon, false, "apps/ctsc/images/Resources/CloseTab.svg");
//        CreateTab(title, id,"ShowPage?Template=Records/frmIdentsES&DBName=CTS&TableName="+view+"&NodeId=" + id + "&" + additionalQueryString +"&HideToolbar=true&UseFM=yes&JSADDON="+addon, false, "apps/ctsc/images/Resources/CloseTab.svg");
    }
}

function CreateDocumentWihtoutFile(id, title, category, status) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'CreateDocumentWithOutFile&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + category,
        cache: false
    }).then(function (data) {
        RefreshTree(true);
        var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + data.FolderId + '&TransferId=' + data.TransferId + '&DocumentCategoryId=' + category + '&StatusId=' + status;
        	url+= '&FolderView=' + data.FolderView
        HideMask();
        OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false);
    });
} 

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
    //$.ajax({
    //    url: document.getElementById("ActionsUrlHidden").value + 'DeleteCorrespondence?token=' + document.getElementById("TokenHidden").value + '&documentId=' + documentId
    //}).then(function (data) {
    //    HideMask();
    //    RefreshTree();
    //}).fail(function () {
    //    HideMask();
    //});
}

function LockUnlock(documentId, transferId, statusId, categoryId, categoryName, transferto, lock, readonly, frameName, purposeId, delegateGctId,delegateDeptId, referenceNum, folderView,mode, transferType) {
	
	if (delegateGctId == null) {
        delegateGctId = '';
    }
    var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&StatusId=" + statusId + "&delegationGctId=" + delegateGctId + "&delegationDeptId=" + delegateDeptId;
    url+="&ReferenceNumber=" +  referenceNum +"&FolderView=" +  folderView+"&mode="+mode + "&transferType=" + transferType;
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
// myo -m228
function Lock(transferId, lock, lockedBy, frameName, delegatedUserGctId, documentId) {
	ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'LockUnlockTransfer&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&lockTransfer=' + lock +'&lockedBy=' +lockedBy +"&delegatedUserGctId=" + (delegatedUserGctId === '' ? 0 : delegatedUserGctId)  + '&documentId=' + documentId,
        cache: false
    }).then(function () {
		HideMask();
        if (frameName != '' && frameName != null) {
//            window.frames[frameName].ChangeLockIcon(lock);
        }
    }).fail(function () {
        HideMask();
    });
}

function DissmissCopy(transferId,frameName,folderId) {
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'DismissCopy&token=' + document.getElementById("TokenHidden").value + '&transferId=' + transferId + '&documentId=' + folderId
    }).then(function (result) {
        HideMask();
        if (result) {
            RefreshTree();
            //2016-12-21_17-03-37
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

function CreateDelegationTrees() {
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ContactsThoseDelegateYou&token=' + document.getElementById("TokenHidden").value,
        cache: false 
    }).then(function (contacts) {
    	// mfd - issue m259
    	var id = [];
        for (var contactsIndex = 0; contactsIndex < contacts.length; contactsIndex++) {
            var tab = document.createElement("li");
            tab.className = 'li_accordion';
            // mfd - issue m254 ->
            var toggleDelegationTree = document.createElement("i");
            // mfd - issue m254 <-
            var header = document.createElement("a");
            header.className = 'a_accordion';
            header.href = '#inbox_' + contacts[contactsIndex].GctId;
            // mfd - issue m254 ->
            toggleDelegationTree.className = 'tree-toggle closed';
            header.appendChild(toggleDelegationTree);
            // mfd - issue m254 <-
            
            /* bea - issue m278
            var inboxIcon = document.createElement("img");
            inboxIcon.src = 'apps/ctsc/images/Resources/Inbox.png';
            header.appendChild(inboxIcon);*/
            if ($('#LanguageHidden').val() == 'AR') {
                header.innerHTML += '<span>' + contacts[contactsIndex].FullNameAr + '</span>';
            } else {
                header.innerHTML += '<span>' + contacts[contactsIndex].FullName + '</span>';
            }


            /*var refreshIcon = document.createElement("i");

            refreshIcon.setAttribute("class", "icon icon-refresh");
            refreshIcon.setAttribute("title", resources_Refresh);
            refreshIcon.setAttribute("onclick", "RefreshTree()");
            header.appendChild(refreshIcon);*/
            tab.appendChild(header);
             
            var accordingDiv = document.createElement("div");
            accordingDiv.id = 'inbox_' + contacts[contactsIndex].GctId;
            accordingDiv.className = 'accordion';

          
            /******/
            // mfd - issue m243
            //var selectDepartmentDiv = createDepartmentCombo(contacts[contactsIndex].GctId) //mha delegationcombo
            //accordingDiv.appendChild(selectDepartmentDiv); 
            /*****/
            
            var delegatedId = contacts[contactsIndex].GctId;

            // mfd - issue m271
            //delegateUsername = contacts[contactsIndex].Code;
            delegateUsername.push(contacts[contactsIndex].Code);
            // mfd - issue m257
            delegateIds.push(contacts[contactsIndex].GctId);
        	    
            var treeDiv = document.createElement("div");
            treeDiv.id = 'jstreeInbox_' + delegatedId;
            treeDiv.innerHTML = 'a';
            
    	    accordingDiv.appendChild(treeDiv);
            tab.appendChild(accordingDiv);
            
            $('.ul_accordion').append(tab);
            // mfd - issue m259 ->
            //var id = delegatedId;
            id.push(delegatedId);
            // mfd - issue m259 <-
            var j = 0;
          
            $.ajax({
                url: document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + delegatedId+ '&delegatedDepartment='+defaultDepartment,
                cache: false 
            }).then(function (nodes) {
                // mfd - issue m259 ->
            	/*LoadTree(nodes, 'jstreeInbox_' + id, delegateUsername, defaultDepartment);
                
                //bea - m180
				//RefreshDelegationTree(id, $('#departmentForDelegation').find(":selected").val());
                // mfd - issue m243
                RefreshDelegationTree(id, $("#DepartmentNameHidden").val());*/
                // mfd - issue m271
            	//LoadTree(nodes, 'jstreeInbox_' + id[j], delegateUsername, defaultDepartment);
                LoadTree(nodes, 'jstreeInbox_' + id[j], delegateUsername[j], defaultDepartment);
                RefreshDelegationTree(id[j], $("#DepartmentNameHidden").val());
                j++;
                // mfd - issue m259 <-
            });
    	    
            // mfd - issue m254 ->
    	    /*$(".accordions .ul_accordion .li_accordion .a_accordion").click(function (event) {
                event.preventDefault();
                $("." + $(this).next().attr("class")).slideUp();
                $($(this).attr("href")).slideDown();
                $(".accordions .ul_accordion .li_accordion .a_accordion").css("background", "url('apps/ctsc/images/Resources/Maximize.png') 5% no-repeat right");
                $(this).css("background", "url('apps/ctsc/images/Resources/Minimize.png') 5% no-repeat right");
                //mfd - m216 ->
                var $treeview = $("#inbox #jstreeInbox");
				$treeview.slideUp();
				//mfd - m216 <-
            });	*/		
    	    /*$(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").click(function (event) {
                event.preventDefault();
                if($(this).hasClass("closed")){
                    $(this).removeClass("closed");
                    $(this).addClass("opened");
                    $($(this).parent().attr("href")).slideDown();
                }else{
                    $(this).removeClass("opened");
                    $(this).addClass("closed");
                    $("." + $(this).parent().next().attr("class")).slideUp();
                }
                var $treeview = $("#inbox #jstreeInbox");
                $treeview.slideUp();
            }); */
    	    // mfd - issue m254 <-
        }
        // mfd - issue m259 ->
        $(".accordions .ul_accordion .li_accordion .a_accordion i.tree-toggle").click(function (event) {
            event.preventDefault();
            if($(this).hasClass("closed")){
                $(this).removeClass("closed");
                $(this).addClass("opened");
                $($(this).parent().attr("href")).slideDown();
            }else{
                $(this).removeClass("opened");
                $(this).addClass("closed");
                $($(this).parent().attr("href")).slideUp();
            }
            var $treeview = $("#inbox #jstreeInbox");
            $treeview.slideUp();
        }); 
		// mfd - issue m289
		RefreshTree(true);
     // mfd - issue m259 <-
    });

}

function LoadSavedQueries() {
    var tab = document.createElement("li");
    tab.className = 'li_accordion';
    var header = document.createElement("a");
    header.className = 'a_accordion';
    header.href = '#SavedQueryTree';

    var inboxIcon = document.createElement("img");
    inboxIcon.src = 'apps/ctsc/images/Resources/Inbox.svg';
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

function SimpleSearch() {
    if ($('#searchfield').val() != '') {
        CreateTab(resources_SimpleSearch, 'SimpleSearch',getRecords + "Templates/SimpleSearch.html&UseFM=yes&filter=" + $('#searchfield').val(), false, "apps/ctsc/images/Resources/CloseTab.svg");
    } else {
        Alert(resources_FillSearchCriteria);
    }
}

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

function OpenUserProfile() {
    OpenWindow('DialogIframe', 'DialogDiv',showPage + 'Templates/UserProfile.html&UseFM=yes', 600, 580, resources_UserProfile, false, false);
}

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

//function OpenDocument(oldDocument, documentId, category, title) {
//    RefreshTree();
//    if (oldDocument == '' || oldDocument == null) {
//        CloseDialog();
//    }
//    var url = 'ShowPage?Template=apps/ctsc/templates/Templates/DocumentMainPage.html&UseFM=yes&DocumentId=' + documentId + '&DocumentCategoryId=' + category + '&StatusId=Created&OldDocument=' + oldDocument;
//    OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false);
//}

//daf
function OpenDocument(documentId, transferId, category, title, FolderView) {
	var url = showPage + "Templates/DocumentMainPage.html&UseFM=yes&FolderView="+FolderView+"&DocumentId=" + documentId + "&DocumentCategoryId=" + category + "&TransferId=" + transferId+"&StatusId=Created"; 
	OpenWindow('DialogIframe', 'DialogDiv', url, $(window).width(), $(window).height(), title, false, false);
}

function LogOut() {
    ShowConfirmation(resources_Title, resources_LogoutConfirmation, function () { LogoutConfirmation(); }, null, true);
}

function LogoutConfirmation() {
//    ShowMask();
//    HideMask();
//    window.location = "WriteCookie?CookieName=usercode&CookieValue=&MaxAge=1&redirect=apps/ctsc/templates/Login_Form.html";
//    
    window.open("logout?redirect=start","_self");

 /*   $.ajax({
//        url: document.getElementById("AutheticationUrlHidden").value + 'Logout?userToken=' + document.getElementById("TokenHidden").value
    	  url: "WriteCookie?CookieName=usercode&CookieValue=&MaxAge=1&redirect=apps/ctsc/templates/Login_Form.html"
    }).then(function () {
        HideMask();
        window.location = "WriteCookie?CookieName=usercode&CookieValue=&MaxAge=1&redirect=apps/ctsc/templates/Login_Form.html";
    }).fail(function () {
        HideMask();
    });*/
}

//User interface (Design) functions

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
    // mfd - issue m510
    calculatedHeight+=70;
    $(".home_LeftPanel .li_accordion .accordion").css("height", "calc(" + leftPanelHeight + "px - (" + calculatedHeight + "px))");
}

function OpenUserMenu() {
	
//	if ($('#userMenu').is(':visible'))
//	{
//		// if already opened, then hide it
//		$("#userMenu").slideUp("medium");
//	}
//	else
//	{
		$("#userMenu").slideDown("medium");
//	    $(".home_TopMenu_Text .icon-arrow").css("transform", "rotate(360deg)");
//	}
}

function LoadMenuLanguages() {
    $("#langs").slideDown("Medium");
}

$(document).mouseup(function(e) {
	// mfd - issue m331 //$("#userMenu").slideUp("medium");
	/*
	 * if($("#LanguageHidden").val().toUpperCase()=="AR") $(".home_TopMenu_Text
	 * .icon-arrow").css("transform", "rotate(270deg)"); else
	 * $(".home_TopMenu_Text .icon-arrow").css("transform", "rotate(90deg)");
	 */
	// mfd - issue m331 //$("#langs").slideUp("medium");
	// JMS -- Add Notification icon
	// mfd - issue m331 //$("#NotificationsList").slideUp("Medium");
	// mfd - issue m331 ->
	if( e.target.id != "Language" && $(e.target).parent().attr("id")!= "Language"){
       $("#userMenu").slideUp("medium");    
       $("#NotificationsList").slideUp("Medium");    
    }
	// mfd - issue m331 <-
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
	    /*$('#departmentForDelegation').scombobox({
	        beforeOpen: function () {
	            ScomboboxRelativeToParent(this);
	        }
	    });*/
	    $('#departmentForDelegation').change(function(){
	    	RefreshDelegationTree(userDelegatedId,$('#departmentForDelegation').find(":selected").val());
	    });
    });
	return selectList;
}

// mhd - issue m301
var delegatesCount=0;
function RefreshDelegationTree(delegatedId, departmentId)
{
	 $.ajax({
         url: document.getElementById("ActionsUrlHidden").value + 'DelegatedUserNodes&token=' + document.getElementById("TokenHidden").value + '&delegatedGctId=' + delegatedId +'&delegatedDepartment='+ departmentId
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
             
             var newObj = { "id": nodes[i].NodeId,  "ContextParams": nodes[i].ContextParams,"parent": nodes[i].ParentName, "text": nodes[i].NodeText + ' (' + nodes[i].Count + ')', "icon": nodes[i].Icon, "data": queryStrings ,"folderView" : nodes[i].folderView ,"orderBy":nodes[i].orderBy, "view":nodes[i].View,"filter":nodes[i].Filter,"addon":nodes[i].Addon,"mode":nodes[i].Name};
             arrayCollection.push(newObj);
          //   }
         }
         // mhd - issue m301
         delegatesCount = delegatesCount +1 ;
         $('#jstreeInbox_' + delegatedId).jstree(true).settings.core.data = arrayCollection;
         $('#jstreeInbox_' + delegatedId).jstree("refresh");
     });

}

/**
 * JMS Add Notification Icon
 */
function ctsFillNotificationPanel(notificationObject) 
{
	//set notification Count
	var notificationCount = notificationObject[0].NotificationCount;
	$("#CounterSpan").text(notificationCount);
	//set notification Count
	// bea - issue m28 ->
	for(var i = 0;i<notificationObject.length;i++)
	{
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
		//skl - issue m372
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
			
			//skl - issue m372
			//message += "<span href='#' onclick=\"" + openCorrespondenceClick+ "\"> " + fullNameEn + " ${tr.notification_new_transfer} " + referenceNumber +"</span>";
			message += "<span href='#' onclick=\"" + openCorrespondenceClick+ "\"> " + fullNameEn + " ${tr.notification_new_transfer} " + referenceNumber +"<p style='color:#696969'>"+notificationDate+""+"</span>";
			//liElement.attr();
		}
		message += "</div>" + closeButton;
		liElement.append(message);
		$("#NotificatioUl").prepend(liElement);
	}
	// bea - issue m28 <-
		
	/* bea - issue m28
	for(var i = 0;i<notificationObject.length;i++)
	{
		notifType = notificationObject[i].Type;
	  
		if(notifType === 'Correspondence')
		{
		  folderId = notificationObject[i].FolderId;
		  transferId = notificationObject[i].TransferId;
		  subject =  notificationObject[i].Subject;
		  category =  notificationObject[i].Category;
		  referenceNumber = notificationObject[i].ReferenceNumber;
		  transferFrom = notificationObject[i].TranferFrom;
		
	      var liElement = $("<li></li>");
	      liElement.addClass("ui-menu-item");
	      liElement.attr("onclick", "openNotificationCorrespondence("+'\''+folderId+'\''+','+'\''+transferId+'\''+','+'\''+referenceNumber+'\''+','+'\''+subject+'\''+','+'\''+category+'\''+")");
		    
		  var span = $("<span>"+category+" Correspondence - "+subject+" tansferred from "+transferFrom+"</span>");
		  liElement.append(span);
		    
		  $("#NotificatioUl").prepend(liElement); 
		}
		else if(notifType === 'Recall')
		{
		  subject =  notificationObject[i].Subject;
		  category =  notificationObject[i].Category;
		  referenceNumber = notificationObject[i].ReferenceNumber;
		  transferFrom = notificationObject[i].TranferFrom;
		
	      var liElement = $("<li></li>");
	      liElement.addClass("ui-menu-item");
		    
		  var span = $("<span>"+category+" Correspondence - "+subject+" transfer recalled by "+transferFrom+"</span>");
		  liElement.append(span);
		    
		  $("#NotificatioUl").prepend(liElement); 
		}
		else
		{
		  fromDate =  notificationObject[i].FromDate;
		  toDate =  notificationObject[i].ToDate;
		  transferFrom = notificationObject[i].TranferFrom;
			
		  var liElement = $("<li></li>");
		  liElement.addClass("ui-menu-item");
			    
		  var span = $("<span>"+transferFrom+" delegates you from "+fromDate+" to "+toDate+"</span>");
		  liElement.append(span);
			    
		  $("#NotificatioUl").prepend(liElement); 	
		}
	}*/
	
}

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
    	// mfd - issue m425
    	//notifObj.LOCKEDBY = "";
    	notifObj.LOCKEDBY = data.lockedBy;
    	notifObj.TRANSFER_PURPOSE_ID = data.purposeId;
    	notifObj.TRANSFER_PURPOSE = data.transferPurpose;
    	notifObj.IS_NEW = data.isRead;
    	notifObj.TRANSFER_TYPE = data.transferType;
    	notifObj.FolderView = "CSFOLDER_" + category.toUpperCase() + "_" + ($("#LanguageHidden").val()).toUpperCase()
    	transferFrom = data.transferFrom
    	//skl - issue m372
		notifObj.NOTIFICATION_DATE = data.Date;
    	OpenSelected(notifObj);
    });

}

/**
 * JMS - Add Notification Icon
 * Clear All CTS Notifications
 * 
 */
function ctsClearAllNotifications()
{
	$.ajax(
			{
				url : document.getElementById("ActionsUrlHidden").value+ 'clearallnotifications'
			}).then(function(result) {
				
				$("#NotificatioUl").empty();
				$("#CounterSpan").text("");
			});

}



/**
 * JMS Add Notification Icon
 */
function OpenNotifMenu() 
{
	//bea - issue m363 ->
	//$("#NotificationsList").slideDown("Medium");
	if ($('#NotificationsList').is(':visible'))
	{
		$("#NotificationsList").slideUp("Medium");
	}else{
		$("#NotificationsList").slideDown("Medium");
	}
	//bea - issue m363 <-
}
/**
 * bea - issue m28
 * The puprose of this method is to delete a notification by id
 * @param notificationId
 * @param liId the html id of the li item holding the notification
 * 
 */
function ctsClearNotificationById(notificationId, liId)
{
	var loc = document.getElementById("ActionsUrlHidden").value + 'clearnotificationbyid&notificationId='+notificationId;
	console.log( 'ctsClearNotificationById - notificationId = ' + notificationId + ', loc =  ' + loc + ", li= " + liId);
	
		$('#' + liId).remove();
	$.ajax({
		url : loc
	}).then(function(result) {
		$('#' + liId).remove();
		//update notification Count
		var notificationCount = parseInt($("#CounterSpan").text());
		$("#CounterSpan").text(notificationCount-1);
	});
}

// mfd - issue m257
function RefreshDelegationTreeByCode(delegationCode){
    var index = delegateUsername.indexOf(delegationCode);
    RefreshDelegationTree(delegateIds[index],"${se.ctsDepartment}");
}

// mfd - issue m304 ->
$(function(){
    $(".toggle-tree-mobile").click(function(){
        toggleMenu("#site-toolbarId");
        // mfd - issue m573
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
//mfd - issue m304 <-

//skl-issue m639 >
function backToCore() {
    window.open("GlobalMenu?Template=apps/core/templates/frameset/index.html&UseFM=yes","_self");
}
//skl-issue m639 <
