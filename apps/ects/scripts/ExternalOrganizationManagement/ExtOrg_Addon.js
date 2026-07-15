var j = 0;
var data = [];
	data.push({"Function":"Add()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":resources_Add});
	data.push({"Function":"Edit()","Image":"Edit.svg","FunctionType":"Javascript","Name":"Edit","Parameters":" ","ParentId":" ","Text":resources_Edit});
	data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":resources_Delete});
var formOpenedInterval;

$(document).ready(function(){
	var winWidth = $(window).width();//screen.width;//
	if (typeof (winWidth) == 'number') {
		if (winWidth < 769) {
			sessionStorage.setItem('isResponsive', '1');
		}else{
			sessionStorage.setItem('isResponsive', '0');
		}
	}
	$("body").on("click", ".modal-static .close-modal", function(e){
		$(this).closest(".modal-static").remove();
	})
//		$.getScript("ShowPage?Template=apps/ctsc/scripts/common.js&UseFM=yes");
	$("#tb_Actions").prepend("<ul id='site-toolbarId' class='site-toolbar'></ul>");
    CreateMenu(data, 'apps/ctsc/images/Resources/', $("#site-toolbarId"), 'tb_Actions');
});
	
	
//var rootUl = document.createElement("ul");
//    rootUl.id = "site-toolbarId";
//    rootUl.setAttribute("class", "site-toolbar");
//    $("#tb_Actions").prepend($(rootUl));
//    CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

    var menus = [];

    for (var i = 0; i < data.length; i++) 
    {
            var image = data[i].Image;
            var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/css/Resources/Images/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
            menus.push(newContextMenu);
    }
    function Delete() 
    {   	
        var selectedRow = table.rows('.selected').data();
        if (selectedRow.length > 0) {
            var Ids = [];
            for (var i = 0; i < selectedRow.length; i++)
            {
            	Ids.push(selectedRow[i].DKEY);
            }
            ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function ()
    		{
            	    var data = JSON.stringify({
            	        token: $("#TokenHidden").val(),
            	        Ids: Ids,
            	        dbName:"CTS",
            	        tableName:"CTS_EXT_ORGANIZATION"
            	    });
            	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
            	    CallWebMethod(url, data, function (data) {
            	        RefreshGroup();
            	        //window.frames[window.name].RemoveSelectedRow();
            	    }, function (error) {
            	    	
            	    	window.parent.HideMask();
            	    },false);
            	
                RefreshGroup();
                //table.rows('.selected').remove();
           });
        } 
        else 
        {
            ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
        }
    }	
    function Add(){
		var itemObjJson = {};
		itemObjJson.toolbar = "S";
		var win = window.top;
		win.itemObj = itemObjJson;
		
			// OpenWindow("DialogIframe", "DialogDiv", "ShowPageDF?Template=apps/RCJY/templates/DynamicAttributes.html&UseFM=yes&UseDF=yes&EXT=YES&DBName="
   						// + "${DBName}"
   						// + "&TableName="
   						// + "${TableName}"
   						// + "&hideToolbar=true&DocumentId=0&FolderView=CTS_EXT_ORGANIZATION&parentFrame=&ects=true", 
						// $(window.parent).width() - 500, $(window.parent).height() - 200, "${tr.Add}", 
						// false, false, RefreshGroup, "");
			var url = "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName=CTS&TableName=CTS_EXT_ORGANIZATION&CSRFId=" + "${se.CSRFId}"+ "&parentFrame=" + window.name;
			OpenWindow("DialogIframe", "DialogDiv", url, 
						$(window.parent).width() - 500, $(window.parent).height() - 200, "${tr.Add}", 
						false, false, RefreshGroup, "");
			clearInterval(formOpenedInterval);
			//CheckFormOpened();
		
		if(j<1){
			j++;
			Add();
		}
		
   }

	

function Edit()
{
	var selectedRow = table.rows('.selected').data();
	
	if(selectedRow.length > 1)
	{
		//window.top.Alert("${tr.SelectOnly1Record}")
	}
	else
	{
		for (var i = 0; i < selectedRow.length; i++)
	    {
			var url = "ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName=CTS&TableName=CTS_EXT_ORGANIZATION&CSRFId=" + "${se.CSRFId}"+"&parentFrame=" + window.name+"&Code="+selectedRow[0].DKEY
			OpenWindow("DialogIframe", "DialogDiv", url, 
						$(window.parent).width()-500, $(window.parent).height()-200, "${tr.Modify}",
					false, false, RefreshGroup, window.name);
			clearInterval(formOpenedInterval);
			CheckFormOpened();
	    }
		if(j<1){
			j++;
			Edit();
		}
    }
		
}


