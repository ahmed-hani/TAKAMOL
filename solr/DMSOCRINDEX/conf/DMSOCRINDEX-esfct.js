esfct = {};

esfct.addFilePathLink = function (csId, str) {
	var parts = csId.split(";");
	var id = parts.length == 3 ? parts[2] : csId;
	parts = window.location.pathname.split("/");
	var url = "/" + parts[1] + "/GetRecords?Template=apps/esci/ui/htm/stt.xsl&Keys=" + id;
	return "<a href='" + url + "' _path='" + str + "' target='_blank'>Show Video & Text</a>";
};

esfct.addHttpLink = function (csId, str) {
	return "<a href='" + str + "' target='_blank'>" + str + "</a>";
};
