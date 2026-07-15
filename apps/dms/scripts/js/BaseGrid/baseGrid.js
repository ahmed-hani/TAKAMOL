var Store = [];
var SelectedIndex;
var selectedInexes = [];
var table;
var textAlign = "${se.language1}" == "EN" ? "left" : "right";
var totalDataTableRecords = "";
var currentUser = "${se.usercode}";
var nodeId = "";
var relatedColumn = ""; 
$(document).ready(function ()
{
	nodeId = getQuerystring("folderId");
	relatedColumn = parent.getQuerystring("relatedColumn");
	 $(document).mousedown(function(){
		 if (parent.closeParentOpenedMenus) {
				parent.closeParentOpenedMenus();
			}
		 
	 });
	 $(document).tooltip({
		position : {
			my : "left bottom+100%"
		},
		content : function() {
			return this.getAttribute("title");
		}

	});
	 
	columnsCust = columnNames;
	// cols = columnsCust.length - 1;
	
	
	try
	{

		var translationObject = JSON.parse(decodeURIComponent(getQuerystring("transColumnObj")));
	}
	catch(e)
	{
		
	}
	//Translate The HeadersFound given in the url
	if(translationObject)
	{
		for (var key in translationObject) {
			  if (translationObject.hasOwnProperty(key)) {
				  
					$( "th[DBFIELD='"+key+"']" ).html(translationObject[key]);
			  }
		}
	
	}
	
	//Intialize the DataTable
	BuildDataTable();	
});