function closeWindow()
{
	parent.closeWindow();
}

function RefreshGroup()
{
    totalDataTableRecords = "";
    var table = $('#MailDataTable').DataTable();
    table.destroy();
  	BuildDataTable();
}

function CustomValidation(formObj){
	if('ORGANIZATION_CODE' in formObj && 'ORGANIZATION_TYPE_real' in formObj){
		var orgType = formObj['ORGANIZATION_TYPE_real'];
		var orgCode = formObj['ORGANIZATION_CODE'];
		var orgKey = "0";
		if("OBJECT_KEY" in formObj){
			orgKey = formObj["OBJECT_KEY"];
		}
		if(orgType == "CR"){
			if(orgCode.length == 10){
				if(ValidateExternalOrganizationCode(orgType, orgCode)=="true" || ValidateExternalOrganizationCode(orgType, orgCode)){
					return true;
				}else{
					alert(resources_TheOrganizationCodeAlreadyExist);
				}
			}else{
				alert(resources_TheOrganizationCodeMustBeTenOfNumbers);
			}
		}else{
			if(ValidateExternalOrganizationCode(orgType, orgCode)=="true" || ValidateExternalOrganizationCode(orgType, orgCode)){
				return true;
			}else{
				alert(resources_TheOrganizationCodeAlreadyExist);
			}
		}
	}else{
		return true;
	}
}

function CheckFormOpened(){
	var orgName;
	formOpenedInterval = setInterval(function() {
		orgName = $('#DialogIframe').contents().find('#frmRecords').find('#recordView').contents().find('#ORG_NAME');
		if(orgName.length > 0){
			clearInterval(formOpenedInterval);
			var checkSpan = "<span style='position: relative; cursor: pointer' onclick='parent.parent.GetSimilarDepartment()'>"+
								"<img src='apps/ctsc/images/Resources/check.svg' style='width: 20px; top: 0; position: absolute; right: 10px'>"+
							"</span>";
			$('#DialogIframe').contents().find('#frmRecords').find('#recordView').contents().find('#ORG_NAME').parent().append(checkSpan);
		}
	},100);
}

function GetSimilarDepartment(){
	var orgName = $('#DialogIframe').contents().find('#frmRecords').find('#recordView').contents().find('#ORG_NAME').val();
	 $.ajax({
         url: document.getElementById("ActionsUrlHidden").value + 'GetSimilarDepartment',
         cache: false,
         data: {
        	 'OrgName': orgName
         }
     }).then(function (data) {
    	 var div = "";
    	 var text = "";
    	 for(var i=0; i< data.length;  i++){
    		 text += "<p>"+data[i].Name+"</p>";
    	 }
    	 if($("body").find(".modal-static").length > 0){
    		 $("body .modal-static .modal-body").html(text);
    	 }else{
        	 div = "<div class='modal-static' style='background: white; position: fixed; " +
        	 		"top: calc(50% - 100px); z-index: 110; width: 400px; height: 200px; " +
        	 		"right: calc(50% - 200px); -webkit-box-shadow: 0px 0px 10px 0px rgba(0,0,0,0.75); " +
        	 		"-moz-box-shadow: 0px 0px 10px 0px rgba(0,0,0,0.75); box-shadow: 0px 0px 10px 0px rgba(0,0,0,0.75);'>" +
        	 		"<div class='close-modal' style='background-image: url(apps/ctsc/images/Resources/Cancel.svg); " +
        	 		"background-size: cover; position: absolute; height: 20px; width: 20px; " +
        	 		"right: 0; top: 0; cursor: pointer;'></div><div class='modal-body' " +
        	 		"style='max-height: 190px; overflow-y: auto; padding: 10px 10px 0 10px;'>{text}</div></div>";
        	 div = div.replace("{text}", text);
    		 $("body").append(div);
    	 }
     });
}

function ValidateExternalOrganizationCode(type, code){
	var valid = "false";
	var key = "0";
	var selectedRow = table.rows('.selected').data();
	if(selectedRow.length == 1){
		key = selectedRow[0].DKEY;
	}
	$.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'ValidateExternalOrganizationCode',
        cache: false,
        async: false,
        data: {
       	 'OrgType': type,
       	 'OrgCode': code,
       	 'OrgKey': key
        }
    }).then(function (data) {
    	valid = data;
    });
	return valid;
}