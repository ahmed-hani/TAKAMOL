// Sayen

var userEmailElement = top.document.getElementById("UserEmail");
if (userEmailElement) {
	var userEmail = userEmailElement.value.toLowerCase();
	console.log('User email:', userEmail);
} else {
	console.error('Element with ID "UserEmail" not found.');
}

var userFirstNameElement = top.document.getElementById("FirstNameHidden");
if (userFirstNameElement) {
	var userFirstName = userFirstNameElement.value;
	console.log('User FirstName:', userFirstName);
} else {
	console.error('Element with ID "UserFirstName" not found.');
}

var userLastNameElement = top.document.getElementById("LastNameHidden");

if (userLastNameElement) {
	var userLastName = userLastNameElement.value;
	console.log('User LastName:', userLastName);
} else {
	console.error('Element with ID "UserLastName" not found.');
}

var userTokenElement = document.getElementById("UserToken");
if (userTokenElement) {
	var userToken = userTokenElement.value.toLowerCase();
	console.log('User ET:', userToken);
} else {
	console.error('Element with ID "UserToken" not found.');
}

var documentId = '';
var p_email = '';
var p_key = '';
var transactionId = '';

function sayenEmailCheck(annotationsString) {
	
	Swal.fire({
		title: resource_Digital_Signaure,
		html: `
		    <input id="synemail" class="swal2-input" placeholder="البريد الإلكتروني" value="${userEmail}">
		    <input id="synpassword" type="password" class="swal2-input" placeholder="كلمة المرور">
		    <div><a onClick="openRegisterLink()" style="color: blue; float: left;">هل نسيت كلمة المرور؟</a></div>
		    <br><br>
		    <div><span>ليس لديك حساب؟ </span> <a onClick="openRegisterLink()" style="color: blue;">سجّل الآن</a></div>
		`,

		showCancelButton: true,
		confirmButtonText: resource_Sign,
		cancelButtonText: resource_Cancel,
		focusConfirm: false,
		onOpen: () => {
			document.getElementById('synpassword').focus();
		},
		preConfirm: () => {
			const email = document.getElementById('synemail').value;
			p_email = email;
			p_key = document.getElementById('synpassword').value;
			documentId = document.getElementById('itemIdHidden').value;
			console.log('documentId sayenEmailCheck: ', documentId);

			if (!email || !p_key) {
				Swal.showValidationMessage(email_password_required);
				return false;
			}

			return $.ajax({
				url: 'SayenServlet?C=checkEmailStatus&email=' + email+'&documentId='+documentId+'&userCode='+userToken,
				method: 'POST',
				dataType: 'json'
			})
				.then(response => {
					console.log('response: ', response);
					console.log('userEmail: ', userEmail);

					let resultCode = '';
					let res = response.data;
					if(response.data == "Signed"){
						Swal.fire({
							icon: 'info', // Display an error icon
							title: signed_before,
							text: document_signed_by_user, // The
							confirmButtonText: 'OK'
						});
					}else{
					if (typeof res === 'string') {
						resData = JSON.parse(res);
						resultCode = resData.resultCode;
					}

					if (resultCode === '11111') {
						const success = resData.data.success;
						const enrollmentStatus = resData.data.enrollmentStatus;
						if (success === 'true' && enrollmentStatus === 'Approved') {
							userEmail = email;
							return true;
						} else {
							Swal.showValidationMessage(not_registered_stc_syned);
							return false;
						}
					} else if (resultCode === '99999') {
						const errorMessage = JSON.parse(resData.error).Message;
						Swal.showValidationMessage(errorMessage);
						return false;
					} else {
						Swal.showValidationMessage(not_response);
						return false;
					}
				}
				})
				.fail(error => {
					console.error('fail error: ', error);
					Swal.showValidationMessage(fail_validate);
					return false;
				});
		}
	}).then((result) => {
		if (result.value) {
			sayenSignDocument(annotationsString);
		}
	});
	
}

