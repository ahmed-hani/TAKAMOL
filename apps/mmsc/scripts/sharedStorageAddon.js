var mode= $("#Mode").val();
var language = $('#LanguageHidden').val();
var data = [];
data.push({"Function":"Upload()","Image":"Add.svg","FunctionType":"Javascript","Name":"Add","Parameters":" ","ParentId":" ","Text":resources_Add});
data.push({"Function":"Delete()","Image":"Delete.svg","FunctionType":"Javascript","Delete":"Save","Parameters":" ","ParentId":" ","Text":resources_Delete});

$(document).ready(function(){
	$("#tb_Actions").prepend("<ul id='site-toolbarId' class='site-toolbar'></ul>");
    CreateMenu(data, 'apps/mmsc/images/Resources/', $("#site-toolbarId"), 'tb_Actions');
    $("#MailDataTable").on("click", "tr", function() {
    	checkOwner(table.rows($(this)).data());
    });
    $("#MailDataTable").on("change", "input[type='checkbox']", function() {  	
        var selectedRow = table.rows('.selected').data();
    	checkOwner(selectedRow);
    });
    $("#MailDataTable").on("dblclick", "tr", function() {
    	var selectedRow = table.rows('.selected').data();
	    var data = selectedRow[0];
		OpenWindow("DialogIframe", "DialogDiv",
				"ShowPage?UseFM=yes&Template=apps/mmsc/templates/Records/ctsc/frmOneRecord.htm&"
						+ "DBName=CTS&TableName=MMS_STORAGE_ATTACHMENT&parentFrame=" + window.name+"&Code="+data.DKEY, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Modify}",
				false, false, refreshGrid, window.name);
    });
});

var menus = [];
for (var i = 0; i < data.length; i++) {
	var image = data[i].Image;
	var newContextMenu = { title: "<a href='#'><img class='icon' src='apps/mmsc/css/Resources/Images/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
	menus.push(newContextMenu);
}

function refreshGrid(){
	totalDataTableRecords = "";
	var table = $('#MailDataTable').DataTable();
	table.destroy();
	BuildDataTable();
}


function Delete(){   	
    var selectedRow = table.rows('.selected').data();
    if (selectedRow.length > 0) {
        var Ids = [];
        for (var i = 0; i < selectedRow.length; i++){
        	if($("#TokenHidden").val() == selectedRow[i].CREATED_BY_ID){
        		Ids.push(selectedRow[i].DKEY);
        	}else{
        		window.parent.ShowAlert('error', resources_Warning, resources_YouCanOnlyDeleteYourAttachments);
        		return;
        	}
        }
        window.parent.ShowConfirmation(resources_Delete, resources_DeleteConfirmation, function (){
    	    var data = JSON.stringify({
    	        token: $("#TokenHidden").val(),
    	        Ids: Ids,
    	        dbName:"CTS",
    	        tableName:"MMS_STORAGE_ATTACHMENT"
    	    });
    	    var url = document.getElementById("ActionsUrlHidden").value + 'admindeleterecord';
    	    CallWebMethod(url, data, function (data) {
    	        RefreshGroup();
    	        //window.frames[window.name].RemoveSelectedRow();
    	    }, function (error) {
    	    	window.parent.HideMask();
    	    },false);
        	
    	    refreshGrid();
       });
    } else {
    	window.parent.ShowAlert('error', resources_Warning, resources_SelectAtLeastOneRow);
    }
}

function Upload(){
	OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=apps/mmsc/templates/Records/ctsc/frmOneRecord.htm&DBName=CTS&TableName=MMS_STORAGE_ATTACHMENT&parentFrame=" + window.name, $(window.parent).width()-500, $(window.parent).height()-200, "${tr.Add}",
			false, false, refreshGrid, window.name);
}	

function closeWindow(){
	parent.closeWindow();
}

function checkOwner(data){
	if(data.length > 0){
		for (var i = 0; i < data.length; i++){
			if($("#TokenHidden").val() == data[i].CREATED_BY_ID){
				$("#site-toolbarId li[onclick='Delete()']").show();
			}else{
				$("#site-toolbarId li[onclick='Delete()']").hide();
				return
			}
		}
	}else{
		$("#site-toolbarId li[onclick='Delete()']").show();
	}
}