//bea - issue m309 ->
// mfd - issue m375
//if(sessionStorage.isResponsive == "1"){
var checkAll = GetQueryString('checkAll');
if(sessionStorage.isResponsive == "1" && navigator.platform=="iPhone"){
	var winWidth = $(window).width();
	$('body').css('width', winWidth + 'px');
}
//bea - issue m309 <-
var Store = [];
var SelectedIndex;
var selectedInexes = [];
var dateIndexes = [];
var fieldIndexes = [];
var table; //datatable

var Where ="${Where}";
var readyOnly = "${readOnly}";
if(parent.document.getElementById('grid_ifr')!=null)
{
	Where = parent.document.getElementById('grid_ifr').name;
}

var fromWhere = "${fromWhere}";
var auditOperation = "${auditOperation}";
var auditToken = "${auditToken}";

var textAlign = "${se.language}" == "EN" ? "left" : "right";
var totalDataTableRecords = "";
var searchFields          = "";
var additionalWhere       = "";
var filterText = "";
var allFilter = true;
var readFilter = false;
var newFilter = false;
var CCedFilter = false;
var overDueFilter = false;
var IsFollowup = false;
//bea - issue m255
var transferFromColumnId = -1;

$("#searchfield").keypress(function(event){

    if (event.keyCode === 10 || event.keyCode === 13){
        event.preventDefault();
    SearchFields();
    }

  });
$(document).ready(function () {

	$('#DocumentIdHidden').val(GetQueryString('DocumentId'));
	$('#DelegatedUserGtIdHidden').val(GetQueryString('delegationGctId'));
	$('#DelegatedDeptIdHidden').val(GetQueryString('delegationDeptId'));
	$("#NodeIdHidden").val(GetQueryString('NodeId'));
	$("#TokenHidden").val("${se.ctsUserId}"); 
	$("#ActionsUrlHidden").val('CTSC?C='); 
	$("#ContactGcIdHidden").val("${se.ctsUserId}");
	$("#ContactNameHidden").val("${se.ctsUserFullName}");
	$("#RecallNotificationHidden").val("True");	
	
	var hideMainMenu = "${hideToolbar}";
	if(hideMainMenu == "true")
	{
		BuildDataTable();
	}
	else
	{
		FillHiddenValues();
	}
});

function FillHiddenValues()
{ 
	$.ajax({
		url: "MMSC",
		data: {
	    	"C" : "fillhiddenvalues",
	    	"nodeId" : $("#NodeIdHidden").val(), 
			"token"  :  $("#TokenHidden").val()
    	},
        type: 'POST',
        cache: false,
	    success: function(data)
	    {
	    	var values = [];
	    	values = data; 
	    	$('#DocumentCatgeoryHidden').val(values[0].CategoryName);
	    	$('#StatusIdHidden').val(values[0].StatusName);
//	    	BuildMainMenu();
	    	BuildDataTable();
//	        ShowRecallNotification();
	        BuildMainMenu();
//	        Search();   
    $('#tb_Actions .site-toolbar li ul li').click(function () {
        $('#tb_Actions .site-toolbar li.SelectedStatus').removeClass('SelectedStatus');
        $(this).addClass('SelectedStatus');
    });
    	},
    	failure: function(errMsg) 
    	{
    	}
	});
}
/**
 * bea - issue m306
 * isResponsive()
 * By resolving issue m310 this function is useless
 */
function isResponsive()
{
	var winWidth = $(window).width();//screen.width;//
	if (typeof (winWidth) == 'number') {
		if (winWidth < 769) {
			return true;
		}
	}
	return false;
}
/**
 * bea - issue m306
 * showDataTableResponsiveActionsMenu()
 */
function showDataTableResponsiveActionsMenu()
{
	//mfd - issue m413
	// skl - issue m374
	//if(fromWhere!= "LinkedSearch"){
	if(fromWhere!= "LinkedSearch" && ((GetQueryString('nodeText')!="Completed%20" && GetQueryString('folderView')=="FOLLOWUP_USERS_VIEW")||GetQueryString('folderView')!="FOLLOWUP_USERS_VIEW")){
		//bea - issue m344 ->
		$('#tb_Actions').addClass("correspondence_dt_actions");
		//bea - issue m344 <-
		$('#tb_Actions').hide();
		// mfd - issue m392
		if($("#actionsToggleIcon").length==0){
			var actionsToggleIcon = "<img id='actionsToggleIcon' src='apps/ctsc/images/Resources/GreyBars.svg'>";
			$("#GridControlDiv").prepend($(actionsToggleIcon));
			$("#actionsToggleIcon").click(function(){
				if($('#tb_Actions').is(":visible")){
					$('#tb_Actions').slideUp();
				}else{
					$('#tb_Actions').slideDown();
				}
			});
			$('#searchfield').prependTo("#GridControlDiv");
		}// mfd - issue m392
	//mfd - issue m413
	}
}

//bea - issue m310 ->
if(sessionStorage.isResponsive == "1"){
	showDataTableResponsiveActionsMenu();
}
//bea - issue m310 <-

