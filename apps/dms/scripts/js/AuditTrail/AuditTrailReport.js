var disabled;
function loadAuditTrailReport(dateFrom, dateTo, userId, prfCode, actionName, dkey){
	var filter = '';
	disabled = false;
	var tableName = "V_DMS_AUDITTRAIL";
	$('#submit').removeClass('ui-state-disabled');
	$('#submit').addClass('dialog-input-button');
	$('#dialog-box-toolbar').removeClass('ui-state-disabled');
	$('#DialogIframe').attr('src',"GetDMSRecords?Template=apps/dms/templates/BaseGrid/baseGrid.htm"
			+"&DBName=DMS&TableName="+tableName+"&filter="+filter+"&l_tableparams="+tableName+"&hasSelectAll=false&extraColumnsLeft=&extraColumnsRight=&JSADDON=apps/dms/scripts/js/AuditTrail/datatable_audittrailreport_addon.js"
			+"&dateFrom="+dateFrom+"&dateTo="+dateTo+"&userId="+userId+"&prfCode="+prfCode+"&actionName="+actionName+"&dkey="+dkey);
}

function filterSearch()
{
	
	var dateFrom = $('#txtFrom').val();
	var dateTo = $('#txtTo').val();
	var userId = $('#usersSelect option:selected').val();
	var prfCode = $('#profilesSelect option:selected').val();
	var actionName = $('#actionName option:selected').val();
//	var dkey = $('#uniqueKey').val();
	var dkey;
	loadAuditTrailReport(dateFrom, dateTo, userId, prfCode, actionName, dkey);
}

$(document).ready(function ()
{	
	disabled = true;
	$('#dialog-box-toolbar').addClass('ui-state-disabled');
	$('#submit').removeClass('dialog-input-button');
	$('#submit').addClass('ui-state-disabled');
	loadUsersSelect();
	loadProfilesSelect();
	//loadAuditTrailReport();
});

var calendarType = 'gregorian';
InitializeDatePicker(calendarType, "${se.language1}");


/*function doAutoCompleteProfiles()
{
	$('#profilesDefinition').autocomplete({
        minLength : 1,
        source : function(request, response) {

               $.ajax({
                    url : "GetRecords",
                    type : "POST",
                    dataType : "xml",
                    headers : {
                          "X-Requested-With" : "ajaxcall"
                    },
                    data : {
                        "DBName" : 'DMS',
                        "TableName" : 'PRFPROFILES',
                        "FieldLabel" : 'PRFLABEL',
                        "Indicator" : 'PRFLABEL',
                        "FieldList" : 'PRFLABEL,PRFCODE',
                        "FilterQuery" : '',
                        "Distinct" : "no",
                        "ContextParams" : "",
                        "MaxRows" : "10",
                        "Where" : '(UPPER(PRFLABEL) LIKE UPPER(N\'%'+$('#profilesDefinition').val() +'%\'))',
                        "QueryMode" : 'INSERT'    
                    },
                    success : function(xml, textStatus, jqXHR) {
                        var ctrRec = 1;
                        var ctrField;
                        var rsFields = ("PRFLABEL" + "," + "PRFCODE" + "," + $(xml).find('UKField').text()).split(",");
                        var data = [];
                        var divs = "";

                        $(xml).find("record").each(function(){
                            ctrField = 1;
                            var arrFields = [];

                            divs += "<div id='RecordSet.LINKAUTOCOMPLETE'  csIndex='" + ctrRec + "'  csCode='" + $(this).find('UniqueKeyValue').text() + "'>";

                            for(var j=0; j<rsFields.length; j++) {
                                rsField = $.trim(rsFields[j]);
                                if(rsField != "") {
                                    divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + "" + ".R" + "" + ".F" + "" + "' csName='" + rsField + "'>";
                                    divs += "<div id='"+rsField+"_real'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "<div id='"+rsField+"'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "</div>";
                                    ctrField++;
                                }
                            }
                            divs += "</div>";
                            searchFields = [];
                            searchFields.push('PRFLABEL');

                            for (var i=0; i<searchFields.length; i++) {
                                var f = searchFields[i]; 
                                    arrFields.push({
                                        csLabel: f,
                                        csValue: $(this).find(f).text()
                                    });
                            }
                            data.push({
                                csArrFields: arrFields,
                                csIndex: "PRFDKEY",
                                label:$(this).find("PRFLABEL").text(),
                                value: $(this).find("PRFLABEL").text(),
                                hiddenValue:$(this).find("PRFCODE").text(),
                            });
                            ctrRec++;
                        });
                        
                        document.getElementById("RecordSet.LINKAUTOCOMPLETE").innerHTML = divs;
                        response(data);
                    },
                    error : function(jqXHR, textStatus, errorThrown) {
                          console.log(textStatus);
                          console.log(errorThrown);
                    }
              	})  
          },
          select: function (e, term, item) {
        	  $('#profilesDefinition').attr('hiddenValue',term.item.hiddenValue);
        	  
          }   
});
}*/

