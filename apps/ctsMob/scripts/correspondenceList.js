if(sessionStorage.isResponsive == "1" && navigator.platform=="iPhone"){
	var winWidth = $(window).width();
	$('body').css('width', winWidth + 'px');
}
var textAlign = "${se.language}" == "EN" ? "left" : "right";

$(document).ready(function () {
	var countStr = "";
	if(GetQueryString('Count') && GetQueryString('Count') != "noCount"){
		countStr = " ("+GetQueryString('Count')+")";
	}
	parent.document.getElementById("oldTypeClicked").value = decodeURIComponent(GetQueryString('linkText')) + countStr;
	parent.fillLinkText(decodeURIComponent(GetQueryString('linkText')) + countStr ,parent.document.getElementById("originalTitleHidden").value);
	BuildData();
});

var start = 0;
var length = 20;

function BuildData(filter, fromFilter){
	
	var whereFilter ='';
	if(filter)
		whereFilter = filter;
	
	if(fromFilter)
		$(".DataGrid").html("");
    $.ajax({
        url:"GetCTSRecords?NodeName="+GetQueryString('NodeName')+"&UseFM=yes&hideToolbar=true&ContextParams="+ GetQueryString('ContextParams')
        + "&mode=" + GetQueryString('mode') + "&nodeText=" + GetQueryString('nodeText') + "&iconsToDisplay=" + "${iconsToDisplay}" 
        + "&OrderBy=" + GetQueryString('OrderBy') + "&folderView=" +  "${folderView}" + "&DocCount=no&disableHeaderWhere=true&Where=" + GetQueryString('Where')
        + "&start=" + start + "&length="  + length +"&JSONCTS=true&LinkType=both&additionalFilter="+whereFilter ,
        cache: false,
        success: function(result) {
        	debugger
        	parent.fillStaticLinkText(result.iTotalRecords);
        	var resObj = result.aaData;
        	var newSpanLogo = "";
        	var boldNotRead="";
        	var typeAr = "";
        	var transferFromDeptAr = "";
        	
            for(var i = 0; i < resObj.length; i++) {
                if(resObj[i] != null){
            		if(resObj[i].IS_NEW=="1")
            		{          			
            			boldNotRead = "boldNotRead";
            		}
            		
            		if(resObj[i].TYPE_AR){
            			typeAr = resObj[i].TYPE_AR;
            		}else{
            			typeAr = ""
            		}
            		
            		if(resObj[i].TRANSFER_FROM_DEPT_AR == null){
            			transferFromDeptAr = resObj[i].TRANSFER_FROM_DEPT_AR;
            		}else{
            			transferFromDeptAr = ""
            		}

	            	$(".DataGrid").append('<div onclick="removeClassNew(this);openWorkspace('+resObj[i].TRANSFER_ID+','+resObj[i].FOLDER_ID+',\'CSFOLDER_'+resObj[i].TYPE.toUpperCase()+'_AR\''
	            	    +',\''+resObj[i].REFERENCE_NUMBER+'\',\''+resObj[i].TYPE+'\',\''+resObj[i].LABEL+'\',\''+GetQueryString('mode')+'\',\''+transferFromDeptAr+'\')"><span class="list-group-item list-group-item-action flex-column align-items-start span-grid-list">'
	            		+'<div class="mob0">'
	            		+' <div class="mob1 '+boldNotRead+'">' + newSpanLogo + '<span>'+ resObj[i].TRANSFER_FROM_DEPT_AR + '</span></div>'
	            		+' <div class="mob2 '+boldNotRead+'" ><span aria-hidden="true">' + resObj[i].TRANSFER_DATE +'</span></div>'
	            		+'</div>'
	            		+'<div class="mob3" ><span>'+ resObj[i].REFERENCE_NUMBER+'</span></div>'
	            		+'<div class="mob4" ><span>' + resObj[i].LABEL +'</span></div>'
	            		+'<div class="mob0" >'
	             		+'	<div class="mob5"><span>'+ typeAr + '</span></div>'
	            		+'	<div class="mob6">'+displayStatusIcons(resObj[i])+'</div>'
	            		+'</div>'
	            		+'</span></div>'
	            	);
	            	
	            	boldNotRead="";
                }
            }
            if(resObj.length==0){
            	$(".DataGrid").append('<div><a href="#" class="list-group-item list-group-item-action flex-column align-items-start"><center>'+resources_NoRecordsFound+'</center></a></div>');
            }
        	$(".glyphicon-fetch").removeClass("glyphicon-repeat gly-spin");
        	$(".glyphicon-fetch").addClass("glyphicon-option-horizontal");
            $(".dataContainer").css("display","block");
        }
    });
}