function BuildMainMenu()
{
	
    $.ajax({
        url: 'MMSC?C=ViewActions&token=' + document.getElementById('TokenHidden').value + '&viewName=MailListForm.html&categoryId=' + document.getElementById('DocumentCatgeoryHidden').value + '&statusId=' + document.getElementById('StatusIdHidden').value,
        async: false
    }).then(function (data) {
    	/*bea - issue m310 by resolving issue m310 this will be applied leaving this will make the this redundant and show the menu toggle button twice
		// bea - issue m306 ->
    	if ( isResponsive() )
		{
			showDataTableResponsiveActionsMenu();
		}
		// bea - issue m306 <-
		*/
        var rootUl = document.createElement("ul");
        rootUl.id = "site-toolbarId";
        rootUl.setAttribute("class", "site-toolbar mailListFormMenu");
        $("#tb_Actions").prepend($(rootUl));
       CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions', null, "ActionMenu", "");
       
       var menus = [];
        for (var i = 0; i < data.length; i++) {
            if ((data[i].Function != '' || data[i].Name == 'Others') && data[i].Name != 'ShowAll' && data[i].Name != 'ShowRead' && data[i].Name != 'ShowCced' && data[i].Name != 'SignedByMeStatus' && data[i].Name != 'MyLetters'
                && data[i].Name != 'ShowNew' && data[i].Name != 'ShowOverdue' && data[i].Name != 'IncomingFilter' && data[i].Name != 'InternalFilter' && data[i].Name != 'OutgoingFilter' && (document.getElementById('StatusIdHidden').value == "1" || (data[i].Name != 'MultipleNote')) && data[i].Name!="visualTracking") {
                var image = data[i].Image;
                if (image == '') {
                    image = 'AddNote.svg';
                }

                var childrenArray = [];
               
                    childrenArray = CreateContextSubMenu(data[i].Id, data);
                    if (childrenArray.length == 0) {
                        var newContextMenu = { title: "<a href='#'>" + data[i].Text + "</a>", cmd: data[i].Function };
                    } else {
                        var newContextMenu = { title: "<a href='#'>" + data[i].Text + "<img class='icon GreyIcon' src='apps/ctsc/images/Resources/GreyArrow.svg'/></a>", cmd: data[i].Function, children: childrenArray };
                    }
                   
                 if (data[i].ParentId == 0) {
                	 
                	 //JMS The The menus By File By Template are added statically. TO DO Dynamically
                	 if(data[i].Text == "${tr.Others}")
                	{
                		 for(var j=0;j<newContextMenu.children.length;j++)
                		{
                			 if(newContextMenu.children[j].title.indexOf("${tr.createOutgoing}")!=-1)
                			 {
                				 newContextMenu.children[j] = { title: "<a href='#'>" + newContextMenu.children[j].title + "<img class='icon GreyIcon' src='apps/ctsc/images/Resources/GreyArrow.svg'/></a>", cmd: newContextMenu.children[j].Function, children: [{ title: "<a href='#'>${tr.By Template}</a>", cmd: "CreateOutgoingByTemplate()" },{ title: "<a href='#'>${tr.By File}</a>", cmd:"CreateOutgoingByFile()"}] };
                				 
                			 }
                			 
                		}
                		 
                	}
                	//bea - issue m117 ->
 					if (newContextMenu.children != null){
 						for ( var j=0; j < newContextMenu.children.length; j++)
 						{
 							if( newContextMenu.children[j].cmd == "CompleteAndArchive()" ){
 								newContextMenu.children.splice(j, 1);
 							}
 						}
 					}
 					//bea - issue m117 <-
                    menus.push(newContextMenu);
                }
            }
        }
        // mfd - issue m415 ->
        if(sessionStorage.isResponsive=="1"){
            $(".site-toolbar").addClass("site-toolbar-responsive");
            // mfd - issue m381 ->
            $(".correspondence_dt_actions").click(function(event) {
				if($(".site-toolbar-responsive").length>0){
					if ($(event.target).attr('class')=="inbox_Menu correspondence_dt_actions") {
						$(".site-toolbar-responsive li ul").slideUp(fast);
					}
				}
			});
            // mfd - issue m381 <-
        }
        // mfd - issue m415 <-
        
//        var test = JSON.stringify(menus);
//        console.log("menus >>> "+test);

        
        /*
        var rootUl = document.createElement("ul");
        rootUl.id = "site-toolbarId";
        rootUl.setAttribute("class", "site-toolbar");
        $("#tb_Actions").prepend($(rootUl));
        CreateMenu(data, 'apps/ctsc/images/Resources/', $(rootUl), 'tb_Actions');

        var menus = [];

        for (var i = 0; i < data.length; i++) {
        	if(data[i].Name == 'CreateOutgoingByFile')
        		data[i].Text = 'Outgoing By File';
        	if(data[i].Name == 'CreateOutgoingByTemplate')
        		data[i].Text = 'Outgoing By Template';
            if (data[i].Name != 'CreateOutgoing' && data[i].Function != '' && data[i].Name != 'ShowAll' && data[i].Name != 'SendFax' && data[i].Name != 'Export Correspondence' && data[i].Name != 'ShowRead' && data[i].Name != 'ShowCced'
                && data[i].Name != 'ShowNew' && data[i].Name != 'ShowOverdue' && (document.getElementById('StatusIdHidden').value == "Inbox" || (data[i].Name != 'MultipleNote' && data[i].Name != 'MultipleTransfer'))) {
                var image = data[i].Image;
                if (image == '') {
                    image = 'SearchSmall.png';
                }
                var newContextMenu = { title: "<a href='#'> <img class='icon' src='apps/ctsc/images/Resources/" + image + "'/> " + data[i].Text + "</a>", cmd: data[i].Function };
                menus.push(newContextMenu);
            }
        }*/
        
        
        
       /* var temp = [];
        temp.push({title:"<a href='#'>Lock/Unlock</a>",cmd:"LockUnlock()",children:[{title:"<a href='#'>Dismiss Copy</a>",cmd:"DissmissCopy()",children:[{"title":"<a href='#'>Dismiss Copy</a>","cmd":"DissmissCopy()"}]}]} );*/
        
        
//        JSON.stringigy
        
        $(document).contextmenu({
            delegate: ".dataTable td",
            menu: menus ,
            select: function (event, ui) {
                eval(ui.cmd);
            },
            beforeOpen: function (event, ui) {
                var $menu = ui.menu,
                    $target = ui.target,
                    extraData = ui.extraData;
                ui.menu.zIndex(9999);
            }
        });

    });
}


function CreateContextSubMenu(parentId, data) { // Classic
    var children = [];
    var child;
    for (var j = 0; j < data.length; j++) {
        if (data[j].ParentId == parentId) {
            // mfd - issue 453 >
            if('${se.cts_user_create_outgoing}'=="false" && (data[j].Text.indexOf("${tr.createOutgoing}")!=-1)){
                break;
            }
            // mfd - issue m453 <
            var child = { title: "<a href='#'>" + data[j].Text + "</a>", cmd: data[j].Function };
            children.push(child);
        }
    }
    return children;
}

