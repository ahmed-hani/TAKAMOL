$(document).ready(function () {
	//alert("here");
});

function list_combo_selectValues(field){
    var combo = field.getObj().getElementsByTagName("SELECT")[0];
    for(i=0;i<combo.options.length;i++){
         if(isSelected(combo.options[i].value, field.getRealValues())){
            combo.options[i].selected=true;   
            var idx=combo.options[i].getAttribute("csIndex");
         }
    }
   
    var values = getValues(field, combo);
    var isMulti=field.isMulti();
    if (isMulti) {
        field.setVisibleValue(field.getValueFromArray(values.labels, false));
    }
    else {
        field.setVisibleValue(values.label);
    }
    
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



function onChangeListCombo(obj) {
    //On previent tous les autres champs que le champ repr�sent� par ce select a �t� modifi�
    //Par exemple, si un link depend de ce champ, il se remet � jour automatiquement
    var field = ESField.getFromObj(obj);
    
    
    //On doit remettre � jour la valeur visible et reelle
    var controllist =  field.getControl(ControlList);
    field.setCurrentControl(controllist ); 
    var values = getValues(field, obj);  
    field.setControlValue(values);
}

function getValues(field, obj) {
    var isMulti=field.isMulti();
    var ret= new Object;
    if(isMulti){
    var selectedValues = new Array();
    var selectedLabels = new Array();
    var j=0;
    for(i=0;i<obj.options.length;i++){
         if(obj.options[i].selected==true){
                selectedValues[j] =obj.options[i].value;
                selectedLabels[j++]=obj.options[i].text;
         }
      }           
       ret.values=selectedValues;
       ret.labels=selectedLabels;  
     }
      else{         
            ret.value=obj.options[obj.selectedIndex].value;
            ret.label=obj.options[obj.selectedIndex].text;
     }
     return ret;              
}