function sayenSignDocument(annotationsString) {
	  
	  var fd = new FormData(document.getElementById("form1"));
	     var jsonn={};
	     debugger;
	     jsonn.DocumentAnnotationsString=annotationsString;
	     jsonn.CsdocId=$('#itemIdHidden').val();
		 jsonn.nodeId=$("#hd_nodeId").val();
	     jsonn.Token=$("#UserToken").val();
	     //Scale
	  jsonn.scale = PDFView.pdfViewer.currentScale;
	  
	$.ajax({
		url: 'SayenServlet?C=signdocument',
		method: 'POST',
		data: {
			"documentId": documentId,
			"p_key": p_key,
			"firstName": userFirstName,
			"lastName": userLastName,
			"email": userEmail,
			"jsonString":JSON.stringify(jsonn)
		},
		dataType: 'json'
	})
		.then(response => {
			console.log('documentId sayenSignDocument: ', documentId, userEmail, p_key, userFirstName, userLastName);
			console.log('userEmail: ', userEmail);
			console.log('response: ', response);

			let resultCode = '';
			let errorMessage = '';
			let res = response.data;
			if(response.data == "Signed"){
				Swal.fire({
					icon: 'info', // Display an error icon
					title: signed_before,
					text: document_signed_by_user, // The
																			// error
																			// message
																			// to
																			// display
					confirmButtonText: 'OK'
				});
			}else{
	
			if (typeof res === 'string') {
				resData = JSON.parse(res);
				resultCode = resData.resultCode;
			}
			debugger;
			if (resultCode === '11111') {
				const completed = resData.data.Completed;
				const isCompleted = (typeof completed === 'string') ? completed === 'true' : Boolean(completed);
				if (!isCompleted) {
					transactionId = resData.data.TransactionId;
					console.log('transactionId: ', transactionId)
					verifySayenOtp();
				} else {
					errorMessage = 'The Completed status: ' + completed;
					showErrorPopup(errorMessage);
					return false;
				}
			} else if (resultCode === '33301') { // file not exist
				const error = resData.error;
				showErrorPopup(error);
				return false;
			}
			else if (resultCode === '99999') {
				errorMessage = JSON.parse(resData.error).Message;
				showErrorPopup(resources_WrongUserNameorPassword);
				return false;
			} else {
				showErrorPopup(not_response);
				return false;
			}
		}
		})
		.fail(error => {
			console.error('fail error: ', error);
			Swal.showValidationMessage('fail validating. Please try again later.');
			return false;
		});
}

