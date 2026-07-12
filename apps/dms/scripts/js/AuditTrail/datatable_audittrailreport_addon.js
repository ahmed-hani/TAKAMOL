// dataAjaxUrl : the Url requesting the data from server ( build the requested info in queryString
// and parsed as freeMarker
var dataAjaxUrl =  "DMSC?Count=yes&lang=EN&s_cmd=getaudittrailreport&TableName="+getQuerystring("TableName")+"&dateFrom="+getQuerystring("dateFrom")
+"&dateTo="+getQuerystring("dateTo")+"&userId="+getQuerystring("userId")+"&prfCode="+getQuerystring("prfCode")+"&actionName="+getQuerystring("actionName")
+"&dkey="+getQuerystring("dkey");
//dom data for rendering datatable components (In Datatable => dom)
var domData = 'C<"clear">BRZfrtpli';

// buttons objects array  (In Datatable => buttons)
/*var buttonsArray = [
{
	extend: 'print',
	text: "<a class='buttons-print' tabindex='0' aria-controls='DataTable' style='' disabled></a>"
}];

*/


const tr = {
    newtransferattachments: "\u0646\u0642\u0644 \u0627\u0644\u0645\u0631\u0641\u0642\u0627\u062a (\u062c\u062f\u064a\u062f)",
    transferattachments: "\u0646\u0642\u0644 \u0627\u0644\u0645\u0631\u0641\u0642\u0627\u062a",
    downloadrecorddocuments: "\u062a\u062d\u0645\u064a\u0644 \u0645\u0633\u062a\u0646\u062f\u0627\u062a \u0627\u0644\u0633\u062c\u0644",
    mergepdf: "\u062f\u0645\u062c \u0645\u0644\u0641\u0627\u062a PDF",
    createtable: "\u0625\u0646\u0634\u0627\u0621 \u062c\u062f\u0648\u0644",
    deleteattachemnts: "\u062d\u0630\u0641 \u0627\u0644\u0645\u0631\u0641\u0642\u0627\u062a",
    contenttypechange: "\u062a\u063a\u064a\u064a\u0631 \u0646\u0648\u0639 \u0627\u0644\u0645\u062d\u062a\u0648\u0649",
    doupload: "\u062a\u0646\u0641\u064a\u0630 \u0627\u0644\u0631\u0641\u0639",
    prepareupload: "\u062a\u062c\u0647\u064a\u0632 \u0627\u0644\u0631\u0641\u0639",
    savepermissionmenues: "\u062d\u0641\u0638 \u0635\u0644\u0627\u062d\u064a\u0627\u062a \u0627\u0644\u0642\u0648\u0627\u0626\u0645",
    deleteview: "\u062d\u0630\u0641 \u0627\u0644\u0639\u0631\u0636",
    savefields: "\u062d\u0641\u0638 \u0627\u0644\u062d\u0642\u0648\u0644",
    downloaddocuments: "\u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u062a\u0646\u062f\u0627\u062a",
    downloaddocumentszip: "\u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u0633\u062a\u0646\u062f\u0627\u062a \u0643\u0645\u0644\u0641 \u0645\u0636\u063a\u0648\u0637",
    downloadfolderzip: "\u062a\u062d\u0645\u064a\u0644 \u0627\u0644\u0645\u062c\u0644\u062f \u0643\u0645\u0644\u0641 \u0645\u0636\u063a\u0648\u0637",
    savemenuitempermission: "\u062d\u0641\u0638 \u0635\u0644\u0627\u062d\u064a\u0627\u062a \u0639\u0646\u0627\u0635\u0631 \u0627\u0644\u0642\u0627\u0626\u0645\u0629",
    pasteactions: "\u0644\u0635\u0642 \u0627\u0644\u0639\u0645\u0644\u064a\u0627\u062a",
    emptyclipboard: "\u0625\u0641\u0631\u0627\u063a \u0627\u0644\u062d\u0627\u0641\u0638\u0629",
    cutfolder: "\u0642\u0635 \u0627\u0644\u0645\u062c\u0644\u062f",
    cutdocument: "\u0642\u0635 \u0627\u0644\u0645\u0633\u062a\u0646\u062f",
    copyfolder: "\u0646\u0633\u062e \u0627\u0644\u0645\u062c\u0644\u062f",
    copydocument: "\u0646\u0633\u062e \u0627\u0644\u0645\u0633\u062a\u0646\u062f",
    closeroute: "\u0625\u063a\u0644\u0627\u0642 \u0627\u0644\u0645\u0633\u0627\u0631",
    deletesavedquery: "\u062d\u0630\u0641 \u0627\u0644\u0627\u0633\u062a\u0639\u0644\u0627\u0645 \u0627\u0644\u0645\u062d\u0641\u0648\u0638",
    savequery: "\u062d\u0641\u0638 \u0627\u0644\u0627\u0633\u062a\u0639\u0644\u0627\u0645",
    uploadimages: "\u0631\u0641\u0639 \u0627\u0644\u0635\u0648\u0631",
    skipscan: "\u062a\u062e\u0637\u064a \u0627\u0644\u0645\u0633\u062d",
    savescannedimagestopdf: "\u062d\u0641\u0638 \u0627\u0644\u0635\u0648\u0631 \u0627\u0644\u0645\u0645\u0633\u0648\u062d\u0629 \u0643\u0645\u0644\u0641 PDF",
    scanmultidocument: "\u0645\u0633\u062d \u0639\u062f\u0629 \u0645\u0633\u062a\u0646\u062f\u0627\u062a",
    deleteuserfromfolderpermission: "\u0625\u0632\u0627\u0644\u0629 \u0627\u0644\u0645\u0633\u062a\u062e\u062f\u0645 \u0645\u0646 \u0635\u0644\u0627\u062d\u064a\u0627\u062a \u0627\u0644\u0645\u062c\u0644\u062f",
    inviteuser: "\u062f\u0639\u0648\u0629 \u0645\u0633\u062a\u062e\u062f\u0645",
    saveeditpermission: "\u062d\u0641\u0638 / \u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u0635\u0644\u0627\u062d\u064a\u0629",
    setcontenttype: "\u062a\u0639\u064a\u064a\u0646 \u0646\u0648\u0639 \u0627\u0644\u0645\u062d\u062a\u0648\u0649",
    deletecontenttype: "\u062d\u0630\u0641 \u0646\u0648\u0639 \u0627\u0644\u0645\u062d\u062a\u0648\u0649",
    setdefaultcontenttypes: "\u062a\u0639\u064a\u064a\u0646 \u0623\u0646\u0648\u0627\u0639 \u0627\u0644\u0645\u062d\u062a\u0648\u0649 \u0627\u0644\u0627\u0641\u062a\u0631\u0627\u0636\u064a\u0629",
    deletepermission: "\u062d\u0630\u0641 \u0627\u0644\u0635\u0644\u0627\u062d\u064a\u0629",
    editlink: "\u062a\u0639\u062f\u064a\u0644 \u0627\u0644\u0631\u0627\u0628\u0637",
    deletelink: "\u062d\u0630\u0641 \u0627\u0644\u0631\u0627\u0628\u0637",
    savenewlink: "\u062d\u0641\u0638 \u0631\u0627\u0628\u0637 \u062c\u062f\u064a\u062f",
    addtosinglelink: "\u0625\u0636\u0627\u0641\u0629 \u0625\u0644\u0649 \u0631\u0627\u0628\u0637 \u0648\u0627\u062d\u062f",
    restoredeleteditems: "\u0627\u0633\u062a\u0631\u062c\u0627\u0639 \u0627\u0644\u0639\u0646\u0627\u0635\u0631 \u0627\u0644\u0645\u062d\u0630\u0648\u0641\u0629",
    softdeleterecords: "\u062d\u0630\u0641 \u0645\u0624\u0642\u062a \u0644\u0644\u0633\u062c\u0644\u0627\u062a",
    multipleuploadsimul: "\u0631\u0641\u0639 \u0645\u0639\u062f\u062f \u0645\u062a\u0632\u0627\u0645\u0646",
    multipleupload: "\u0631\u0641\u0639 \u0645\u062a\u0639\u062f\u062f",
    renamecontainerandcheckchange: "\u0625\u0639\u0627\u062f\u0629 \u062a\u0633\u0645\u064a\u0629 \u0627\u0644\u062d\u0627\u0648\u064a\u0629 \u0645\u0639 \u0627\u0644\u062a\u062d\u0642\u0642 \u0645\u0646 \u0627\u0644\u062a\u063a\u064a\u064a\u0631",
    renamecontainer: "\u0625\u0639\u0627\u062f\u0629 \u062a\u0633\u0645\u064a\u0629 \u0627\u0644\u062d\u0627\u0648\u064a\u0629",
    softdeletefolderorcabinet: "\u062d\u0630\u0641 \u0645\u0624\u0642\u062a \u0644\u0644\u0645\u062c\u0644\u062f \u0623\u0648 \u0627\u0644\u062e\u0632\u0627\u0646\u0629",
    deletefolder: "\u062d\u0630\u0641 \u0627\u0644\u0645\u062c\u0644\u062f",
    permadeleteitems: "\u062d\u0630\u0641 \u0646\u0647\u0627\u0626\u064a \u0644\u0644\u0639\u0646\u0627\u0635\u0631",
    permadeleteallitems: "\u062d\u0630\u0641 \u0646\u0647\u0627\u0626\u064a \u0644\u0643\u0644 \u0627\u0644\u0639\u0646\u0627\u0635\u0631",
    savefolder: "\u062d\u0641\u0638 \u0627\u0644\u0645\u062c\u0644\u062f",
    manipulatecabinet: "\u0625\u062f\u0627\u0631\u0629 \u0627\u0644\u062e\u0632\u0627\u0646\u0629",
	openviewer: "\u0641\u062a\u062d \u0627\u0644\u0645\u0633\u062a\u0646\u062f",
    savemodifycontenttype: "\u062d\u0641\u0638 \u0623\u0648 \u062a\u0639\u062f\u064a\u0644 \u0646\u0648\u0639 \u0627\u0644\u0645\u062d\u062a\u0648\u0649"
};



