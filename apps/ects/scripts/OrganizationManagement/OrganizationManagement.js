var ActionsUrlHidden = 'OrganizationServlet?C=';
var languageUrl = "";
var tableNodeName = 'ORGANIZATION_MGT';
var tableTransferNodeName = 'CTS_FOLDER_TRANSFER';
var table;
var trasnferTable;
var tree
var totalDataTableRecords = "";
var totalDataTableRecords2 = "";
var searchFields = "";
var formData = {};
var idNum = 1;

var adminType ;
var empCount;
var roleCount;
var lang;
if ($(window.parent.document).find('#UserLanguage').val().toLocaleLowerCase() === 'ar') {
	  lang = "ar";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
}else{
	  lang = "en";
	  languageUrl = "apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt";
}
$(document).ready(function () {

	var adminType = $("#adminType").val(); 
	var empCount =  $("#empCount").val()+'dummy';
	var roleCount = $("#roleCount").val();


	$('#roleCountId').append(roleCount.replace(/\D/g,''));
	$('#empCountId').append(empCount.replace(/\D/g,''));
	// animate increment ===================
		Number.prototype.format = function(n) {
		    var r = new RegExp('\\d(?=(\\d{3})+' + (n > 0 ? '\\.' : '$') + ')', 'g');
		    return this.toFixed(Math.max(0, Math.floor(n))).replace(r, '$&,');
		};
		
		$('.conuterInc').each(function () {
		    $(this).prop('counter', 0).animate({
		        counter: $(this).html()
		    }, {
		        duration: 3000,
		        easing: 'easeOutExpo',
		        step: function (step) {
		            $(this).text(step.format());
		        }
		    });
		});
	// ====================================
	buildTreeView();

	$("#searchfield").keypress(function (event) {

		if (event.keyCode === 10 || event.keyCode === 13) {
			event.preventDefault();
			SearchFields();
		}
	});


	/* ===select2=== */
	$(".select2_normal").select2({
		theme: 'bootstrap4',
		language: 'ar'
	}).on('change', function () {
		$(this).valid();
	});

	$(".select2_disabled").select2({
		theme: 'bootstrap4',
		language: 'ar',
		disabled: true
	});

	$(".select2_multi").select2({
		theme: 'bootstrap4',
		placeholder: resources_selectEmps,
		closeOnSelect: false,
		maximumSelectionLength: 6,
		language: 'ar'
	}).on('change', function () {
		$(this).valid();
	});

	$("#jstreeSearch").on('input',function(e){
	
		$('.transaction_data').addClass('no_transaction');

		var v = $('#jstreeSearch').val();
		
		setTimeout(function () {
			 buildTreeView(v);		    
		 }, 100);		
	});
	$(".structureCheckall").click(function(e){
		e.preventDefault();
		if($("#structureModal #sendingRules").hasClass("active")){
			$("#treeCheckDivId").treeview('checkAll', { silent: true });
		}else{
			$("#treeReceiveCheckDivId").treeview('checkAll', { silent: true });
		}
	});
	$(".structureUnCheckall").click(function(e){
		e.preventDefault();
		if($("#structureModal #sendingRules").hasClass("active")){
			$("#treeCheckDivId").treeview('uncheckAll', { silent: true });
		}else{
			$("#treeReceiveCheckDivId").treeview('uncheckAll', { silent: true });
		}
	});
	$("body").on("click", ".check-icon", function() {
		var applySubChild = $("#checkSubStructure").prop("checked");
		if(applySubChild){
			var nodeId = $(this).closest("li").attr("id");
		}
	});
	
	
});


