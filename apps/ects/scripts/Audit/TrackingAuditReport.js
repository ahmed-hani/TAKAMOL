var ActionsUrlHidden = 'CTSC?C=';
var language = "apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt";
var table;
var jsonArray = [];
var parentTableNodeName = "ESCTS_TrackingAuditReport";
var AuditData = [];
var formData = {};
var rownNum = -1;
var idNum = 1;
var whereStatement = '';
//======================================
var lang;
var language = $(window.parent.document).find('#UserLanguage').val();
if(!language){
	var language = $(window.parent.parent.document).find('#UserLanguage').val();
}
if (language == 'ar' || language == 'AR') {
  lang = "ar";
}else{
  lang = "en";
	  
}

//======================================
var lang = top.document.getElementById("UserLanguage").value;
lang = lang.toLocaleLowerCase();
var privacy="";
$(document).ready(function () {		
	
    $('.ibox-content').addClass('sk-loading');
	var datee = new Date();
	var datee2 = new Date();
    datee2.setDate(datee2.getDate() + 1);
	$('#fromDate').val(datee.getDate() + '-' + (datee.getMonth() + 1) + '-' +  datee.getFullYear());
	$('#toDate').val(datee2.getDate() + '-' + (datee2.getMonth() + 1) + '-' +  datee2.getFullYear());
    $.when(
        initDate(),
        fillOperationsList(),
        initUsers()
    ).done(function (a1, a2, a3) {
        $('.ibox-content').removeClass('sk-loading');
    });
    $("body").on("click", ".select2-selection__clear", function (e) {
        e.preventDefault();
        $(this).closest(".form-group").find("select").val("").trigger('change');
    });
    $("#trackingAuditForm").submit(function (e) {
        e.preventDefault();
        var inputs = ["fromDate", "toDate"];
        if (validateRequiredFields(inputs)) {
            // if ($("#fromDate").data() != undefined && $("#fromDate").val() != "")
                // formData.FROMDATE = $("#fromDate").data().HijriDatePicker.date().format("YYYY-MM-DD");

            // if ($("#toDate").data() != undefined && $("#toDate").val() != "")
                // formData.TODATE = $("#toDate").data().HijriDatePicker.date().format("YYYY-MM-DD");

            if (compareDate(formData.FROMDATE, formData.TODATE)) {
                if ($("#referenceNumber").val() != "" || $("#operationList").val() != null || $("#usercode").val() != null) {
                    formData.REFERENCE_NUMBER = $("#referenceNumber").val();
                    formData.OPERATION = $("#operationList").val();
                    formData.USERCODE = $("#usercode").val();
                    search();
                } else {
                    var fields = $("#operationDiv label").text() + ", " + $("#usercode").parent().find("label").text()
                        + ", " + $("#referenceNumber").parent().find("label").text();
                    var message = resources_PleaseFillOneOfTheseFieldsToSearchForAudits.replace("{0}", fields);
                    Swal.fire({
                        title: new_corr_warning,
                        text: message,
                        showCloseButton: true,
                        confirmButtonText: new_corr_ok,
                        icon: 'warning'
                    });
                }
            }
        }
    });
		
    $("#usersList").change(function () {
        var userKey = $(this).select2('data')[0].id;
        var filter = "";
        url = "HomePageServlet?C=getctsdepartmentsfordropdownmenu&filter=" + filter + "&userKey=" + userKey;
        $.ajax({
            url: url,
            async: false,
            cache: false
        }).then(function (data) {
            $("#usersRolesList").html("");
            if (data.userDepartment.length > 0) {
                $('#usersRolesList').append($('<option>', {
                    id: "-1",
                    text: "فضلا حدد الإدارة"
                }));
                var data = data.userDepartment;
                for (var x = 0; x < data.length; x++) {
                    $('#usersRolesList').append($('<option>', {
                        id: data[x].ROLEDKEY,
                        text: data[x].RoleNameAR,
                        value: data[x].RoleKey
                    }));
                }

            }

        });
    });


    $("#searchByPersonPermissions").change(function () {
        if ($("#searchByPersonPermissions").is(":checked")) {
            if ($("#searchByPermissions").is(":checked")) {
                $("#searchByPermissions").prop("checked", false);
            }
            if ($("#searcgByReferenceNumber").is(":checked")) {
                $("#searcgByReferenceNumber").prop("checked", false);
            }
            $("#fromDate").attr("disabled", true);
            $("#toDate").attr("disabled", true);
            $("#usersList").attr("disabled", false);
            $("#usersRolesList").attr("disabled", false);
            $("#permissions").attr("disabled", true);
            $("#REFERENCE_NUMBER").attr("disabled", true);
        } else {
            $("#fromDate").attr("disabled", false);
            $("#toDate").attr("disabled", false);
            $("#usersList").attr("disabled", false);
            $("#usersRolesList").attr("disabled", false);
            $("#permissions").attr("disabled", true);
            $("#REFERENCE_NUMBER").attr("disabled", true);
        }
    });



    $("#searcgByReferenceNumber").change(function () {
        if ($("#searcgByReferenceNumber").is(":checked")) {
            if ($("#searchByPermissions").is(":checked")) {
                $("#searchByPermissions").prop("checked", false);
            }
            if ($("#searchByPersonPermissions").is(":checked")) {
                $("#searchByPersonPermissions").prop("checked", false);
            }
            $("#fromDate").attr("disabled", true);
            $("#toDate").attr("disabled", true);
            $("#usersList").attr("disabled", true);
            $("#usersRolesList").attr("disabled", true);
            $("#permissions").attr("disabled", true);
            $("#REFERENCE_NUMBER").attr("disabled", false);
        } else {
            $("#fromDate").attr("disabled", false);
            $("#toDate").attr("disabled", false);
            $("#usersList").attr("disabled", false);
            $("#usersRolesList").attr("disabled", false);
            $("#permissions").attr("disabled", true);
            $("#REFERENCE_NUMBER").attr("disabled", true);
        }
    });



    $("#searchByPermissions").change(function () {
        if ($("#searchByPermissions").is(":checked")) {
            if ($("#searcgByReferenceNumber").is(":checked")) {
                $("#searcgByReferenceNumber").prop("checked", false);
            }
            if ($("#searchByPersonPermissions").is(":checked")) {
                $("#searchByPersonPermissions").prop("checked", false);
            }
            $("#fromDate").attr("disabled", true);
            $("#toDate").attr("disabled", true);
            $("#usersList").attr("disabled", true);
            $("#usersRolesList").attr("disabled", true);
            $("#permissions").attr("disabled", false);
            $("#REFERENCE_NUMBER").attr("disabled", true);
        } else {
            $("#fromDate").attr("disabled", false);
            $("#toDate").attr("disabled", false);
            $("#usersList").attr("disabled", false);
            $("#usersRolesList").attr("disabled", false);
            $("#permissions").attr("disabled", true);
            $("#REFERENCE_NUMBER").attr("disabled", true);
        }
    });


    $('#logsResultsDatatables').on('click', '.details-control', function () {

        var id = $(this).attr("id");
        var thisElement = this;
        var check = document.getElementById(id + "tr");

        if (check == null) {
            var object = {
                "id": id,
            };
            $.ajax({
                url: "HomePageServlet?C=returnauditcommentdetails",
                type: 'POST',
                data: {
                    "data": JSON.stringify(object)
                },
                async: false,
            }).then(function (result) {
                if (result == "") {
                    var comment = "لا يوجد بيانات متاحة...."
                } else {
                    var comment = prepareThecommentSection(result);
                }

                var tr = document.createElement("tr");
                var td = document.createElement("td");
                td.colSpan = 6;

                var div = document.createElement("div");
                div.innerText = comment;
                td.append(div);
                tr.append(td);
                tr.id = $(thisElement).attr("id") + "tr";
                insertAfter(thisElement.parentNode, tr);


            });
        } else {
            $("#" + id + "tr").toggle();
        }


    });


    //$("#dataTables-cts").on("click", ".view_roles_btn", function () {
    //    var row = $(this).closest("tr");
    //    var rowIndex = row.index();
    //    var rowData = [];
    //
    //    // Retrieve data from each cell in the row
    //    row.find("td").each(function () {
    //        var cellData = $(this).text();
    //        rowData.push(cellData);
    //    });
    //    globalRow = ExtendRequests.filter(item => item.referenceNumber == rowData[0])[0];
    //    AcceptExtensionRequest();
    //    // Log row index and data
    //    console.log("Row Index:", rowIndex);
    //    console.log("Row Data:", rowData);
    //
    //
    //});
    $("#showUserRolesModal")
        .on('show.bs.modal', function () {
            $("#rolesModal .modal_item_name").text(
                emp.FIRSTNAME_AR + ' '
                + emp.LASTNAME_AR + '('
                + emp.USERCODE + ')');
        })
		/*
    $('#logsResultsDatatables')
        .on('click', '.view_roles_btn',
            function (e) {
            var emp = $('#logsResultsDatatables').DataTable().row(
                    $(this).parents('tr')).data();
                $("#rolesModal .modal_item_name").text(emp.receiver_name);
//                var isSecerty = emp.IS_SECRETARY;

                var viewName = 'CSUSERROLES';

//                if (isSecerty == 'true') {
//                    viewName = 'CSUSERROLES_SECRETARY';
//                }

                var data = {
                    DKEY: emp.dkey,
                    FolderView: viewName,
                    DBName: 'dPortal',
                    UseFM: 'yes',
                    UseDF: 'yes'
                };

                $
                    .ajax({
                        type: "POST",
                        url: 'ShowOrganization',
                        data: data,
                        success: function (data) {
							debugger;
							$("#userPropDivId").empty();
                            var parentElement = document
                                .getElementById("userPropDivId");
                            var firstRec = [
                                data[0],
                                data[1],
                                data[2]];
                            var secondRec = data
                                .splice(
                                    3,
                                    data.length - 3);

                            var secondRec2 = [];
                            for (var i = 0; i < secondRec.length; i++) {
                              //  if (secondRec[i].columnname != "DMS_ACCESS") {
                                    secondRec2
                                        .push(secondRec[i])
                             //   }
                            }

                            secondRec = secondRec2;

                            appendElements(
                                firstRec,
                                parentElement,
                                idNum, 4);
                            appendElements(
                                secondRec,
                                parentElement,
                                idNum, 4);

                            // $("#userPropDivId").css({"pointer-events":
                            // "none", "opacity":
                            // "0.6"});

                            // fillPermissionNames("PERMISSION_ID",
                            // "permissionNameDiv");
                            // $('#PERMISSION_ID').val(data[data.length-1].filleddata).trigger('change');
							$("#PRIVACY").val(privacy).trigger("change");
							$("#PRIVACY").prop("disabled", true); 
                        }
                    });
            });*/
			
			const style = document.createElement('style');
			style.innerHTML = `
			.switch {
			  position: relative;
			  display: inline-block;
			  width: 50px;
			  height: 24px;
			  margin: 6px;
			}
			.switch input {
			  opacity: 0;
			  width: 0;
			  height: 0;
			}
			.slider {
			  position: absolute;
			  cursor: pointer;
			  background-color: #ccc;
			  transition: .4s;
			  border-radius: 34px;
			  top: 0;
			  left: 0;
			  right: 0;
			  bottom: 0;
			}
			.slider:before {
			  position: absolute;
			  content: "";
			  height: 18px;
			  width: 18px;
			  left: 3px;
			  bottom: 3px;
			  background-color: white;
			  transition: .4s;
			  border-radius: 50%;
			}
			input:checked + .slider {
			  background-color: #2196F3;
			}
			input:checked + .slider:before {
			  transform: translateX(26px);
			}
			.slider.round {
			  border-radius: 34px;
			}
			.checkbox-item {
			  margin-bottom: 10px;
			  display: flex;
			  
			  align-items: center;
			  gap: 15px;
			}
			#userPropDivId {
			    display: grid;
			    grid-template-columns: 1fr 1fr 1fr;
			    gap: 12px;
			}
			.secret-input {
				font-size: 16px !important;
				    height: 28px !important;
				    padding: 2px 6px !important;
				    width: 200px !important; 
			}
			`;
			document.head.appendChild(style);
			
			$('#logsResultsDatatables')
			    .on('click', '.view_roles_btn', function (e) {

			        // Get datatable row
			        var emp = $('#logsResultsDatatables').DataTable()
			                    .row($(this).parents('tr')).data();

			        // Set modal title
			        $("#rolesModal .modal_item_name").text(emp.receiver_name);

			        // Clear DIV
			        $("#userPropDivId").empty();
			        var parentElement = document.getElementById("userPropDivId");

					let raw = emp.comments;
					let params = {};
					   // Fix invalid JSON syntax
					   if(raw.includes("Parameters=")){
					             raw = raw.replace("Parameters=", "\"Parameters\":");
					             let parsed = JSON.parse(raw);
					             params = parsed.Parameters;
					         } else {
					             // الحالة النصية العادية: DMS_ACCESS = 1 , ...
					             let items = raw.split(",");
					             items.forEach(item => {
					                 let [key, value] = item.split("=").map(s => s.trim());
					                 params[key] = value;
					             });
					         }

					   // Build HTML content
					   let html = "";

					   for (let key in params) {
					       let value = params[key];
						   
						   if (key === "درجة السرية") {

						          let privacyText = "";
						          if (value === "1") privacyText = "عام";
						          else if (value === "3") privacyText = "سرى";
								  else if (value === "2") privacyText = "مقيد";
								  else if (value === "4") privacyText = "سرى للغاية";
						          else privacyText = value;

						          html += `
						              <div class="checkbox-item">	
									  <span>${key}</span>					                  
						                  <input type="text" class="form-control " disabled value="${privacyText}">
										  
						              </div>
						          `;

						      }else if(key === "PRIVACY"){
								let privacyText = "";
						          if (value === "1") privacyText = "NORMAL";
						          else if (value === "3") privacyText = "Confidential";
								  else if (value === "2") privacyText = "Restricted";
								  else if (value === "4") privacyText = "High Confident";
						          else privacyText = value;

						          html += `
						              <div class="checkbox-item">
									  <span>${key}</span>						                  
						                  <input type="text" class="form-control " disabled value="${privacyText}">
										  
						              </div>
						          `;
							  }else if(key === "مركز"){
								
								html += `
							              <div class="checkbox-item">	
										  <span>${key}</span>						                  
							        <input type="text" class="form-control " disabled value="${value}">
									
							              </div>
							          `;
							  }
							  
							  else{
						   
					       let checked = value === "true" || value === "1" ? "checked" : "";

					       html += `
					           <div class="checkbox-item">					               
					               <label class="switch">
					                   <input type="checkbox" disabled ${checked}>
					                   <span class="slider round"></span>
					               </label>
								   <span>${key}</span>
					           </div>
					       `;
						   }
					   }
			        // Insert HTML inside parentElement
			        parentElement.innerHTML = html;
			    });

			
			
			
			
			
			
			
			
			
			
			
			
			

});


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
						input.setAttribute("placeholder",  element.name + ' ...');
					}

					td2.appendChild(label);
					td2.appendChild(input);
					orderElement[Number(element.order)] = td2;
					input.disabled = true;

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
//							input.prop("checked", "checked");
							input.click();
					}

					label.setAttribute("for", element.columnname + +idNum);
					label.setAttribute("class", "form-check-label");
					td2.appendChild(input);
					td2.appendChild(label);
					orderElement[Number(element.order)] = td2;
					input.disabled = true;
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
					debugger;
					add.setFilleddata(element.filleddata);
					add.setSelectedValues(element.filleddata);
				}
				privacy=element.filleddata.value;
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

