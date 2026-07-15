$(document).ready(function () {
                window.parent.HideMask();
                var url = document.getElementById('ActionsUrlHidden').value+"Upload&token=" + $('#TokenHidden').val() + '&documentId=' + GetQueryString('DocumentId') + '&folderId=' + GetQueryString('folderId');
              //  __doPostBack('Save','');
                
                var extraObj = $("#multipleupload").uploadFile({
                    url: url,
                    multiple: true,
                    dragDrop: true,
                    showDelete: true,
                    uploadStr: resources_ChooseFiles,
                    showProgress: true,
                    autoSubmit: false,
                    showFileCounter: false,
                    afterUploadAll: function (obj) {
                        HideMask();
                        window.parent.frames['ifr_AttachementsTab'].RefreshTree();
                        window.parent.frames['ifr_AttachementsTab'].RefreshSelected();
                        window.parent.CloseDialog();
                    }
                               });
               
                $("#UploadLi").click(function () {
                    if (extraObj.selectedFiles != 0) {
                        ShowMask();
                        document.getElementsByName('file[]').files;
                        extraObj.startUpload();
                        document.getElementsByName('file[]');
                    }
                    else {
                        Alert(resources_ChooseAtLeastOneFile);
                    }
                });
                
                $.ajax({
                    url: document.getElementById('ActionsUrlHidden').value+"uploadformtrail&token=" + $('#TokenHidden').val() + '&documentId=' + GetQueryString('DocumentId') + '&fromWhere=multipleUploadForm'
                }).then(function () {
                }).fail(function () {
                });
            });


function __doPostBack(eventTarget, eventArgument) {
	  
    var xhr = new XMLHttpRequest();
    var fd = new FormData();
    fd.append("token", document.getElementById('TokenHidden').value);
    fd.append("folderId", document.getElementById('FileIdHidden').value);
    fd.append("documentId", document.getElementById('DocumentIdHidden').value);
    fd.append("FilePath", document.getElementById('fileUploadInput').value); 
    fd.append(document.getElementById("ActionsUrlHidden").value , "Upload");
    document.getElementsByName('file[]').files;
    fd.append("fileToUpload", document.getElementById('fileUploadInput').files[0]);
    xhr.open("POST", document.getElementById("ActionsUrlHidden").value+"Upload");
    xhr.onreadystatechange = function() {
   	  if (xhr.readyState == 4 && xhr.status == 200) {
   		  var response = jQuery.parseJSON(xhr.responseText);
   		  UploadSuccess(document.getElementById('DocumentIdHidden').value,document.getElementById('fileUploadInput').value);
   	  }
    }
    xhr.send(fd);
    
}