function buildDataTableColumnsDef(formData) {

  if(formData.roleName == "Admin"){	
	
	  $(".editManagment").hide();
	  $(".newManagment").hide();
	  $(".sturctureManagment").hide();
	  $(".deleteManagment").hide();
    
  }else{
  
	  $(".editManagment").show();
	  $(".newManagment").show();
	  $(".sturctureManagment").show();
	  $(".deleteManagment").show();
    }
	
totalDataTableRecords = ""

	$.ajax({
		type: "POST",
		url: 'AdvancedSearchColumnsDef',
		data: formData,
		success: function (data) {

			var jsonArray = [];

			for (var y = 0; y < data.ColumnsDef.length; y++) {

				var obj = {};
				obj.data = data.ColumnsDef[y].Name;
				obj.title = data.ColumnsDef[y].Description;
				obj.width = data.ColumnsDef[y].width + 'px';
				jsonArray.push(obj);
			}

			var lastObject = {
				className: "text-center actions",
				orderable: false,
				data: null,
				width: "400px",
				title: '${tr.Procedures}',
				render: function (data, type, row) {
					
					var buttons = '';
					
					if(formData.roleName != "Admin"){						
						
						buttons = '<button type="button" class="btn btn-info btn-circle dtooltip roles_btn" data-original-title="${tr.UserProps}" data-toggle="modal" data-target="#rolesModal"><i class="fa fa-check"></i></button>' +
						'<button type="button" class="btn btn-success btn-circle dtooltip moveTransactions_btn" data-original-title="${tr.TransferCorrespondences}"data-toggle="modal" data-target="#moveTransactionModal"><i class="fa fa-send-o"></i></button>';
					
//						buttons += '<button type="button" class="btn btn-warning btn-circle dtooltip empStructure_btn" data-original-title="'+resources_SearchRules+'"data-toggle="modal" data-target="#empStructureModal"><i class="fa fa-sitemap"></i></button>';
					}
					buttons += '<button type="button" class="btn btn-danger btn-circle dtooltip delete_btn" data-original-title="${tr.Delete}"><i class="fa fa-trash"></i></button>';

					return buttons;
				}
			};

			jsonArray.push(lastObject);

			if ($.fn.dataTable.isDataTable('#dataTables-employees')) {
				$('#dataTables-employees').DataTable().clear();
				$('#dataTables-employees').DataTable().destroy();
			}

			table = $('#dataTables-employees').DataTable({
				ordering: false,
				filter: false,
				language: {
					"url": languageUrl
				},
				pageLength: 10,
				responsive: true,
				dom: '<"html5buttons"B>lTfgitp',
				"scrollX": true,
				columns: jsonArray,
				'bJQueryUI': true,
				"processing": true,
				"serverSide": true,
				"deferRender": true,

				"ajax": {
					"url": "GetCTSRecords",
					"type": "POST",
					"data": function (d) {
						return $.extend({}, d, {
							"NodeName": formData.NodeName,
							"Count": "no",
							"JSONCTS": "true",
							"FieldList": "min",
							"DocCount": "${DocCount}",
							"totalDataTableRecords": totalDataTableRecords,
							"additionalFilter": searchFields,
							"LinkType": "both",
							"TableType": "Parent",
							"Where": "NAME='" + formData.roleName + "'",
							"OrderBy" : "DKEY DESC"
						});
					}
				},
				"initComplete": function (settings, json) {
					totalDataTableRecords = json.totalDataTableRecords;
				},
				"fnDrawCallback": function (oSettings) {
		            $('.dtooltip').tooltip({placement : 'right'});
				}
			});
		}
	});
}



function SearchFields() {
	searchFields = document.getElementById("searchfield").value;
	buildDataTableColumnsDef(formData);
}


