$(document).ready(function () {
	
	if (GetQueryString('ViewMode') != 'true') {
		BuildMainMenu();
	}
	
	if(GetQueryString('classificationFolderDkey'))
	{
		// edit mode
		fillClassifications(GetQueryString('classificationType'), GetQueryString('classificationId'));
	}
	else
	{
		// insert mode
		fillClassifications();
	}
	
	$("#ClassificationType").change(function () {
    	fillClassifications();
    });
	
});

function fillClassifications(type, id) {
	
	if(type)
	{
		$('#ClassificationType').val(type);
	}
	
    var data = {
	        type: $('#ClassificationType').val(),
	        departmentName: $("#DepartmentName").val()
	    };
	    var postedData = JSON.stringify(data);
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'classificationlist',                       
        type: 'POST',
        data: JSON.parse(postedData),
        success: function(response){
        	
        	var options="";
            for(var i=0;i<response.length; i++)
            {
            	var description = "";
            	var language = document.getElementById("languageHidden").value;
        		if(language == 'AR')
        		{
        			description = response[i].DESCRIPTION_AR;
        		}
        		else
        		{
        			description = response[i].DESCRIPTION;
        		}
        		
            	if(response[i].DKEY == id)
            	{
            		
            		options += "<option value="+response[i].DKEY+" selected>" +description+ "</option>";
            	}
            	else
            	{
            		options += "<option value="+response[i].DKEY+">" + description+ "</option>";
            	}
            }

            $("#Classifications").html(options);
        }
    });
	
}

function BuildMainMenu() {
    if ($("#ViewModeHidden").val() != 'True' && $("#ViewModeHidden").val() != 'true') {
        BuildMenu(document.getElementById('TokenHidden').value, 'ClassificationList.html', document.getElementById('DocumentCatgeoryHidden').value, document.getElementById('StatusIdHidden').value, 'apps/ctsc/images/Resources/', 'tb_Actions');
    } else {
        $('#tb_Actions').hide();
    }
}

function Save() {
	
	var data;
	var postedData;
	var url;
	var classificationId = $('#Classifications').val();
	if (GetQueryString('classificationFolderDkey')) 
	{
		// edit mode
		data = {
		        newClassificationId: classificationId,
		        classificationFolderDkey: GetQueryString('classificationFolderDkey'),
		        folderId: GetQueryString('DocumentId')
		};
		postedData = JSON.stringify(data);
		url = document.getElementById("ActionsUrlHidden").value + 'editdocumentclassification';
	}
	else
	{
		// insert mode
	    data = {
		        classificationId: classificationId,
		        folderId: GetQueryString('DocumentId'),
		        userCode: $("#ContactUserIdHidden").val()
		};
		postedData = JSON.stringify(data);
		url = document.getElementById("ActionsUrlHidden").value + 'adddocumentclassification';
	}
	
	 $.ajax({
	        url: url,                       
	        type: 'POST',
	        data: JSON.parse(postedData),
	        success: function(response){
	        	
	        	if(response.AddClassificationResult || response.EditClassificationResult)
	        	{
	        		window.parent.CloseDialog();
	        		var frame = window.parent.document.getElementById('ifr_ClassificationsTab');
	        		frame.src = frame.src;
	        	}
	        	else
	        	{
	        		Alert(resources_ClassificationAlreadyExist);
	        	}
	        	
	        }
	    });
}

