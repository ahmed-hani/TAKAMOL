﻿$('#DocumentCatgeoryHidden').val(GetQueryString('documentCategory'))

$(document).ready(function () {
 	
    ShowMask();
    $.ajax({
        url: document.getElementById("ActionsUrlHidden").value + 'Templates&token=' + document.getElementById("TokenHidden").value + '&documentCategory=' + GetQueryString('documentCategory'),
        cache: false
    }).then(function (data) {
    	debugger;
        LoadTree(data);
        HideMask();
    });
});

function LoadTree(objects) {
    $('#jstreeInbox').jstree({
        plugins:
            ["wholerow"],
        'core':
            {
                data: eval(TreeObjects(objects))
            }
    })
        .bind("loaded.jstree", function (event, data) {
            $(this).jstree("open_all");
        })
        .bind("select_node.jstree", function (event, data) {

        })
        .bind("dblclick.jstree", function (event) {

            var tree = $(this).jstree();
            var node = tree.get_node(event.target);
            if (node.data.IsFile) {
                Save(node.data.Path , node.data.Name);
            }
        });
}

function TreeObjects(data) {
    var arrayCollection = [];
    for (var i = 0; i < data.length; i++) {
        var extraParams = {};
        extraParams.IsFile = data[i].IsFile;
        extraParams.Path = data[i].Path;
        extraParams.Name = data[i].Name;
        extraParams.ParentId = data[i].ParentId;
        var obj = {};
        obj.id = data[i].Path;

        if (data[i].ParentId != "") {
            obj.parent = data[i].ParentId;
        } else {
            obj.parent = "#";
        }
        obj.text = data[i].Name;
        if (data[i].IsFile) {
            obj.icon = 'apps/ctsc/images/Resources/Word.svg';
        } else {
            obj.icon = 'apps/ctsc/images/Resources/FolderTree.svg';
        }
        obj.data = extraParams;
        arrayCollection.push(obj);

    }
    return arrayCollection;
}

var templatePath = '';

function Save(path,name) {
	 
  	        ShowMask();
	        var category = $('#DocumentCatgeoryHidden').val();
	        
	        
	    	postedData = JSON.stringify(postedData);
	    	
	    	 var postedData = {
	    			    token: document.getElementById('TokenHidden').value,
		                documentCategory: category,
		                filePath: path,
		                TransferId: GetQueryString('TransferId'),
		                FileName: name,
		                documentId: GetQueryString('DocumentId')
		            };
		    	postedData = JSON.stringify(postedData);
		    	
	    	
	        $.ajax({
	            type: "POST",
	            url: document.getElementById("ActionsUrlHidden").value + 'GenerateFillManualBookmarks',
	            data: {"data": postedData},
	            dataType: "json",
	            processData: true
	        }).then(function (result) {
	        	window.parent.RefreshAttachementTree()
  	        	  window.parent.CloseDialog();
 	        }).fail(function (xhr) {
 	        	window.parent.RefreshAttachementTree()
	        	 window.parent.CloseDialog();
               
          
 
 	      	
	       
	      });
	    
	
}

 
function Upload() {
    if ($('#jstreeInbox').jstree().get_selected(true).length > 0) {
        var selectedNode = $('#jstreeInbox').jstree().get_selected(true)[0].data;
        if (selectedNode.IsFile) {
        	Save(selectedNode.Path , selectedNode.Name);
        } else {
            Alert(resources_SelectATemplate);
        }

    } else {
        Alert(resources_SelectATemplate);
    }

}

 
