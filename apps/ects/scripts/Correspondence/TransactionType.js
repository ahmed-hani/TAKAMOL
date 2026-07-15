$(document).ready(function() {
	loadTemplates();
	$("#c_templates").modal();
});

function loadTemplates(){
	var documentCategory=$("#category").val();
	var token = $("#Token").val();
    $.ajax({
        url:'TemplateManagementServlet?C='+ 'TemplatesNew&token=' + token + '&documentCategory=' + documentCategory  +'&IsTemplate=true&Type=G',
        async : false,
    }).then(function (data) {

    	$("#templatesList1").empty();
    	
    	var halfData = (data.length / 2 ).toFixed();
		for(var i = 0 ; i < halfData  ; i++){
			var viewId = data[i].VIEW_ID;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			
			var mainSection = viewId + "_Main";
			var extraSection = viewId + "_Sub";
			var documentCategoryId = data[i].ID;
			var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category="+$("#category").val()+"&main-section="+mainSection+"&extra-section="+extraSection + "&physAttachments-section=" + $("#physAttachments-section").val() + "&links-section=" + $("#links-section").val() +"&documentCategoryId="+documentCategoryId + '&folderView=' + viewName;
			$("#templatesList1").append('<li class="" ><a href="#" onclick="newCorrespondenceWithTemplate(\'' + url + '\');" >'+ name +'</a></li>');
		}
		for(var i = halfData++ ; i < data.length ; i++){
			var viewId = data[i].VIEW_ID;
			var name = data[i].Name;
			var viewName = data[i].VIEW_NAME;
			
			var mainSection = viewId + "_Main";
			var extraSection = viewId + "_Sub";
			var documentCategoryId = data[i].ID;
			var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category="+$("#category").val()+"&main-section="+mainSection+"&extra-section="+extraSection + "&physAttachments-section=" + $("#physAttachments-section").val() + "&links-section=" + $("#links-section").val() +"&documentCategoryId="+documentCategoryId + '&folderView=' + viewName;
			$("#templatesList1").append('<li class="" ><a href="#" onclick="newCorrespondenceWithTemplate(\'' + url + '\');" >'+ name +'</a></li>');
		}
    });
}

function newCorrespondenceWithTemplate(url) {
	parent.document.getElementById("iframe_container").src = url;
}

function newCorrespondenceWithoutTemplate()
{
	var url = "Correspondence?Template=apps/ects/templates/Correspondence/NewCorrespondence.html&status=Created&category="+$("#category").val()+"&main-section="+$("#main-section").val()+"&extra-section="+$("#extra-section").val() + "&physAttachments-section=" + $("#physAttachments-section").val() + "&links-section=" + $("#links-section").val();
	parent.document.getElementById("iframe_container").src = url;
}