//use to store temporary datas
var tmpData = new Data("", "", "", "");
function Data(tmpDBName, tmpDBTable, tmpTableName, tmpContext) {
    this.tmpDBName = tmpDBName;
    this.tmpDBTable = tmpDBTable;
    this.tmpTableName = tmpTableName;
    this.tmpContext = tmpContext;
    this.metadatas = new Array;
    this.firstLoad = true;
    this.filesName = new Array;
}

// use to store metadata from the file uploaded (files[0])
function Metadata(name, visiblevalue, realvalue) {
    this.name = name;
    this.visiblevalue = visiblevalue;
    this.realvalue = realvalue;
}

// listener to hide some inputs
function hideInputs() {
    container = document.getElementById("resultInput_form");
    if (container.addEventListener) {
        container.addEventListener('DOMSubtreeModified', OnSubtreeModifiedInResultInputForm, false);
    }
}

//
function OnSubtreeModifiedInResultInputForm() {
    var curForm = $("#maindiv_record");
    var curSubmit = curForm.find("input[type='button']");
    curSubmit.hide();
}

// load all forms : inputs record form and file upload form
function loadAllDiv() {
    $("#slct_Table_Or_Profil").change();
}

$(document).ready(function() {
    loadAllDiv();
    hideInputs();
});

// select view table or profile
$(document).on("change", "#slct_Table_Or_Profil", function() {
    var value = $("#slct_Table_Or_Profil option:selected").val();
    $("#resultInput_form").empty();
    $("#resultUpload_form").empty();
    $("#btn_" + value).click();
});

// select
$(document).on("change", "#slct_result_table_or_Profil", function() {
    loadInputRecordForm();
    setTimeout(loadFileUploadForm, 100);
});

// load inputs record form
function loadInputRecordForm() {
    var $form = $("#input_form");
    var Template = "Records/frmInsert.htm";
    var DBName = $("#slct_result_table_or_Profil option:selected").attr( "csdbname");
    var DBTable = $("#slct_result_table_or_Profil option:selected").attr( "csdbtable");
    var TableName = $("#slct_result_table_or_Profil option:selected").attr( "cstablename");
    var Category = $("#slct_result_table_or_Profil option:selected").attr( "cscategory");
    var ServiceName = $("#slct_result_table_or_Profil option:selected").attr( "csservicename");
    var ProfileURI = $("#slct_result_table_or_Profil option:selected").attr( "csprofileuri");
    var Manage = "yes";
    var UseFM = "yes";
    var TableAction = "INSERT";
    var ContextParams = "R.ProfileURI=" + $("#slct_result_table_or_Profil option:selected").attr( 'csprofileuri') + ";R.ProfileContext=PRF;R.SERVICENAME=PRF;R.ServicesList=prf";
    tmpData.tmpDBName = DBName;
    tmpData.tmpTableName = TableName;
    tmpData.tmpDBTable = DBTable;
    tmpData.tmpContext = "R.ProfileURI=" + ProfileURI + ";R.ProfileContext=PRF;R.UPLOAD.ShuntURI=esdb:///" + tmpData.tmpDBName + "/" + tmpData.tmpTableName + "/";
    $form.append($("<div id='tmp_div_input_form'>"));
    $('#tmp_div_input_form').append(
            $("<input>").attr("type", "hidden").attr("name", "Template").val( Template)).append(
            $("<input>").attr("type", "hidden").attr("name", "DBName").val(DBName)).append(
            $("<input>").attr("type", "hidden").attr("name", "DBTable").val(DBTable)).append(
            $("<input>").attr("type", "hidden").attr("name", "TableName").val(TableName)).append(
            $("<input>").attr("type", "hidden").attr("name", "Category").val(Category)).append(
            $("<input>").attr("type", "hidden").attr("name", "ServiceName").val(ServiceName)).append(
            $("<input>").attr("type", "hidden").attr("name", "Manage").val(Manage)).append(
            $("<input>").attr("type", "hidden").attr("name", "UseFM").val(UseFM)).append(
            $("<input>").attr("type", "hidden").attr("name", "TableAction").val(TableAction)).append(
            $("<input>").attr("type", "hidden").attr("name", "ContextParams").val(ContextParams));
    $.post($form.attr("action"), $form.serialize(), function(responseHtml) {
        responseHtml = $(responseHtml);
        $("#resultInput_form").html(responseHtml);
    }).done(function() {
        $('#tmp_div_input_form').remove();
        tmpData.firstLoad = false;
    });
}

