var ActionsUrlHidden = 'OrganizationServlet?C=';

$(document).ready(function() {

	$('#NATIONAL_ID').select2({
		theme: 'bootstrap4',
		language: 'ar',
		minimumInputLength: 3,
		ajax: {
			url: ActionsUrlHidden + "getuserbynationalid",
			params: {
				contentType: 'application/json; charset=utf-8'
			},
			dataType: 'json',
			type: 'POST',
			delay: 150,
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
						text: result[i].name,
						value: true
					});
				}
				return {
					results: users
				};
			}
		}
	});
	
	// serach role event button
	$("#printReport").click(function () {

		var nationalId = $('#NATIONAL_ID').find(":selected").val();
		if (nationalId != "") {

	    	var date = new Date();
			var res = convertDatess('gregorian', 'islamic', date.getFullYear(), date.getMonth() + 1, date.getDate());
			var currentHijriStr = res.split("/")[2] + "-" + res.split("/")[1] + "-" + res.split("/")[0];

			var paramNames="NATIONAL_ID,CURRENT_DATE";
	        var paramValues=nationalId+"~~"+currentHijriStr;
	        var reportName = "UserPerformance";

			var url = "CTSC?C=showreport&UseFM=yes&output=PDF"
				+ "&SignatureInfo=false&UserInfo=false&ImagePath=false&showDeptDesc=true&code="+reportName+"&paramNames="
				+ paramNames + "&paramValues="
				+ paramValues;
			window.open(url);
		}
	});
});