var sameItemClick;
function BuildDataTable()
{
	var rows_selected = [];
	var columnsCust = [];
	var columnDef = [];
	
	fillColumns(columnsCust,columnDef);
	  //LEL  No arrows should appear at the initial load of the grid, and at the thrid time of sorting it should hide the arrows. Only 1 arrow appears after sorting and the arrow that appears is vertically aligned with the text
	  $.fn.dataTable.defaults.column.asSorting = ['desc', 'asc', ''];
    // fix filter after refresh datatable
    rebuildAdditionalWhere();
    //Create the datatable after finish of creating the table above
	// table = $('#MailDataTable').DataTable($.extend(true,{
	table = $('#MailDataTable').DataTable({
			'bJQueryUI'	:true,
	        "processing": true,
	        "serverSide": true,
			"deferRender": true,
			// colResize: {
				// resizeTable: true
			// },
	 /*  "language": {
            "zeroRecords": resources_NoMatchingRecordsFound,
            "info": "(" + resources_Showing + " " + resources_Page + " _PAGE_ " + resources_Of + " _PAGES_ )",
            "infoEmpty": resources_ShowingZeroEntries,
            "infoFiltered": "(" + resources_FilteredFrom + " _MAX_ " + resources_TotalEntries + ")",
            "sEmptyTable": resources_NoDataInTable,
            "sLengthMenu": resources_Show + " _MENU_ " + resources_Entries,
            oPaginate: {
                "sFirst": resources_First,
                "sLast": resources_Last,
                "sNext": resources_Next,
                "sPrevious": resources_Previous
            }
        },*/
	         "ajax": {
	             "url": "GetMMSRecords?DBName="+"${DBName}"+"&TableName="+"${TableName}",
	             "type":"POST",
	             "data": function ( d ) {
	               return $.extend( {}, d, {
	                 "DBName"                : "${DBName}",
	                 "TableName"             : "${TableName}",
	                 "Where"         		 : Where,
		             "OrderBy"     			 : "${OrderBy}",
		             "JSONCTS"				 : "true",
		             "Count"       			 : "no",
		             "FieldList"   			 : "min",
		             "totalDataTableRecords" : totalDataTableRecords,
		             "iconsToDisplay"        : "${iconsToDisplay}",
		             "additionalFilter"		 : searchFields,
		             "additionalWhere"       : additionalWhere,
		             "DocCount"	        	 : "${DocCount}",
		             "LinkType" 			 : "both",
		             "auditOperation" 		 : auditOperation,
		             "auditToken" 		     : auditToken,
		             "fromWhere"             :fromWhere
	               } );
	             }
	         },
//	        "ajax": {
//	            "url": "GetCTSRecords?DBName="+"${DBName}"+"&TableName="+"${TableName}"+"&Count=yes&Where=${Where}&JSONCTS=true&MaxRows=10",
//	            "dataSrc": function ( json ) 
//	            {
//	              return json.aaData;
//	            }
//	        },			
	         "scrollX": true,
	         //"bSort":true,
//	         "responsive": true,
//            "scrollY": "70vh",
            "scrollCollapse": true,
            "iDisplayLength": 20,
            createdRow: function (row, data, index) {
                        $('td', row).eq(1).html(displayStatusIcons(/*row,*/ data, index,row));
                    if (data.PRIORITY_ID == '2') {
//                        $(row).css('cssText', 'color: #00AE8D !important;');
                        $(row).css('cssText', 'color: #25677d !important;');
                    }
                    if (data.PRIORITY_ID == '3') {
                        $(row).css('cssText', 'color: #FFA500 !important;');
                    }
                    if (data.PRIORITY_ID == '4') {
                        $(row).css('cssText', 'color: #FF0033 !important;');
                    }
           
            },
            "lengthMenu": [10,20, 25, 50, 75, 100],
            "blength":true,
//            "bLengthChange": false,
            "pagingType": "input",
	        "language": {
	            "sSearch": " " + "${tr.Search}" + " ",
	            "zeroRecords": "${tr.NoMatchFound}",
	            "info": "_START_ "+"${tr.to}" + " _END_ " + "${tr.Items} " +"${tr.of}" +" _TOTAL_ ",
	            "infoFiltered": "${tr.of}" + " _TOTAL_ " + "${tr.Items}",
	            "sLengthMenu": " _MENU_ ",
	            "infoEmpty": "${tr.NoEntries}",
	            "sEmptyTable": "${tr.TableIsEmpty}",
	            "sProcessing": "<img src='apps/ctsc/images/Resources/Loading.gif' /><span class='GridLoadingMessage'>" + resources_Loading + " " + resources_PleaseWait + "</span>",
	            oPaginate: {
	                "sFirst": "",
	                "sLast": "",
	                "sNext": "",
	                "sPrevious": ""
	            }
	        }, 
             "bAutoWidth": false,
            "initComplete":function(settings,json){
	      	  $("#DataTable_wrapper .Header th > div > span").each(function(index ){
	    		  if($(this).parent().text()!="")
	    			  $(this).addClass("icon");
	    		});
	      	$('.paginate_page').text(resources_Page+" ");
	      	$('.paginate_of').text($('.paginate_of').text().replace( /of/gi,resources_Of));
	      	
           	 addToolTips();
             totalDataTableRecords = json.totalDataTableRecords;
				$("#dataTableHeader1").css("opacity","1");
				
				// change td width >
				var tableWidth = 0;
				$('#MailDataTable thead tr:first').each(function() {
					var columnIndex = 0;
					$.each(this.cells, function(){
						var columnSize = $(this).attr("fieldsize");
						if(columnSize>=150 && columnSize!=undefined){
							$("#MailDataTable thead tr th:eq("+columnIndex+")").width(columnSize);
							$("#MailDataTable thead tr th:eq("+columnIndex+")").css("min-width",columnSize+"px");
							$("#MailDataTable thead tr th:eq("+columnIndex+")").css("max-width",columnSize+"px");
							$("#MailDataTable thead tr th:eq("+columnIndex+")").removeClass("MinimumImageColumnWidth");		
							
							$("#MailDataTable tbody tr td:eq("+columnIndex+")").width(columnSize);
							$("#MailDataTable tbody tr td:eq("+columnIndex+")").css("min-width",columnSize+"px");
							$("#MailDataTable tbody tr td:eq("+columnIndex+")").css("max-width",columnSize+"px");
							$("#MailDataTable tbody tr td:eq("+columnIndex+")").removeClass("MinimumImageColumnWidth");
							
							columnSize = parseInt(columnSize) + 10;
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").width(columnSize);
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").css("min-width",columnSize+"px");
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").css("max-width",columnSize+"px");
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").removeClass("MinimumImageColumnWidth");
						}else{
							columnSize = $(this).innerWidth() + 4;						
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").width(columnSize);
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").css("min-width",columnSize+"px");
							$(".dataTables_scrollHead .MailDataTable thead tr th:eq("+columnIndex+")").css("max-width",columnSize+"px");
						}	
						tableWidth += parseInt(columnSize);
						columnIndex++;
					});
				});		
				$('.dataTables_scrollHead .dataTables_scrollHeadInner').width(tableWidth);
				$('.dataTables_scrollHead .MailDataTable').width(tableWidth);
				$('#MailDataTable').width(tableWidth);
				// change td width <<
			// draggable column			 
			// $('#MailDataTable').colResizable({
				// liveDrag:true, 
				// gripInnerHtml:"<div class='grip'></div>", 
				// draggingClass:"dragging", 
				// resizeMode:'overflow',
				// disabledColumns: [0],
				// partialRefresh:1
			// });
            },
        	columns: columnsCust,
            columnDefs: columnDef
            ,deferRender: true
           , dom: '<"top">rt<"bottom">ilBp<"clear">'
           //, dom: '<"top">Rrt<"bottom">ilBp<"clear">'
            ,buttons: [
          			{
          			    header: true,
          			    text: "<img src='apps/ctsc/images/Resources/refresh.svg' style='width:16px;height:16px'  title='"+ resources_Refresh+"'/>",
          			    className: 'refreshbtn',
          			    action: function(){
          			    	if ($('#MailDataTable tbody tr').length > 0) 
          			    	{
          			    		totalDataTableRecords = "";
          			            var table = $('#MailDataTable').DataTable();
          			            table.destroy();
          			        }
          			    	BuildDataTable();
          			    }
          			},
                      {
                          extend: 'print',
                          header: true,
                          text: "<img onclick=auditTrail('printcorrespondences') src='apps/ctsc/images/Resources/Print.svg' style='width:16px;height:16px'  title='"+resources_Print+"'/>"
                      },
                      {
                          extend: 'excel',
                          header: true,
                          text:"<img onclick=auditTrail('exporttoexcel') src='apps/ctsc/images/Resources/Excel.svg' style='width:16px;height:16px' title='"+ resources_Excel+"'/>",
                          //Bug - 85 - the exported file doesn't have a name --[JMS]
                          filename:'${tr.exportToExcel}',
                      },
                       {
                           extend: 'pdf',
                           header: true,
                           text: "<img onclick=auditTrail('exporttopdf') src='apps/ctsc/images/Resources/PDF.svg' style='width:16px;height:16px'  title='"+ resources_Pdf+"'/>",
                           orientation: 'landscape',
                           pageSize: 'LEGAL',
                           //Bug - 86 - the expoerted file doesn't have a name --[JMS]
                           filename:'${tr.exportToPDF}'
                       }
                  ],
				"fnDrawCallback": function(settings) {
					// draggable column  
					// $('#MailDataTable').colResizable({
						// liveDrag:true, 
						// gripInnerHtml:"<div class='grip'></div>", 
						// draggingClass:"dragging", 
						// resizeMode:'overflow',
						// disabledColumns: [0],
						// partialRefresh:1
					// });
					// change td width >>
					$("#MailDataTable thead tr th:eq(0)").width(40);
					$("#MailDataTable thead tr th:eq(0)").css("min-width","40px");
					$("#MailDataTable thead tr th:eq(0)").css("max-width","40px");	
					
					$("#MailDataTable tbody tr td:eq(0)").width(60);
					$("#MailDataTable tbody tr td:eq(0)").css("min-width","60px");
					$("#MailDataTable tbody tr td:eq(0)").css("max-width","60px");
					
					$('.dataTables_scrollHead .dataTables_scrollHeadInner').width($('#MailDataTable').width());
					$('.dataTables_scrollHead .MailDataTable').width($('#MailDataTable').width());
					// change td width <<
					
//					if(!isCorrespondenceTable()){
//						$(".MinimumImageColumnWidthIcon").hide();
//					}
				},
           
//           ,"fnDrawCallback": function() {
//   	        var $dataTable = table.dataTable();
//   	        $dataTable.fnAdjustColumnSizing(false);
//
//   	        // TableTools
//   	        if (typeof(TableTools) != "undefined") {
//   	            var tableTools = TableTools.fnGetInstance(table);
//   	            if (tableTools != null && tableTools.fnResizeRequired()) {
//   	                tableTools.fnResizeButtons();
//   	            }
//   	        }
//   	        //
//   	        var $dataTableWrapper = table.closest(".dataTables_wrapper");
//   	        var panelHeight = $dataTableWrapper.parent().height();
//
//   	        var toolbarHeights = 0;
//   	        $dataTableWrapper.find(".fg-toolbar").each(function(i, obj) {
//   	            toolbarHeights = toolbarHeights + $(obj).height();
//   	        });
//
//   	        var scrollHeadHeight = $dataTableWrapper.find(".dataTables_scrollHead").height();
//   	        var height = panelHeight - toolbarHeights - scrollHeadHeight;
//   	        $dataTableWrapper.find(".dataTables_scrollBody").height(height - 24);
//
//   	        $dataTable._fnScrollDraw();
//   	    }
           
           
           
           
           
//	        "ajax": {
//	        	url: "DMSC?maxRows=20&lang=EN&folderId=386&s_cmd=getdatatablerecords",
//	        	dataSrc: function(json){
//	        		columns = json.columns;
//	        		return json.aaData;
//	        	}
//	        },
//	        "columns" : columns
        	
//	      'columnDefs': [{
//	         'targets': 0,
//	         "bSort": false,
//	         'searchable':false,
//	         'orderable':false,
//	         "aaSorting": [],
//	         'className': 'dt-body-center',
//	         'render': function (data, type, full, meta){
//	             return '<input type="checkbox" name="id[]" value="' 
//	                + $('<div/>').text(data).html() + '">';
//	         }
//	      }]
//	      ,'order': [1, 'desc']
	   // }, {colResize: {
            // resizeTable: true
        // }}));
		});
		// table.colResize.redraw();
				// draggable column
				// $("body").on("mouseup mousemove",".JColResizer",function(e){
					// var i=0;
					// if(e.target.className=="JColResizer"){
						// $('#MailDataTable tbody tr:first').each(function() {
							// $.each(this.cells, function(){
								// $(".dataTables_scrollHead .MailDataTable thead tr th:eq("+i+")").width($(this).width());
								// $(".dataTables_scrollHead .MailDataTable thead tr th:eq("+i+")").css("max-width",$(this).css("width"));
								// $(".dataTables_scrollHead .MailDataTable thead tr th:eq("+i+")").css("padding",$(this).css("padding"));
								// $(".dataTables_scrollHead .MailDataTable thead tr th:eq("+i+")").css("text-align",$(this).css("text-align"));
								// i++;
							// });
						// });		
						// $('.dataTables_scrollHead .dataTables_scrollHeadInner').width($('#MailDataTable').width());
						// $('.dataTables_scrollHead .MailDataTable').width($('#MailDataTable').width()).removeClass("JCLRFlex JColResizer");
					// }
				// });

//	
//	  table.on('draw', function (a, b, c) {
//	        table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
//	            cell.innerHTML = "<input type='checkbox' style='border: 0px;display: inline-block;' /><span class='RowNumber' style='border: 0px;display: inline-block;'>" + (i + 1) + ".</span>";
//	        });
//	    });
//	
//	
//	 $('#table').on('draw.dt', function() {
//	     $('.paginate_button').not('.previous, .next').each(function(i, a) {
//	        var val = $(a).text();
//	        val = new Intl.NumberFormat('ar-EG').format(val);
//	        $(a).text(val);
//	     })
//	  });
	if(readyOnly != "true")
	{
		$("#MailDataTable").on("dblclick", "tr", function() {
			//bea - issue m502 ->
			/*
			//bea - issue m432
			var noneCorrespondenceTables = ['CTS_BOOKMARKS', 'CTS_ATTACHMENT_TAG', 'CTS_USER_ROLE_FAVORITE_VIEW', 'CTS_TRANSFER_PRIORITY', 'CTS_TRANSFER_PURPOSE', 'CSUSERROLEVIEW'];
			if ( noneCorrespondenceTables.indexOf('${TableName}') > -1 )
			{
				return;
			}
			/*
			//mfd - issue m298
			//bea - 118, 115
			//if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG"){
			if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG" || "${TableName}" == "CTS_USER_ROLE_FAVORITE_VIEW"){		
				return;
			}
			*/
			if ( !isCorrespondenceTable('${TableName}') )
			{
				return;
			}
			//bea - issue m502 <-
		    var selectedRow = table.rows('.selected').data();;
		    var data = selectedRow[0];
		    OpenSelected(data);
		});
	}
	
	 $('#MailDataTable').on('mousedown', 'tbody td, thead th:first-child', function (e) {
	        if (!$(this).children().is("input[type='checkbox']")) {
	            $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
	            $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
	            $(this).parent().find('input[type="checkbox"]').trigger('click');
}//SAUUPDATE260218
	            if ($("#PreviewDiv").length > 0) {
	                var $row = $(this).closest('tr');
	                var data = table.row($row).data();
	                if (data != "undefined" && data != null) {

                        sameItemClick = $(this).parent().closest('tr').hasClass('selected') && table.rows('.selected').data().length == 1;
                        if ($("#PreviewDiv").is(":visible") && !sameItemClick) {
                            LoadDocumentPreview(data, 1);
                        }
                        if (!$("#PreviewDiv").is(":visible")) {
                            firstClick = true;
                        }
                    }

                }
            //}//SAUUPDATE260218
        });
    
    
       // Handle click on "Select all" control
        /* $('#SelectAllCheckBox').on('click', function(){
	      // Check/uncheck all checkboxes in the table for the current page
	      var rows = table.rows({ 'search': 'applied' , 'page': 'current'}).nodes();
	      $('input[type="checkbox"]', rows).prop('checked', this.checked);
	   });*/
	 $('#SelectAllCheckBox').on('click', function (e) {
         if (this.checked) {
             $('#MailDataTable tbody input[type="checkbox"]:not(:checked)').trigger('click');
         } else {
             $('#MailDataTable tbody input[type="checkbox"]:checked').trigger('click');
         }
         // Prevent click event from propagating to parent
         e.stopPropagation();
     });
	 table.on('draw', function (a, b, c) {
	        table.column(0, { search: 'applied', order: 'applied' }).nodes().each(function (cell, i) {
	            cell.innerHTML = "<input type='checkbox' style='border: 0px;' /><span class='RowNumber'>" + (i + 1 + b._iDisplayStart) + ".</span>";
	        });
	    });
	 table.on( 'init.dt', function () {
		 if(checkAll == "true"){
		    setTimeout(function () { $('#SelectAllCheckBox').trigger('click'); }, 500);
		 }
	 });
    table.on( 'page.dt', function () {
        rebuildAdditionalWhere();
    });
	   // Handle click on checkbox to set state of "Select all" control
		$('#MailDataTable tbody').on('click', 'input[type="checkbox"]', function (e){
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
			if (this.checked)
			{
				$row.addClass('selected');
			}
			else
			{
				$row.removeClass('selected');
			}
//			updateSelectAllCheckBox();
			e.stopPropagation();
		});
		
		// mfd - issue m350 ->
		var tapped=false;
		// mfd - issue m389
		var tappedIndex = null;
	    $("#MailDataTable").on("touchend","tr",function(e){
	        // mfd - issue m389 ->
	    	/*if(!tapped){
	            tapped=setTimeout(function(){
	                tapped=null
	            },500);
	        }else{
	            clearTimeout(tapped);
	            tapped=null
	            if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG" || "${TableName}" == "CTS_USER_ROLE_FAVORITE_VIEW"){    
	                return;
	            }
	            var selectedRow = table.rows('.selected').data();;
	            var data = selectedRow[0];
	            OpenSelected(data);
	        }
	        e.preventDefault();*/
	        $("#MailDataTable").on("touchend","tr",function(e){
                if(tappedIndex != table.row(this).index()){
                    tappedIndex = table.row(this).index();
                    $(this).find("input[type='checkbox']").trigger('click');
                }else{
                    $(this).find("input[type='checkbox']").trigger('click');
                    if(!tapped){
                        tapped=setTimeout(function(){
                            tapped=null;
                        },500);
                    }else{
                        clearTimeout(tapped);
                        tapped=null;
                        $(this).trigger('dblclick');	
                    }
                }
                e.preventDefault();
                // mfd - issue m389 <-
            });
	    });
		// mfd - issue m350 <-
}