function verifySayenOtp() {
	Swal.fire({
		title: enter_otp,
		html: `<input id="synotp" class="swal2-input" placeholder="OTP"">`,
		showCancelButton: true,
		confirmButtonText: resources_Ok,
		cancelButtonText: resend_otp,
		showCloseButton: true,
		focusConfirm: false,
		onOpen: () => {
			document.getElementById('synotp').focus();
		},
		preConfirm: () => {
			debugger;
			const OTP = document.getElementById('synotp').value;
			console.log('OTP verifySayenOtp: ', OTP);

			if (!OTP) {
				Swal.showValidationMessage(should_enter_otp);
				return false;
			}
			if (OTP.length !== 6) {
				Swal.showValidationMessage(otp_6_digits);
				return false;
			}

			// Show loading spinner and Hide the cancel button
			Swal.showLoading();
			const cancelButton = Swal.getCancelButton();
			if (cancelButton) {
				cancelButton.style.display = 'none';
			}
			
			return $.ajax({
				url: 'SayenServlet?C=verifydocument',
				method: 'POST',
				data: {
					"p_key": p_key,
					"email": p_email,
					"documentId": documentId,
					"attachmentId":$("#attachmentIdHidden").val(),
					"userCode": userToken,
					"transactionId": transactionId,
					"verificationCode": OTP
				},
				dataType: 'json'
			})
				.then(verifyDocresponse => {
					response=verifyDocresponse.responsedata;
					var lastestDkey=verifyDocresponse.lastestDkey;
					debugger;
					console.log('response: ', response);
					console.log('userEmail: ', userEmail);
					console.log('lastestDkey: ', lastestDkey);

					/*let resData;
					if (typeof response.data === 'string') {
					    try {
					        resData = JSON.parse(response.data);
					    } catch(e) {
					        console.error('Invalid JSON from server:', response.data);
					        showErrorPopup(not_response);
					        return false;
					    }
					} else {
					    resData = response.data;
					}*/

					const resData = response.data;
					    console.log('resData:', resData);
					const resultCode = response.resultCode;
					console.log('resultCode : ', resultCode);
					// Hide loading spinner
					Swal.hideLoading();

					if (resultCode === '11111') {
						const completed = resData.Completed;
						console.log('completed : ', completed);
						const isCompleted = (typeof completed === 'string') ? completed === 'true' : Boolean(completed);
						console.log('isCompleted : ', isCompleted);
						
						if (isCompleted) {
							Swal.fire({
								icon: 'info',
								text: document_verified,
								confirmButtonText: 'OK'
							});
						//	$('#pdfModal').modal('hide');
       
        var attachId = $("#attachmentIdHidden").val();
    
        openAnnotViewer(lastestDkey ,attachId,"");
       
    	   window.parent.GetAttachments();

			return true;
						} else {
							showErrorPopup(document_not_verified);
							return false;
						}
					} else if (resultCode === '33302') { // original file not
															// exist
						const error = resData.error;
						showErrorPopup(error);
						return false;
					}
					else if (resultCode === '99999') {
						const errorMessage = JSON.parse(resData.error).Message;
						Swal.showValidationMessage(errorMessage);
						// Hide Loading and showing the resend button
						Swal.hideLoading();
						const cancelButton = Swal.getCancelButton();
						if (cancelButton) {
							cancelButton.style.display = '';
						}
						return false;
					} else {
						showErrorPopup(not_response);
						return false;
					}

				})
				.fail(error => {
					Swal.hideLoading();
					console.error('fail error: ', error);
					showErrorPopup(fail_validate);
					return false;
				});
		}
	}).then((result) => {
		console.log(result);
		if (result.dismiss === 'cancel') {
			console.log('resendOtp');
			Swal.fire({
				icon: 'info',
				title: resend_otp,
				text: new_otp,
				confirmButtonText: resources_Ok,
				preConfirm: () => {
					console.log('transactionId resendOtp: ', transactionId);

					if (!transactionId) {
						Swal.showValidationMessage('transaction Id is required!');
						return false;
					}

					return $.ajax({
						url: 'SayenServlet?C=resetotp&transactionId=' + transactionId,
						method: 'POST',
						dataType: 'json'
					})
						.then(response => {
							debugger;
							console.log('response: ', response);
							let resultCode = '';
							let errorMessage = '';
							let res = response.data;

							if (typeof res === 'string') {
								resData = JSON.parse(res);
								resultCode = resData.resultCode;
							}

							if (resultCode === '11111') {
								const completed = resData.data.Completed;
								const isCompleted = (typeof completed === 'string') ? completed === 'true' : Boolean(completed);
								if (!isCompleted) {
									transactionId = resData.data.TransactionId;
									console.log('transactionId: ', transactionId)
									return true;
								} else {
									errorMessage = 'The Completed status: ' + completed;
									showErrorPopup(errorMessage);
									return false;
								}
							} else if (resultCode === '99999') {
								errorMessage = JSON.parse(resData.error).Message;
								Swal.showValidationMessage(errorMessage);
								return false;
							} else {
								showErrorPopup(not_response);
								return false;
							}
						})
						.fail(error => {
							console.error('fail error: ', error);
							Swal.showValidationMessage(fail_validate);
							return false;
						});
				}
			}).then(() => {
				verifySayenOtp();
			});
		}
	});
}

function showErrorPopup(errorMessage) {
	Swal.fire({
		icon: 'error', // Display an error icon
		title:resources_Error,
		text: errorMessage, // The error message to display
		confirmButtonText: resources_Ok
	});
}



// Main function to execute
async function openRegisterLink() {
	
	$.ajax({
		url: 'SayenServlet?C=register',
		method: 'POST',
		dataType: 'json'
	})
		.then(response => {
			let resultCode = '';
			let errorMessage = '';
			let res = response.data;
			var result=null;
				if (typeof res === 'string') {
					result = JSON.parse(res);
					resultCode = result.resultCode;
				}			
				if (resultCode === '11111') {
			 window.open(result.data, '_blank');
				} else if (resultCode === '99999') {
					errorMessage = JSON.parse(result.error).Message;
					Swal.showValidationMessage(errorMessage);
					return false;
				} else {
				     showErrorPopup(not_response);
					return false;
				}
		})
}