// load file upload form
function loadFileUploadForm() {
    var $form = $("#upload_form");
    $form.append($("<div id='tmp_div_upload_form'>"));
    var UseFM = "yes";
    var Template = "Records/fileupload.htm";
    var DBName = tmpData.tmpDBName;
    var TableName = tmpData.tmpTableName;
    var DBTable = tmpData.tmpDBTable;
    var UniqueKeyValue = "";
    var ContextParams = tmpData.tmpContext;
    $('#tmp_div_upload_form').append(
            $("<input>").attr("type", "hidden").attr("name", "UseFM").val(UseFM)).append(
            $("<input>").attr("type", "hidden").attr("name", "Template").val(Template)).append(
            $("<input>").attr("type", "hidden").attr("name", "DBTable").val(DBTable)).append(
            $("<input>").attr("type", "hidden").attr("name", "DBName").val(DBName)).append(
            $("<input>").attr("type", "hidden").attr("name", "TableName").val(TableName)).append(
            $("<input>").attr("type", "hidden").attr("name", "ContextParams").val(ContextParams));
    $.post($form.attr("action"),$form.serialize(),
            function(responseHtml) {
                responseHtml = $(responseHtml);
                responseHtml.find(".fileupload-buttons").find("input[type='submit']").hide();
                responseHtml.find(".fileupload-buttons").find("input[type='button']").hide();
                $("#resultUpload_form").html(responseHtml);
            }).done(function() {
        $('#tmp_div_upload_form').remove();
        tmpData.firstLoad = false;

    });
}

// load all view table
$(document).on(
        "click",
        "#table_form",
        function() {
            var $form = $(this);
            var template = $("<input>").attr("type", "hidden").attr("name","Template").val("");
            var ESAService = $("<input>").attr("type", "hidden").attr("name","ESAService").val("Views");
            var Command = $("<input>").attr("type", "hidden").attr("name","Command").val("ECMViews");
            var UsePRF = $("<input>").attr("type", "hidden").attr("name","UsePRF").val("false");
            var ProfilOrTable = $("#slct_Table_Or_Profil option:selected").text();
            $form.append($(template));
            $form.append($(ESAService));
            $form.append($(Command));
            $form.append($(UsePRF));

            if (ProfilOrTable == "Profil") {
                var PrfAllViews = $("<input>").attr("type", "hidden").attr("name", "PrfAllViews").val("true");
                var ServiceName = $("<input>").attr("type", "hidden").attr("name", "ServiceName").val("PRF");
                var TableAction = $("<input>").attr("type", "hidden").attr("name", "TableAction").val("INSERT");
                var ContextParams = $("<input>").attr("type", "hidden").attr("name", "ContextParams").val(";R.ServicesList=core");
                $form.append($(PrfAllViews));
                $form.append($(ServiceName));
                $form.append($(TableAction));
                $form.append($(ContextParams));
            }
            $.post(
                    $form.attr("action"),
                    $form.serialize(),
                    function(responseJson) {
                        $("#slct_result_table_or_Profil").find("option")
                                .remove();
                        $(responseJson).find('View').each(
                                function() {
                                    var Description = $(this).find( "Description").text();
                                    var csprofileuri = $(this).find( "ProfileURI").text();
                                    var csdbname = $(this).find("DBName").text();
                                    var csdbtable = $(this).find("DBTable").text();
                                    var cstablename = $(this).find("TBName").text();
                                    var cscategory = $(this).find("Category").text();
                                    var csservicename = $(this).find("ServiceName").text();
                                    $("<option>").val(cstablename).text(cstablename)
                                      .attr("csprofileuri",csprofileuri)
                                      .attr("csdbname", csdbname)
                                      .attr("csdbtable", csdbtable)
                                      .attr("cstablename", cstablename)
                                      .attr("cscategory", cscategory)
                                      .attr("csservicename", csservicename)
                                      .attr("selected",sArgDBName==csdbname&&sArgTBName==cstablename?true:false)
                                      .appendTo('#slct_result_table_or_Profil');
                                });
                    }).done(function() {
                setTimeout(loadForms, 50);
            });
        });

// load all profile
$(document).on(
        "click",
        "#profil_form",
        function() {
            var $form = $(this);
            var Template = $("<input>").attr("type", "hidden").attr("name", "Template").val("");
            var ESAService = $("<input>").attr("type", "hidden").attr("name", "ESAService").val("Views");
            var Command = $("<input>").attr("type", "hidden").attr("name", "Command").val("ECMViews");
            var UsePRF = $("<input>").attr("type", "hidden").attr("name", "UsePRF").val("false");
            var PrfAllViews = $("<input>").attr("type", "hidden").attr("name", "PrfAllViews").val("true");
            var ServiceName = $("<input>").attr("type", "hidden").attr("name", "ServiceName").val("PRF");
            var TableAction = $("<input>").attr("type", "hidden").attr("name", "TableAction").val("INSERT");
            var ContextParams = $("<input>").attr("type", "hidden").attr( "name", "ContextParams").val(";R.ServicesList=prf");

            $form.append($(Template));
            $form.append($(ESAService));
            $form.append($(Command));
            $form.append($(UsePRF));
            $form.append($(PrfAllViews));
            $form.append($(ServiceName));
            $form.append($(TableAction));
            $form.append($(ContextParams));

            $.post(
                    $form.attr("action"),
                    $form.serialize(),
                    function(responseXML) {
                        $("#slct_result_table_or_Profil").find("option")
                                .remove();
                        $(responseXML).find('View').each(
                                function() {
                                    var Description = $(this).find('Description').text();
                                    var csprofileuri = $(this).find( 'ProfileURI').text();
                                    var csdbname = $(this).find('DBName').text();
                                    var csdbtable = $(this).find('DBTable').text();
                                    var cstablename = $(this).find('TBName').text();
                                    var cscategory = $(this).find('Category').text();
                                    var csservicename = $(this).find('ServiceName').text();
                                    $('<option>').val(Description).text(
                                            Description).attr('csprofileuri',
                                            csprofileuri).attr('csdbname',
                                            csdbname).attr('csdbtable',
                                            csdbtable).attr('cstablename',
                                            cstablename).attr('cscategory',
                                            cscategory).attr('csservicename',
                                            csservicename).attr("selected",
                                            true).appendTo(
                                            '#slct_result_table_or_Profil');
                                });
                    }).done(function() {
                setTimeout(loadForms, 50);
            });

        });