function insertAfter(referenceNode, newNode) {
    referenceNode.parentNode.insertBefore(newNode, referenceNode.nextSibling);
}


function prepareThecommentSection(data) {
    debugger;
    var comment = "";
    if (data.type == "SAVEPERMISSIONS") {
        var comment = "درجة السرية=" + data.PRIVACY + "\nMohamed Saleh";

    }

    else if (data.type == "CREATENEWEMP") {
        var comment = "اسم الموظف الجديد=" + data.FirstName + " " + data.LastName;

    }

    else if (data.type == "SAVECITIZEN") {
        var comment = "الرقم القومي=" + data.NATIONALid + "\n الجنسية= " + data.nationality + "\n الأسم= " + data.name + "\n الجوال= " + data.mobile;

    }


    else if (data.type == "EDITROLE") {
        var comment = "أسم الأدارة التي تم التعديل عليها=" + data.FirstName;

    }
    else if (data.type == "SAVEEXTERNALORGANIZATION") {
        var comment = "أسم المنظمة التي تم إضافتها:=" + data.ORG_NAME;

    }

    else if (data.type == "EDITGROUP") {
        var comment = "أسم المجموعة التي تم التعديل عليها:=" + data.GROUP_NAME_AR;

    }

    else if (data.type == "SHOWREPORT") {
        var comment = "أسم التقرير الذي تم عرضه وطباعته:=" + data.code;

    }

    //		if(data.type == "SHOWREPORT"){
    //			var comment = "أسم التقرير الذي تم عرضه وطباعته:="+data.code ;
    //			
    //		}
    else if (data.type == "ADDNEWROLE") {
        var comment = "اسم الأدارة التي تم إضافتها:=" + data.ROLENAME_AR;

    }

    else if (data.type == "UPDATEEMPINFO") {
        var comment = "أسم الموظف الذي تم تحديث بياناته:" + data.FULL_NAME;

    }
    else if (data.type == "CANCELDELEGATION") {
        var comment = "أسم المفوض:" + data.DELEGATED_FROM;

    }
    else {
        var comment = "لا يوجد بيانات متاحة...."
    }
    return comment;
}


