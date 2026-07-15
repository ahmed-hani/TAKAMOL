      	
    function MultiStructureLazyLoad() {

    	fillInternalDeptCombo("InternalDeptFavListDiv", "InternalDeptFavDiv");
			MultiFavorites();
         }  

    function MultiFavorites() {
    	$("#treeFavorites").empty();
    	
        var treeFavorites = $('#treeFavorites').treeview({
        	nodeIcon: "fa fa-heart text-info",
        	expandIcon: 'fa fa-angle-left',
    		collapseIcon: 'fa fa-angle-down',
    		checkedIcon: 'fa fa-check-circle',
    		uncheckedIcon: 'fa fa-circle-o',
    		showBorder: false,
    		showCheckbox: true,
            dataUrl: {
    			type: "POST",
    			url: "OrganizationServlet?C=getuserfavorites", // fake url for Favorites demo only
    			success: function (data) {
    				
    				// instead of var and for loop, you can set node.selectable(false); in response
    				var map = new Map();
    				for (var i = 0; i < data.length; i++) {
    					var node = data[i];
    					node.selectable = false;
    					map.set(node.id, node);
    				}
    				//================================
    								
    				return map;
    			}
    		},
        }); 	
    }

    function AddToFavorites(){
    	var favId = $("#InternalDeptFavListDiv").val();
    	
    	if(favId!=null){
    		var isContact = $("#InternalDeptFavListDiv").select2("data")[0].isContact;
        	var forGrouping = $("#InternalDeptFavListDiv").select2("data")[0].forGrouping;
        	$('#addToFavModal .modal-body').addClass('sk-loading');
        	var favorites = [];
			
			var favorite = {};
			favorite['type'] = (isContact == false || isContact == 'false') ? 'dept' : 'user';
			favorite['id'] = favId;
			
			favorites.push(favorite);
			$.ajax({
    			type: "POST",
    			url: "OrganizationServlet?C=saveuserfavorite",
    			data: {"data" : JSON.stringify(favorites) },
    			processData: true,
    			success: function (data) {
    				MultiFavorites();
    				$('.modal-body').removeClass('sk-loading');
    			}
    		});
    	
    	}else{
    		Swal.fire({
    			title: "${tr.Warning}",
    			text: resources_Select_One_Item_Atleast,
    			showCloseButton: true,
    			confirmButtonText: '${tr.Resource_OK}',
    			icon: 'warning'
    		});
    	}
        
    	
    }

    function RemoveFromFavorites(){
    	var checked_nodes = $('#treeFavorites').treeview('getChecked');
    	
    	if (checked_nodes.length > 0){
    		
    		$('#addToFavModal .modal-body').addClass('sk-loading');
    		
    		var favorites = [];
    		for(var i in checked_nodes)
    		{
    			var node = checked_nodes[i];
    			var favorite = {};
    			favorite['dkey'] = node.id;
    			
    			favorites.push(favorite);
    		}
    		
    		$.ajax({
    			type: "POST",
    			url: "OrganizationServlet?C=removefavorite",
    			data: {"data" : JSON.stringify(favorites) },
    			processData: true,
    			success: function (data) {
    				MultiFavorites();
    				$('.modal-body').removeClass('sk-loading');
    			}
    		});
    		
    	}else{
    		Swal.fire({
    			title: "${tr.Warning}",
    			text: resources_Select_One_Item_Atleast,
    			showCloseButton: true,
    			confirmButtonText: '${tr.Resource_OK}',
    			icon: 'warning'
    		});
    	}
    }
