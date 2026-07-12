var color = ["#006d69","#40c2cc","#84BD00","#777679","#7fcc99","#006699","#00ced1","#8000ff","#ffff00","#00ffff","#996633","#ff66ff"];	
//Chart.defaults.global.tooltips.enabled = false;
function drawTransfersDueDoughnutChart(ctx, legend1, data) {
    var listData = [];
    	for(var i =0;i<data.length; i++){
        if (data[i].label != 0) {
            var obj = {};
            obj.color = color[i];
            obj.value = data[i].value;
            obj.label = data[i].label;
            obj.labelColor = 'white';
            obj.labelFontSize = '16';
            
            
            
            listData.push(obj);
        }
        

    };
    
    if (listData[listData.length - 1].value != undefined) {
        var chart = new Chart(ctx).Doughnut(
        		listData
//        		, 
//        		{
//           animationSteps: 100,
//           tooltipTemplate: "<%= numeral(circumference / 6.283).format('(0[.][00]%)') %>",
//
//            tooltipEvents: [],
//
//            showTooltips: true
//        }
        		);//, options);
        //debugger;
        legend(legend1, listData, chart);
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
}

function drawDoughnutChart(ctx, legend1, data) {
    var listData = [];
    	for(var i =0;i<data.length; i++){
        if (data.label != 0) {
            var obj = {};
            obj.color = color[i];
            obj.value = data[i].value;
            obj.label = data[i].label;
            obj.labelColor = 'white';
            obj.labelFontSize = '16';

            listData.push(obj);
        }
        

    };
    if (listData[listData.length - 1].value != undefined) {
        var chart = new Chart(ctx).Doughnut(listData, {
            animationSteps: 100,
           tooltipTemplate: "<%= numeral(circumference / 6.283).format('(0[.][00]%)') %>",
            /*tooltipTemplate: "<%= value %>",*/
           /* onAnimationComplete: function () {
                this.showTooltip(this.segments, true);
            },*/

            tooltipEvents: [],

            showTooltips: true
        });//, options);
        legend(legend1, listData, chart);
        
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
}


function drawCorrBarChart(ctx,legend,labels, dataClosed,dataInbox,dataCreated,dataSent) {
	//debugger;
//	window.aa = labels;
//	var color = ["#006d69","#FAA43A"];
//	alert(dataCreated.toSource());
	labels[0] = '${tr.Incoming}';
	 labels[1] = '${tr.Outgoing}';
	 labels[2] = '${tr.Internal}';		
    var data = {
    	labels: labels,
        datasets: [
            {
                label: "dataCreated",
              //  backgroundColor: "rgb(79,129,189)",
               // borderColor: "rgba(220,220,220,0.8)",
               //hoverBackgroundColor: "rgba(220,220,220,0.75)",
                //hoverBorderColor: "rgba(220,220,220,1)",
                data: dataCreated
            }
            ,
            {
                label: "dataInbox",
              //  backgroundColor: "rgb(79,129,189)",
              //  borderColor: "rgba(220,220,220,0.8)",
                //hoverBackgroundColor: "rgba(220,220,220,0.75)",
                //hoverBorderColor: "rgba(220,220,220,1)",
                data: dataInbox
            }
            ,
            {
                label: "dataClosed",
               // backgroundColor: "rgb(79,129,189)",
             //   borderColor: "rgba(220,220,220,0.8)",
               // hoverBackgroundColor: "rgba(220,220,220,0.75)",
               // hoverBorderColor: "rgba(220,220,220,1)",
                data: dataClosed
            }
            ,
            {
                label: "dataSent",
                //backgroundColor: "rgb(79,129,189)",
               // borderColor: "rgba(220,220,220,0.8)",
               // hoverBackgroundColor: "rgba(220,220,220,0.75)",
               // hoverBorderColor: "rgba(220,220,220,1)",
                data: dataSent
            }
        ]
    
    };
    if (dataClosed[dataClosed.length-1]!= undefined) {
    	 var myBarChart1 = new Chart(ctx).Bar(data);
    	//adime
    	//var myBarChart1 = new Chart(ctx).Bar(
    	//	data
    		
    	//	, {
    			
    			//animationSteps: 100,
 //   	        tooltipTemplate: "<%= value %>",
//    	        onAnimationComplete: function () {
//    	        	this.showTooltip(this.datasets[0].bars);
//    	        },
   	        //tooltipEvents: [],
//    	        showTooltips: true,
 //   	        scaleBeginAtZero : true,
    	//animationSteps: 100,
 //       tooltipTemplate: "<%= value %>",
//        toolTip:{
 //           enabled: true,       //disable here
 //           animationEnabled: true //disable here
 //         },
 //      onAnimationComplete: function () {
 //       	this.showTooltip(this.datasets[0].bars);
 //       },
 //       tooltipEvents: [],
 //       showTooltips: true,
 //       scaleBeginAtZero : true,
 //   		toolTipContent: "{label} <hr/> x: {x}, y: {y}"
   // }
    		
 //   );
    	 var adime = myBarChart1.showTooltip;
    	 myBarChart1.showTooltip = function (activeElements) {
   		  $("#myChart3").css("cursor", activeElements.length ? "pointer" : "default");
   		  adime.apply(this,arguments);
    	 }
    	 //debugger;
//    legendCorrBar(legend, data.labels, myBarChart1);
    //bea - issue m286
    //var legendLabels = ["${tr.Created}","${tr.Inbox}","${tr.Closed}","${tr.Sent}"];
    var legendLabels = ["${tr.Created1}","${tr.New}","${tr.Closed}","${tr.Sent}"];
    legendCorrBar(legend, legendLabels, myBarChart1);
    //var length = myBarChart1.datasets[0].bars.length;
    
    //debugger;
    for(var i = 0; i<4 ; i++)
    {
    	
    	if(myBarChart1.datasets[i] != null)
    	{
	    	if(myBarChart1.datasets[i].label == 'dataClosed')
	    	{
	    		for(var j = 0; j<3 ; j++)
	    	    {
	    			if(myBarChart1.datasets[i].bars[j] != null)
	            	{
	    				myBarChart1.datasets[i].bars[j].fillColor = color[2];
//	    				myBarChart1.datasets[i].bars[j].hoverBackgroundColor = color[2];
	    				myBarChart1.datasets[i].bars[j].strokeColor = color[2];
	    				myBarChart1.datasets[i].bars[j].highlightFill = color[2];
	    				myBarChart1.datasets[i].bars[j].highlightStroke = color[2];
	    				myBarChart1.update();
	            	}
	    	    }
	    	}
	    	else if(myBarChart1.datasets[i].label == 'dataInbox')
	    	{
	    		for(var j = 0; j<3 ; j++)
	    	    {
	    			if(myBarChart1.datasets[i].bars[j] != null)
	            	{
	    				myBarChart1.datasets[i].bars[j].fillColor = color[1];
//	    				myBarChart1.datasets[i].bars[j].hoverBackgroundColor = color[1];
	    				myBarChart1.datasets[i].bars[j].strokeColor = color[1];
	    				myBarChart1.datasets[i].bars[j].highlightFill = color[1];
	    				myBarChart1.datasets[i].bars[j].highlightStroke = color[1];
	    				myBarChart1.update();
	            	}
	    	    }
	    	}else if(myBarChart1.datasets[i].label == 'dataCreated')
	    	{
	    		for(var j = 0; j<3 ; j++)
	    	    {
	    			if(myBarChart1.datasets[i].bars[j] != null)
	            	{
	    				myBarChart1.datasets[i].bars[j].fillColor = color[0];
//	    				myBarChart1.datasets[i].bars[j].hoverBackgroundColor = color[0];
	    				myBarChart1.datasets[i].bars[j].strokeColor = color[0];
	    				myBarChart1.datasets[i].bars[j].highlightFill = color[0];
	    				myBarChart1.datasets[i].bars[j].highlightStroke = color[0];
	    				myBarChart1.update();
	            	}
	    	    }
	    	}else if(myBarChart1.datasets[i].label == 'dataSent')
	    	{
	    		for(var j = 0; j<3 ; j++)
	    	    {
	    			if(myBarChart1.datasets[i].bars[j] != null)
	            	{
	    				myBarChart1.datasets[i].bars[j].fillColor = color[3];
//	    				myBarChart1.datasets[i].bars[j].hoverBackgroundColor = color[3];
	    				myBarChart1.datasets[i].bars[j].strokeColor = color[3];
	    				myBarChart1.datasets[i].bars[j].highlightFill = color[3];
	    				myBarChart1.datasets[i].bars[j].highlightStroke = color[3];
	    				myBarChart1.update();
	            	}
	    	    }
	    	}
    	}
    }
    
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
    //LEL
    $("#myChart3").click(function(e) {
    	//debugger;
    	window.parent.ctsTreeNodes;
    	   var activePoints = myBarChart1.getBarsAtEvent(e), // returns array of bars underneath pointer
    	      mouse_position = Chart.helpers.getRelativePosition(e), // tells us the x/y of the mouse relative to the chart

    	  // Now filter the array to return just a single bar chart by computing the rectangle of the bar and checking whether the mouse pointer is inside it
    	  activePoints = $.grep(activePoints, function(activePoint, index) {
    	    var halfWidth = activePoint.width / 2, 
    	      leftX = activePoint.x - halfWidth, 
    	      rightX = activePoint.x + halfWidth, 
    	      top = activePoint.base - (activePoint.base - activePoint.y), 
    	      halfStroke = activePoint.strokeWidth / 2; 

    	    if (activePoint.showStroke) { 
    	      leftX += halfStroke; 
    	      rightX -= halfStroke; 
    	      top += halfStroke; 
    	    }
    	    return mouse_position.x >= leftX && mouse_position.x <=rightX && mouse_position.y >= top && mouse_position.y <= activePoint.base;
    	  });

    	  // activePoints[0] now contains just the bar you clicked!
    	  //alert(activePoints[0].fillColor);
    	  //debugger;
    	  //window.parent.ctsTreeNodes;
//    	  foreach(Object in window.parent.ctsTreeNodes){
//    		  Console.log(Object.text);
//    	  }
    	  var treeNodes = window.parent.ctsTreeNodes;
    	  var nodeLabel;
    	  switch(activePoints[0].datasetLabel){
    	  case "dataCreated":
    		  nodeLabel = "Created";
    		  break;
    	  case "dataClosed":
    		  nodeLabel = "Closed";
    		  break;
    	  case "dataInbox":
    		  nodeLabel = "New";
    		  break;
    	  case "dataSent":
    		  nodeLabel = "Sent";
    		  break;
    	  }
    	  debugger;
    	  var obj;
    	  for(var i = 0 ; i < treeNodes.length; i++){
    		  var txt = treeNodes[i].text.split(" ");
    		  if(treeNodes[i].parent.indexOf(activePoints[0].label)> -1){
    			  //console.log(treeNodes[i].parent + " " + activePoints[0].label);
    			  if(nodeLabel == txt[0]){
    				  //console.log(nodeLabel);
    				  //debugger;
    				  obj = treeNodes[i];
    				  break;
    	              //CreateMailTab(treeNodes[i].parent + ' - ' + treeNodes[i].text, treeNodes[i].id, treeNodes[i].data + "&nodeText=" + treeNodes[i].text,treeNodes[i].view+"&ContextParams="+treeNodes[i].ContextParams+"&Mode="+treeNodes[i].mode+"&Where="+treeNodes[i].filter,treeNodes[i].addon,treeNodes[i].folderView,treeNodes[i].orderBy);
    			  }
    		  }
    		  //console.log(treeNodes[i].parent);
    	  }
    	 debugger;
    	  var t = obj.text.substr(0, obj.text.indexOf('('));
          CreateMailTab(obj.parent + ' - ' + t, obj.id, obj.data + "&nodeText=" + obj.text,obj.view+"&ContextParams="+obj.ContextParams+"&mode="+obj.mode+"&Where="+obj.filter,obj.addon,obj.folderView,obj.orderBy);

    	   //var lbl = activePoints[0] + "Correspondences";
          // CreateMailTab(lbl + ' - ' + "New", activePoints[0].value, data.node.data + "&nodeText=" + text,data.node.original.view+"&ContextParams="+data.node.original.ContextParams+"&Mode="+data.node.original.mode+"&Where="+data.node.original.filter,data.node.original.addon,data.node.original.folderView,data.node.original.orderBy);
              
    	});
    	
   //alert(myBarChart1.toSource());
    // mhd - issue 186
    $("#internalCor").click(function(e) {
        notificationOpen("Internal");
    });
    $("#incommingCor").click(function(e) {
        notificationOpen("Incoming");
    });	
    $("#outGoingCor").click(function(e) {
        notificationOpen("Outgoing");
    });		
}
// mhd - issue 186
function notificationOpen(activeNode){
    window.parent.ctsTreeNodes;
    var treeNodes = window.parent.ctsTreeNodes;
    var obj;
    for(var i = 0 ; i < treeNodes.length; i++){
        var txt = treeNodes[i].text.split(" ");
        if(treeNodes[i].parent.indexOf(activeNode)> -1){
            if(txt[0]=="New"){
                obj = treeNodes[i];
                break;
            }
        }
    }
    var t = obj.text.substr(0, obj.text.indexOf('('));
    CreateMailTab(obj.parent + ' - ' + t, obj.id, obj.data + "&nodeText=" + obj.text,obj.view+"&ContextParams="+obj.ContextParams+"&mode="+obj.mode+"&Where="+obj.filter,obj.addon,obj.folderView,obj.orderBy);
}
//LEL
function CreateMailTab(title, id, additionalQueryString,view,addon,folderView,orderBy) {
	
//	alert("title :"+title);
//	alert("${tr.correspondence}");
//	
//	//jsm if from Follow Up menu
//	if(orderBy == "" && title.toString().contains("${tr.Follow Up}"))
//	{
//		orderBy = "to_date(FU_CREATIONDATE,'dd/mm/yyyy')desc";
//	}
//	
//	if(orderBy == "")
//	{
//		orderBy = "to_date(creation_date,'dd/mm/yyyy')desc";
//	}

	
	
	//Follow Up icons
    if (title.toString().contains("${tr.Follow Up}")) {
//        CreateTab(title, id, showPage + "Templates/FollowupList.html&UseFM=yes&NodeId=" + id + "&" + additionalQueryString, false, "apps/ctsc/images/Resources/CloseTab.svg");
        CreateTab(title, id,"GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName="+view+"&NodeId="+ id + "&" +additionalQueryString +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+ orderBy +"&UseFM=yes&folderView="+ folderView + "&DocCount=no&JSADDON="+addon, false,"apps/ctsc/images/Resources/CloseTab.svg");
    } else {
    	//debugger;
    	CreateTab(title, id,"GetRecords?Template=apps/ctsc/templates/genericDataTable.html&DBName=CTS&TableName="+view+"&NodeId=" + id + "&" + additionalQueryString +"&HideToolbar=true&iconsToDisplay=1&OrderBy="+orderBy+"&UseFM=yes&folderView="+folderView+"&DocCount=no&JSADDON="+addon, false, "apps/ctsc/images/Resources/CloseTab.svg");
//        CreateTab(title, id,"ShowPage?Template=Records/frmIdentsES&DBName=CTS&TableName="+view+"&NodeId=" + id + "&" + additionalQueryString +"&HideToolbar=true&UseFM=yes&JSADDON="+addon, false, "apps/ctsc/images/Resources/CloseTab.svg");
    }
}
//LEL
function CreateTab(title, id, url, hideController, iconUrl) {
	//debugger;
	if(url!='null'){
		var openedTabsWidth=0;
		   $(".tab-container ul.chrometabs li").each(function () {
			   //debugger;
			  openedTabsWidth+=$(this).width();
	     });
	 	   if(openedTabsWidth>600){
	 		  if($("#li_OtherOptionsTab").length==0)
	 		  CreateTabInCustomPanel('div_TabsIframes','...', 'OtherOptionsTab', '', true, 'apps/ctsc/images/Resources/CloseGrey.png', '');
	 	       CreateTabInCustomPanel('div_TabsIframes', title, id, url, hideController,iconUrl,'HiddenTab');
//               $("#li_"+id).css("display","list-item");
               $("#li_"+id+"Link").click();
               if($(".OtherOptionsTabDropdown li").length==1)
            	   $("#li_OtherOptionsTab").css("display","none");
               else
            	   $("#li_OtherOptionsTab").css("display","block");
//               $("#li_"+id+"Link").css("display","none");
	 	   }else
			CreateTabInCustomPanel('div_TabsIframes', title, id, url, hideController, iconUrl);
		
	    if (typeof (window.screen.width) == 'number') {
	        if ((window.screen.width) < 767) {
	            CloseTreePanel();
	        }
	    }
	    ResizeRightPanelContent();
	}
    
}
//LEL
function ResizeRightPanelContent() {
	//debugger;
	//element = 'div#home_RightPanel_Menu.home_RightPanel_Menu';
    var element = window.parent.document.getElementById("home_RightPanel_Menu");
    if (typeof (element) != 'undefined' && element != null) {
    	window.parent.$("#div_TabsIframes").css("height", "calc(100% - (" + element.clientHeight + "px))");
    }
    //$("#div_TabsIframes").css("height", "calc(100% -("+50+"px))");
}
//LEL
var dropdownOpened = false;
function CreateTabInCustomPanel(divName, title, id, url, hideController, iconUrl, hiddenClass) {
	//debugger;
    if ($('#ifr_' + id).length > 0) {
        $('#ifr_' + id).remove();
        $('#li_' + id).remove();
    }
    var tab = window.parent.document.createElement("li");
    tab.id = "li_" + id;
    if (hiddenClass != '' && hiddenClass != undefined) {
    	window.parent.$(tab).addClass("HiddenTab");
        var dropdownLi = window.parent.document.createElement("li");
        dropdownLi.id = "li_" + id + "Link";
        var href = window.parent.document.createElement("a");
        href.innerHTML = title;
        href.href = "#";
        dropdownLi.appendChild(href);
        window.parent.$(".tab-container ul.OtherOptionsTabDropdown").append(dropdownLi);
        if (id == "AttachementsTab") {
        	window.parent.$(tab).show();
            window.parent.$(dropdownLi).hide();
        }
        window.parent.$(dropdownLi).click(function () {
        	window.parent.$(".tab-container ul.OtherOptionsTabDropdown li").each(function () {
        		$(this).show();
            });
        	window.parent.$(".tab-container ul.chrometabs li.HiddenTab").each(function () {
        		$(this).hide();
            });
        	$(this).hide();
            var chosenTab = window.parent.$(this).attr("id").substring(0, $(this).attr("id").length - 4);
            window.parent.$("#" + chosenTab).show();
            window.parent.$("#" + chosenTab).click();
            if (window.parent.$(".OtherOptionsTabDropdown").is(":visible")) {
            	window.parent.$(".OtherOptionsTabDropdown").toggle("blind");
            	window.parent.$("#invisibleBlockForclick").hide();
            }
        });
    }
    var href = window.parent.document.createElement("a");
    href.innerHTML = title;
    href.href = "#";
    tab.appendChild(href);

    if (hideController != true) {
        if (iconUrl != "" && iconUrl != null) {
            var img = window.parent.document.createElement("img");
            img.src = iconUrl;
            if(iconUrl != "")
        	{
            	img.setAttribute('class','icon-closeTab');
        	}
            window.parent.$(img).click(function () {
          //debugger;
                var idImage = $(this).parent()[0].id.replace("li_", "ifr_");
                window.parent.$("#" + idImage).remove();
                
                if(window.parent.$("#" + $(this).parent()[0].id+"Link").length){
                	window.parent.$("#" + $(this).parent()[0].id+"Link").remove();
                if(window.parent.$(".OtherOptionsTabDropdown li").length!=0){
                	window.parent.$(".OtherOptionsTabDropdown li:first-child").click();
                if(window.parent.$(".OtherOptionsTabDropdown li").length==1)
                	window.parent.$("#li_OtherOptionsTab").css("display","none");
                }
                }else{
                	if(window.parent.$(".OtherOptionsTabDropdown li").length!=0){
                	var id =window.parent.$(".OtherOptionsTabDropdown li:first-child").attr("id").replace("Link", "");
                	window.parent.$("#"+id).removeClass("HiddenTab");
                	window.parent.$(".OtherOptionsTabDropdown li:first-child").remove();
                	window.parent.$(".OtherOptionsTabDropdown li:first-child").click();
                	if(window.parent.$(".OtherOptionsTabDropdown li").length==1)
                		window.parent.$("#li_OtherOptionsTab").css("display","none");
                }
                }
                SetTheTabsDesignsOnClose($(this).parent());
            });
            tab.appendChild(img);
        }
    }
    if (id != 'OtherOptionsTab') {
        //tab Buttons
        var tabButton = window.parent.document.createElement("i");
        tabButton.id = "li_" + id + "Button";
        tabButton.title = title;
        tabButton.className = "icon-" + id;
        if (hiddenClass != '' && hiddenClass != undefined) {
        	window.parent.$(tabButton).addClass("HiddenLinks");
        }      
        window.parent.$("#tabButtonContainer").append(tabButton);

        //Related iframe
        var iframe = window.parent.document.createElement("iframe");
        iframe.id = "ifr_" + id;
        iframe.name = "ifr_" + id;
        if (url.indexOf("?") > -1) {
            url += "&time=" + new Date().getTime().toString();
        } else {
            url += "?time=" + new Date().getTime().toString();
        }
        if (url != '') {
            iframe.src = url;
            iframe.height = "100%";
            iframe.className = "rightPanelFrame";
            window.parent.$(".rightPanelFrame").css("display", "none");
            window.parent.$(iframe).css("display", "block");
            window.parent.$("#" + divName).append(iframe);
        }
        window.parent.$(".tab-container").css("display", "block");
        window.parent.$(tab).click(function () {
        	window.parent.$(".rightPanelFrame").css("display", "none");
        	window.parent.$("#ifr_" + this.id.split("_")[1]).css("display", "block");
        	window.parent.$(tab).siblings().removeClass("active");
        	window.parent.$(tab).addClass("active");
        });

        window.parent.$(tabButton).click(function () {
        	window.parent.$("#tabButtonContainer i").each(function () {
                $(this).removeClass("Active");
            });
            $(this).addClass("Active");
            if (hiddenClass != '' && hiddenClass != undefined) {
                $("#" + $(this).attr("id").replace("Button", "Link")).click();
            } else {
                $("#" + $(this).attr("id").replace("Button", "")).click();
            }
            ToggleLeftDetails();
        });

    } else {
    	window.parent.$(".tab-container").css("display", "block");
    	window.parent.$(tab).click(function () {
            if(window.parent.$(".OtherOptionsTabDropdown").is(":visible")) {
            	window.parent.$("#invisibleBlockForclick").hide();
            } else {
            	window.parent.$("#invisibleBlockForclick").show();
            }
            window.parent.$(".OtherOptionsTabDropdown").toggle("blind");
        });
    }
    //JMS QA_Bug 2016-12-29_10-15-56 -- Insert Barcode Tab after Attachments tab
    if (id == 'BarcodeTab' && window.parent.$("#li_AttachementsTab").length > 0) {
    	window.parent.$(tab).insertAfter($("#li_AttachementsTab"));
    } else {
    	if(window.parent.$("#li_OtherOptionsTab").length)
    		window.parent.$("#li_OtherOptionsTab").before(tab);
    	else
    		window.parent.$(".tab-container ul.chrometabs").append(tab);
    }
    if (id != 'OtherOptionsTab') {
    	window.parent.$(tab).siblings().removeClass("active");
    	window.parent.$(tab).addClass("active");
    }
    if (id == "BAMTab") {
    	window.parent.$('#ifr_' + id).load(function () {
            var url = window.parent.document.getElementById("RootUrlHidden").value + "Style/BamOverwrite.css";
            window.parent.$('#ifr_' + id).contents().find("head").append($("<link/>", { rel: "stylesheet", href: url, type: "text/css" }));
        });
    }
}
//LEL
function SetTheTabsDesignsOnClose(tab) {
	//debugger;
    var nextTab = $(tab).next().length > 0 ? $(tab).next() : ($(tab).prev().length > 0 ? $(tab).prev() : null);
    window.parent.$(tab).remove();
    ResizeRightPanelContent();
    window.parent.$(nextTab).click();
}
function drawBarChart(ctx,legend, labels, datas) {
	//debugger;
//	window.aa = labels;
//	alert(labels);
//	var color = ["#006d69","#FAA43A"];
    var data = {
        labels: labels,
        datasets: [
            {
                label: "Correspondences By Status",
                backgroundColor: "rgb(79,129,189)",
                borderColor: "rgba(220,220,220,0.8)",
                hoverBackgroundColor: "rgba(220,220,220,0.75)",
                hoverBorderColor: "rgba(220,220,220,1)",
                data: datas
            }
        ]
    };
    
    if (datas[datas.length-1]!= undefined) {
    var myBarChart1 = new Chart(ctx).Bar(data, {
    	animationSteps: 100,
        tooltipTemplate: "<%= value %>",
        onAnimationComplete: function () {
        	this.showTooltip(this.datasets[0].bars);
        },
        tooltipEvents: [],
        showTooltips: true,
        scaleBeginAtZero : true,
    });
    legendBar(legend, data.labels, myBarChart1);
    
    var length = myBarChart1.datasets[0].bars.length;
    
    for(var i = 0; i<length ; i++)
    	{
    	myBarChart1.datasets[0].bars[i].fillColor = color[i]; //bar 1
    	}
    }
    else {
    	ctx.font = "13px " + Chart.defaults.global.tooltipTitleFontFamily;
        ctx.textAlign = "center";
        ctx.textBaseline = "middle";
        ctx.fillStyle = Chart.defaults.global.scaleFontColor;
        ctx.fillText("No data Available", 50, 10);
    }
}
    
//    myBarChart = new Chart(ctx, {
//        type: 'bar',
//        data: data,
//        responsive: true,
//        maintainAspectRatio: false,
//        isFixedWidth: true,
//        barWidth: 40
//    });
//
//    for (var i = 0; i < myBarChart1.datasets.length; i++) {
//
//    	myBarChart1.datasets[i].backgroundColor = "#" + ((1 << 24) * Math.random() | 0).toString(16); //bar i
//    	myBarChart1.datasets[i].hoverBackgroundColor = "rgba(220,220,220,0.75)";
//        myBarChart1.update();
//
//    }

//    GetMainParentWindow(window).hideLoading();


 /* document.getElementById("myChart").onclick=

		    function (evt) {
		        var activePoints = myChart.getSegmentsAtEvent(evt);
		        var activeLabel = activePoints[0].label;

		        if (activeLabel == "Red") {
		            while (myChart.segments.length > 0) {
		                myChart.removeData()
		            }
		            for (i = 0; i < data2.length; i++) {
		                myChart.addData(data2[i])
		            }
		        }

		    }; */