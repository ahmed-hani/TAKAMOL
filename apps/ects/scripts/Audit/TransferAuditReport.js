var ActionsUrlHidden = 'CTSC?C=';
var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var jsonArray = [];
var parentTableNodeName = "ESCTS_TransferAuditReport";

var formData = {};
var rownNum = -1;
var whereStatement = '';

var lang = top.document.getElementById("UserLanguage").value;
lang = lang.toLocaleLowerCase();

$(document).ready(function() {	
	$('.ibox-content').addClass('sk-loading');
	$.when(
		initDate(),
		initUsers()
	).done(function(a1, a2, a3) {	  
		$('.ibox-content').removeClass('sk-loading');
	});
	$("body").on("click", ".select2-selection__clear", function(e){
		e.preventDefault();
		$(this).closest(".form-group").find("select").val("").trigger('change');
	});
    $("#transferAuditForm").submit(function(e) {
        e.preventDefault();
		var inputs = ["fromDate", "toDate", "usercode"];
		if(validateRequiredFields(inputs)){
    		if($("#fromDate").data() != undefined && $("#fromDate").val() != "")
    			formData.FROMDATE = $("#fromDate").data().HijriDatePicker.date().format("YYYY-MM-DD");

    		if($("#toDate").data() != undefined && $("#toDate").val() != "")
    			formData.TODATE = $("#toDate").data().HijriDatePicker.date().format("YYYY-MM-DD");
    		
    		if(compareDate(formData.FROMDATE, formData.TODATE)){
    			search();
    		}
    	}
    });
});

function initDate(){
	$(".hijri-date").hijriDatePicker({
		locale: "ar-sa",
		allowInputToggle: true,
		isRTL: true,
		keepOpen: false,
		useCurrent: false,
		hijri: true,
		showClear: false,
		showTodayButton: false,
		showClose: false,
		showSwitcher: true,
		icons: {
			previous: '<i class="fa fa-angle-double-right"></i>',
			next: '<i class="fa fa-angle-double-left"></i>',
			today: resources_date_of_day,
			clear: resoursec_clear,
			close: resources_close
		}
	});
}

function gregorianHijriConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);
	var delta = 0;

	var JD = $.calendars.instance("gregorian").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("Islamic").fromJD(JD);

	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function hijriGregorianConvert(day, month, year) {
	var d = parseInt(day);
	var m = parseInt(month);
	var y = parseInt(year);

	var JD = $.calendars.instance("Islamic").newDate(parseInt(year), parseInt(month), parseInt(day)).toJD();
	var convertedDate = $.calendars.instance("gregorian").fromJD(JD);
	
	var result = {};
	result.month = pad(convertedDate.month());
	result.day = pad(convertedDate.day());
	result.year = convertedDate.formatYear();
	
	return result;
}

function pad(n) {
    return (n < 10) ? ("0" + n) : n;
}

function compareDate(startDate, endDate){
	var startDateInt = parseInt(startDate.replace(/-/g, ""));
	var endDateInt = parseInt(endDate.replace(/-/g, ""));
	if(startDateInt > endDateInt) {
		Swal.fire({
			title: new_corr_warning,
			text: del_warning_txt,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
		return false;
	}else{
		return true;
	}
}

function validateRequiredFields(fields){
	var valid = true;
	for(var i=0; i< fields.length; i++){
		var value = "";
		if($("#"+fields[i]).length > 0){
			if($("#"+fields[i]).val() != null){
				value = $("#"+fields[i]).val();
			}
			if(value == ""){
				valid = false;
				i = fields.length;
			}
		}
	}
	if(!valid){
		Swal.fire({
			title: new_corr_warning,
			text: resources_fill_required_fields,
			showCloseButton: true,
			confirmButtonText: new_corr_ok,
			icon: 'warning'
		});
	}
	return valid;
}

function initUsers(){
	$('#usercode').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 1,
		ajax: {
			url: "OrganizationServlet?C=getusersbybranchid&adminType=SUPER_ADMIN",
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 250,
			data: function (params) {
				var query = {
					search: params.term,
					page: params.page || 1
				}
				return query;
			},
			processResults: function (result) {
				users = [];
				users.push({
					id: '0',
					text: " ",
					selected: true
				});
				for (var i = 0; i < result.length; i++) {
					users.push({
						id: result[i].userCode,
						text: result[i].firstName + " " + result[i].lastName + '(' + result[i].userCode + ')',
						value: true
					});
				}
				return {
					results: users
				};
			}
		}
	});
}

