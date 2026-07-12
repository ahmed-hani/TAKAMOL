function saveRole()
{
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
	 
		formData.DKEY = document.getElementById("DKEY").value;
		formData.BRANCH_ID = document.getElementById("branchId").value;
		formData.FIRSTMENU = "CTSC";
		formData.ROLE_NUMBER = formData.NAME;
		data.form = formData;
		parent.window.ShowMask();
			        // process the form
			        $.ajax({
			            type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
			            url         : 'CTSC?C=addnewrole', // the url where we want to POST
			            data        : JSON.stringify(data), // our data object
			            dataType    : 'json', // what type of data do we expect back from the server
		                 encode          : true,
		                 contentType: 'application/json; charset=utf-8' 
			        }).then(function (data) {
			        	
			        	parent.window.HideMask();
			        	if(data == true)
			        	{
			        		Alert(resources_GeneratedSuccessfully);
			        	}
			        	else
			        	{
			        		Alert(resources_CallFailed);
			        	}
			        	
			            //BuildGrid(data);
			        }).fail(function (xhr) {
			        	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
	       	            Alert(node.innerHTML);
			            //Alert(resources_CallFailed);
			        });


}


function ModifyParent()
{
	
	 var formData = {};
	 var data     = {};
	 if(!processData(formData)) return;
	 formData.DKEY = document.getElementById("FolderId").value;
	 data.form = formData;
	 
	 parent.window.ShowMask();
     // process the form
     $.ajax({
         type        : 'POST', // define the type of HTTP verb we want to use (POST for our form)
         url         : 'ADMINC?C=modifyparent', // the url where we want to POST
         data        : JSON.stringify(data), // our data object
         dataType    : 'json', // what type of data do we expect back from the server
          encode          : true,
          contentType: 'application/json; charset=utf-8' 
     }).then(function (data) {
     	
     	parent.window.HideMask();
     	if(data == true)
     	{
     		Alert(resources_GeneratedSuccessfully);
     	}
     	else
     	{
     		Alert(resources_CallFailed);
     	}
     	
         //BuildGrid(data);
     }).fail(function (xhr) {
     	var node = (new DOMParser()).parseFromString(xhr.responseText, "text/xml").documentElement;
            Alert(node.innerHTML);
         //Alert(resources_CallFailed);
     });

	 
	 
	 
	 
}