function BuildDataTable()
{
	if(typeof paramInBody === 'undefined') {
		paramInBody = "";
	}
	
	try
	{
		if(pageLength)
		{
		}
	}
	catch(e)
	{
		pageLength = 25;
	}	
	var rows_selected = [];
	var orderIndex = 0;
	var ordering = "desc";
	var expandOrLocation;
	table = $('#DataTable').DataTable(
	{
		"bJQueryUI": true,
		"processing": true,
		"serverSide": true,
		rowReorder: {
            selector: 'td:nth-child(2)'
        },
		"columns": columnsCust, 
		 "ajax": {
            "url":dataAjaxUrl,
	            "type": "POST",
	        	  data: {
	        		    paramInBody: paramInBody
	        		  }
	        },
		"sAutoWidth": true,
		"scrollY": "150px",
		"scrollX": true,
		"fnInitComplete": fnComplete,
		"pagingType": "input",
		"pageLength": pageLength,
		"lengthMenu": [ 10, 20, 25, 50, 75, 100 ],
		buttons: buttonsArray,
		"language":
		{
			"sSearch": " ${tr.Search} ",
			"zeroRecords": "${tr.NoMatchingResults}",
			"info": "${tr.Of}" + " _TOTAL_ " + "${tr.PagingItems}",
			"infoFiltered": "",
			"sLengthMenu": " _MENU_ ",
			"infoEmpty": "${tr.NoMatchingRecordsFound}",
			"sEmptyTable": "${tr.NoMatchingRecordsFound}",
			"sProcessing": "<img src='apps/dms/scripts/css/images/Loading.gif' width='50px' /><span class='GridLoadingMessage'>${tr.Loading} ${tr.PleaseWait}</span>",
			oPaginate:
			{
				"sFirst": "",
				"sLast": "",
				"sNext": "",
				"sPrevious": ""
			}
		},
		"rowCallback": function( row, data ) {
			if(parent.$("#mainMenu").find("li.locateNode").length > 0){
				parent.$("#mainMenu").find("li.locateNode").remove();
			}
			var card = $(document.createElement('div'));
			$(card).addClass("col-lg-3 col-md-4 col-sm-12 mb-sm-3");
			var icons = "";
			icons += "<span class='text-muted'><input type='checkbox'/></span>";
			icons += "<span class='text-muted more-option icon'><i class='fa fa-ellipsis-h'></i></span>";
			var text = "";
			for(var i=2;i<columnsCust.length;i++){
				if(i==2){
					if(data['NumberOfAttachments'] > 0){
						icons += "<span class='text-muted icon'>"
								+"<img title='${tr.HasAttachments} "+data['NumberOfAttachments']+" ' class='fa fa-lg icon' src='apps/dms/scripts/css/images/attachmentsRecord.svg' />"
								+"</span>";
					}
				}else{
					var title = columnsCust[i].mData;
					var textData = "";
					title = $("#DataTable_wrapper th[dbfield='"+title+"'] > div").html();
					if(data[columnsCust[i].mData]!=undefined){
						textData = data[columnsCust[i].mData];
					}else{
						textData = "";
					}
					text += "<p class='card-text'>"
								+"<strong>"+title+" : </strong>"
								+"<span title='"+textData+"'>"+textData+"<span>"
							+"</p>";
				}
			}
			card.append("<div class='card shadow hasmenu'>"
						+"<div class='card-footer'>"+icons+"</div>"
						// +"<div class='card-footer d-flex justify-content-between'>"+icons+"</div>"
						+"<div class='card-body'>"+text+"</div>"
					+"</div>");
			$('#table-card').append(card);
			$("#table-card .card .card-body .DataTables_sort_icon").remove();
		},
		"preDrawCallback": function( settings ) {
			$('#table-card').empty();
			if(localStorage.GirdView=="true" && localStorage.GirdView != undefined){
				switchToGird();
			}else{
				switchToList();
			}
		},
		dom: domData,
		rowId: '${uniqueKeyFieldName}',
		createdRow: createdRowFunction,
		responsive: true,
		columnDefs: columnDefsArray
	});
	new $.fn.dataTable.ColReorder(table,{
		fixedColumnsLeft: 2,
		order: [0]
	});
	$('#SelectAllCheckBox').on('click', function (e)
	{
		if (this.checked)
		{
			$('#DataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
			$("#table-card input[type='checkbox']").prop("checked",true);
			$("#table-card .card").addClass("selected");
		}
		else
		{
			$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
			$("#table-card input[type='checkbox']").prop("checked",false);
			$("#table-card .card").removeClass("selected");
		}
		// Prevent click event from propagating to parent
		e.stopPropagation();
	});
	// Handle click on checkbox to set state of "Select all" control
	$('#DataTable tbody').on('click', 'input[type="checkbox"]', function (e)
	{
		var $row = $(this).closest('tr');
		var data = table.row($row).data();
		$row.addClass('selected');
		var rowId = data[0];
		// Determine whether row ID is in the list of selected row IDs
		var index = $.inArray(rowId, rows_selected);
		// If checkbox is checked and row ID is not in list of selected row IDs
		if (this.checked && index === -1)
		{
			rows_selected.push(rowId);
			// Otherwise, if checkbox is not checked and row ID is in list of
			// selected row IDs
		}
		else if (!this.checked && index !== -1)
		{
			rows_selected.splice(index, 1);
		}
		var selectedIndex = $(this).closest('tr').index();
		if (this.checked)
		{
			$row.addClass('selected');
			$("#table-card input[type='checkbox']").eq(selectedIndex).prop("checked",true);
			$("#table-card .card").eq(selectedIndex).addClass("selected");
			if(relatedColumn != undefined && relatedColumn != null && relatedColumn != ""){
				if(table.rows('.selected').data().length == 1){
					parent.$("#mainMenu").find("li.locateNode").remove();
					parent.$("#mainMenu").append("<li class='dialog-input-button SeparatorBorder locateNode' onclick='locateNode("+nodeId+",\""+relatedColumn+"\");'>"
													+"<a>"
														+ resources_GoToLocation
														+ "<i class='mainGridMenuIcons icon visibleIcon fa fa-lg icon-location' title='"+resources_GoToLocation+"'></i>"
													+ "</a>"
												+ "</li>");
				}else{
					parent.$("#mainMenu").find("li.locateNode").remove();
				}
			}
		}
		else
		{
			$row.removeClass('selected');
			$("#table-card input[type='checkbox']").eq(selectedIndex).prop("checked",false);
			$("#table-card .card").eq(selectedIndex).removeClass("selected");
			if(relatedColumn != undefined && relatedColumn != null && relatedColumn != ""){
				if(table.rows('.selected').data().length == 1){
					parent.$("#mainMenu").find("li.locateNode").remove();
					parent.$("#mainMenu").append("<li class='dialog-input-button SeparatorBorder locateNode' onclick='locateNode("+nodeId+",\""+relatedColumn+"\");'>"
													+"<a>"
														+ resources_GoToLocation
														+ "<i class='mainGridMenuIcons icon visibleIcon fa fa-lg icon-location' title='"+resources_GoToLocation+"'></i>"
													+ "</a>"
												+ "</li>");
				}else{
					parent.$("#mainMenu").find("li.locateNode").remove();
				}
			}
		}
		updateSelectAllCheckBox();
		e.stopPropagation();
	});
	$('#DataTable').on('mousedown', 'tbody td, thead th:first-child', mouseDownMethod);
	
	
	$.fn.dataTable.ext.errMode = 'none';

	$('#DataTable')
	    .on( 'error.dt', function ( e, settings, techNote, message ) {
	        console.log( 'An error has been reported by DataTables: ', message );
	    } )
	    .DataTable();
		
	$('#table-card').on('click', '.card', function (e){
		var selectedIndex = $(this).parent().index();
		if(e.target.type=="checkbox" || e.ctrlKey){
			if($(this).find("input[type='checkbox']").prop("checked")==true){
				$(this).addClass("selected");
				var selectedIndex = $(this).parent().index();
			}else{
				$(this).removeClass("selected");
			}
			$('#DataTable tbody input[type="checkbox"]').eq(selectedIndex).click();
		}else{
			if(!$(this).hasClass("selected")){
				$("#table-card .card").removeClass("selected");
				$("#table-card .card input[type='checkbox']").prop("checked",false);
				$(this).find("input[type='checkbox']").prop("checked",true);
				$(this).addClass("selected");
				$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
				$('#DataTable tbody input[type="checkbox"]').eq(selectedIndex).click();
			}else{
				$("#table-card .card").removeClass("selected");
				$(this).addClass("selected");
				$("#table-card .card input[type='checkbox']").prop("checked",false);
				$(this).find("input[type='checkbox']").prop("checked",true);
				$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
				$('#DataTable tbody input[type="checkbox"]').eq(selectedIndex).click();
			}
		}
	});
	$('#table-card').on('dblclick', '.card', function (e){
		if($(this).hasClass("selected")){
			var selectedIndex = $(this).parent().index();
			$('#DataTable tbody tr').eq(selectedIndex).trigger('dblclick');
		}
	});
	$("body").on("click",".GirdLayoutButton",function(){
		switchToGird();
	}).on("click",".ListLayoutButton",function(){
		switchToList();
	}).on("click","#table-card-paging .RefreshButton",function(){
		$("#DataTable_wrapper .RefreshButton").click();
	}).on("click","#table-card-paging .ExcelButton",function(){
		$("#DataTable_wrapper .ExcelButton").click();
	}).on("click","#table-card-paging .PdfButton",function(){
		$("#DataTable_wrapper .PdfButton").click();
	}).on("click","#table-card-paging .PrintButton",function(){
		$("#DataTable_wrapper .PrintButton").click();
	}).on("click",".more-option",function(e){
		var contextMenuLeft = e.pageX;
		var contextMenuTop = e.pageY;
		var contextMenuHeight = $(".ui-menu").height();
		var contextMenuWidth = $(".ui-menu").width();
		var windowHeight = $(window).height();
		var windowWidth = $(window).width();
		if((contextMenuTop + contextMenuHeight )> windowHeight){
			contextMenuTop = windowHeight - contextMenuHeight - 10;
		}
		if((contextMenuLeft + contextMenuWidth )> windowWidth){
			contextMenuLeft = windowWidth - contextMenuWidth - 10;
		}
		$(document).contextmenu("open", $(".hasmenu:first"));
		$(".ui-menu").css({left:contextMenuLeft, top:contextMenuTop});
	}).on("mousedown",".card",function(event) {
		if(event.which==3){
			$(this).click();
		}
	});
}
$( window ).resize(function() {
	resizeTableCard();
});
function resizeTableCard(){
	var dataTableHeight = $("#DataTable_wrapper").height() - 52;
	$("#table-card").height(dataTableHeight);
}
function switchToGird(){
	setTimeout(function(){
		resizeTableCard();
		$('#table-card-paging').append($(".dataTables_paginate"));
		$('#table-card-paging').append($(".dataTables_info"));
		$('#table-card-paging').append($(".dataTables_length"));
		$('#table-card-paging .buttonDiv').remove();
		$('#table-card-paging').append(
			"<div class=\"buttonDiv\">"
			+"<a class=\"RefreshButton\"><span></span></a>"
			+"<a class=\"ExcelButton\"><span></span></a>"
			+"<a class=\"PdfButton\"><span></span></a>"
			+"<a class=\"PrintButton\"><span></span></a>"
			+"<a class=\"ListLayoutButton\"><span></span></a>"
			+"</div>");
		$("#DataTable_wrapper").hide();
		$("#DataTable").css("width","100%");
		$(".dataTables_scrollHead .dataTables_scrollHeadInner").css("width","100%");
		$(".dataTables_scrollHead .dataTable").css("width","100%");
		$("#table-card").show();
		$("#table-card-paging").show();
		
		localStorage.GirdView = true;
	}, 200);
}
function switchToList(){
	setTimeout(function(){
		$('#DataTable_wrapper').append($("#table-card-paging .dataTables_paginate"));
		$('#DataTable_wrapper').append($("#table-card-paging .dataTables_info"));
		$('#DataTable_wrapper').append($("#table-card-paging .dataTables_length"));
		$("#DataTable_wrapper").show();
		$("#DataTable").css("width","100%");
		$(".dataTables_scrollHead .dataTables_scrollHeadInner").css("width","100%");
		$(".dataTables_scrollHead .dataTable").css("width","100%");
		$("#table-card").hide();
		$("#table-card-paging").hide();
		localStorage.GirdView = false;
	}, 200);
}