function initDate() {
    $(".hijri-date").hijriDatePicker({
        locale: lang == 'ar' ? "ar-sa":"",
        allowInputToggle: true,
        isRTL: true,
        keepOpen: false,
        useCurrent: false,
        hijri: false,
        showClear: false,
        showTodayButton: false,
        showClose: false,
        showSwitcher: false,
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

function compareDate(startDate, endDate) {
  /*  var startDateInt = parseInt(startDate.replace(/-/g, ""));
    var endDateInt = parseInt(endDate.replace(/-/g, ""));
    if (startDateInt > endDateInt) {
        Swal.fire({
            title: new_corr_warning,
            text: del_warning_txt,
            showCloseButton: true,
            confirmButtonText: new_corr_ok,
            icon: 'warning'
        });
        return false;
    } else {
        return true;
    }*/
	
	
	 if (!startDate || !endDate) {
	        Swal.fire({
	            title: new_corr_warning,
	            text: "من فضلك أدخل التاريخين أولاً",
	            icon: 'warning',
	            confirmButtonText: new_corr_ok
	        });
	        return false;
	    }

	    // تحويل DD-MM-YYYY إلى YYYY-MM-DD
	    function convert(d) {
	        var parts = d.split("-");
	        return parts[2] + "-" + parts[1] + "-" + parts[0];
	    }

	    var start = new Date(convert(startDate));
	    var end = new Date(convert(endDate));

	    if (start > end) {
	        Swal.fire({
	            title: new_corr_warning,
	            text: del_warning_txt,
	            showCloseButton: true,
	            confirmButtonText: new_corr_ok,
	            icon: 'warning'
	        });
	        return false;
	    }

	    return true;
	
}

function validateRequiredFields(fields) {
    var valid = true;
    for (var i = 0; i < fields.length; i++) {
        var value = "";
        if ($("#" + fields[i]).length > 0) {
            console.log("#" + fields[i]);
            if ($("#" + fields[i]).val() != null) {
                value = $("#" + fields[i]).val();
            }
            if (value == "") {
                valid = false;
                i = fields.length;
            }
        }
    }
    if (!valid) {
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

function fillOperationsList() {
    return $.ajax({
        url: 'CTSC?C=GetAuditOperations&operationType=Tracking',
        async: false,
    }).then(function (result) {
        var operationsList = [];
        operationsList.push({ id: 0, text: "" });
        for (var i = 0; i < result.length; i++) {
            var operation = result[i].keyword;
            operationsList.push({ id: operation, text: operation });
        }

        var controlObj = {
            "Type": "list",
            "DBName": "",
            "TableName": "",
            "IdField": "",
            "TextField": "",
            "values": operationsList
        }

        var values = controlObj.values != null ? controlObj.values : [];
        var add = new LinkControl(window, document);
        add.setCtrlType(controlObj.Type);
        add.setLinkType(controlObj.Type);
        if (values) {
            add.setValues(top.jsonArrayToHashmap(values));
        }
        add.setName("operationList");
        add.setParent($("#operationDiv"));
        add.setIsMand("true");
        add.setDBName(controlObj.DBName);
        add.setTableName(controlObj.TableName);
        add.setSrcFields(controlObj.IdField);
        add.setReturnField(controlObj.TextField);
        add.initiate();
        $('#operationList').val(0).trigger('change');
    });
}

function initUsers() {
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

function clearForm() {
    $("input").val("");
    $("#operationList").val("").trigger("change");
}

function search() {
    whereStatement = "";
    formData.NodeName = parentTableNodeName;

    var dateFilter = " trunc(action_date) >= TO_DATE('" + formData.FROMDATE + "','YYYY-MM-DD') " +
        " and trunc(action_date) <= TO_DATE('" + formData.TODATE + "','YYYY-MM-DD') ";
    addToWhereStatement(dateFilter);

    if (formData.REFERENCE_NUMBER != null && formData.REFERENCE_NUMBER.trim() != '') {
        var referenceFilter = " REFERENCE_NUMBER like '%" + formData.REFERENCE_NUMBER.trim() + "%' ";
        addToWhereStatement(referenceFilter);
    }

    if (formData.OPERATION != null && formData.OPERATION.trim() != '') {
        var operationFilter = " action = '" + formData.OPERATION.trim() + "' ";
        addToWhereStatement(operationFilter);
    }

    if (formData.USERCODE != null && formData.USERCODE.trim() != '') {
        var usercodeFilter = " user_code = '" + formData.USERCODE.trim() + "' ";
        addToWhereStatement(usercodeFilter);
    }

    addToWhereStatement(" OPERATION_TYPE = 'Tracking' ");

    buildDataTableColumnsDef(formData);
}


function buildDataTableColumnsDef(formData) {
    $.ajax({
        type: "POST",
        url: 'AdvancedSearchColumnsDef',
        data: formData,
        success: function (data) {
            $('.dataTable').removeClass("d-none");
            $(".dataTable .sk-spinner").show();
            var jsonArray = [];
            for (var y = 0; y < data.ColumnsDef.length; y++) {
                var obj = {};
                obj["data"] = data.ColumnsDef[y].Name;
                obj["title"] = data.ColumnsDef[y].Description;
                obj["width"] = data.ColumnsDef[y].width + 'px';
                if (data.ColumnsDef[y].Name == "TYPE") {
                    typeColumnIndex = y + 1;
                }
                jsonArray.push(obj);
            }

            var commnetsObject = {
                orderable: false,
                width: "10px",
                render: function (data, type, row) {
                    return '<button type="button" class="btn btn-primary btn-circle" title="' + resources_open + '" onclick=loadComments("' + row.DKEY + '")><i class="fa fa-info"></i></button>';
                }
            };
            jsonArray.push(commnetsObject);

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
                lengthMenu: [10, 25, 50, 100, 200],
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
                    "data": function (d) {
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

function addToWhereStatement(statement) {
    if (whereStatement != "") {
        whereStatement += " and ";
    }
    whereStatement += statement;
}

function loadComments(dkey) {
    $("#commentsModal .modal-header .modal-title").html("&nbsp;");
    $("#commentsModal .modal-body").html("<div class='text-center'><i class='fa fa-spinner fa-pulse fa-3x'></i></div>");
    $.ajax({
        url: 'CTSC?C=GetAuditComments',
        cache: false,
        data: {
            'Id': dkey
        }
    }).then(function (data) {
        var comment = data.Comment;
        if (comment == "") {
            $("#commentsModal .modal-body").html("<pre>---</pre>");
        } else {
            try {
                comment = JSON.parse(comment);
                $("#commentsModal .modal-body").html("<pre style='direction: ltr; text-align: left;'>" + JSON.stringify(comment, null, '\t') + "</pre>");
            } catch (e) {
                comment = comment.replace(/&/g, "<br>");
                $("#commentsModal .modal-body").html("<pre style='direction: ltr; text-align: left;'>" + comment + "</pre>");
            }
            //    		comment = comment.replace(/&/g, "<br>");
            //    		$("#commentsModal .modal-body").html("<pre style='direction: initial'>"+comment+"</pre>");
        }
    });
    $("#commentsModal").modal();

}



function GenerateAudit() {
    var refNumberCheckBox = false;
    var searchByPermissions = false;
    var searchByPersonPermessions = false;
    var permissionId = "";
    var roleName = "";
    var roleId = "";
    var permessionsSelectedOptionValid = true;
    var rolesSelectedOptionValid = true;
    //	if( $("#searcgByReferenceNumber").is(":checked")){
    //		var inputs = ["REFERENCE_NUMBER"];
    //		refNumberCheckBox =  true;
    //	}else if($("#searchByPermissions").is(":checked")){
    //		var inputs = [ "permissions"];
    //		var e = document.getElementById("permissions");
    //		var id = e.options[e.selectedIndex].id;
    //		if(id == -1){
    //			permessionsSelectedOptionValid = false;
    //		}
    //		searchByPermissions = true;
    //	}else if($("#searchByPersonPermissions").is(":checked")){
    //		var inputs = ["usersList" , "usersRolesList"];
    //		var e = document.getElementById("usersRolesList");
    //		var id = e.options[e.selectedIndex].id;
    //		if(id == -1){
    //			rolesSelectedOptionValid = false;
    //		}
    //		
    //		searchByPersonPermessions =  true;
    //	}else{
    //	     var inputs = ["fromDate", "toDate" , "usersList" , "usersRolesList"];
    //	}

    var inputs = ["permissions"];
    //	var e = document.getElementById("permissions");
    var id = 1;
    if (id == -1) {
        permessionsSelectedOptionValid = false;
    }
    searchByPermissions = true;
    
    $(".hijri-date").hijriDatePicker({
        locale: "ar-sa",
        allowInputToggle: true,
        isRTL: true,
        keepOpen: false,
        useCurrent: false,
        hijri: false,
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
    
    debugger;
    if (validateRequiredFields(inputs) && permessionsSelectedOptionValid && rolesSelectedOptionValid) {
        var fromDate = $('#fromDate').val();
        var toDate = $('#toDate').val();
	
	if(compareDate(fromDate, toDate)){
				
				var fromDateHijri = $("#fromDate").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");//formData.FROMDATE;
				var toDateHijri = $("#toDate").data().HijriDatePicker.date().format("iYYYY-iMM-iDD");//formData.TODATE;
				
				var fromDateGreg = '';
				if (fromDateHijri) {

					fromDateGreg = convertDatess('islamic', 'gregorian',
							fromDateHijri.split("-")[0], fromDateHijri
									.split("-")[1], fromDateHijri.split("-")[2])
				}

				var toDateGreg = '';
				if (toDateHijri) {

					toDateGreg = convertDatess('islamic', 'gregorian',
							toDateHijri.split("-")[0],
							toDateHijri.split("-")[1],
							toDateHijri.split("-")[2])
				}
				
            permissionId = id;


            var columns = [];
            //				if(userId == null || userId == "" ){
            //					userId = "0";
            //					userName = "";
            //				}
            //				if(referenceNumber == null || referenceNumber == "" ){
            //					referenceNumber = "0";
            //				}
            //				else{
            //					userId =  userId.toString().replace(/,/g, "','");
            //					
            //					referenceNumber =  referenceNumber.toString().replace(/,/g, "','");
            //				}


            //				userName =  userName.toString().replace(/,/g, "','");
            //				userName =  userName.toString().replace(/\n/g, '');
            //				userName =  userName.toString().replace(/\t/g, '');
            var userId = $("#usersList").select2('data')[0].id;
            var roleName = $("#usersRolesList").children(":selected").attr("value");
            roleName = roleName == undefined ? "0" : roleName;
/*            if (fromDate != "") {
                var fromDateGreg = hijriGregorianConvert(fromDate.split("-")[2], fromDate.split("-")[1], fromDate.split("-")[0]);
                const fromDateMonthName = new Date(fromDateGreg.year, fromDateGreg.month, fromDateGreg.day);
                const fromDateMonth = fromDateMonthName.toLocaleString('default', { month: 'short' });
                fromDateGreg = fromDateGreg.day + "/" + fromDateGreg.month + "/" + fromDateGreg.year;
            }

            if (toDate != "") {
                var toDateGreg = hijriGregorianConvert(toDate.split("-")[2], toDate.split("-")[1], toDate.split("-")[0]);
                const toDateMonthName = new Date(toDateGreg.year, toDateGreg.month, toDateGreg.day);
                const toDateMonth = toDateMonthName.toLocaleString('default', { month: 'short' });
                toDateGreg = toDateGreg.day + "/" + toDateGreg.month + "/" + toDateGreg.year;
            }*/
            


            //				postedData = {
            //						"fromDate"                  : fromDateGreg,
            //						"toDate"                    : toDateGreg,
            //						"userId"                    : userId,
            //
            //						"roleId"                    : roleId,
            //						"roleName"                  : roleName,
            //						"refNumberCheckBox"         : refNumberCheckBox,
            //						"searchByPermissions"       : searchByPermissions,
            //						"searchByPersonPermissions" : searchByPersonPermessions,
            //                        "permissionId"              : permissionId
            //				};


            postedData = {
                "fromDate": fromDateGreg,
                "toDate": toDateGreg,
                "userId": userId,
                "roleId": roleId,
                "roleName": roleName,
            };
            console.log(postedData);
            //				if($("#searcgByReferenceNumber").is(":checked")){
            //					dataTableForNormalCaseAndRefNumber(postedData);
            //		        }else if($("#searchByPersonPermissions").is(":checked")){
            //		        	dataTableForSearchByPersonPermission(postedData);
            //		        }else if($("#searchByPermissions").is(":checked")){
            //		        	dataTableForSearchByPermission(postedData);
            //		        }else{
            //		        	dataTableForNormalCaseAndRefNumber(postedData);
            //		        }

            dataTableForSearchByPermission(postedData);



        }
    }
    if (permessionsSelectedOptionValid == false) {
        Swal.fire({
            title: new_corr_warning,
            text: 'من فضلك اختار صلاحية...',
            showCloseButton: true,
            confirmButtonText: new_corr_ok,
            icon: 'warning'
        });
    }
    if (rolesSelectedOptionValid == false) {
        Swal.fire({
            title: new_corr_warning,
            text: 'من فضلك اختار إدارة...',
            showCloseButton: true,
            confirmButtonText: new_corr_ok,
            icon: 'warning'
        });
    }

}



function initUsers() {
    $('#usersList').select2({
        theme: 'bootstrap4',
        language: 'ar',
        placeholder: {
            text:  lang === 'en' ? 'Username' :  'إسم المستخدم'
        },
        minimumInputLength: 1,
        ajax: {
            url: "OrganizationServlet?C=getusersbybranchid&adminType=SUPER_ADMIN",
            params: {
                contentType: 'application/json; charset=utf-8'
            },
            dataType: 'json',
            type: 'POST',
            delay: 250,
            async: false,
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
                        id: result[i].id,
                        text: result[i].firstName + " " + result[i].lastName + "(" + result[i].userCode + ")",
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


function dataTableForNormalCaseAndRefNumber(postedData) {
    var actionArray = ["SAVEPERMISSIONS", "CREATENEWEMP", "SAVECITIZEN", "EDITROLE", "SAVEEXTERNALORGANIZATION", "EDITGROUP", "SHOWREPORT"
        , "ADDNEWROLE", "UPDATEEMPINFO", "CANCELDELEGATION"];

    if ($.fn.dataTable.isDataTable('#logsResultsDatatables')) {
        $('#logsResultsDatatables').DataTable().destroy();
        $('#logsResultsDatatables').html("");
    }

    $.ajax({

        type: 'POST',
        async: false,
        url: "HomePageServlet?C=getUserAudit",
        data: {
            "data": JSON.stringify(postedData)
        },
        dataType: 'json',
        processData: true,
        success: function (data) {

            $('#logsResultsDatatables').DataTable({

                columnDefs: [{
                    "defaultContent": "-",
                    "targets": "_all",
                }],
//                dom: '<"html5buttons"B>lTfgitp',
                "bDestroy": true,
                buttons: [
                    {
                        extend: 'print',
                        text: '<i class="fa fa-print"></i>',
                        title: '',
                        titleAttr: resources_print,
                        exportOptions: {
                            columns: [1, 2, 3, 4, 5]
                        }
                    },
                    {
                        extend: 'excelHtml5',
                        text: '<i class="fa fa-file-excel-o"></i>',
                        titleAttr: resources_export_to_excel,
                        exportOptions: {
                            columns: [1, 2, 3, 4, 5]
                        }
                    }
                ],
                data: data,
/*                "language": {
                    "infoEmpty": "لا يوجد بيانات متاحة ...",
                    url: '//cdn.datatables.net/plug-ins/1.13.6/i18n/ar.json'
                },*/
                language: {
                    "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
                },
                columns: [
                    //		             {
                    //		                 render: function (data, type, row, meta) {
                    //		                     return meta.row + meta.settings._iDisplayStart + 1;
                    //		                 }
                    //		             },
                    { className: 'details-control', orderable: false, id: 'dkey', defaultContent: '', width: "10px" },
                    { data: 'full_name', title: 'أسم المستخدم', className: 'text-right' },
                    { data: 'label', title: 'الموضوع', className: 'text-right' },
                    { data: 'action_ar', title: 'العملية', className: 'text-right' },
                    { data: 'reference_number', title: 'رقم المعاملة', className: 'text-right' },
                    { data: 'uniformed_action_date', title: 'التاريخ', className: 'text-right' }
                ],
                "paging": true,
                "info": true,
                "createdRow": function (row, data, index) {
                    //			    	  if(actionArray.indexOf(data.action) > -1){
                    $('td', row).eq(0).attr('id', data.dkey);
                    //			    	  }

                }
            });


        }


    });
}


function dataTableForSearchByPersonPermission(postedData) {
    if ($.fn.dataTable.isDataTable('#logsResultsDatatables')) {
        $('#logsResultsDatatables').DataTable().destroy();
        $('#logsResultsDatatables').html("");
    }
    $.ajax({

        type: 'POST',
        async: false,
        url: "HomePageServlet?C=getUserAudit",
        data: {
            "data": JSON.stringify(postedData)
        },
        dataType: 'json',
        processData: true,
        success: function (data) {
            AuditData = data;
            $('#logsResultsDatatables').DataTable({
                columnDefs: [{
                    "defaultContent": "-",
                    "targets": "_all",
                    targets: [2],
                    render: function (data, type, row) {
                        if (data == "1") {
                            return "عادي"
                        } if (data == "2") {
                            return "سري"
                        } if (data == "3") {
                            return "سري جدا"
                        }
                        if (data == "4") {
                            return "سري للغاية"
                        }
                    }

                }],

                // dom: '<"html5buttons"B>lTfgitp',
                "bDestroy": true,
                buttons: [
                    {
                        extend: 'print',
                        text: '<i class="fa fa-print"></i>',
                        title: '',
                        titleAttr: resources_print,
                        exportOptions: {
                            columns: [1, 2, 3, 4, 5]
                        }
                    },
                    {
                        extend: 'excelHtml5',
                        text: '<i class="fa fa-file-excel-o"></i>',
                        titleAttr: resources_export_to_excel,
                        exportOptions: {
                            columns: [1, 2, 3, 4, 5]
                        }
                    }
                ],
                data: data,
/*                "language": {
                    "infoEmpty": "لا يوجد بيانات متاحة ...",
                    url: '//cdn.datatables.net/plug-ins/1.13.6/i18n/ar.json'
                },*/
                language: {
                    "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
                },
                columns: [
                    {
                        render: function (data, type, row, meta) {
                            return meta.row + meta.settings._iDisplayStart + 1;
                        }
                    },
                    { data: 'giver_name', title: 'مانح الصلاحية', className: 'text-right' },
                    { data: 'privacy', title: 'نوع الصلاحية', className: 'text-right' },
                    { data: 'privacy_reason', title: 'سبب السرية', className: 'text-right' },
                    { data: 'action_date', title: 'تاريخ منح الصلاحية', className: 'text-right' }
                ],
                "paging": false,
                "info": false,
                "searching": false,
                "fnRowCallback": function (nRow, aData, iDisplayIndex) {
                    $("td:first", nRow).html(iDisplayIndex + 1);
                    return nRow;
                },
            });


        }


    });
}


function dataTableForSearchByPermission(postedData) {
    if ($.fn.dataTable.isDataTable('#logsResultsDatatables')) {
        $('#logsResultsDatatables').DataTable().destroy();
        $('#logsResultsDatatables').html("");
    }

    $.ajax({

        type: 'POST',
        async: false,
        url: "HomePageServlet?C=getUserAudit",
        data: {
            "data": JSON.stringify(postedData)
        },
        dataType: 'json',
        processData: true,
        success: function (data) {
			debugger;
            for (let i = 0; i < data.length; i++) {
            	if(data[i].action_ar === "إعطاء صلاحيات"){
            		
            
                data[i]["operations"] = '<button type="button" class="btn btn-info btn-circle dtooltip view_roles_btn" data-original-title="عرض" data-original-title="${tr.UserProps}" data-toggle="modal" data-target="#rolesModal"><i class="fa fa-eye"></i></button>'
          	}else{
          		data[i]["operations"]="---"
          	}  
            	}

            console.log(data);
            AuditData = data;

            $('#logsResultsDatatables').DataTable({
                columnDefs: [{  
                	targets: [8,9,10],
                    visible: false,
                    searchable: false
                    },
                    {
                    "defaultContent": "-",
                    "targets": "_all",
                    targets: [3],
                    render: function (data, type, row) {
                        if (data == "1") {
                            return "عادي"
                        } if (data == "2") {
                            return "سري"
                        } if (data == "3") {
                            return "سري جدا"
                        }
                        if (data == "4") {
                            return "سري للغاية"
                        }
                    }
                }],
                // dom: '<"html5buttons"B>lTfgitp',
                "bDestroy": true,
                data: data,
/*                "language": {
                    "infoEmpty": "لا يوجد بيانات متاحة ...",
                    url: '//cdn.datatables.net/plug-ins/1.13.6/i18n/ar.json'
                },*/
                language: {
                    "url": lang == 'ar' ? 'apps/ects/scripts/plugins/dataTables/dataTablesArabic.txt' : 'apps/ects/scripts/plugins/dataTables/dataTablesEnglish.txt'
                },
                columns: [
                    {
                        render: function (data, type, row, meta) {
                            return meta.row + meta.settings._iDisplayStart + 1;
                        }
                    },
                    { data: 'giver_name', title: 'مانح الصلاحية', className: 'text-right' },
                    { data: 'receiver_name', title: 'مستقبل الصلاحية', className: 'text-right' },
                    { data: 'privacy', title: 'نوع الإجراء', className: 'text-right' },
                    { data: 'action_ar', title: 'نوع الإجراء', className: 'text-right' },
                    { data: 'action_date', title: 'تاريخ منح الصلاحية', className: 'text-right' },
					{ data: 'RECEIVE_DEPT', title: 'الادارة المستقبلة', className: 'text-center' },
                    { data: 'operations', title: 'العمليات', className: 'text-center' },
                    { data: 'comments', title: 'التغييرات', className: 'text-right' },
                    { data: 'receiver_dkey', title: 'كود المستقبل', className: 'text-center' },
                    { data: 'dkey', title: 'كود الصف', className: 'text-center' }
					
                ],
                "paging": false,
                "info": false,
                "fnRowCallback": function (nRow, aData, iDisplayIndex) {
                    $("td:first", nRow).html(iDisplayIndex + 1);
                    return nRow;
                },
            });


        }


    });
}


function Clear() {
    $("#fromDate").val("");
    $("#toDate").val("");
    $("#usersList").empty();
    $("#usersRolesList").find('option').not(':first').remove();
    $("#REFERENCE_NUMBER").val("");
    $("#permissions").val($("#permissions option:first").val());

}


