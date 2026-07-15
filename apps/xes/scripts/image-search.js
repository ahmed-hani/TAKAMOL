function search() {
	var q = $F("query");
	if (q) {
		q = "cs_contents:" + q;
	} else {
		q = "cs_type:db";
	}
	var params = "DBName=" + db + "&TableName=" + tbl + "&Template=apps/xes/templates/images&Query=" + q;
	new Ajax.Updater("results", "FTSearch", {parameters : params});
}

function selectImage(img) {
	var tr = $(img).up("tr");
	var uri = tr.getAttribute("csUri");
	var src = "AisManager?Action=ViewDoc&Format=image/jpeg&Location=" + uri;
	if (window.opener.es.params) {
		window.opener.document.getElementById("image-path").value = src;
		window.opener.es.xml.obj.editor.insertImage();
	} else {
		var sel = window.opener.vSel;
		if (sel.tagName == "ILELT") {
			sel.innerHTML = '<img src="' + src + '" contentEditable="true" onresizeend="fResize();" />';
		} else {
			var html = '<ecs:ILELT csImgRef="' + src + '"><img src="' + src + '" contentEditable="true" onresizeend="fResize();" /></ecs:ILELT>';
			if (window.opener.document.selection) {
				var range = window.opener.document.selection.createRange();
				range.pasteHTML(html);
			} else {
				sel.innerHTML = html;
			}
		}
	}
	close();
}