function OpenTransferSearch(row) {
    var documentId = row.BaseDocument.DocumentId;
    var categoryId = row.BaseDocument.Category;
    var transferId = row.TransferId;
    var url = "Templates/DocumentMainPage.aspx?DocumentId=" + documentId + "&DocumentCategoryId=" + categoryId + "&TransferId=" + transferId + "&ViewMode=true" + '&FormObjectName=' + GetQueryString('FormObjectName') + '&FormViewName=' + GetQueryString('FormViewName') + '&DbName=' + GetQueryString('DbName') + '&KeyName=' + GetQueryString('KeyName') + '&FormMode=' + GetQueryString('FormMode'); //&StatusId=" + row.TransferStatusId;
    window.parent.OpenWindow('DialogIframe', 'DialogDiv', url, $(window.parent).width(), $(window.parent).height(), row.BaseDocument.ReferenceNumber + " | " + row.BaseDocument.Subject, false, false);
}

var transferSubjectColumnIndex = -1;
var retransferCommentColumnIndex = -1;
function fillColumns(columnsCust,columnDef)
{
	var iconCount = parseInt("${iconsToDisplay}");
	//bea - issue m255 ->
	var i = 0;
	//bea - issue m255 <-
	$("#MailDataTable th").each(function(index )
	{
		   if($(this).attr("DBField"))
		   {
			   var obj = {};
			   var columnName = $(this).attr("DBField");
			   //bea - issue m255 ->
			   if( columnName == 'TRANSFER_FROM')
			   {
				   transferFromColumnId = i-1;
			   }
			   if( columnName == 'TRANSFER_SUBJECT')
			   {
				   transferSubjectColumnIndex = i-1;
			   }
			   if( columnName == 'RETRANSFER_COMMENT')
			   {
				   retransferCommentColumnIndex = i-1;
			   }
			   i++;
			   //bea - issue m255 <-
			   if($(this).attr("dateIndex"))   
			   {
				   var index = $(this).attr("dateIndex");
				   dateIndexes.push(parseInt(index)+iconCount+1);
			   }
			   if($(this).attr("index"))   
			   {
				   var index = $(this).attr("index");
				   fieldIndexes.push(parseInt(index)+iconCount+1);
			   }
			   obj["data"] = columnName;
			   columnsCust.push(obj);
		   }
		   else
		   {
			   if($(this).find('#SelectAllCheckBox').attr("id") == "SelectAllCheckBox")
			   {
				   var obj = {};
				   obj["data"] = "CHECKBOX";
				   columnsCust.push(obj);
			   }
		   }
		   $(this).attr("style","");
	});
	
	fillColumnDef(columnDef);
}

