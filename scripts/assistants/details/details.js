

function details_insert(obj, idx){
  var field=ESField.getFromObj(obj);
  var ctrl= field.getControl(ControlDetails, parseInt(idx));
  ctrl.showLinkInsert(field, null);
}


function details_refresh(obj, idx, page){
  var field=ESField.getFromObj(obj);
  var ctrl= field.getControl(ControlDetails,parseInt(idx));
  ctrl.refresh(field, page);
}




function details_search(obj, idx){
  var field=ESField.getFromObj(obj);
  var ctrl= field.getControl(ControlDetails, parseInt(idx));
  var ctrl= field.getControl(ControlDetails, parseInt(idx));
  ctrl.search(field);
}


function details_deleteLink(obj, idx, linkCode, e){
  var field=ESField.getFromObj(obj);
  var ctrl= field.getControl(ControlDetails, parseInt(idx));
  ctrl.deleteLink(field, linkCode);
  e.stopPropagation ? e.stopPropagation() : e.cancelBubble = true;
}



function details_showLink(obj, linkCode, idx){
  var field= ESField.getFromObj(obj);
  var ctrl= field.getControl(ControlDetails, parseInt(idx));
  ctrl.showLink(field, linkCode);
}









