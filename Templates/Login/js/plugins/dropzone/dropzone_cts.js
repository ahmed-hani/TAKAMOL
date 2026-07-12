// Dropzone.prototype.defaultOptions.dictDefaultMessage = "<i class='fa fa-cloud-upload dropzone_cloud'></i><br/><strong>اسحب الملفات هنا أو إضغط للإختيار </strong></br> المرفقات المسموحة pdf, word, images وأقصي حجم للملفات 5MB";
Dropzone.prototype.defaultOptions.dictDefaultMessage = "<i class='fa fa-cloud-upload dropzone_cloud'></i><br/><strong>اسحب الملفات هنا أو إضغط للإختيار </strong>";
Dropzone.prototype.defaultOptions.dictFallbackMessage = "Your browser does not support drag'n'drop file uploads.";
Dropzone.prototype.defaultOptions.dictFallbackText = "Please use the fallback form below to upload your files like in the olden days.";
Dropzone.prototype.defaultOptions.dictFileTooBig = "حجم الملف كبير ({{filesize}}MB). أقصي حجم: {{maxFilesize}}MB.";
Dropzone.prototype.defaultOptions.dictInvalidFileType = "لا يمكنك رفع هذا النوع من الملفات";
Dropzone.prototype.defaultOptions.dictResponseError = "Server responded with {{statusCode}} code.";
Dropzone.prototype.defaultOptions.dictCancelUpload = "إلغاء الرفع";
Dropzone.prototype.defaultOptions.dictCancelUploadConfirmation = "هل متأكد من الإلغاء؟?";
Dropzone.prototype.defaultOptions.dictRemoveFile = "حذف";
Dropzone.prototype.defaultOptions.dictMaxFilesExceeded = "لا يمكنك رفع المزيد من الملفات";
Dropzone.prototype.defaultOptions.addRemoveLinks = true;
Dropzone.prototype.defaultOptions.acceptedFiles = ".png,.jpg,.jpeg,.pdf,.xlsx,.txt,.docx",

Dropzone.options.dropzoneForm = {
  paramName: "file",
  maxFiles: 2,
  maxFilesize: 1, // MB
};

