$(document).ready(function() {

	setTimeout(function() {
		$('#PROCEDURE_ID').attr("disabled", "disabled");
		$("#PROCEDURE_ID").val(GetQueryString('PROCEDURE_ID'));
	}, 30);

});