$(document).ready(function() {
	var title = $( "#title" ),
	password = $( "#password" ),
	allFields = $( [] ).add( title ).add( password ),
	tips = $( ".validateTips" );
	$(".strongDefinition").html(replaceParams("${tr.StrongPasswordsDefinition}", ["8-16"]));
	
	title.keyup(checkTitle).blur(checkTitle).focus(checkTitle);
	
	function updateTips( t ) {
	    setError(".errorTitle", t);
	}
	
	
	function checkTitle() {
	    checkLength( title, "${tr.title}", 3, 70 );
	    initSubmitButton();
	}
	
	function checkLength( o, n, min, max ) {
		if ( o.val().length > max || o.val().length < min ) {
			o.addClass( "ui-state-error" );
			var message = "${tr.LengthInterval}";
			message = replaceParams(message, [n, min, max]);
			updateTips(message);			
			return false;
		} else {
		    updateTips( "" );
		    o.removeClass( "ui-state-error" );
			return true;
		}
	}
	
	function replaceParams(message, replacements) {
	    return message.replace(/\{(\d+)\}/g, function() {
	        return replacements[arguments[1]];
	    });
	}
	
	
	function checkRegexp( o, regexp, n ) {
		if ( !( regexp.test( o.val() ) ) ) {
			o.addClass( "ui-state-error" );
			updateTips( n );
			return false;
		} else {
			return true;
		}
	}
	$( "#dialog-form" ).dialog({
		autoOpen: false,
		height: 350,
		width: 700,
		modal: true,
		resizable: false,
		buttons: [
    		          {
    		              id: "button-ok",
    		              text: "${tr.PublishNf641}",
    		              click: function() {
    		                  var bValid = true;
    		                  allFields.removeClass( "ui-state-error" );
    		                  if ( bValid ) {
    		                      nf461.publish(title.val(), password.val());
    		                      $("body").toggleClass("dialogIsOpen");
    		                      $( this ).dialog( "close" );
    		                  }
    		              }
    		          },
		          
    		          {
    		              id: "button-cancel",
    		              text: "${tr.Cancel}",
    		              click: function() {
    		                  $(this).dialog("close");
    		              }
    		          }
		],
		close: function() {
			allFields.val( "" ).removeClass( "ui-state-error" );
		}
	});
	
	fillTable();
	$("table").click(function(evt){
		if (evt.target.tagName == "TD") {
			alert(evt.target.parentNode.className);
		}
	});

    
	
	///passwords management
    $('.password-container').pschecker({ onPasswordValidate: validatePassword, onPasswordMatch: matchPassword });
    var submitbutton = $('#button-ok');
    submitbutton.addClass( 'ui-state-disabled' );
    submitbutton.attr("disabled", "disabled");
    
    
    //this function will handle onPasswordValidate callback, which mererly checks the password against minimum length
    function validatePassword(isValid) {
        if (isValid) {
            if (!($(".meter").hasClass( "strong" ))) {
                setErrorPassword( "${tr.PasswordMustBeStrong}" );
            }
        }
        else {
            setErrorPassword( "${tr.PasswordNotLongEnough}" );
        }
        
    }
    
    //this function will be called when both passwords match
    function matchPassword(isMatched) {
        if (isMatched) {
            if ($(".meter").hasClass( "strong" )) {
                setErrorPassword( "" );
            }
            else {
                setErrorPassword(  "${tr.PasswordMustBeStrong}" );
            }
        }
        else {
            if ($("#confirmPassword").val().toString().length > 0) {
                setErrorPassword( "${tr.PasswordsNotMatch}" );
            }
        }
        
        initSubmitButton();
      
    }
   
    
    function initSubmitButton() {
        if (!hasErrors()) {
            submitbutton.removeClass( 'ui-state-disabled' );
            submitbutton.removeAttr("disabled", "disabled");
        }
        else {
            submitbutton.addClass( 'ui-state-disabled' );
            submitbutton.attr("disabled", "disabled");
        }
    }
    
    
    function hasErrors() {
        return ($(".errorPassword").html().length>0) || ($(".errorTitle").html().length>0);
       
    }

    function setError(selector, message) {
        $(selector)
        .text(message)
        .addClass( "error" );
    }
    
    
    function setErrorPassword(message) {
        setError(".errorPassword", message);
    }
});

var URIS;

