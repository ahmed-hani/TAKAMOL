function es_select() {
	var html = document.body.innerHTML;
	
	window.es_iframe = createElement("iframe", {id: "es.frame", name: "es.frame", style: "display: none"}, document.body);
	var div = createElement("div", {id: "es.div", style: "display: none"}, document.body);
	window.es_div = div;
	var form = createElement("form", {id: "es.form", method: "post", target: "es.frame", action: window.eshost + "jsp/selectPage.jsp"}, div);
	form.onsubmit = removeDiv;
	var title = createElement("input", {name: "title", value: document.title}, form);
	var link = createElement("input", {name: "link", value: location.href}, form);
	var channelId = createElement("input", {name: "channelId", value: "2000"}, form);
	var content = createElement("textarea", {name: "content"}, form);
	content.value = html;
	form.submit();
	//removeDiv();
}

function createElement(tag, atts, par) {
	var elt = document.createElement(tag); 
	for (key in atts) {
		elt.setAttribute(key, atts[key]);
	}
	if (par) {
		par.appendChild(elt);
	}
	return elt;
}

function removeDiv() {
	document.removeChild(window.es_div);
	document.removeChild(window.es_iframe);
}

es_select();