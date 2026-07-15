var actionUrlCTS = 'CTSC?C=';
var actionUrl = 'CTSMOB?C=';
var userDefaultDepartment = document.getElementById('UserDefaultDepartment').value;
var depLi = "";
if(sessionStorage.isResponsive == "1" && navigator.platform=="iPhone"){
	var winWidth = $(window).width();
	$('body').css('width', winWidth + 'px');
}

$(document).ready(function () {
	$("#backUl").hide();
	$("#linkText").text($('#titleHidden').val());
	getUserInfo();
	buildMenu();
});

function openNav() {
  document.getElementById("mySidenav").style.width = "250px";
}

function closeNav() {
  document.getElementById("mySidenav").style.width = "0";
}

function getUserInfo(){
	$("#lblUsername").text('${se.ctsUserFullName}'.replace("null",""));
	$("#lblStructure").text('${se.ctsDepartment_ar}');
	
	depLi = "";
    var currentDep;
    $.ajax({
        url: actionUrlCTS + 'getctsdepartments',
        cache: false,
        success: function(data) {
            for(var i = 0; i < data.userDepartment.length; i++) {
                if(data.userDepartment[i]!=null){
                	if(data.userDepartment[i].RoleKey.trim() == userDefaultDepartment.trim())
                        currentDep = data.userDepartment[i].RoleKey.trim(); 
                	depLi += '<li onClick="changeDept(this);" id="'+data.userDepartment[i].RoleKey.trim()+'"><a href="">'
                	    + '- ' + data.userDepartment[i].RoleName${se.language} +'</li>';
                }
            }
            $("#submenu1").html(depLi);
        }
    });
}

function buildMenu(){
    var nodesPanel = "";
    $.ajax({
        url: actionUrl + 'getmobilectsnodelist',
        cache: false,
        success: function(data) {
            for(var i = 0; i < data.length; i++) {
                if(data[i] != null){
                	var countStr = "";
                	if(data[i].Count != "noCount")
                		countStr = " ( "+data[i].Count+" ) ";
                	debugger
                	nodesPanel += '<div class="col-md-12 col-xs-12 main-menu-div list-group-item-menu href-menus" '
                			   + 'link="ShowPageCustom?Template=apps/ctsMob/templates/correspondenceList.html'
			     	           + '&iconsToDisplay=0&UseFM=yes&hideToolbar=true&ContextParams='+ data[i].ContextParams +'&NodeName='+ data[i].Name+'&mode='+ data[i].mode
                               + '&Count=' + data[i].Count + '&nodeText=' + data[i].NodeTextAr+'">'
                			   + '<div class="col-md-3 col-xs-4 counter">'+countStr+'<span class="glyphicon glyphicon-chevron-left"></span></div>'
                			   + '<div class="col-md-7 col-xs-6 menu-title">'
                			   + '<span class="flex-column" role="button"> '+ data[i].NodeTextAr + '</span>'
                		       + '</div>'
                		       + '<div class="col-md-2 col-xs-2"><img src='+data[i].Icon+' style="width:20px"></div>'
                		       + '</div>';
                }
            }
            
            nodesPanel += '<div class="col-md-12 col-xs-12 main-menu-div list-group-item-menu href-menus" id="activitiyStudy"'
	        	   + 'link="ShowPage?Template=apps/ctsMob/templates/correspondenceList.html&DBName=CTS&TableName=test'+'">'
			   + '<div class="col-md-3 col-xs-4 counter"><span class="glyphicon glyphicon-chevron-left"></span></div>'
			   + '<div class="col-md-7 col-xs-6 menu-title">'
			   + '<span class="flex-column" role="button">${tr.ActivityStudyPanel}</span>'
		       + '</div>'
		       + '</div>';
            
            $("#mobTreeNodes").html(nodesPanel);
            
            $(".href-menus").click(function(){
            	var menuLink = $(this).attr("link");
            	if($(this).attr("id") != null && $(this).attr("id") == 'addNew'){
            	    $.ajax({
            	        url: actionUrlCTS + 'CreateDocumentWithOutFile&token=' + document.getElementById("TokenHidden").value  + '&documentCategory=Internal',
            	        cache: false,
            	        async:false
            	    }).then(function (data) {
//            	    	alert(data.FolderId + "/" + data.TransferId);2036756/3156474
            	    	parent.navigateToPage("menuBox",true, '<iframe id="workspaceIframe" src="ShowPage?Template=apps/ctsMob/templates/workspace.html&UseFM=yes&TransferId='
            	    			+data.TransferId+'&DocumentId='+data.FolderId+ '&mode=Created'+'&folderView=CSFOLDER_INTERNAL_AR'+'&refNb='+'&type='+encodeURI("${tr.New Internal Correspondence}")
            	    			+'&label='+'&transferFromDept=' +'">',false,false);
            	    });
            	}
            	else if($(this).attr("id") != null && $(this).attr("id") == 'activitiyStudy'){
        	    	parent.navigateToPage("menuBox",true, '<iframe id="workspaceIframe" src="ShowPage?Template=apps/ctsMob/templates/activityStudyPanel.html">',false,false);
            	}
            	else{
            		navigateToPage("menuBox",true, '<iframe id="transferIframe" src="'+menuLink+'" >',false,false);
            		$("#categoryList").val('<iframe id="transferIframe" src="'+menuLink+'" >');
            	}
            });
        }
    });
}