function fillTable() {
	URIS = $("#hiddenInfo").attr("esDocUri");
	var params;
	if (URIS.charAt(0)!="") {
		params = {
			Action: "EventLogManagerListDocEvents",
			DocURI: URIS
		};
	}
	else {
		URIS =  $("#hiddenInfo").attr("uris");
		params = {
			Action: "EventLogManagerListUriEvents",
			Documents: "yes",
			URI: URIS
		};
	}
	$.get("SAEManager", params, function(data) {
		
		var pbody =  $("#page-wrapper");
		
		for (var i = 0; i < data.journals.length; i++) {
			var jrn = data.journals[i];
			var monHTM = "";

			/*
			monHTM += "<h3>" +
					"<img src=\"images/toolbar/icons/icn_news.png\" style=\"position:relative;top:16px;\" />" +
					"journal: " + jrn.journal + "</h3>";
			*/
					
			for (var j = 0; j < jrn.xml_journals.length; j++) {
				var xmlJrn = jrn.xml_journals[j];
				
				monHTM += "<div class='toolbar_container'>";
				monHTM += "<div class='toolbar_left'></div>";
				monHTM += "<div class='toolbar_center'>";
				monHTM += "<div style='margin-top:5px;'>${tr.SeeJournalLog} : <img id=\"saePrintPDF\" style=\"cursor:pointer;position:relative;top:3px;margin-left:5px;\" src=\"icons/icon16/pdf.gif\" title=\"${tr.PrintPDF}\" onclick=\"nf461.generateLogTo('pdf','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/>" +
		 		"<img id=\"saePrintHTML\" style=\"cursor:pointer;position:relative;top:3px;margin-left:5px;\" src=\"icons/icon16/html.png\" title=\"${tr.VisualizeHtml}\" onclick=\"nf461.generateLogTo('html','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/>" +
		 		"<img id=\"saeGetXmlWithSchema\" style=\"cursor:pointer;position:relative;top:3px;margin-left:5px;\" src=\"icons/icon16/icn_docCompressed.png\" title=\"${tr.GetXmlWithSchema}\" onclick=\"nf461.generateLogTo('zip','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/></div>";
				monHTM += "</div>";
				monHTM += "<div class='toolbar_right'></div>";
				monHTM += "</div>";
				
				/*
				monHTM += "<h4 class='xmljrn'>" +
		        "<img id=\"saePrintPDF\" style=\"cursor:pointer;position:relative;top:3px;\" src=\"icons/icon16/pdf.gif\" title=\"${tr.PrintPDF}\" onclick=\"generateLogTo('pdf','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/>" +
		 		"<img id=\"saePrintHTML\" style=\"cursor:pointer;position:relative;top:3px;\" src=\"icons/icon16/html.png\" title=\"${tr.VisualizeHtml}\" onclick=\"generateLogTo('html','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/>" +
		 		"<img id=\"saeGetXmlWithSchema\" style=\"cursor:pointer;position:relative;top:3px;\" src=\"icons/icon16/icn_docCompressed.png\" title=\"${tr.GetXmlWithSchema}\" onclick=\"generateLogTo('zip','"+ jrn.journal +"','" + xmlJrn.xml_journal + "');\"/>" +
		 		"<span style='position:relative;top:-4px;'>xml_file: " + xmlJrn.xml_journal + "</span></h4>";
		 		*/
				monHTM += "<div class='event_container' record='"+jrn.journal+"' doc='"+xmlJrn.xml_journal+"'>";
				monHTM += "<table class='maintable' border='1'>";
				monHTM += "<thead><th>${tr.Event}</th><th>${tr.Type}</th><th>${tr.Class}</th><th>${tr.Date}</th><th>${tr.URI}</th>";
 
				for (var k = 0; k < xmlJrn.events.length; k++) {
					var evt = xmlJrn.events[k];
					
					monHTM += "<tr class='event'/>";
					
					monHTM += "<td _id='" + evt.id + "'>" + evt.id + "</td>" +
					"<td>" + evt.type + "</td>" +
					"<td>" + evt["class"] + "</td>" +
					"<td>" + evt.date + "</td>" +
					"<td name='docUriMatch'>" + evt.uri + "</td>" +
					"</tr>";
				}
				monHTM += "</table>";
				monHTM += "</div>";
				pbody.append(monHTM);
			}
		}
	}, "json");
}


var nf461 = {
		publish : function (title, password) {
			var	params = {
				Action: "EventLogManagerPublish",
				Documents: "yes",
				Title: title,
				Password: password,
				URI: URIS   // can be esdb or getdocs
			};
			
			$.ajax({
				type: "POST",
				url: "SAEManager",
				data: params,
				dataType: "html",
				success: function(data) {
					window.open(data, "_blank");
				},
				complete: function() {
					$("body").toggleClass("dialogIsOpen");
				}
			});
		},
		generateLogTo: function(format, record, seldocs) {
		  	var url = "SAEManager"
			  		+ "?Action=EventLogManagerReport"
			  		+ "&Format=" + format
					+ "&objURI="   + seldocs
					+ "&getFile=true";
		  	window.open(url,'_blank');
		}
};