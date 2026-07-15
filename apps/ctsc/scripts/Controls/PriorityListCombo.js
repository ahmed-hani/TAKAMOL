$(document).ready(function () {
	if(document.getElementById("priorityComboBox").value == "")
	{
		document.getElementById("priorityComboBox").selectedIndex = "1";
		onChangePriorityListCombo(document.getElementById("priorityComboBox"));
	}
});


function prioritylist_combo_selectValues(field){
    var combo = field.getObj().getElementsByTagName("SELECT")[0];
    for(i=0;i<combo.options.length;i++){
         if(isSelected(combo.options[i].value, field.getRealValues())){
            combo.options[i].selected=true;   
            var idx=combo.options[i].getAttribute("csIndex");
         }
    }
    var values = getValues(field, combo);
    field.setVisibleValue(values.label);
};

function priorityList_combo_oninit(field){
	prioritylist_combo_selectValues(field);
};

function isSelected(realValue, fieldValues) {
    var bRet = false;
    for (var i = 0; i < fieldValues.length; i++) {
    if (fieldValues[i] == realValue)
        bRet = true;
        break;
    }
    return bRet;    
};


function onChangePriorityListCombo(obj) 
{
	var field = ESField.getFromObj(obj);    
	var priorityListControl = field.getControl(ControlPriorityList);
	field.setCurrentControl(priorityListControl);
	var values = getValues(field, obj);  
	field.setControlValue(values);
	var control =  field.getControl(ControlPriorityList);
	var fieldToAdjust = field.record.getField(control.params.DateFieldToAdjust);
	var hijrifieldToAdjust = field.record.getField(control.params.HijriDateFieldToAdjust);
	var numberOfDays = 0;
	for(i=0;i<obj.options.length;i++){
       if(obj.options[i].value ==  obj.value){
    	   numberOfDays= obj.options[i].getAttribute("csdayscount")?obj.options[i].getAttribute("csdayscount"):0;
       }
	}
	var hijriDateControl = null;
	if(fieldToAdjust)
	{
//		var dateControl = fieldToAdjust.getControl(ControlDate);
		var dateControl =true;
		if(hijrifieldToAdjust)
		{
			hijriDateControl = hijrifieldToAdjust.getControl(ControlGeneric);
		}
		if(dateControl)
		{	
			var dat = new Date();
			var startDate = dat.addDays(parseInt(numberOfDays)); 
//			var format = dateControl.field.getVisibleDateFormat();
			var fieldToAdjustName = fieldToAdjust.getName();
			$("#Date_"+fieldToAdjustName).val(formatDate(new Date(startDate),'dd/MM/yyyy'));
			$("#"+fieldToAdjustName).val(formatDate(new Date(startDate),'dd/MM/yyyy'));
			$("#Date_"+fieldToAdjustName).change();
//			fieldToAdjust.setValueFromString(formatDate(new Date(startDate),'dd/MM/yyyy'));
			
//			fieldToAdjust.setValueFromString(startDate);
			if(hijriDateControl)
			{
//				var hijriDate = hijriDateControl.gregorianToHijri(startDate.getDate(), (startDate.getMonth() + 1), startDate.getFullYear(), true);
//				hijrifieldToAdjust.setValueFromString(hijriDate.day+"/"+hijriDate.month+"/"+hijriDate.year);
			}
		}
		else
		{
			alert("${tr.FieldToAdjustMustBeDateControl}");
			return;
		}	
		
	}
	else
	{
		alert("${tr.FieldToAdjustWasNotSet}");
		return;
	}
};


function getValues(field, obj) {
    var ret= new Object;
	ret.value=obj.options[obj.selectedIndex].value;
	ret.label=obj.options[obj.selectedIndex].text;
    return ret;              
};

Date.prototype.addDays = function(days)
{
    var dat = new Date(this.valueOf());
    dat.setDate(dat.getDate() + days);
    return dat;
}