function changeDept(elmnt) {
	if(elmnt.id != null){
		
		data = {
				token: document.getElementById('TokenHidden').value,
				defaultDepartment: elmnt.id,
		};
		postedData = JSON.stringify(data);
		$.ajax({
			type: "POST",
			url: actionUrlCTS + 'SaveUserDepartment',
			data:{"data" :postedData},
			processData: true,
			async: false,
			error: function (xhr) {
			}
		}).then(function (result) {
			parent.location.reload();
		}).fail(function (xhr) {
			alert(xhr);
		});
	}
}

function SaveSuccess(refreshparent) {
    if (refreshparent == 'True') {
        window.parent.location.reload();
    }
}

function LogOut() {
    ShowConfirmation(resources_Title, resources_LogoutConfirmation, function () { LogoutConfirmation(); }, null, true);
}

function LogoutConfirmation() {
  window.open("logout?redirect=start","_self");
}

function navigateToPage(pageId, reload, link, fromBack,fromInsideWorkspace){
	var direction = '';
	var textAlign = '';
	if(fromBack){
		direction = '100%';
		textAlign = '-150%';
	}
	else{
		direction= '-100%';
		textAlign = '150%';
	}

	$("#"+pageId).animate({
		right:direction
	}, 600, function() {
	    $(this).css('right', textAlign);
	    if(reload && !fromBack){
	    	$("#"+pageId).next().html(link);
	    }
	    
	    if(fromBack){
			$("#"+pageId).prev().css('right','0');
			$("#"+pageId).prev().css('width','100%');
		}else{
			$("#"+pageId).next().css('right','0');
			$("#"+pageId).next().css('left','-25%');
			$("#"+pageId).next().css('width','100%');
		}
	});
	
	if(fromBack){
		var backPage=$("#"+pageId).prev()[0].id;
		if($("#"+pageId).prev().attr("id")=="menuBox"){
			$("#backUl").hide();
		}else{
			$("#backUl").show();
			$("#backUl").attr("onclick","navigateToPage('"+backPage+"',false,'',true,false)");
		}
		if(!fromInsideWorkspace)
		{
			fillLinkOnBack(backPage);
		}
		if(reload){
	    	$("#"+pageId).prev().html(link);
	    }
		if($("#"+pageId).prev().attr("id")=="menuBox"){
			buildMenu();
		}
	}else{
		var backPage=$("#"+pageId).next()[0].id;
		if($("#"+pageId).next().attr("id")=="menuBox"){
			$("#backUl").hide();
		}else{
			$("#backUl").show();
			$("#backUl").attr("onclick","navigateToPage('"+backPage+"',false,'',true,false)");
		}
	}
}

function fillLinkText(value,oldVal){
	$("#oldTitleHidden").val($("#linkText").html());
	$("#titleHidden").val(value);
	$("#linkText").html(value);
}

function fillStaticLinkText(value){
	var oldText = $("#linkText").text();
	var newText = '';
	if(oldText.indexOf("(") >-1)
		newText = oldText.substring(1, oldText.indexOf("(")) +"("+value+")";
	else
		newText = oldText +" ("+value+")";
	$("#linkText").text(newText);
	$("#oldTitleHidden").val(newText);
}

function fillLinkOnBack(backPage){
	if(backPage =="menuBox" )
	{
		$("#linkText").text($("#originalTitleHidden").val());
	}
	else
	{
		$("#linkText").text($("#oldTitleHidden").val());
	}
}

function backToWorkspace(documentId){
	navigateToPage('transfersList',false,'',false,true);
	window.history.back();
}