function fetchMore(){
	$(".glyphicon-fetch").removeClass("glyphicon-option-horizontal");
	$(".glyphicon-fetch").addClass("glyphicon-repeat gly-spin");
	start = start+length;
	BuildData($("#searchBarId").val());
}

function searchGrid(){
	start = 0;
	BuildData($("#searchBarId").val(), true);
}


function displayStatusIcons(data, i,row) {
	var actIcons="";
	
	if(data.HAS_LINKED_CORRESPONDENCE != "0")
    {
		actIcons+='<span class="glyphicon glyphicon-link" title="${tr.LinkedTo} ' + data.HAS_LINKED_CORRESPONDENCE + '"></span>';
    }

	if(data.TRANSFER_TYPE=="CC")
	{
		actIcons+='<span class="glyphicon glyphicon-subtitles" title="${tr.Copy}"></span>';
	}
	else
	{
		var today = new Date();
		var date = "";
	    if (data.FOLDER_DUEDATE != null && data.FOLDER_DUEDATE !="" && data.DUEDATE != null && data.DUEDATE!=""){
			if (data.FOLDER_DUEDATE != null && data.FOLDER_DUEDATE !=""){
				date = data.FOLDER_DUEDATE.split("/");
			}else if(data.DUEDATE != null && data.DUEDATE!=""){
				date = data.DUEDATE.split("/");
			}
			var duedate = Date.parse(date[1]+"/"+date[0]+"/"+date[2]);
			var locked = "false";
			var dueDays = Math.floor((new Date(duedate) - new Date() ) / (1000 * 60 * 60 * 24))
			
			if(dueDays == 2 || dueDays == 1)
			{
				actIcons+='<span class="glyphicon glyphicon-time" title="'+resources_Overdue_esc1+'"></span>';
			}
			else if(dueDays == 0)
			{
				actIcons+='<span class="glyphicon glyphicon-time" style="color: yellow" title="'+resources_Overdue_esc2+'"></span>';
			}
			else if(dueDays < 0)
			{
				actIcons+='<span class="glyphicon glyphicon-time" style="color: red" title="'+resources_Overdue_esc3+'"></span>';
			}
	    }
		
	}
	if(data.DOCCOUNT > 0)
	{
		actIcons+='<span class="glyphicon glyphicon-paperclip" title="${tr.attachments} '+data.DOCCOUNT+'"></span>';
	}
 	if(data.IS_PAPER_LESS=="true"){
 		actIcons+='<span class="glyphicon glyphicon-phone" title="${tr.ElectronicDocument}"></span>';
	}else{
		actIcons+='<span class="glyphicon glyphicon-file" title="${tr.PaperDocument}"></span>';
	}
	
 	if (data.PRIORITY_ID == "4") {
 		actIcons+='<span class="glyphicon glyphicon-exclamation-sign" style="color:red;" title="${tr.TopUrgent}"></span>';
    } else {
        if (data.PRIORITY_ID== "3") {
        	actIcons+='<span class="glyphicon glyphicon-exclamation-sign" style="color:orange;" title="${tr.Urgent}"></span>';
        }
    }

	return actIcons; 
}

function openWorkspace(transferId,documentId,folderView, refNb, type, label,mode, transferFromDept){
	parent.navigateToPage("transfersList",true, '<iframe id="workspaceIframe" src="ShowPageCustom?Template=apps/ctsMob/templates/workspace.html&UseFM=yes&TransferId='
			+transferId+'&folderView='+folderView+'&DocumentId='+documentId+'&refNb='+refNb+'&type='+encodeURI(type)+'&label='+encodeURI(label) 
			+ '&mode='+mode+'&documentCatgeory='+type
			+'&transferFromDept='+ encodeURI(transferFromDept)+"&NodeName="+GetQueryString('NodeName')+'">',false,false);
	
}

function removeClassNew(obj){
	$(obj).find(".mob1").removeClass("boldNotRead");
	$(obj).find(".mob2").removeClass("boldNotRead");
}