function clearForm(){
	$("input").val("");
	$("#operationList").val("").trigger("change");
}

function search(){
	whereStatement = "";
    formData.NodeName = parentTableNodeName;

    var dateFilter = " trunc(transfer_date) >= TO_DATE('" + formData.FROMDATE + "','YYYY-MM-DD') " +
    		" and trunc(transfer_date) <= TO_DATE('" + formData.TODATE + "','YYYY-MM-DD') ";
    addToWhereStatement(dateFilter);

    if (formData.REFERENCE_NUMBER != null && formData.REFERENCE_NUMBER.trim() != '') {
    	var referenceFilter = " REFERENCE_NUMBER like '%" + formData.REFERENCE_NUMBER.trim() + "%' ";
        addToWhereStatement(referenceFilter);
    }

    if (formData.USERCODE != null && formData.USERCODE.trim() != '') {
    	var usercodeFilter = " transfer_from = '" + formData.USERCODE.trim() + "' ";
        addToWhereStatement(usercodeFilter);
    }
    
    addToWhereStatement(" TYPE in ('Incoming', 'Outgoing', 'Internal', 'Internal_Draft', 'External_Draft') ");

    buildDataTableColumnsDef(formData);
}


function buildDataTableColumnsDef(formData) {
    $.ajax({
        type: "POST",
        url: 'AdvancedSearchColumnsDef',
        data: formData,
        success: function(data) {
        	$('.dataTable').removeClass("d-none");
        	$(".dataTable .sk-spinner").show();
            var jsonArray = [];
            for (var y = 0; y < data.ColumnsDef.length; y++) {
                var obj = {};
                obj["data"] = data.ColumnsDef[y].Name;
                obj["title"] = data.ColumnsDef[y].Description;
                obj["width"] = data.ColumnsDef[y].width + 'px';
				 if(data.ColumnsDef[y].Name == "TYPE"){
					 typeColumnIndex = y + 1;
				 }
                jsonArray.push(obj);
            }

            if ($.fn.dataTable.isDataTable('#dataTables-cts')) {
                $('#dataTables-cts').DataTable().clear();
                $('#dataTables-cts').DataTable().destroy();
            }

            table = $('#dataTables-cts').DataTable({
                ordering: true,
                filter: false,
                language: {
                    "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
                },
                pageLength: 10,
                lengthMenu: [ 10, 25, 50, 100, 200],
                responsive: true,
                dom: 'BlTfgitp',
                "scrollX": true,
                columns: jsonArray,
                'bJQueryUI': true,
                "processing": true,
                "serverSide": true,
                "deferRender": true,
                "ajax": {
                    "url": "GetCTSRecords",
                    "type": "POST",
                    "data": function(d) {
                        return $.extend({}, d, {
                            "NodeName": parentTableNodeName,
                            "Count": "no",
                            "FieldList": "min",
                            "JSONCTS": "true",
                            "DocCount": '',
                            "LinkType": "both",
                            "Where": whereStatement
                        });
                    }
                },
				"initComplete": function (settings, json) {
					$(".dataTable .sk-spinner").hide();
				}
            });
        }
    });
}

function addToWhereStatement(statement){
	if(whereStatement != ""){
    	whereStatement += " and ";
    }
	whereStatement += statement;
}