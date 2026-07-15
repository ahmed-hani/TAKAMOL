$().ready(function() {

		function formatItem(row, i, max) {
			return  row.name + " [" + row.to + "]";
		}
		function formatResult(row) {
			return row.name + " <" + row.to + ">";
		}
		
		function formatMatch(row, i, max){
			return row.name + " " + row.to;
		}
		
		
		var emails = getEmails();

		$("#toTmp").autocomplete(emails, {
			minChars: 0,
			width: '60%',
			matchContains: "word",
			multiple: true,
			multipleSeparator: ";",
			autoFill: false,
			scroll: true,
			scrollHeight: '60',			
			formatItem: formatItem,
			formatMatch: formatMatch,
			formatResult: formatResult
		});
		
		$("#ccTmp").autocomplete(emails, {
			minChars: 0,
			width: '60%',
			matchContains: "word",
			multiple: true,
			multipleSeparator: ";",
			autoFill: false,
			scroll: true,
			scrollHeight: '80',
			formatItem: formatItem,
			formatMatch: formatMatch,
			formatResult: formatResult
		});
		
		$("#bccTmp").autocomplete(emails, {
			minChars: 0,
			width: '60%',
			matchContains: "word",
			multiple: true,
			multipleSeparator: ";",
			autoFill: false,
			scroll: true,
			scrollHeight: '50',
			formatItem: formatItem,
			formatMatch: formatMatch,
			formatResult: formatResult
		});
});