function fillColumnDef(columnDef)
{
	var obj = {'targets': 0,
	 			'searchable': false,
	 			'orderable': false,
	 			'className': 'dt-body-center checkBoxWidth',
	 			'render': function (data, type, full, meta)
	 			{
	 				return '<input type="checkbox" style="border: 0px;">';
	 			}
 			  };
	
	columnDef.push(obj);
	
	var iconCount = parseInt("${iconsToDisplay}");
	for(var i = 1 ;i<= iconCount ; i++)
	{
		obj = {};
		obj.targets = i;
		obj.searchable = false;
		obj.orderable = false;
		obj.className = 'MinimumImageColumnWidthIcon';
		obj.render = function(data , type , full,meta)
		{
			return displayStatusIcons(full, i );
		}
		columnDef.push(obj)
	
	}
	
	var columnsCount = parseInt("${columnsCount}");
	for(var j=0 ; j<dateIndexes.length;j++)
	{
		obj = {};
		obj.targets = dateIndexes[j];
		obj.searchable = false;
		obj.orderable = true;
//		includes(2)
		obj.className = 'MaximumColumnWidth';
		obj.render = function(data , type , full,meta)
		{
			return data;
		}
		columnDef.push(obj)
	
	}
	
	for(var j=0 ; j<fieldIndexes.length;j++)
	{
		obj = {};
		obj.targets = fieldIndexes[j];
		obj.searchable = false;
		obj.orderable = true;
		obj.className = 'MinimumImageColumnWidth';
		//bea - m255 ->
		/*obj.render = function(data , type , full,meta)
		{	
			return data;
		}*/
		if(j == transferFromColumnId)	
		{
			obj.render = function(data , type , full,meta)
			{
				if (full.DELEGATE_FOR != "" )
				{
					data = full.TRANSFER_FROM + " " + resources_OnBehalfOf + " " + full.DELEGATE_FOR;
				}
				return data;
			}
		}else if(j == retransferCommentColumnIndex || j == transferSubjectColumnIndex){
			obj.render = function(data , type , full,meta){	
				return "<div class='HtmlTD'>"+data+"</div>";
			}
		}else{
			obj.render = function(data , type , full,meta)
			{	
				return data;
			}
		}
		//bea - m255 <-
		columnDef.push(obj)
	
	}
	
}


function CheckIfDocExistInStore(docId) {
    for (var i = 0; i < Store.length; i++) {
        if (Store[i].DocumentId == docId) {
            return true;
        }
    }
    return false;
}


//var clickedAdd = false;
function Add() {
    if (selectedInexes.length > 0) {
//        if (!clickedAdd) {
//            clickedAdd = true;
//            event.preventDefault();
//            $("#add_li").prop("disabled", true);
            window.parent.ShowMask();

            var url = document.getElementById("ActionsUrlHidden").value + 'AddLinkedMail';
            linkedDocIds = [];
            $.each(selectedInexes, function (index, value) {
                linkedDocIds.push(Store[parseInt(value)].DocumentId);
            });
            var postedData = JSON.stringify({
                token: $("#TokenHidden").val(),
                currentDocumentId: $("#DocumentIdHidden").val(),
                linkedDocumentIds: linkedDocIds,
                delegateFor: GetQueryString("delegateId")
            });
//        CallWebMethod(url, data, function (data) {
//                window.parent.HideMask();
//                window.parent.CloseDialog();
//                var frame = window.parent.document.getElementById('ifr_LinkedMailsTab');
//                frame.src = frame.src;
//                //window.parent.frames['ifr_LinkedMailsTab'].location = window.parent.frames['ifr_LinkedMailsTab'].location;
//
//            }, function (error) {
//                Alert(resources_CallFailed);
//            });
            $.ajax({
                url: url,
                type: "POST",
                data: {"data": postedData},
                dataType: "json",
                processData: true
            }).then(function (result) {
            	window.parent.HideMask();
              window.parent.CloseDialog();
              var frame = window.parent.document.getElementById('ifr_LinkedMailsTab');
              frame.src = frame.src;
            }).fail(function (result) {
                Alert(resources_CallFailed);
            });

//        }
    } else {
        Alert(resources_NoRowsSelected);
    }
}

function Paging(number) {
    var recordCount = $('#PageNumber').val();
    var pageNumber = number * recordCount;
    $('#table tbody tr').each(function () {
        $(this).hide();
    });
    for (var z = pageNumber - recordCount; z < pageNumber ; z++) {
        if ($('#trbody_' + z).length > 0) {
            $('#trbody_' + z).show();
        }
    }
}

function Clear() {
    $('#SearchInput').val('');
    selectedInexes = [];
    $('#table').html('');
    BuildGridHeader();
}

function SearchFields()
{
    rebuildAdditionalWhere();
	searchFields = document.getElementById("searchfield").value;
	if ($('#MailDataTable tbody tr').length > 0) 
  	{
  		  totalDataTableRecords = "";
          var table = $('#MailDataTable').DataTable();
          table.destroy();
    }

    BuildDataTable();
}

