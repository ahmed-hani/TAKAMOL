$(document).ready(function () {

    var id = GetQueryString('Id');
    if (id != '') {
        $.ajax({
            url: document.getElementById("ActionsUrlHidden").value + 'GetFilingPlan&token=' + document.getElementById("TokenHidden").value + '&id=' + id
        }).then(function (data) {
            $('#NameInput').val(data.Name);
            $('#DescriptionInput').val(data.Description);
            $('#OrderInput').val(data.Order);
        });
    }
    setTimeout(function () { $("#NameInput").focus(); }, 300);
    
});

function Save() {
	debugger;
    if ($('#NameInput').val() != '' && $('#OrderInput').val() != '') {
        var url = document.getElementById("ActionsUrlHidden").value;
        var id = GetQueryString('Id');
        var order = $('#OrderInput').val();
        var name = $('#NameInput').val();
        var description = $('#DescriptionInput').val();
        var token = document.getElementById("TokenHidden").value;
        if (id != '') {
            // mfd - issue m205 ->
        	//url += 'EditFilingPlan&token=' + token + '&id=' + id + '&name=' + name + '&desription=' + description + '&order=' + order;
        	url += 'EditFilingPlan&token=' + token + '&id=' + id + '&name=' + name + '&description=' + description + '&order=' + order;
        	// mfd - issue m205 <-
        } else {

            var parentId = GetQueryString('ParentId');
            if (parentId == '') {
                parentId = 0;
            }
            var parentType = GetQueryString('ParentType');
            var type;
            if (parentType == '') {
                type = 1;
            } else {
                type = parseInt(parentType) + 1;
            }

            // mfd - issue m205 ->
            //url += 'AddFilingPlan&token=' + token + '&name=' + name + '&desription=' + description + '&parent=' + parentId + '&order=' + order + '&type=' + type;
            url += 'AddFilingPlan&token=' + token + '&name=' + name + '&description=' + description + '&parent=' + parentId + '&order=' + order + '&type=' + type;
            // mfd - issue m205 <-
        }
        $.ajax({
            url: url
        }).then(function (data) {
            window.parent.RefreshTree(data);
            window.parent.CloseDialog();
        });
    } else {
        Alert(resources_FillMandatoryFields);
    }
}