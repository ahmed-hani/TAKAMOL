/*
 * jQuery ESCI Results
 *
 * http://docs.jquery.com/UI/Button
 *
 * Depends on :
 *	jquery.ui.core.js
 *	jquery.ui.widget.js
 */

    
/*
   results  = [{
       "id":"id_",
       "num":"num_", 
       "fields":{"CHP1":"CHP1_"}, 
       "snippets":{"SNP1":"SNP1_"}}]
*/


(function( $ ) {

$.widget("esci.results", $.extend({
   // default options

   options: {
		//templates for each mode 
		templates : {list: "#resultBodyTmpl", doc: "#docTmpl", clusters: "#clustersTmpl", pivot: "#pivotTmpl"},
		//field name id 
		idField : es.idField || "",
		//hidden fields (comma separated)
		hiddenFields : "",
        //treemap params
        treeMap : (es.treeMap && es.treeMap.facets) ? es.treeMap : {facets: ["NE_PERSON", "NE_ORGANISATION", "NE_LOCATION"]},
        //main query widget
        mainQuery: null,
        //getDoc query widget
        docQuery: null,
        //Access to standard ES templates
        esAccess: null,
        //ViewName : if present, il replaces the table name part in the key of and indexed document
        viewName: null,
		//related widgets
		rw : {query: null, pages: null, modes: null, timeLine: null, resultsHeader: null}
   },
   
   _create: function() {
	 var self = this;
	 var o = self.options;
	 self.selection = [];
	 
	 self.element.addClass("esci esci-results");
	 this.load(o.results);
	 self.element.click(self.procClick.bind(self));
	 
	 var vns = [];
	 if (o.viewName) {
		 var a = o.viewName.split(",");
		 for (var i = 0; i < a.length; i++) {
			 var parts = a[i].split(":");
			 if (parts.length == 2) {
				 vns[parts[0]] = parts[1];
			 }
		 }
	 }
	 self.viewNames = vns;
	 
	 /*
	 self.element.click(function(event) {
		 var target = event.target.tagName == "A" ? $(event.target) : $(event.target).parent("a");
		 var action = $(target).attr("_action");
		 if (action) {
			 if (o[action]) {
				 self._trigger(action, event);
			 } else {
				 self[action](event);
			 }
		 }
	 });
	 */
	 if (es.selArray == null || es.selArray == undefined) {
		 es.selArray = [];
	 }
	 self.element.on("click", "input.cb", function(event) {self.checkItem(event);});
   },

   qry : function() {
	   return this.options.mainQuery || this.$query;
   },
   
   checkAll: function(value) {
	   var self = this;
	   $("input[type=checkbox]", this.element).each(function(ind, elt) {
		   elt.checked = value;
		   var doc = $(elt).parents(".esci-result").data("item.result");
		   self._checkItem(elt, doc);
	   });
   },
   
   uncheckAll: function() {
	   this.checkAll(false);
	   es.selArray = [];
	   $(this.$resultsHeader).resultsHeader("setNbrOfSelectedItems");
   },
   
   checkItem: function(event) {
	   var elt = event.target;
	   if (elt) {
		   var doc = $(elt).parents(".esci-result").data("item.result");
		   this._checkItem(elt, doc);
	   }
   },
   
   _checkItem: function(elt, doc) {
	   this._initRelatedWidgets();
	   var checked = elt.checked;
	   var p = es.selArray.indexOf(doc.id); 
	   if (p == -1 && checked) {
		   es.selArray.push(doc.id);
	   } else if (p > -1 && !checked) {
		   es.selArray.removeAt(p);
	   }
	   $(this.$resultsHeader).resultsHeader("setNbrOfSelectedItems");
   },
   
   getDoc: function(event) {
	   this._initRelatedWidgets();
	   var doc = $(event.target).parents(".esci-result").data("item.result");
	   var qryObject = this.options.docQuery || this.qry();
	   $(qryObject).query("getDoc", event, doc);
   },
   getHlight: function(event) {
	   this._initRelatedWidgets();
	   var doc = $(event.target).parents(".esci-result").data("item.result");
	   var qryObject = this.options.docQuery || this.qry();
	   $(qryObject).query("getHlight", event, doc);
   },
   
   getSimilar: function(event) {
	   this._initRelatedWidgets();
	   var doc = $(event.target).parents(".esci-result").data("item.result");
	   $(this.qry()).query("getSimilar", event, doc);
   },
   
   showRelatedDocs: function(event) {
	   var doc = $(event.target).parents(".esci-result").data("item.result");
	   var parts = (doc.id.indexOf("#0;") > -1) ? doc.id.split("#0;") : doc.id.split("-");  
	   var url = ES_CONTEXT + "/Doc?HideToolBar=&Action=SearchFromRecord&Template=apps/esci/ui/htm/doc-thumbs.htm&DBName=" + parts[0] 
	       + "&TableName=" + parts[1] 
	       + "&Code=" + parts[2] 
	       + "&ContextParams=R.ProfileURI%3D%3BR.ProfileContext%3DPRF&DocToLoad=undefined&Refresh=&CategoryFilter=";
	   $.get(url, function(data) {
		   $("#rel-docs-dlg").html(data);
		   $(".doc-type").each(function(index, elt) {
			   var ext = $(elt).attr("_ext").toLowerCase();
			   var docType = "mime";
			   if ("tiff bmp jpg jpeg gif png svg".indexOf(ext) > -1) {
				   docType = "img";
			   } else if ("docx".indexOf(ext) > -1) {
				   docType = "doc";
			   } else if ("pptx".indexOf(ext) > -1) {
				   docType = "ppt";
			   } else if ("xls pdf txt odt msg mpp zip swf".indexOf(ext) > -1) {
				   docType = ext;
			   }
			   $(elt).css({"background-image": "url('../../../../icons/icon16/docType_" + docType + ".gif')"});
		   });
		   $("#rel-docs-dlg").dialog();
	   });
   },
   
   search: function(event) {
	   this._initRelatedWidgets();
	   var elt = event.target; 
	   var qry = $(elt).parents('div[name]').attr('name') + ':"' + $(elt).text() + '"';
	   $(this.$query).query("setCalcQuery", qry);
	   $(this.$query).query("search", event, qry);
   },
   
  
   
   destroy: function() {
       $.Widget.prototype.destroy.apply(this, arguments); // default destroy
   },
   
   setMode: function(event, mode) {
	   this.options.mode = mode;
   },
   
   load: function(results) {
        
        if (results) {
            var mode = results.params.mode;
            
            if (mode == "list" || mode == "clusters") {
                this._showResults(results);
                this.show();
            }
            else if (mode == "graph") {
                this._showGraph(results.data);
                this.show();
            }
            else if (mode == "treeMap") {
                this._showTreeMap(results, this.options.treeMap.facets);
                this.show();
            }
            else if (mode == "calendar") {
                this._showCalendar(results);
                this.show();
            }
            else if (es.motions[mode]) {
            	this._showMotions(results);
            	this.show();
            }
            //pivot
            else {
                this._showPivot(results);
            }
        }
   },
   
   _showResults: function (results) {
       var self = this;
       var o = self.options;
       var docs = results.docs;
       
       self.element
       .fadeOut("fast", function() {
           var tmplObj = o.templates["list"];
           var idf = es.idField + ":";
           if (docs.length == 1 && results.params.q.substr(0, idf.length) == idf) {
               if(o.templates.doc) {
                    tmplObj = o.templates.doc;
                    $(self.element).removeClass("tiles");
               } 
               self._displayDoc(docs[0], tmplObj);
           }
           else {
               self._displayResult(results, tmplObj);
               if (localStorage["esci.search.view-type"] == "tiles") {
            	   $(self.element).addClass("tiles");
               }
           }
           self._checkTrigger("list", null, results);
           
           // Clustering left menu 
           $( "#tabs" ).tabs().addClass( "ui-tabs-vertical ui-helper-clearfix" );
           $( "#tabs li" ).removeClass( "ui-corner-top" ).addClass( "ui-corner-left" );
           
           $("#tabs a").on("click",function(){
        	      $(".clustersDocs").scrollTop(0);
           });
           $("div.cluster").scrollTop(300);

       })
       .fadeIn("fast", function() {
    	   self.element.find("a[href^=http]").attr("target", "_blank");
       });
       if (self.options.onShow && typeof self.options.onShow == "function") {
           self.options.onShow(results);
       }
       
   },
   
   
   _displayDoc : function(doc, tmplObj) {
	      if (!doc.id) return;
	      if ($.isArray(doc.id)) {
	    	  doc.id = doc.id[0];
	      }
          var uri = doc.id;
          var parts = (uri.indexOf("#0;") > -1) ? uri.split("#0;") : uri.split("-");
          if (parts.length == 3 && this.options.esAccess) {
              this.element.empty();
              
              var dbname = parts[0];
              var tablename = this.viewNames[parts[1]] || parts[1];              
              var code = parts[2];
              
              var url = "../../../../ShowPage?UseFM=yes&Template=Records/frmOneRecord";
              url += "&CSRFId=${se.CSRFId}";
              url += "&DBName=" + dbname;
              url += "&TableName=" + tablename;
              url += "&Code=" + code;
              url += "&Mode=VIEW";
              
              var $iframe = $('<iframe></iframe>')
              .attr("border", "0")
              .attr("style", "margin:0; padding:0; border-width:0; border-style:none; scrolling:none")
              .attr("width", "100%")
              .attr("height", "99%")
              .attr("src", url);
              
              this.element.append($iframe);
          }
          else {
              this.element.html($(tmplObj).tmpl({results:[doc]}));
          }
          this.element.find(".esci-result").data("item.result", doc);
   },
   

	procClick : function(event) {
	    if (event.target.tagName == "INPUT" && event.target.type == "checkbox") {
	        return;
	    }
		var isAction = false;
		var self = this;
		var o = self.options;
		var target = event.target.tagName == "A" ? $(event.target) : $(event.target).parent("a");
		var action = $(target).attr("_action");
		if (action) {
			isAction = true;
			if (o[action]) {
				self._trigger(action, event);
			} else {
				self[action](event);
			}
		} if (event.target.tagName == "A") {
			isAction = true;
		}
        return isAction;
	},
   
   _displayResult: function(results, tmplObj) {
       var o = this.options;
       var docs = results.docs;
       if (results.clusters && $(o.templates.clusters).length > 0) {
           tmplObj = o.templates.clusters;
           docs = results.clusters;
       } 
       this.element.html($(tmplObj).tmpl({results:docs}));
       this.element.find(".esci-result").each(function( index, item ) {
       
           if( ES_ACCESS == "false"){
               var elem = item.getElementsByClassName("es-access")[0];
               $(elem).hide();
           }
           
           var curDoc = null;
           if (docs == results.clusters) {
               var clusterId = $(this).parent(".cluster").attr("_id");
               if (clusterId) {
                   var docId = $(this).attr("_id"); 
                   curDoc = results.clusters[clusterId].docs[docId];
               }
           } else {
               curDoc = docs[index];
           }
           if (curDoc && es.selArray.indexOf(curDoc.id) > -1) {
        	   $("input.cb[type=checkbox]", item).attr("checked", true);
           }
           $(item).mouseenter(function( event ) {
               $(this).addClass("line-active");
               $(this).addClass("ui-state-hover");
           })
           .mouseleave(function( event ) {
               $(this).removeClass("line-active");
               $(this).removeClass("ui-state-hover");
           })
           .addClass("esci-result")
           .data("item.result", curDoc);
       });
   },
   
   doList: function(event, results) {
	   this._initRelatedWidgets();
	   if (results.header.count > 1) {
	       $(this.$timeLine).show();
	       if (this.$pages) {
	           $(this.$pages).show().pages('load', results.pages);
	       }
	   }
	   else {
	       $(this.$pages).hide();
	       $(this.$timeLine).hide();
	   }
   },
   
   _showPivot: function (results) {
	   if (results.params.view == "chart") {
		   this._showLineChart(results);
		   return;
	   }
       var self = this;
       var o = self.options;
       self.element
       .fadeOut("fast", function() {
           $(this).html($(o.templates.pivot).tmpl(results.pivots));
           $(".pivotBody tr:nth-child(2n+2)", this).addClass("ui-widget-content");
   		   $(".pivotBody").click(function(event) {
   			   self._filterOnCell(event);
   		   });	           
   		   self._checkTrigger("pivot", null, results);
       })
       .fadeIn("fast");
   },
   
   doPivot: function(event, results) {
        this._initRelatedWidgets();
		$(this.$pages).hide();
		var vertType = results.pivots.cp.vert.info.type;
		$(".pivotBody tr td:last-child").each(function(i) {
			if (i < results.pivots.pivot.length) {
				var values = results.pivots.pivot[i].values;
				$(this).sparkline(values, {
					type : vertType == "ranges" ? "line" : "bar",
					width : vertType == "ranges" ? 50 : 100,
					height: 12
				});
			}
		});
   },
   
   _filterOnCell: function(event) {
	    var elt = event.target;
	    var col = elt.cellIndex - 1;
		var tr = $(elt).parents("tr");
		var row =  tr.index();
		var data = $(elt).parents(".pivot").data("tmplItem").data;
		
		if (col < 0 || col > (data.cols.length - 1) || row > data.pivot.length) return;
		var vert = {
			realValue : data.cp.vert.nameArray[col],
			visibleValue : data.cp.vert.titles[col],
			gap : data.cp.vert.info.gap,
			field : data.cp.vert.info.name,
			label : data.cp.vert.info.title
		};
		var horz = {
			realValue : data.pivot[row].name,
			visibleValue : data.pivot[row].title,
			gap : data.cp.horz.info.gap,
			field : data.cp.horz.info.name,
			label : data.cp.horz.info.title
		};
		
 	    if (this.options.select) {
		    self._trigger("select", event, [vert, horz]);
	    } else {
		    this.doSelect(event, [vert, horz]);
	    }
   },
   
   doSelect: function(event, filters) {
	   this._initRelatedWidgets();
	   if (this.options.onSelect && typeof this.options.onSelect == "function") {
		   this.options.onSelect(event, filters);
	   }
	   if (!event || !event.ctrlKey) {
		   this.setMode(event, "list");
		   $(this.$modes).modes("refresh");
		   $(this.qry()).query("changeModeValue", {type: "list", title: "List"});
	   }
	   $(this.qry()).query("addFilter", event, filters);
   },

   _showTreeMap: function(results, facets) {
	   var self = this;
	   var retValue = null;
	   
	   var findFacetObject = function(facet) {
		   for (var i = 0; i < results.facets.length; i++) {
			   var facetObject = results.facets[i];
			   if (facetObject && facetObject.field == facet) {
				   retValue = facetObject;
				   break;
			   }
		   }
		   return retValue;
	   };
	   
	   if (!$.isArray(facets)) {
		   facets = facets.replace(/, */g, ",").replace(/,$/, "").split(","); 
	   }
	   
	   var f = [];
	   for (var i = 0; i < facets.length; i++) {
		   var facet = facets[i];
		   var facetObject = findFacetObject(facet);
		   if (facetObject) {
	           var a = [];
	           $(facetObject.items).each(function( index, item ) {
	        	   a.push({name: item.label, size: item.count, item: item, text: item.label + " : " + item.count});
	           });		   
	           f.push({name: facet, label: facetObject.label, children: a});
		   }
	   }
	   var data = {name: "TreeMap", children: f};
	   var w = Math.max(this.element.width() - 100, 300);
	   var h = Math.max((this.element.height()) - 50, 250);
	   this.element.empty();
	   eschart.createTreeMap(this.element.get(0), w, h, {data: data});
	   $(this.$pages).hide();
	   $(".treeMap", this.element).click(function(event) {
		   var data = event.target.__data__;
		   var field = data.parent.name;
		   if (field) {
			   var filter = {
					   field: field,
					   label: data.parent.label,
					   realValue: data.item.value,
					   visibleValue: data.item.label || data.item.value
			   };
			   self.doSelect(event, filter);
		   }
	   });
   },
   
   _showCalendar: function(results) {
       var self = this;
       this.element.empty();
       
       var facet = results.special["ranges." + es.calendar.fieldName];
//       var facet = null;
       
       if (facet == null) {
           for (var i = 0; i < results.facets.length; i++) {
               facet = results.facets[i];
               if (facet.field == es.calendar.fieldName && facet.gap) {
                   break;
               }
           }
       }

	   if (facet) {
		   var max = 0;
		   var fromYear = 9999;
		   var toYear = 1111;
		   for (var i = 0; i < facet.items.length; i++) {
			   var item = facet.items[i];
			   if (item.count > max) {
				   max = item.count;
			   }
			   var year = item.value.substr(0, 4) * 1;
			   fromYear = Math.min(year, fromYear);
			   toYear = Math.max(year, toYear);
		   }		   
		   for (var i = 0; i < facet.items.length; i++) {
			   var item = facet.items[i];
			   item.opacity = Math.ceil(item.count / max * 10) / 10;
		   }
		   eschart.createCalendar(self.element.get(0), fromYear, toYear, {data: facet});
		   

	        $("svg rect[_title]").hover(function(event) {
				var target = event.target;
				var title = $(target).attr("_title");
				if (title) {
					es.tooltipDiv = es.tooltipDiv || $("<div class='dayToolTip' />");
					es.tooltipDiv.css({
						left : (event.pageX) + "px",
						top : (event.pageY + 20) + "px"
					});
					es.tooltipDiv.html(title);
					$("body").append(es.tooltipDiv);
				}
			}, function(event) {
				$(es.tooltipDiv).remove();
			});
		   
		   $("svg.year").click(function(event) {
		    	var target = event.target;
		    	var resPos = $("#results").offset();
		    	var targetPos = $(target).offset();
		    	es.animDiv = es.animDiv || $("<div />"); 
		    	es.animDiv.css({
					position: "absolute",
					"z-index": 1000,
					left: (targetPos.left - resPos.left) + "px",
					top: (targetPos.top - resPos.top - 10) + "px",
					width: target.width.baseVal.value + "px",
					height: target.height.baseVal.value + "px",
					border: "1px solid red",
					"background-color": "white",
					opacity: "0.8"
				})
				.appendTo($("#results"));
		    	es.animDiv.animate({left: 0, top: 0, width: "100%", height: "100%"}, 1000, function() {es.animDiv.hide();});
		    	self.element.children().first().fadeOut(1000);
		    	self._daySelect(es.calendar.fieldName, $(target).attr("id"));
		   });
		   $(self.$pages).hide();
	   }
   },
   
   _daySelect: function(fieldName, value) {
	   var filter = {
			   field: fieldName,
			   label: es.$t("Date"),
			   realValue: value + "T00:00:00Z",
			   visibleValue: value,
			   gap: "+1DAY"
	   };
	   this.doSelect(null, filter);
   },
   
   _showLineChart: function(results) {
	   this.element.empty();
	   var horzField = results.pivots.cp.horz.info.name; 
	   var vertField = results.pivots.cp.vert.info.name; 
	   var w = Math.max(this.element.width() - 240, 300);
	   var h = Math.max((this.element.height()) - 50, 200);
	       eschart.createLineChart(this.element.get(0), w, h, {
				rows : results.pivots.pivot,
				cols : results.pivots.cols,
				horzField : horzField,
				vertField : vertField,
				showLabels: true,
				labelsPos: -180,
				margins: {top: 20, right: 20, bottom: 20, left: 200}
			});
   },
   
   _showGraph:function(data, id) {
	   if (!Modernizr.svg) {
		   alert("This navigator is unable to use SVG graphics");
		   return;
	   }
	   
       var self = this;
       this.element.empty();
       
       var facets = {};
       var graphData = [];

       /*if (data.moreLikeThis && id) {
           data.response = data.moreLikeThis[id];
       }*/
       
       var maxScore = data.response.maxScore;
       var docs = data.response.docs;
       
       var d3nodes = [];
       var d3links = [];
       var nodeHash = {};
       
       // prepare the cluster values if available
       if (data.clusters) {
           var docHash = {};
           for (var i = 0; i < docs.length; i++) {
        	   var doc = docs[i];
        	   var docId = doc[es.idField];
        	   docHash[docId] = doc;
           }
           
           for (var i = 0; i < data.clusters.length; i++) {
        	   var cluster = data.clusters[i];
        	   var label = cluster.labels.join(", ");
        	   for (var j = 0; j < cluster.docs.length; j++) {
        		   var id = cluster.docs[j];
        		   var doc = docHash[id];
        		   var clField = doc["_cluster_"];
        		   if (clField) {
        			   clField.push(label);
        		   } else {
        			   clField = [label];
        		   }
        		   doc["_cluster_"] = clField;
        	   }
           }
    	   
       }
       
       // prepare the dataGraph
       for (var i = 0; i < docs.length; i++) {
           var doc = docs[i];
           
           var title = doc[es.graph.title];
           if (!title) continue;
           
           var id = doc[es.idField];
           var facetValue = doc[es.graph.facet] || "...";
           var score = doc["score"];
           var dim = Math.ceil(score / maxScore * 40);
           if (dim < 12) {
               dim = 12;
           }
           if (title.length > 50) {
               title = title.substr(0, 20) + "...";
           }
           
           var links = [];
           if (facetValue) {
	   			var facetArray = $.isArray(facetValue) ? facetValue : [facetValue];
				for (var k = 0; k < facetArray.length; k++) {
					var oneValue = facetArray[k]; 
					if (!facets[oneValue]) {
						var groupId = oneValue || "unknown";
						var obj = self._createNode(groupId, groupId, null, [], {"$color" : "#0080ff", "$color2" : "#99ccff", "$type" : "esSquare", "$dim" : 15});
						facets[groupId] = obj;
						obj.nodeIndex = graphData.push(obj) -1;
						nodeHash[groupId] = obj.nodeIndex;
					}
					
					var link = {
							"nodeTo" : oneValue,
							"nodeFrom" : id,
							"data" : {
								"$color" : "#557EAA"
						    }
						};
					links.push(link);
				}
				
				var len = graphData.length;
				for (var j = 0; j < len; j++) {
					var nd = graphData[j];
					var ctr = 0;
					if (nd.linkValue) {
						var linkArray = $.isArray(nd.linkValue) ? nd.linkValue : [nd.linkValue];
						for (var k = 0; k < facetArray.length; k++) {
							var oneValue = facetArray[k];
							if ($.inArray(oneValue, linkArray) > -1) {
								ctr++; 
							}
						}
						if (ctr > 1) {
							var link = {
								"nodeTo" : nd.id,
								"nodeFrom" : id,
								"data" : {
									"$color" : "#557EAA"
							    }
							};
							links.push(link);
						}
					}
				}
           }
           var node = this._createNode(id, title, facetValue, links, {"$color" : "#00aa55", "$color2" : "#99ffcc", "$type" : "esCircle", "$dim" : dim, "doc" : doc});
           obj.nodeIndex = graphData.push(node) - 1;
           nodeHash[id] = obj.nodeIndex;
       }
       
       for (var i = 0; i < graphData.length; i++) {
    	   var d = graphData[i];
    	   var type = d.data["$type"] == "esCircle" ? "doc" : "group";
    	   d3nodes.push({id: d.id, title: d.name, type: type, size: d.data["$dim"]});
    	   if (d.adjacencies) {
        	   for (var j = 0; j < d.adjacencies.length; j++) {
        		   var l = d.adjacencies[j];
        		   var from = nodeHash[l.nodeFrom];
        		   var to = nodeHash[l.nodeTo];
        		   d3links.push({source: from, target: to, value: 1});
        	   }
    	   }
       }
       eschart.createForceDirectedChart(this.element[0], this.element.width() - 40, this.element.height() - 40, {nodes: d3nodes, links: d3links});
       
       $("svg", this.element).click(function(event) {
     		var eltData = event.target.__data__;
       		if (eltData) {
         	    var qryObject = self.qry();
           		if (eltData.type == "group") {
           			if (eltData.id != "Other Topics") {
                	    $(qryObject).query("setCalcQuery", event, eltData.title);
                	    $(qryObject).query("search", event, eltData.title);
           			}
           		} else {
           		   $(qryObject).query("getDoc", event, {id: eltData.id});
           		}
       		}
    	   
       });

       self._checkTrigger("graph", null, data);
   },
   
   doGraph: function(event, obj) {
	   this._initRelatedWidgets();
	   $(this.$pages).hide();
   },
       
   _createNode : function(id, title, linkValue, links, data) {
	   var tl = $.isArray(title) ? title.join(", ") : title;
       var node = {
           "adjacencies" : links,
           "data" : data,
           "id" : id,
           "name" : tl.length > 50 ? tl.substr(0, 20) + "..." : tl
       };
       if (linkValue) {
           node["linkValue"] = linkValue;
       }
       return node;
   },
   
   _getRelativeDate: function(gap, value) {
		var d = new Date();
		if (gap == "DAY") {
			d.setDate(d.getDate() + value); 
		} else if (gap == "MONTH") {
			d.setMonth(d.getMonth() + value);
		} else if (gap == "YEAR") {
			d.setFullYear(d.getFullYear() + value);
		}
		return d;
   },
   
   _getQueryStartDate: function(gap, date) {
	   var displayDate = null;
	   if (gap == "DAY") {
		   displayDate = $.datepicker.formatDate("yy-mm-dd", date) + "T00:00:00Z";
		} else if (gap == "MONTH") {
			displayDate = $.datepicker.formatDate("yy-mm", date) + "-01T00:00:00Z";
		} else if (gap == "YEAR") {
			displayDate = $.datepicker.formatDate("yy", date) + "-01-01T00:00:00Z";
		}
	   return displayDate;
   },
   
   _getQueryEndDate: function(gap, date) {
	   var displayDate = null;
	   if (gap == "DAY") {
		   displayDate = $.datepicker.formatDate("yy-mm-dd", date) + "T23:59:59Z";
		} else if (gap == "MONTH") {
			displayDate = $.datepicker.formatDate("yy-mm", date) + "-31T23:59:59Z";
		} else if (gap == "YEAR") {
			displayDate = $.datepicker.formatDate("yy", date) + "-12-31T23:59:59Z";
		}
	   return displayDate;
   },
   
   _getDisplayDate: function(gap, date) {
	   var displayDate = null;
	   if (gap == "DAY") {
		   displayDate = $.datepicker.formatDate("dd/mm/yy", date);
		} else if (gap == "MONTH") {
			displayDate = $.datepicker.formatDate("mm/yy", date);
		} else if (gap == "YEAR") {
			displayDate = $.datepicker.formatDate("yy", date);
		}
	   return displayDate;
   },
   
   _showMotions: function(results) {
	   if (!Modernizr.svg) {
		   alert("This navigator is unable to use SVG graphics");
		   return;
	   }
	   this.element.empty();
	   $(this.$pages).hide();
	   
	   var mode = results.params.mode;
	   var motion = es.motions[mode];
	   
	   // Get data
	   var self = this;

	   var mcData = {};
	   eschart["dataMotions"] = {};
	   mcData["data"] = {};
	   mcData["xlabel"] = es.fields[motion.xaxis].label;
	   mcData["xScale"] = "linear";
	   mcData["ylabel"] = es.fields[motion.yaxis].label;
	   mcData["yScale"] = "linear";
	   mcData["facet"] = motion.facet;
	   mcData["xmin"] = 0;
	   mcData["xmax"] = 0;
	   mcData["ymin"] = 0;
	   mcData["ymax"] = 0;
	   mcData["radiusmax"] = 0;
	   mcData["dates"] = [];
	   mcData["selectedValues"] = {};
	   mcData["nbPeriods"] = Number.parseInt(motion.nbPeriods);
	   
	   //var filters = $query.query("getFilters");

	   var statFields = results.data.stats.stats_fields;
	   if(statFields) {
	       mcData.xmin = (statFields[motion.xaxis]) ? statFields[motion.xaxis].min : 0;
	       mcData.xmax = (statFields[motion.xaxis]) ? statFields[motion.xaxis].max : 0;
	       mcData.ymin = (statFields[motion.yaxis]) ? statFields[motion.yaxis].min : 0;
	       mcData.ymax = (statFields[motion.yaxis]) ? statFields[motion.yaxis].max : 0;
	   }
	   
	   var startDate = null;
	   for(var i = 0 ; i <= mcData.nbPeriods ; i++) {
			   
		   var date = self._getRelativeDate(motion.gap, - mcData.nbPeriods + i);
		   if (i == 0) {
		       startDate = date;
		   }
		   mcData.dates[i] = self._getDisplayDate(motion.gap, date);
				
			   (function(i) {
				   var params = {
					   "wt" : "json",
					   "q" : $query[0].value,
					   "fq" : [],
					   "stats" : "true",
					   "stats.field" : [motion.xaxis,motion.yaxis],
					   "stats.facet" : motion.facet
				   };
				   params.fq.push($query.query("getFilterQuery"));
				   params.fq.push(motion.date + ":[" + self._getQueryStartDate(motion.gap, startDate) + " TO " + self._getQueryEndDate(motion.gap, date) + "]");
				   $.post(ES_CONTEXT + "/rest/collections" + es.core + "/select/", params, function(data) {
				   
						// Prepare Data
						if(data.stats && data.stats.stats_fields) {
							var dateStr = mcData.dates[i];
							mcData.data[dateStr] = {};
							
    						var xaxis = data.stats.stats_fields[motion.xaxis];
    						var yaxis = data.stats.stats_fields[motion.yaxis];
							if(xaxis && yaxis) {
							    mcData.xmax = (xaxis.max > mcData.xmax) ? xaxis.max : mcData.xmax;
								
								var label = xaxis.facets[motion.facet];
								$.each(label, function(key, value) {
									var arrayUser = mcData.data[dateStr][key];
									if(!arrayUser) {
										arrayUser = {};
										mcData.data[dateStr][key] = arrayUser;
									}
									if(!arrayUser["xaxis"])
										arrayUser["xaxis"] = {};
									if(!arrayUser["radius"])
										arrayUser["radius"] = {};
									
									arrayUser["xaxis"] = value.max;
									arrayUser["radius"] = value.count;
									mcData.radiusmax = (value.count > mcData.radiusmax) ? value.count : mcData.radiusmax;
										
								});
								
								mcData.ymax = (yaxis.max > mcData.ymax) ? yaxis.max : mcData.ymax;
								
								var label = yaxis.facets[motion.facet];
								$.each(label, function(key, value) {
									var arrayUser = mcData.data[dateStr][key];
									if(!arrayUser) {
										arrayUser =  {};
										mcData.data[dateStr][key] = arrayUser;
									}
									if(!arrayUser["yaxis"])
										arrayUser["yaxis"] = {};
									arrayUser["yaxis"] = value.max;
								});
							}
							
						}
						if(i == 0)
							eschart.motionChart(self.element[0], 0, mcData);
				   }, "json");
			   })(i);
			   
		   }
	   
   }
   
 }, es.baseClass));
// }, $.esci.base.prototype));
}( jQuery ) );