function ValidateCheckboxes(obj) {
    var allChecked = true;
    var allUnchecked = true;
    selectedInexes = [];
    $(".SearchLinkedMailCheckbox").each(function () {
        if (!$(this).is(":checked")) {
            $(this).parent().parent().removeClass("active");
            allChecked = false;
            $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", true);
        }
        if ($(this).is(":checked")) {
            $(this).parent().parent().addClass("active");
            allUnchecked = false;
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        }
    });
    if (allChecked) {
        $(".SearchLinkedMailCheckbox").addClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", true);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
    if (allUnchecked) {
        $(".SearchLinkedMailCheckbox").removeClass("active");
        $("#LinkedMailMultiSelectCheckbox").prop("checked", false);
        $("#LinkedMailMultiSelectCheckbox").prop("indeterminate", false);
    }
}

function CheckAllCtrl(obj) {
    selectedInexes = [];
    if ($(obj).is(':checked')) {
        $(".SearchLinkedMailCheckbox").prop("checked", true);
        $('#table tbody tr').addClass("active");
        $(".SearchLinkedMailCheckbox").each(function () {
            selectedInexes.push($(this).parent().parent()[0].id.split('_')[1]);
        });
    }
    else {
        $(".SearchLinkedMailCheckbox").prop("checked", false);
        $('#table tbody tr').removeClass("active");

    }
}

function addbtn(dbname,tablename,extraparams)
{
	if(extraparams!="" && extraprams!=null){
		extraparams="&"+extraparms;
	}else{
		extraparams="";
	}
	
window.top.OpenWindow("DialogIframe", "DialogDiv",
			"ShowPage?UseFM=yes&Template=Records/ctsc/frmOneRecord.htm&DBName="
					+ dbname + "&TableName=" + tablename + extraparams
					+ "&parentFrame=" + window.name, $(window.parent)
					.width(), $(window.parent).height(), "${tr.Add}",
			false, false, reloadGrid, window.name);
}


function updatebtn(dbname,tablename,extraparams){
	var dataSelected = table.rows('.selected').data();
}

//$('#MailDataTable input[type="checkbox"]').each(function() {
//	if (this.checked) {
//		var tableRowId = $(this).parent().parent().attr('id');
//		var tableDatas = $('#' + tableRowId)[0].children;
//		var recordKey = $(this).parent().parent().attr('UniqueKeyValue');
//		
//		var aRecord = {};
//		$(tableDatas).each(function() {
//			if ($(this).attr("DBFIELD") != undefined) {
//				var dbField = $(this).attr("DBFIELD");
//				var dbFieldValue = $(this).text();
//
//				if (dbField === "DKEY") {
//					choosenItems.push(dbFieldValue);
//				}
//				
//				if (dbField === "DKEY") {
//					aRecord.DKEY = dbFieldValue;
//				}
//
//				if (dbField === "TYPE") {
//					aRecord.TYPE = dbFieldValue;
//				}
//
//				if (dbField === "RECORDKEY") {
//					aRecord.RECORDKEY = dbFieldValue;
//				}
//
//				if (dbField === "TABLENAME") {
//					aRecord.TABLENAME = dbFieldValue;
//				}
//
//			}
//		});
//		allSelectedRecords.push(JSON.stringify(aRecord));
//	}
//
//});

function addToolTips()
{
	var tds=$("#MailDataTable td"); 
	tds.each(function(){
		if($(this).text()){
			$(this).attr("title",$(this).text());
//			if($(this).attr("title")){
//				$(this).attr("title",$(this).text());
//			}
//			$(this).html("<div style='max-width:40%;overflow:hidden;'>"+$(this).text()+"</div>");
//			$(this).css({overflow:"visible"});
		}
	});
}
var hideBtnReceiptNote  = "${decode(ContextParams,R_RECEIPTNOTE, R_RECEIPTNOTE)}"!="1"; //unused
var hihglight           = "${decode(ContextParams,R_HIGHLIGHT, R_HIGHLIGHT)}"=="1"; //unused
var hideBtnReceived     = "${decode(ContextParams,R_RECEIVE, R_RECEIVE)}"!="1"; //unsused
var hideBtnNewTransfer  = "${decode(ContextParams,R_TRANSFER, R_TRANSFER)}"!="1";
var hideBtnHold         = "${decode(ContextParams,R_HOLD, R_HOLD)}"!="1";//unsused
var hideBtnMerge        = "${decode(ContextParams,R_MERGE, R_MERGE)}"!="1";//unsused
var hideBtnClose        = "${decode(ContextParams,R_CLOSE, R_CLOSE)}"!="1";
var hidebtnViewCorresp  = "${decode(ContextParams,R_VIEW, R_VIEW)}"!="1"; //to be added open in view mode
var hideBtnPrint        = "${decode(ContextParams,R_PRINT, R_PRINT)}"!="1";//unsused
var hidebtnMail         = "${decode(ContextParams,R_EMAIL, R_EMAIL)}"!="1";
var hidebtnTracker      = "${decode(ContextParams,R_TRACKER, R_TRACKER)}"!="1";
var hidebtnExport       = "${decode(ContextParams,R_EXPORT, R_EXPORT)}"!="1";//unsused
var hideBtnCreateOut    = "${decode(ContextParams,R_CREATEOUTGOING, R_CREATEOUTGOING)}"!="1";
var hideBtnSend         = "${decode(ContextParams,R_SEND, R_SEND)}"!="1";//unsused
var hideBtnRecall       = "${decode(ContextParams,R_RECALL, R_RECALL)}"!="1";
var hideBtnFollowUp     = "${decode(ContextParams,R_FOLLOWUP, R_FOLLOWUP)}"!="1";
var hideBtnFilter       = "${decode(ContextParams,R_FILTER, R_FILTER)}"!="1";
var hideBtnDelete       = "${decode(ContextParams,R_Delete, R_Delete)}"!="1";
var hideBtnRegister     = "${decode(ContextParams,R_Register, R_Register)}"!="1";//unsused
var hideBtnArchive      = "${decode(ContextParams,R_Archive, R_Archive)}"!="1";
var hideBtnUnlock       = "${decode(ContextParams,R_UNLOCK, R_UNLOCK)}"!="1";
var hideBtnSignature    = "${decode(ContextParams,R_SIGNATURE, R_SIGNATURE)}"!="1";//unsused
var hideBtnRestore      = "${decode(ContextParams,R_RESTORE, R_RESTORE)}"!="1";//unsused
var hideBtnReply        = "${decode(ContextParams,R_REPLY, R_REPLY)}"!="1";//unsused
var hideBtnAdditionalAction  = "${decode(ContextParams,R_ADDITIONALACTION, R_ADDITIONALACTION)}"!="1";//unsused
var mode= $("#Mode").val();
function displayStatusIcons(/*row, */data, i,row) {
	//bea - issue m502 ->
	/*
	//bea - m177 and myo - m233, m220, m246->
	var tableIsCorrespondence = true;
	// mfd - issue m298
	//if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG" || "${TableName}" == "FOLLOWUP_USERS_VIEW" || "${TableName}" == "CTS_EXT_ORGANIZATION" || "${TableName}" == "CTS_FOLDER_TRANSFER_EN" ) {
	if ("${TableName}" == "CTS_BOOKMARKS" || "${TableName}" == "CTS_ATTACHMENT_TAG" || "${TableName}" == "FOLLOWUP_USERS_VIEW" || "${TableName}" == "CTS_EXT_ORGANIZATION" || "${TableName}" == "CTS_FOLDER_TRANSFER_EN"  || "${TableName}" == "CTS_USER_ROLE_FAVORITE_VIEW") {
		tableIsCorrespondence = false;
	}
	//bea - m177 and myo - m233, m220, m246 <-
	*/
	var tableIsCorrespondence = false;
	if( isCorrespondenceTable("${TableName}") ){
		tableIsCorrespondence = true;
	}
	//bea - issue m502 <-
	var actIcons="";
	data.FolderView = "${folderView}";
	if(expandObj.length > 0) 
	{
		actIcons+="<i class='icon icon-expandColumn' title='${tr.ViewDetails}' style='margin-top:1px' onclick='ExpandDetails(this);'></i>";
	}
	
	//actIcons+="<a style='display:inline-block;position:relative;' onclick='OpenSelected("+JSON.stringify(data) +");'><i class='icon' title='${tr.OpenCorrespondence}' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/OpenTransfer.svg);background-size:100%;'></i></a>";
	//JMS -- Add an icon to distinguish linked correspondences from ordinary correspondences
//	if(data.HAS_LINKED_CORRESPONDENCE == "true")
//    {

//		//create a copy of data object to do not affect the original object
//		var jsonData = jQuery.extend(true, {}, data);
//		jsonData.fromIcon = "hasLinkedCorrIcon";
//		actIcons+="<a style='display:inline-block;position:relative;' onclick='OpenSelected("+JSON.stringify(jsonData) +");'><i class='icon' title='${tr.hasLinkedCorrespondence}' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/linked.svg);background-size:100%;'></i></a>";
//    }
	//JMS --
	//bea - m177
	if (tableIsCorrespondence) {
	//LEL-- tooltip of "Has linked Correspondences" should be changed to llinked to "Number of correspondence"
	if(data.HAS_LINKED_CORRESPONDENCE != "0")
    {

		//create a copy of data object to do not affect the original object
		var jsonData = jQuery.extend(true, {}, data);
		jsonData.fromIcon = "hasLinkedCorrIcon";
		actIcons+="<a style='display:inline-block;position:relative;' onclick='OpenSelected("+JSON.stringify(jsonData) +");'><i class='icon' title='${tr.LinkedTo} " + data.HAS_LINKED_CORRESPONDENCE + "' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/linked.svg);background-size:100%;'></i></a>";
    }
	//LEL --

	if(data.DOCCOUNT >= 1)
    {
		//actIcons+="<a style='display:inline-block;position:relative;' onclick='NavigateFormGridButton();'><i class='icon' title='${tr.Preview}' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Preview.svg);background-size:100%;'></i></a>";
    }
	else
	{
		//actIcons+="<a style='display:inline-block;position:relative;' '><i class='icon' title='No Document To Preview' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/preview_gray.svg);background-size:100%;'></i></a>";
	}
//	actIcons+="<a style='display:inline-block;position:relative;' onclick='NavigateFormGridButton();'><i class='icon' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Preview.svg);background-size:100%;'></i></a>";
	if(mode=="Inbox" || mode=="Sent")
	{
		if(data.IS_NEW=="1")
		{
			$(row).addClass("NotRead");
			//actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='${tr.New}' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/NewDocument.svg);background-size:100%;'></i></a>";
		}
		else
		{ $(row).addClass("BeenRead");
	        if (data.OPENED_BY_DELEGATE_BY_EN != '' && data.OPENED_BY_DELEGATE_BY_EN != " ") 
	        {
				//actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='${tr.DocumentOpenedBy} "+($('#LanguageHidden').val().toLowerCase()=='ar'?data.OPENED_BY_NAME_AR:data.OPENED_BY_NAME_EN)+" ${tr.onBehalfof} "+($('#LanguageHidden').val().toLowerCase()=='ar'?data.OPENED_BY_DELEGATE_BY_AR:data.OPENED_BY_DELEGATE_BY_EN)+" ${tr.HourAt} "+data.OPENED_BY_DATE +"' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Read.svg);background-size:100%;'></i></a>";
	        }
	        else
			{
	        	//actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='${tr.DocumentOpenedBy} "+"("+($('#LanguageHidden').val().toLowerCase()=='ar'?data.OPENED_BY_NAME_AR:data.OPENED_BY_NAME_EN)+") "+" ${tr.HourAt} ("+data.OPENED_BY_DATE +")' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Read.svg);background-size:100%;'></i></a>";
		        	
			}
		}
		
		if(data.TRANSFER_TYPE=="CC")
		{
			actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Cced.svg);background-size:100%;'></i></a>";
		}
		else
		{
			var today = new Date();
			// mfd - issue m457 ->
			var date = "";
		    if (data.FOLDER_DUEDATE != null && data.FOLDER_DUEDATE !="" && data.DUEDATE != null && data.DUEDATE!=""){
				if (data.FOLDER_DUEDATE != null && data.FOLDER_DUEDATE !=""){
					date = data.FOLDER_DUEDATE.split("/");
				}else if(data.DUEDATE != null && data.DUEDATE!=""){
					date = data.DUEDATE.split("/");
				}
		    // mfd - issue m457 <-
			var duedate = Date.parse(date[1]+"/"+date[0]+"/"+date[2]);
//			var locked  = data.LOCKEDBY == ""?"false":"true" ;
			var locked = "false";

//			var dueDays = Math.floor((new Date() - new Date(duedate)) / (1000 * 60 * 60 * 24))
			var dueDays = Math.floor((new Date(duedate) - new Date() ) / (1000 * 60 * 60 * 24))
			
			
			if(dueDays == 2 || dueDays == 1)
			{
				iconStatusTitle = resources_Overdue_esc1;
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='"+iconStatusTitle+"' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Overdue.svg);background-size:100%;'></i></a>";
			}
			else if(dueDays == 0)
			{
				iconStatusTitle = resources_Overdue_esc2;
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='"+iconStatusTitle+"' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Overdue_yellow.svg);background-size:100%;'></i></a>";
			}
			else if(dueDays < 0)
			{
				iconStatusTitle = resources_Overdue_esc3;
				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='"+iconStatusTitle+"' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Overdue_red.svg);background-size:100%;'></i></a>";
			}
		}
			
//			if(dueDays>1)
//			{
//				
//				iconStatusTitle = resources_Overdue + " " + resources_Since + " " + Math.floor((new Date() - new Date(duedate)) / (1000 * 60 * 60 * 24)) + " " + resources_Days;
//				actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='"+iconStatusTitle+"' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Overdue.svg);background-size:100%;'></i></a>";
//			}
//			else{ //LEL -- Overdue Due since, in 
//				// mfd - issue m457 ->
//				var date = "";
//			    if (data.FOLDER_DUEDATE != null){
//			        date = data.FOLDER_DUEDATE.split("/");
//			    }else {
//			        date = data.DUEDATE.split("/");
//			    }
//			    // mfd - issue m457 <-
//				iconStatusTitle1 = resources_Due
//				+ " "
//				+ resources_In
//				+ " "
//				+ date[0];
//				actIcons += "<a style='display:inline-block;position:relative;' onclick=''><i class='icon' title='"
//				+ iconStatusTitle1
//				+ "' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Overdue.svg);background-size:100%;'></i></a>";
//			}

		}
		if(locked == "true")
		{    //2016-12-21_10-07-27: GNE
			 if (!isEmptyOrNull(data.LOCK_DELEGATE_BY_EN) && data.LOCK_DELEGATE_BY_EN != " " && ($('#LanguageHidden').val().toLowerCase()=='en')) 
			 {
				 actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon'  title='${tr.LockedBy} ( " + data.LOCKEDNAME_EN + ") ${tr.onBehalfof} " + data.LOCK_DELEGATE_BY_EN + " ${tr.HourAt} ("+ data.LOCKED_BY_DATE +")'  style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/Locked.svg);background-size:100%;'></i></a>";
		     }
			 else if (!isEmptyOrNull(data.LOCK_DELEGATE_BY_AR) && data.LOCK_DELEGATE_BY_AR != " " && ($('#LanguageHidden').val().toLowerCase()=='ar')) 
			 {
				 actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon'  title='${tr.LockedBy} ( " + data.LOCKEDNAME_AR + ") ${tr.onBehalfof} " + data.LOCK_DELEGATE_BY_AR + " ${tr.HourAt} ("+ data.LOCKED_BY_DATE +")'  style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/Locked.svg);background-size:100%;'></i></a>";
		     }
		     else
	    	 {
		    	 var dateValue = "";
		    	 if(data.LOCKED_BY_DATE != null && data.LOCKED_BY_DATE != '' && data.LOCKED_BY_DATE  != undefined && data.LOCKED_BY_DATE != 'undefined')
	    		 {
		    		 dateValue = " ${tr.HourAt} ("+data.LOCKED_BY_DATE +")";
	    		 }
		    	 actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon'  title='${tr.LockedBy} (" 
		    		 + ($('#LanguageHidden').val().toLowerCase()=='ar'?data.LOCKEDNAME_AR:data.LOCKEDNAME_EN)+ ") " + dateValue 
		    	 +"' style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/Locked.svg);background-size:100%;'></i></a>";
	    	 }
		 }
	}
    // for cced icon
    else{
        if(GetQueryString("showCCedIcon")=="true"){
            if(data.TRANSFER_TYPE=="CC"){
                actIcons+="<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='margin-top:0px;background-image:url(apps/ctsc/images/Resources/Cced.svg);background-size:100%;'></i></a>";
            }
        }
    }
    // for cced icon
	 if(data.DocCount == 1)
	 {
		 actIcons += "<i title='Hide Details'title='${tr.attachments}' class='icon icon-attachment' style='margin-top:0px'></i>";
	 }
	 
	  if (data.PRIORITY_ID == "4") {
		  actIcons += "<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/TopUrgentIcon.svg);background-size:100%;' title='${tr.TopUrgent}'/></i></a>";
	    } else {
	        if (data.PRIORITY_ID== "3") {
	        	actIcons += "<a style='display:inline-block;position:relative;' onclick=''><i class='icon' style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/UrgentIcon.svg);background-size:100%;' title='${tr.Urgent}'/></i></a>";
	        }
	    }
	  
	//by Layal Check in .Net how we can know if the correspondence has attached documents�
	//mfd - issue m494
	  //if (data.DOCCOUNT != 0) {
	  if (data.DOCCOUNT != 0 && data.DOCCOUNT!=null){
		//bea - issue 475 ->
		//actIcons += "<a style='display:inline-block;position:relative;' onclick=''><i class='icon'  title='${tr.has} "
		var jsonData = jQuery.extend(true, {}, data);
		jsonData.fromIcon = "hasAttachmentIcon";
		actIcons += "<a style='display:inline-block;position:relative;' onclick='OpenSelected("+JSON.stringify(jsonData) +");'><i class='icon'  title='${tr.has} "
		//bea - issue 475 <-
			+ data.DOCCOUNT
			+ " ${tr.attachments} "
			+ "' style='margin-top:0px;margin-bottom:2px;background-image:url(apps/ctsc/images/Resources/Attachment.svg);background-size:100%;'></i></a>";
		//actIcons += "<i title='Hide Details'title='${tr.attachments}' class='icon icon-attachment' style='margin-top:0px'></i>";
	}

	  
