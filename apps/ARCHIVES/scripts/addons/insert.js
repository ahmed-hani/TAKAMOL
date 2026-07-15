
function doBeforeLoad_Toolbar (result) {
	var htmlSource = result;
	var tree = $("<div>" + htmlSource + "</div>");
	$(tree).find("div[id^='Record'].toolbar_container").css("display", "none");
	htmlSource = tree.html();
	return htmlSource;
}

function confirmOK(record) {
	if (record.getCleanKey()) {
		var object = $("#archive_table_elem").attr("csObject");
		var parent = window.opener;
		var keys = parent.getIdentSelectedKeys();
		
		var params={};
		if (object=="DOSSIER") {
			params = {
				Action : "DescBoiteAttacheDocuments",
				BoiteCle : record.getCleanKey(),
				DocsCles : keys
			};
		}
		else if (object=="BOITE") {
			params = {
					Action : "DescVersementAttacheBoites",
					VersementCle : record.getCleanKey(),
					BoitesCles : keys
			};
		}
		$.ajax({
			url: "Archives",
			data : params,
			type : 'POST',
			dataType : 'text',
			success : function (data) {
				var strCle = data;
				parent.getRecordSet().refresh();
				window.close();
	    	}
		});
	}

}