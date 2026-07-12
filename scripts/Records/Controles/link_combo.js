function link_combo_selectValues(field){
    var rs= getRs(field);
    var combo = field.getObj().getElementsByTagName("SELECT")[0];
    for(i=0;i<combo.options.length;i++){
         if(isSelected(combo.options[i].value, field.getRealValues())){
            combo.options[i].selected=true;
            var idx=combo.options[i].getAttribute("csIndex");

            rs.selectOneRecord(idx,true);
         }
    }
}

function link_combo_onchange(field){
    var combo =  field.getObj().getElementsByTagName("SELECT")[0];
    initFromCombo(field, combo);
}


function isSelected(realValue, fieldValues) {
    var bRet = false;
    for (var i = 0; i < fieldValues.length; i++) {
    if (fieldValues[i] == realValue)
        bRet = true;
        break;
    }
    return bRet;
}



function getRs(field){
    var rs;
    var divs = field.getObj().getElementsByTagName("DIV");
    for(i=0;i<divs.length;i++){
        if(divs[i].id=="RecordSet.LINKCOMBO." + field.getName()){
            var rs = new RecordSet();
            rs.initFromObj(divs[i]);
            break;
        }
    }
    return rs;
}

function onChangeLinkCombo(obj) {
    var field = ESField.getFromObj(obj);

    initFromCombo(field, obj);

}


function initFromCombo (field, obj) {
    var rs=getRs(field);

    var ctrValue;
    if(field.isMulti()){
        for(i=0;i<obj.options.length;i++){
             var idx=obj.options[i].getAttribute("csIndex");
             if(idx>0){
                rs.selectOneRecord(idx,obj.options[i].selected);
             }
        }
        ctrValue=rs;
    }else{
        for(i=0;i<obj.options.length;i++){
         if(obj.options[i].selected==true){
            ctrValue =rs.getRecord(obj.options[i].getAttribute("csIndex"));
            break;
         }
        }
   }

   var controllink =  field.getControl(ControlLink);
   field.setCurrentControl(controllink );
   field.setControlValue(ctrValue);
    
}
