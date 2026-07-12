function $(id){
	return document.getElementById(id);
}
function onMouseOverLink(obj) {
	obj.style.textDecoration = "underline";

}
function onMouseOutLink(obj) {
	obj.style.textDecoration = "none";
	
}
function openNewTab(name,url){
	parent.openNewTab(name,url);
}
function mouseOverRow(obj) {
	obj.style.fontWeight = "bold";
}
function mouseOutRow(obj) {
	obj.style.fontWeight = "normal";
}