var buttonsArray = ['copy', 'csv', 'excel', 'pdf', 'print'];
// on datatable Complete (In Datatable => fnInitComplete )
var fnComplete = function ()
{
	
	$($(".FullArea")[0]).removeClass(".FullArea");
	$("#SelectAllCheckBox").hide();
	$("#datatableHead").css("opacity","1");
	$("#DataTable_wrapper").append(
			"<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>"
					+ "<a class=\"RefreshButton\"><span></span></a>"
					+ "<a class=\"PrintButton\"><span></span></a></div>");
	var parentWidth = $(".buttonDiv").parent().parent().width() * 0.5;
	if ("${se.language1}" == "AR") {
		$(".buttonDiv").css("margin-right", parentWidth + "px");
	} else {
		$(".buttonDiv").css("margin-left", parentWidth + "px");
	}
	$(".ExcelButton").prop("title", resources_ExportToExcel);
	$(".RefreshButton").prop("title", resources_Refresh);
	$(".PrintButton").prop("title", resources_Refresh);
	$(".RefreshButton").click(function() {
		Refresh_Click();
		return false;
	});
	$(".ExcelButton").click(function() {
		excelButton_Grid();
		return false;
	});	
	$(".PrintButton").click(function() {
		PrintButton_Grid();
		return false;
	});
	
	  parent.$('#searchfield').keypress(function (e) {
	    	
    	  if (e.which == 13) {
    		  table.search( this.value ).draw();
    		  return false;    
    	  }
    	});
};