function appendElements(elements, parentElement, idNum, colsNum = 6) {

	var orderElement = new Array();

	var td1 = document.createElement("div");
	td1.className = "row";

	for (var i = 0; i < elements.length; i++) {

		var element = elements[i];

		if (element != null) {

			var td2 = document.createElement("div");
			td2.className = "col-lg-" + colsNum + " form-group";

			var label = document.createElement("label");
			label.innerHTML = element.name;

			if (element.isMand == 1)
				label.className = "required_mark";

			if (element.ctrltype == "text") {

				if (element.formType == "ES_TextArea") {

					var input = document.createElement("textarea");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("class", "form-control");
					input.setAttribute("rows", "5");

					if (element.isMand == 1)
						input.setAttribute("required", true);

					if (element.filleddata != "" && element.filleddata != null) {
						input.value = element.filleddata;
					} else {
						input.setAttribute("placeholder", '${tr.PleaseWrite} ' + element.name + ' ...');
					}

					td2.appendChild(label);
					td2.appendChild(input);
					orderElement[Number(element.order)] = td2;

				} else if (element.formType == "ES_TextBox") {

					var input = document.createElement("input");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("class", "form-control");

					if (element.isMand == 1)
						input.setAttribute("required", true);

					if (element.filleddata != "" && element.filleddata != null) {
						input.value = element.filleddata;
					} else {
						input.setAttribute("placeholder", '${tr.PleaseWrite} ' + element.name + ' ...');
					}

					td2.appendChild(label);
					td2.appendChild(input);
					orderElement[Number(element.order)] = td2;

				} else if (element.formType == "ES_CheckBox") {

					//td1.className = "row txt_switch";
					td2.className = "col-lg-" + colsNum + " form-group p-md";
					var input = document.createElement("input");
					input.setAttribute("type", "checkbox");
					input.setAttribute("id", element.columnname + idNum);
					input.setAttribute("name", element.columnname);
					input.className = 'js-switch';
					
					if (element.filleddata != "" && element.filleddata != null) {
						element.filleddata = element.filleddata.trim();
						if (element.filleddata == "1" || element.filleddata == "true")
							input.setAttribute("checked", "checked");
					}

					label.setAttribute("for", element.columnname + +idNum);
					label.setAttribute("class", "form-check-label");
					td2.appendChild(input);
					td2.appendChild(label);
					orderElement[Number(element.order)] = td2;

					var switchery = new Switchery(input, {
						size: "small",
						color: "#1c84c6"
					});

				} else if (element.formType == "ES_Hidden") {

					var input = document.createElement("input");
					input.id = element.columnname + idNum;
					input.name = element.columnname;
					input.setAttribute("type", "hidden");
					input.value = element.filleddata;

					parentElement.appendChild(input);
				}
			} else if (element.ctrltype == "cts_addressbook") {

				td2.appendChild(label);

				var values = element.values != null ? element.values : "";
				var add = new AddressBookDynamic(window, document);
				add.setIsInternal(values.IsInternal);
				add.setIsMulti(values.IsMulti);
				add.setShowContacts(values.ShowContacts)
				add.setIsMand(element.isMand)
				add.setName(element.columnname);
				add.setId(element.columnname + idNum)
				add.setTranslatedName(element.name);
				add.setReadOnly(element.readOnly);
				add.setParent(td2);
				if (element.filleddata != "" && element.filleddata != null) {
					add.setObjectValue(element.filleddata);
				}
				add.initiate();

				orderElement[Number(element.order)] = td2;

			}
			if (element.ctrltype == "list" || element.ctrltype == "link") {

				td2.appendChild(label);

				var values = element.values != null ? element.values : "";
				var add = new LinkControl(window, document);
				add.setCtrlType(element.ctrltype);
				add.setLinkType('combo');
				if (values) {
					add.setValues(values);
				}

				if (element.filleddata != "" && element.filleddata != null) {

					add.setFilleddata(element.filleddata);
					add.setSelectedValues(element.filleddata);
				}

				add.setName(element.columnname);
				add.setParent(td2);
				add.setIsMand(element.isMand);
				add.initiate();
				orderElement[Number(element.order)] = td2;
			}
		}
	}

	orderElement.forEach(function (ele) {
		td1.appendChild(ele);
	});

	parentElement.appendChild(td1);

	idNum++;
}


function serializeFormJSON(form) {

	var _serializeArray = $.fn.serializeArray;
	var results = _serializeArray.call(form);

	//Now, find all the checkboxes and append their "checked" state to the results.
	form.find('input[type=checkbox]').each(function (id, item) {
		var $item = $(item);
		var item_value = $item.is(":checked") ? 1 : 0;
		var item_name = $item.attr('name');
		var result_index = null;
		$.each(results, function (index, value) {
			if (value.name == item_name) {
				result_index = index;
			}
		});

		if (result_index != null) {
			// FOUND replace previous value
			results[result_index].value = item_value;
		} else {
			// NO value has been found add new one
			results.push({
				name: item_name,
				value: item_value
			});
		}
	});

	var object = {};
	$.each(results, function (index, item) {
		object[item.name] = item.value;
	});

	return object;

}

function buildTreeView(search) {

	var url = ActionsUrlHidden + "inittreenodes&adminType=" + $("#adminType").val();
	if(search != undefined && search.trim().length > 0 && search.replace(/\s+/g, '') != '')	
		url = ActionsUrlHidden + "getorgagnizationtreenodebysearch&adminType=" + adminType+'&search='+search.trim();
	
	tree = $('#treeview_json').treeview({
		nodeIcon: "fa fa-desktop",
		expandIcon: 'fa fa-angle-left',
		collapseIcon: 'fa fa-angle-down',
		showBorder: false,
		dataUrl: {
			type: "POST",
			url: url,
			success: function (data) {
				setTimeout(function() {
					return data;
				}, 30);
			}
		},
		lazyLoad: function (node, display) {
			$.ajax({
				type: "POST",
				url: ActionsUrlHidden + "getorgagnizationtreenodes&id=" + node.name,
				success: function (data) {
					setTimeout(function() {
						display(data);
					}, 100);
				}
			});
		},
		onNodeSelected: function (event, data) {

			$(".transaction_data #managementMainName").text(data['text']);

			document.getElementById("searchfield").value = '';
			searchFields = "";

			formData.NodeName = tableNodeName;
			formData.roleName = data.name;
			buildDataTableColumnsDef(formData)

			$('.transaction_data').removeClass('no_transaction');
			$('.tab-content').addClass('sk-loading');
			setTimeout(function () {
				$('.tab-content').removeClass('sk-loading');
			}, 100);
		}
	});
}