//    var html = '';
//    html += "<i title='Hide Details' class='icon icon-expandColumn' onclick='ExpandDetails(this);'></i>";
//    html += "<i title='Hide Details' class='icon icon-gridOpenTransfer' onclick='OpenSelected("+JSON.stringify(data)+")'></i>";
//    html += "<i title='Hide Details' class='icon icon-preview' ></i>";
//    html += "<i title='Hide Details' class='icon icon-gridRead' ></i>";
//    html += "<img class='GenericgridIcons icon'  src='apps/ctsc/images/Resources/Expand.svg' onClick='ExpandDetails(this)' title='resources_Expand'/>";
	 }else{
		 if("${TableName}" == "MMS_STORAGE_ATTACHMENT"){
			 actIcons += "<a style='display:inline-block;position:relative;' onclick='showPreview("+data.DKEY+")'>" +
			 		"<i class='icon' title='${tr.has} ${tr.attachments}' " +
			 		"style='margin-top:0px;margin-bottom:2px;" +
			 		"background-image:url(apps/mmsc/images/Resources/Attachment.svg);background-size:100%;'></i></a>";
		 }
	 }
	return actIcons; 
}

function auditTrail(operation){
	
    $.ajax({
        url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&fromWhere=gdtFunctions&auditOperation=" + operation
    }).then(function () {
    }).fail(function () {
    });
}