//custom variables
var type = "";
var colWidth = "190";
var specificMenu;
var j2eServerHtml = "apps/dms/templates/";

/*Menu Variables*/
var toolbarControls;
var menuItems;



$(document).ready(function ()
{

	//parent.innerDone(table);
	
});


/*
 * 
 * ******************************************Custom Functions ***************************************************************/

$("#DataTable_wrapper").append("<div class=\"buttonDiv\"><a class=\"ExcelButton\"><span></span></a>" +
		"<a class=\"RefreshButton\"><span></span></a>" +
		"<a class=\"PrintButton\"><span></span></a></div>");



function Refresh_Click()
{
	table.ajax.reload();
}
function PrintButton_Grid() {
    $($(".buttons-print")[0]).click();
}

function excelButton_Grid() {
    $($(".buttons-excel")[0]).click();
}

// on data row created method used for rendering before row creationg (In Datatable => createdRowFunction )
function createdRowFunction(row, data, index)
{
	
	
		$(row).dblclick(function ()
		{
			
		});
		
		//$('td', row).eq(1).html(imgRenderer(data.DocIcon, ""));
};
// Column Definitions for datatables (In Datatable => columnDefs )


		/*var columnDefsArray =[
       		   {
   				"orderable": true,
   				width:"190",
   				targets:"_all"
       		   }*/
			   var columnDefsArray = [

			       // إظهار أول 6 أعمدة فقط
			       {
			           targets: [1,2,3,4],
			           visible: true,
			           orderable: true,
			           render: function (data, type, full, meta) {
						debugger;
						if (meta.col === 1) { // غير الرقم حسب index العمود
						                return '<span>' + (tr[full.ACTION_NAME] || full.ACTION_NAME) + '</span>';
											                       
						            }
			               return data;
			           }
			       },

			       // إخفاء باقي الأعمدة
			       {
			           targets: '_all',
			      //     visible: false
			       }
			   
/*		   ,
		   {
				"orderable": false,
				'searchable': false,
				"targets": 1,
				width:"",
				'render' : function(data, type, full, meta) {
					
					return "<img title='${tr.GoToLocation}' class='fa fa-lg icon' src='apps/dms/scripts/css/images/GoToLocation.svg' onclick='GoToLocations(\""+full.PATH_ID+"\");' />";

				}
			}*//*,
		{
			"orderable": true,
			'searchable': true,
			"targets": leftCount+rightCount+colCount-1,
			width:"",
			'render' : function(data, type, full, meta) {
				
				var Icon = "<i class='icon fa fa-lg EditPen Pointer' id='"
						+ full.DKEY
						+ "' onclick='parent.editContentType(this);' ></i>";
				if (full.isDefaultDocument == true)
					return  Icon +"<i class='icon fa fa-lg Shield Pointer' title='${tr.defaultDoc}' style='margin: 0px 3px;'>" ;
				else if (full.isDefaultRecord == true)
					return  Icon +"<i class='icon fa fa-lg Shield Pointer' title='${tr.defaultRec}' style='margin: 0px 3px;'>" ;
				else {
					if (full.isDefaultFolder == true) {
						return  Icon + "<i class='icon fa fa-lg Shield Pointer' title='${tr.defaultFold}' style='margin: 0px 3px;'>" ;
					} else {
						return Icon;

					}
				}

			}
		}*/];
		
		



// function defined for mouse click on a datatable row

function mouseDownMethod(e)
{


	var small = false;
	if (typeof (window.screen.width) == 'number')
	{
		if ((window.screen.width) < 767)
		{
			small = true;
		}
	}
	if (e.which == 3 || small)
	{
		$(this).parent().find('input[type="checkbox"]').trigger('click');
		// }
	}
	if (!$(this).children().is("input[type='checkbox']"))
	{
		$('#DataTable tbody input[type="checkbox"]:checked').trigger('click');
		$(this).parent().find('input[type="checkbox"]').trigger('click');
	}
}



function Reload()
{

	table.ajax.reload();

}

function updateSelectAllCheckBox()
{

}