// load forms : record input form and upload file form
function loadForms() {
    tmpData.tmpDBName = $("#slct_result_table_or_Profil option:selected").attr('csdbname');
    tmpData.tmpTableName = $("#slct_result_table_or_Profil option:selected").attr('cstablename');
    tmpData.tmpDBTable = $("#slct_result_table_or_Profil option:selected").attr('csdbtable');

    // load inputs record form
    loadInputRecordForm();
    // load file upload form
    setTimeout(loadFileUploadForm, 100);
    $("#btn_metadata").css("display", "none");
    $("#btn_submit").css("display", "block");

}

$(document).on("click", "#btn_metadata", function() {
    sendTmpFiles();
});
// submit
$(document).on("click", "#btn_submit", function() {
    try {
        RECORD.insert(attachFiles, null);
    } catch (e) {
        alert("error");
    }
});

// get files name uploaded
function getFilesName() {
    $.each(tmp_files, function(i, val) {
        console.log(tmp_files[i]);
        $.each(tmp_files[i], function(k, val2) {
            if (tmp_files[i][k].name == "metadata_DESCRIPTION") {
                tmpData.filesName.push(tmp_files[i][k].value);
            }
        });
    });
}

function sendTmpFiles() {
    var data = {
        link : "Doc",
        action : "cmd_edi",
        actionEdi : "getMetadataFile"
    };
    // I used a form element to create the fileupload widget
    $("#fileupload").fileupload("option", "url", data.link);
    $("#fileupload input[name=Action]").val(data.action);
    $("input[name='actionEdi']").val(data.actionEdi);
    $("#fileupload input[name=submitSave]").click();
    setTimeout(getMetadataFile, 1000);
}

// attach docs to record
function attachFiles(record) {
    var data = {
        link : "Doc",
        action : "cmd_edi",
        actionEdi : "attachFilesFromEdi"
    };
    $("#fileupload input[name=Code]").val(record.getKey(Record.escapeURL));
    $form = $("#fileupload");
    getFilesName();
    var tmpInput;
    $.each(tmpData.filesName, function(i, val) {
        tmpInput = $("<input>").attr("type", "hidden").attr("name", "TmpFile").val(tmpData.filesName[i]);
        $form.append($(tmpInput));
    });
    $("input[name='actionEdi']").val(data.actionEdi);
    $("#fileupload input[name=Action]").val(data.action);
    tmpData.filesName = new Array;
    $.post(data.link, $("form#fileupload").serialize(), function(responseXML) {

    }).done(function() {
        loadInputRecordForm();
        setTimeout(loadFileUploadForm, 100);
    });
}

// get files[0] metadata
function getMetadataFile() {
    getFilesName();
    var data = {
        link : "Doc",
        action : "cmd_edi",
        actionEdi : "getMetadataFile"
    };
    $("input[name='actionEdi']").val(data.actionEdi);
    var fileName = tmpData.filesName[0] == null ? "" : tmpData.filesName[0];
    $("input[name='metadata_DESCRIPTION']").val(fileName);
    $.post(data.link, $("form#fileupload").serialize(), function(responseXML) {
        $(responseXML).find('Field').each(function() {
            var Name = $(this).find('Name').text();
            var VisibleValue = $(this).find('VisibleValue').text();
            var RealValue = $(this).find('RealValue').text();
            var metadata = new Metadata(Name, VisibleValue, RealValue);
            tmpData.metadatas.push(metadata);
        });

    }).done(function() {
        tmpData.filesName = new Array;
        tmpData.tmpDBName = "";
        tmpData.tmpDBTable = "";
        tmpData.tmpTableName = "";
        tmpData.tmpContext = "";
        setTimeout(mappedmetadata, 900);
    });
}

// map metadata files[0] to the RECORD input fields
function mappedmetadata() {
    for (i = 0; i < tmpData.metadatas.length; i++) {
        $("#" + tmpData.metadatas[i].name).val(tmpData.metadatas[i].visiblevalue);
    }
    $("#btn_metadata").css("display", "none");
    $("#btn_submit").css("display", "block");
}

function ExpandResultInputForm() {
    var display = $("#resultInput_form").css("display");
    if (display == 'block') {
        $("#expand").attr("src", "images/other/minus.gif");
        $("#resultInput_form").css("display", "none");

    } else {
        $("#expand").attr("src", "images/other/plus.gif");
        $("#resultInput_form").css("display", "block");
    }
}