function ExpandDetails(obj) {
    var tr = $(obj.parentElement.parentElement);
    var row = table.row(tr);
    try {
        if (row.child.isShown()) {
            row.child.hide();
            tr.children()[0].setAttribute("class", "DetailsRow");
            tr.children()[1].children[0].setAttribute("class", "icon icon-expandColumn"); //.src = "Style/" + imagePath + "/Resources/Images/toggle_plus.png";
            if (IsFollowup)
                tr.children()[1].children[0].src = "../../Style/" + imagePath + "/Resources/Images/toggle_plus.svg";
            else
                tr.children()[1].children[0].src = "Style/" + imagePath + "/Resources/Images/toggle_plus.svg";
            tr.children()[1].children[0].title = resources_ShowDetails;
        } else {
        	
            var data = row.data();
            var url = "MMSC?C=getextrameetingedata";
            var postedData = {
            	folderId: data.FOLDER_ID
            };
            $.ajax({
                url: url,
                type: "POST",
                data: postedData,
                dataType: "json",
                processData: true
            }).then(function (retVal) {
            var attendance = JSON.parse(retVal.AttendanceList);   
            var agenda = JSON.parse(retVal.AgendaList);
            var notes = retVal.Notes;
          
            var htmlTable = '<table><tr><td style="text-align: center;" colspan="2">'+resources_Attendance+'</td></tr>';
                htmlTable += '<tr><td style="text-align: center;">'+resources_Attendance+'</td><td style="text-align: center;">'+resources_Role+'</td></tr>';
                
              for (var i= 0; i<attendance.length ; i++){
                    var attend = attendance[i];
                    htmlTable += '<tr><td style="text-align: center;">'+attend.userName+'</td><td style="text-align: center;">'+attend.role+'</td></tr>';
                }
                
                htmlTable += '</table>';
 	
            var moreDetailsTable = '<table><tr><td style="text-align: center;" colspan="2">'+resources_Agenda+'</td></tr>';
                moreDetailsTable += '<tr><td style="text-align: center;">'+resources_Subject+'</td><td style="text-align: center;">'+resources_DiscussionDurationMinutes+'</td></tr>';
            
            for (var i= 0; i<agenda.length ; i++){
                var agend = agenda[i];
                moreDetailsTable += '<tr><td style="text-align: center;">'+agend.subject+'</td><td style="text-align: center;">'+agend.discussionDuration+'</td></tr>';
            }

            moreDetailsTable += '</table>';
            
            var notesTable = '<table><tr><td style="text-align: center;">'+resources_Notes+'</td></tr>';
            notesTable += '<tr><td class="detailsNotes">'+notes+'</td></tr>';
            notesTable += '</table>';
            
            row.child("<div class='DetailsSection'>" + htmlTable + "</div><div class='DetailsSection MoreDetails'>" + moreDetailsTable + "</div><div class='DetailsSection MoreDetails'>" + notesTable + "</div>").show();
            row.child()[0].setAttribute("style", "background-color: rgb(248, 248, 248);")
            //row.child("<div class='DetailsSection'><div class='ChildRowIcon'></div>" + htmlTable + "</div>").show();
            tr.children()[0].setAttribute("class", "DetailsRow");
            tr.children()[1].children[0].setAttribute("class", "icon icon-collapse");
            if (IsFollowup)
                tr.children()[1].children[0].src = "apps/ctsc/images/Resources/toggle_minus.svg";
            else
                tr.children()[1].children[0].src = "apps/ctsc/images/Resources/toggle_minus.svg";
            tr.children()[1].children[0].title =' ${tr.HideDetails}';
        
            });
            }
    } catch (ex) {
    }
}

/**
 * bea - issue 502
 * 
 */
function isCorrespondenceTable()
{
	//bea - issue m502
	var noneCorrespondenceTables = ['CTS_BOOKMARKS', 'CTS_ATTACHMENT_TAG', 'CTS_USER_ROLE_FAVORITE_VIEW', 'CTS_TRANSFER_PRIORITY', 'CTS_TRANSFER_PURPOSE', 'CSUSERROLEVIEW', 'CTS_PROBLEM', 'CTS_EXT_USER', 'CTS_DOCUMENT_CATEGORY', 'CTS_EXT_ORGANIZATION', 'CTS_GROUP_DETAILS_V', 'CTS_NOTIFICATIONS','CTS_USER_ROLE', 'MMS_STORAGE_ATTACHMENT'];

	if ( noneCorrespondenceTables.indexOf(tableName) > -1 )
	{
		return false;
	}
	return true;
}


function showPreview(recordId){
	$("#PreviewDiv").show();
	$("#GridControlDiv").css("width", "50%");
	var itemId = null;
	$.ajax({
		type: "POST",
		url: "MMSC?C=getsharedattachementsbyrecordid&RecordId="+recordId,
		success: function (result){
			itemId = null;
			$("#AttachmentsCombobox").html("");
			if(result.length > 0){
				for(var i = 0; i < result.length; i++){
					if(itemId == null){
						itemId = result[i].Key;
						$("#previewedSubject").html(result[i].Name)
					}
					$("#AttachmentsCombobox").append("<option value='"+result[i].Key+"'>"+result[i].Name+"</option>");
				}
				$("#AttachmentsCombobox").show();
				url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes";
				url += "&itemId="+itemId;
				url += "&UserToken=${se.ctsUser}&Language=${se.language1}&viewMode=true&documentMode=Read&from=Shared";
				$("#DocumentFrame").attr("src", url);
			}else{
				$("#AttachmentsCombobox").hide();
				$("#previewedSubject").html("");
				$("#DocumentFrame").attr("src", "");
			}
		}	
	});
}

function ViewFileChanged(ele){
	const text = $(ele).find(":selected").text();
	const id = $(ele).find(":selected").val();
	$("#previewedSubject").html(text);
	url = "ShowPage?Template=/apps/ects/pdfjs/web/VIPViewer.html&UseFM=yes";
	url += "&itemId="+id;
	url += "&UserToken=${se.ctsUser}&Language=${se.language1}&viewMode=true&documentMode=Read&from=Shared";
	$("#DocumentFrame").attr("src", url);
}