function loadProfilesSelect() {
    $.ajax({
        url: "GetRecords",
        type: "POST",
        dataType: "xml",
        headers: {
            "X-Requested-With": "ajaxcall"
        },
        data: {
            "DBName": 'DMS',
            "TableName": 'PRFPROFILES',
            "FieldLabel": 'PRFLABEL',
            "Indicator": 'PRFLABEL',
            "FieldList": 'PRFLABEL,PRFCODE',
            "FilterQuery": '',
            "Distinct": "no",
            "ContextParams": "",
            "MaxRows": "1000", // Adjust if needed
            "Where": "", // remove filtering, get all
            "QueryMode": 'SELECT'
        },
        success: function(xml) {
           // var select = $('#profilesSelect');
			var select = '';
            //select.empty(); // clear existing options
         //   select.append('<option value="">--Select Profile--</option>');

            $(xml).find("record").each(function() {
                var label = $(this).find("PRFLABEL").text();
                var value = $(this).find("PRFCODE").text();
           //     select.append('<option value="' + value + '">' + label + '</option>');
            });

            // Optional: make the select scrollable (if not already)
            select.css({
                'max-height': '150px',
                'overflow-y': 'auto'
            });
        },
        error: function(jqXHR, textStatus, errorThrown) {
            console.log(textStatus);
            console.log(errorThrown);
        }
    });
}





/*function doAutoComplete()
{
	$('#usersDefinition').autocomplete({
        minLength : 1,
        source : function(request, response) {

               $.ajax({
                    url : "GetRecords",
                    type : "POST",
                    dataType : "xml",
                    headers : {
                          "X-Requested-With" : "ajaxcall"
                    },
                    data : {
                        "DBName" : 'dPortal',
                        "TableName" : 'CSUSER',
                        "FieldLabel" : 'FIRSTNAME',
                        "Indicator" : 'FIRSTNAME',
                        "FieldList" : 'FIRSTNAME',
                        "FilterQuery" : '',
                        "Distinct" : "no",
                        "ContextParams" : "",
                        "MaxRows" : "10",
                        "Where" : '(UPPER(FIRSTNAME) LIKE UPPER(N\'%'+$('#usersDefinition').val() +'%\'))',
                        "QueryMode" : 'INSERT'    
                    },
                    success : function(xml, textStatus, jqXHR) {
                        var ctrRec = 1;
                        var ctrField;
                        var rsFields = ("FIRSTNAME" + "," + "DKEY" + "," + $(xml).find('UKField').text()).split(",");
                        var data = [];
                        var divs = "";

                        $(xml).find("record").each(function(){
                            ctrField = 1;
                            var arrFields = [];

                            divs += "<div id='RecordSet.LINKAUTOCOMPLETE'  csIndex='" + ctrRec + "'  csCode='" + $(this).find('UniqueKeyValue').text() + "'>";

                            for(var j=0; j<rsFields.length; j++) {
                                rsField = $.trim(rsFields[j]);
                                if(rsField != "") {
                                    divs += "<div id='RecordSet.LINKAUTOCOMPLETE." + "" + ".R" + "" + ".F" + "" + "' csName='" + rsField + "'>";
                                    divs += "<div id='"+rsField+"_real'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "<div id='"+rsField+"'>"+$(this).find(rsField).text()+"</div>";
                                    divs += "</div>";
                                    ctrField++;
                                }
                            }
                            divs += "</div>";
                            searchFields = [];
                            searchFields.push('FIRSTNAME');

                            for (var i=0; i<searchFields.length; i++) {
                                var f = searchFields[i]; 
                                    arrFields.push({
                                        csLabel: f,
                                        csValue: $(this).find(f).text()
                                    });
                            }
                            data.push({
                                csArrFields: arrFields,
                                csIndex: "DKEY",
                                label:$(this).find("FIRSTNAME").text(),
                                value: $(this).find("FIRSTNAME").text(),
                                hiddenValue:$(this).find("DKEY").text(),
                            });
                            ctrRec++;
                        });
                        
                        document.getElementById("RecordSet.LINKAUTOCOMPLETE").innerHTML = divs;
                        response(data);
                    },
                    error : function(jqXHR, textStatus, errorThrown) {
                          console.log(textStatus);
                          console.log(errorThrown);
                    }
              	})  
          },
          select: function (e, term, item) {
        	  $('#usersDefinition').attr('hiddenValue',term.item.hiddenValue);
        	  
          }   
});
}*/
function loadUsersSelect() {
    $.ajax({
        url: "GetRecords",
        type: "POST",
        dataType: "xml",
        headers: {
            "X-Requested-With": "ajaxcall"
        },
        data: {
            "DBName": 'dPortal',
            "TableName": 'CSUSER',
            "FieldLabel": 'FIRSTNAME_AR',
            "Indicator": 'FIRSTNAME_AR',
            "FieldList": 'FIRSTNAME_AR,LASTNAME_AR,DKEY',
            "FilterQuery": '',
            "Distinct": "no",
            "ContextParams": "",
            "MaxRows": "1000",
            "Where": ' DKEY > 372 ',
            "QueryMode": 'INSERT'
        },
        success: function(xml) {
			var select = document.getElementById('usersSelect');
			//select.empty(); // امسح أي خيارات موجودة

			// خيار فارغ واحد فقط في البداية (اختياري)
		

			$(xml).find("record").each(function() {
			    var firstName = $(this).children("FIRSTNAME_AR").last().text().trim();
			    var lastName = $(this).children("LASTNAME_AR").last().text().trim();
			    var key = $(this).children("DKEY").first().text().trim();

			    // تجاهل أي record بدون DKEY
			    if (!key) return;

			    if (!firstName && !lastName) {
			        firstName = $(this).children("FIRSTNAME").text().trim() || "NoName";
			        lastName = $(this).children("LASTNAME").text().trim() || "";
			    }

			   // $select.append(`<option value="${key}">${firstName} ${lastName}</option>`);
				select.innerHTML += '<option value="' + key + '">' + firstName + ' ' + lastName + '</option>';

			});

        },
        error: function(jqXHR, textStatus, errorThrown) {
            console.error(textStatus, errorThrown);
        }
    });
}


