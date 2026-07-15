/*
 * Depends on :
 *	jquery.ui.core.js
 *	jquery.ui.widget.js
 *  jquery.ui.autocomplete.js
 */

(function( $ ) {
            jQuery.ajaxSettings.traditional = true;
            jQuery.ajaxSettings.contentType = "application/x-www-form-urlencoded; charset=UTF-8";
            try {
                //google.load("language", "1");
                //es.google = true;
            	es.google = false;
            }
            catch(e) {
            	es.google = false;
            }

			$.widget("esci.query", $.extend({
			// default options
     	    options: {
			    //facet list; example : ["fields.ID_SRC_facet", "fields.TYPOLOGIE_facet", "ranges.DTCRE"],
				facets : es.facets.used || [],
				//SOLR root name; example : "core-ar"
				core: es.core || "",
				//Field list in VISUALISATION mode; example : "id,TIT_ART,STITCHAPO_ART,TEXTE_ART,ID_CLEREP,ID_SRC,NATURE_ART,NM_AUT,DTCRE""
				docFields : es.docFields || "",
				//Field list in LIST mode; example : "score,id,TIT_ART"
				flFields : es.params.fl || "",

				//Field list to highLite; example : "TIT_ART,STITCHAPO_ART,TEXTE_ART"
                hlFields  : es.hlFields || "",
                //Languages; example : ["en, "fr"]
                languages : es.languages || [],
                //maximum rows per page
                rows : $("#esci-rows").val() || es.params.rows || 20,
                //more like this params
                mlt : es.mlt || {},
                //calendar params
                calendar : es.calendar || {},
                //sort fields
                sortFields : (es.sort ? es.sort.defaultFields : ""),
                //
                procs : es.procs || {},
                //multi-selection
                multi: false,
                //use history features
                useHistory: true,
                //related widgets
                rw : {filters: null, results: null, resultsHeader: null, document: null, facets: null, relatedSearches: null, modes:null, queryHistory:null, pages: null, trends: null, pivot: null}
	 	    },

			_create: function() {
			    var self = this;
			    var o = self.options;
			    //field, type, value
                self.filters = [];
                self.staticFilters = {};
                self.historic = [];
                self.rows = o.rows;
                self.params = null;
                self.calcQuery = "";

				self.element
				.addClass("esci esci-query")

				//catch enter key event
				.bind( "keyup.query", function( event ) {
				    var keyCode = $.ui.keyCode;
				    switch( event.keyCode ) {
				        case keyCode.ENTER:
				        	self.calcQuery = "";
    					    self.element.autocomplete('close');
							$query.query("search", null, null, true);
    					    self.element.data("inlate", true);
    					    break;
				    }
    			})

    			//add catch enter key event
				.autocomplete( {
				    source : function( request, response ) {
				    	self.element.data("inlate", false);
				    	var prefix = self.element.val();
				    	var params = {"wt": "json", "suggest.q": self.element.val()};
				        $.ajax({
				            url : ES_CONTEXT + "/rest/collections" + o.core + "/suggest/",
                            dataType: "json",
    	                    data: params,
    	                    type: "POST",

    	                    success: function( data ) {
    	                        if (data) {
    	                            var suggestions = data.suggest["default"][prefix].suggestions;
                                    var terms = [];
                                    for (var i=0; i < suggestions.length; i++) {
                                        var term = suggestions[i].term;
                                        terms.push({label: term, value: term});
                                    }
                                    if (!self.element.data("inlate")) {
                                       response(terms);
                                    }
    	                        }
    	                    }


    	                });
	                },
	                select : function(event, ui) {
                        self.element
                                .val(ui.item.value);
                        self.calcQuery = "";
                        var keyCode = $.ui.keyCode;
                        if (event.keyCode != keyCode.ENTER) {
                            self.search(event);
                        }
                    }
				});

				if (o.useHistory) {
					$.history.init(function(hash) {
	                    self.restore(hash);
	                });
				}

    		},

    		restore : function(hash) {
    		    var self = this;

                var context = this.context || "search";

                var params = self._getRestoreParams(hash);

                var query = params.oq;
                if (query) {
                    params.q = query;
                    self.element.val(query);
                    self._search(null, params, context);
                }

            },


            _getRestoreParams : function(hash) {
                var params = this._buildParams();
                var str = decodeURI(hash);
                var pairs = str.split('|');
                var idx = null;
                for ( var i = 0; i < pairs.length; i++) {
                    var p = pairs[i].split('=');
                    idx = p[0];

//                    params[idx] = p[1];
                    params[idx] = p.getRange(1).join("=");
                }
                this.rows = params.rows;

                var pivot = es.pivots[params.mode];
                if (!pivot && params.mode == "pivot") {
                	pivot = {
                		type: "pivot",
                		title: params.pt,
                		fields: params.pf,
                		isPivot: true,
                		view: params.view
                	};
                }

                this.mode = pivot || {type:params.mode};

                var pivotParams = [];
                var fctParams = {};

                var facets = this._getFacets();
                $(facets).each(function(index, facet) {
                    if (facet.type == "fields") {
                        pivotParams.push(facet.name);
                    } else if (facet.type == "queries" || facet.type == "querySets") {
                        pivotParams.push("{queries}");
                    } else {
                        pivotParams.push("{" + facet.type + "}");
                    }
                });

                if (params.mode != "trends" && pivotParams.length > 0) {
                    params["facet.pivot"] = pivotParams.join(",");
                    //$.extend(params, es.pivots["_params"]);
                }

                $(facets).each(function(index, fct) {
                    // get facets from family id
                    var obj = es.facets[fct.type];

                    // get params id for facet family
                    var paramName = obj["_param"];
                    var paramArray = fctParams[paramName] || [];

                    if (fct.type != "querySets") {
                        paramArray.push(fct.name);
                    }
                    fctParams[paramName] = paramArray;

                    var fieldObj = obj[fct.name];
                    if (fieldObj) {
                    	if (fieldObj.mode && fieldObj.mode == "path") {
                    		fctParams["f." + fct.name + ".facet.limit"] = "-1";
                    	}
                        if (fieldObj.queries) {
                            // paramArray = [];
                            for ( var j = 0; j < fieldObj.queries.length; j++) {
                                paramArray.push(fieldObj.queries[j].q);
                            }
                            fctParams[paramName] = paramArray;
                        }
                        for (att in fieldObj) {
                            if (att.substr(0, 6) == "facet.") {
                                fctParams["f." + fct.name + "." + att] = fieldObj[att];
                            }
                        }
                    }
                });

                $.extend(params, fctParams);

                if (params.mode == "clusters" || params.mode == "graph") {
                	$.extend(params, es.clusters);
                }

                if (params.mode == "calendar" && es.calendar && es.calendar.fieldName) {
                	if (params["facet.range"]) {
                		params["facet.range"].push(es.calendar.fieldName);
                	}
                	var prefix = "f." + es.calendar.fieldName + ".facet.";
                	params[prefix + "range.start"] = es.calendar.firstDate || "NOW/YEAR-10YEAR";
                	params[prefix + "range.end"] = es.calendar.lastDate || "NOW/YEAR+1YEAR";
                	params[prefix + "range.gap"] = "+1DAY";
                	params[prefix + "limit"] = 0;
                }

                return params;
            },

            _dumpParams : function(params) {
                var encoded = "";
                encoded += "oq=" + (params.oq  || params.q);
                encoded += "|start=" + params.start;
                encoded += "|mode="  + params.mode;
                encoded += "|view="  + (params.view || "normal");
                encoded += "|rows="  + (params.rows || this.options.rows);
                if (params.mode == "trends") {
                	encoded += "|trends=true|trends.gap=" + params["trends.gap"]
                			+ "|trends.nbr=" + params["trends.nbr"]
        					+ "|trends.minus=" + params["trends.minus"]
                			+ "|trends.fl=" + params["trends.fl"];
                }
                if (params.mode == "pivot") {
                	encoded += "|pf=" + (params.pivotFields || params.pf) + "|pt=" + (params.pivotTitle || params.pt);
                }
                return encoded;
            },

			setCalcQuery: function(qry) {
				this.calcQuery = qry;
			},

			changeModeValue: function(mode) {
				this.mode = mode;
                var params = this.getLatestParams();
                params.start = 0;
                params.mode = mode.type;
			},

			setMode : function(event, mode, query) {
                this.mode = mode;
                var params = this.getLatestParams();
                if (query) {
                	params.q = params.oq = query;
                }
                params.start = 0;
                params.mode = mode.type;
                params.view = mode.view || "normal";
                this.context = "changeMode";
                if (mode && mode.type == "trends") {
                	$.extend(params, this.getTrendsParams());
                }
                if (mode.type == "pivot") {
                	params.pivotFields = mode.fields;
                	params.pivotTitle = mode.title;
                }

                if (this.options.useHistory) {
                    $.history.load(this._dumpParams(params));
                } else {
                	var hash = "q=" + params.q + "|oq=" + params.oq + "|mode=" + params.mode + "|view=" + (params.view || "normal");
                	if (params.mode == "trends") {
                		hash += "|trends=true|trends.gap=" + params["trends.gap"]
            			+ "|trends.nbr=" + params["trends.nbr"]
            			+ "|trends.fl=" + params["trends.fl"];
                       	params = this._getRestoreParams(hash);
                       	this.searchForTrends();
                	} else {
                       	params = this._getRestoreParams(hash);
                        this._search(event, params, "search");
                	}
                }
            },

            setSortFields : function(sf) {
            	this.options.sortFields = sf;
            	this.search(null, null, true, null);
            },

            setMulti : function(event, value) {
            	this.options.multi = value;
            },

            getMulti : function(event) {
            	return this.options.multi;
            },

            setRows : function(event, rows) {
                var params = this.getLatestParams();
                params.start = 0;
                if (params.rows != rows) {
                	params.rows = parseInt(rows);
                	this.rows = params.rows;
                	if (params.q) {
                    	this._search(event, params, "changeRows");
                	}
                }
            },


			_getPivotFacets: function() {
			      var facets = [];
                  if (this.mode) {
	                  var fcts = this.mode.fields;
	                  if (fcts) {
	                      facets = fcts.split(',');
	                  }
                  }
                  return facets;
			},


			_getFacets: function() {
                var facets = this._getPivotFacets();
                if (facets.length ==0) {
                    facets = this.options.facets;
                }
			    var fcts =[];
			    $(facets).each(function (index, facet) {
			        var fctAtts = facet.split(".");
			        var typeArg = fctAtts[0];
			        var nameArg = fctAtts[1];
			        if(typeArg == 'dynTree') {
			        	typeArg = "fields";
			        	if(nameArg.split(",").length > 1)
			        		nameArg = nameArg.split(",")[0];
			        }
			        fcts.push({type: typeArg, name: nameArg});
			    });
			    return fcts;
			},

 			setFilters : function(filters) {
 				this.filters = filters;
 			},

			/**
			 * Add a filter or an array of filters using the following structure for each filter
			 * {realValue, visibleValue, gap, field, label}
			 */
			addFilter : function(event, filter, addOnly) {
				var argFilter = filter;

				if(!addOnly && addOnly != null) {
					this.filters = [];
				}

				var filters = this.filters;
				if (!$.isArray(filter)) {
					filter = [filter];
				}
				var sf = argFilter.type && argFilter.type == "static";

				if (this.options.multi || sf) {
					var done = false;
					for (var i = 0; i < filters.length; i++) {
						var curFilter = filters[i];
						if (curFilter.field == filter[0].field) {
							if (sf) {
								curFilter.criteria = argFilter.criteria;
								curFilter.visibleValue = argFilter.visibleValue;
							} else {
								if (!curFilter.realValues) {
									curFilter.realValues = [curFilter.realValue];
									curFilter.visibleValues = [curFilter.visibleValue];
								}
								curFilter.realValues.push(filter[0].realValue);
								curFilter.visibleValues.push(filter[0].visibleValue);
								if (!curFilter.oper) {
									curFilter.oper = " || ";
								}
							}
							done = true;
						}
					}
					if (!done) {
						this.filters = filters.concat(filter);
					}
					if (this.$filters) this.$filters.filters("refresh", this.filters);
				} else {
					this.filters = filters.concat(filter);

					var params = this.getLatestParams();
					params.fq  = this._getFilterQuery();
					params.start  = 0;

					if (params.q != this.element.val()) {
						params.q = params.oq = this.element.val();
					}
					if (!addOnly) {
						this._search(event, params, "addFilter");
					}
				}
				if (this.options.onAddFilter && typeof this.options.onAddFilter == "function") {
					this.options.onAddFilter(event, filter);
				}
			},

			setFilterOperator : function(index, oper) {
				this.filters[index].oper = oper;
			},

			setFilterNegated : function(index, negated) {
				this.filters[index].negated = negated;
			},

			removeFilter : function(event, index) {
				var filter = this.filters[index];
				if (filter.type && filter.type == "static") {
					this.staticFilters[filter.id] = null;
					if (this.$staticFilters) this.$staticFilters.staticFilters("resetFilter", filter.id);
				}
		        this.filters.splice(index,1);
		        var params = this.getLatestParams();
                params.fq  = this._getFilterQuery();
		        params.start  = 0;
		        this._search(event, params, "removeFilter");
				if (this.options.onRemoveFilter && typeof this.options.onRemoveFilter == "function") {
					this.options.onRemoveFilter(event, filter);
				}
            },

            getFilterQuery : function() {
            	return this._getFilterQuery();
            },

            getFilters : function() {
            	return this.filters;
            },

            setFilters : function(filters) {
            	this.filters = filters;
            },

            clearFilters : function() {
            	for (var i = 0; i < this.filters.length; i++) {
            		var filter = this.filters[i];
            		if (filter.type && filter.type == "static") {
    					this.staticFilters[filter.id] = null;
    					if (this.$staticFilters) this.$staticFilters.staticFilters("resetFilter", filter.id);
            		}
            	}
            	this.filters = [];
		        var params = this.getLatestParams();
                params.fq  = this._getFilterQuery();
		        params.start  = 0;
		        this._search(null, params, "removeFilter");
            },

            setStaticFilter : function(event, filter) {
                this.initStaticFilter(event, filter);
                this.addFilter(event, filter);
                var params = this.getLatestParams();
                params.fq  = this._getFilterQuery();
                params.start  = 0;
                this._search(event, params ,"search");
            },

            resetStaticFilter : function(event, filter) {
                var id = filter.id;
                if (id) {
                    this.staticFilters[id] = null;
                    var params = this.getLatestParams();
                    params.fq  = this._getFilterQuery();
                    params.start  = 0;
                    this._search(event, params, "search");
                }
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
        	   var displayDate;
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
        	   var displayDate;
        	   if (gap == "DAY") {
        		   displayDate = $.datepicker.formatDate("yy-mm-dd", date) + "T23:59:59Z";
        		} else if (gap == "MONTH") {
        			displayDate = $.datepicker.formatDate("yy-mm", date) + "-31T23:59:59Z";
        		} else if (gap == "YEAR") {
        			displayDate = $.datepicker.formatDate("yy", date) + "-12-31T23:59:59Z";
        		}
        	   return displayDate;
           },

            getMotionsParams : function(mode) {
            	var motion = es.motions[mode];
            	var query = this.element.val() || "*:*";
            	var params = {
         			   "wt" : "json",
         			   "q" : query,
         			   "fq" : [],
         			   "stats" : "true",
         			   "stats.field" : [motion.xaxis,motion.yaxis],
         			   "stats.facet" : motion.facet,
         			   "mode" : mode
         	   };
            	params.fq.push(motion.date + ":[" + this._getQueryStartDate(motion.gap, this._getRelativeDate(motion.gap, -Number.parseInt(motion.nbPeriods))) + " TO " + this._getQueryEndDate(motion.gap, this._getRelativeDate(motion.gap, 0)) + "]");
            	return params
            },

            getTrendsParams : function(gap, nbr, minus, fields) {
            	var query = this.element.val() || "*:*";
            	var fl = fields || es.trends.availFields;
            	if (!fl || ! es.trends.dateField) return;
            	fl = fl.split(/[,\s]/).filter(Boolean).join(",");

            	var params = {
            			q : query,
            			oq : query,
            			trends : true,
            			view : "normal",
            			start : 0,
            			facet: true,
            			mode : "trends",
            			rows : es.params.rows || 20,
            			"trends.gap" : gap || es.trends.gap || "DAY",
            			"trends.nbr" : nbr || es.trends.nbrOfPerdiods || 6,
            			"trends.minus" : minus == undefined ? es.trends.minus || 0 : minus,
            			"trends.fl" : fl,
            			"trends.df" : es.trends.dateField,
            			wt : "json"
            	};
            	return params;
            },

            searchForTrends : function(gap, nbr, minus, fields) {
            	var params = this.getTrendsParams(gap, nbr, minus, fields);
                if (this.options.useHistory) {
                    $.history.load(this._dumpParams(params));
                } else {
                	this._search(null, params, "getTrends");
                }
            },

            initStaticFilter : function(event, filter) {
                var id = filter.id;
                if (id) {
                    this.staticFilters[id] = filter;
                }
            },

			gotoPage : function(event, pageIndex) {
                var params = this.getLatestParams();
                params.start = (pageIndex - 1) * this.rows;

                this.context = "changePage";
                if (this.options.useHistory) {
                    $.history.load(this._dumpParams(params));
                }
            },

            search : function(event, query, force, mode) {
            	if (mode) {
            		if (typeof mode == "string") {
            			mode = {type: mode, view: "normal"};
            		}
            	}
                var params = this.getLatestParams();
                if (query) {
                    this.element.val(query);
                } else {
                	query = this.element.val();
                }

                var oldOQ = params.oq;

                params.oq = this.element.val();
                params.start =  0;
                params.sort = this._getSortFields();

                if (oldOQ != params.oq && !force) {
                	if (this.$queryHistory) {
                    	this.$queryHistory.queryHistory('add', oldOQ);
                    }
                    this.context = "search";
                    if (this.options.useHistory) {
                    	$.history.load(this._dumpParams(params));
                    } else {
                    	params.fq  = this._getFilterQuery();
                    	params.q = params.oq;
                    	this._search(event, params, "search");
                    }
                } else if (force) {
                	params = this._getRestoreParams();
                	params.q = params.oq = query;
                	params.fq  = this._getFilterQuery();
                	if (mode) {
                		this.setMode(event, mode, query);
                	} else {
                    	this._search(event, params, "search");
                	}
                }

            },

            listExport: function(action) {
                var params = this.getLatestParams();
                var query = this.element.val();
                params.start =  0;
                
                if (es.selArray.length == 0) {
                    params.rows = es.exportParams ? (es.exportParams.rows || 100) : 100;
                    params.fq  = this._getFilterQuery();
                    params.q = query;
                } else {
                    params.rows = es.selArray.length;
                    params.fq = "";
                    params.q = "cs_uid:(" + es.selArray.join(" OR ") + ")";
                }
            	var fields = params.fl.split(",");
            	var p = fields.indexOf("_cluster_");
            	fields.splice(p, 1);
            	p = fields.indexOf("cs_docsnbr_i");
            	fields.splice(p, 1);
            	var fl = fields.join(",");
            	
                form = $("<form id='export-form' target='_blank' method='POST'>");
                form.attr("action", ES_CONTEXT + "/rest/collections" + es.core + "/select");
                form.css({display: "none"});
                $("body").append(form);
                
                $("<input name='q'>").appendTo(form).val(params.q);
                if (params.fq) {
                    $("<input name='fq'>").appendTo(form).val(params.fq);
                }
                $("<input name='rows'>").appendTo(form).val(params.rows);
                $("<input name='fl'>").appendTo(form).val(fl);
                $("<input name='wt'>").appendTo(form).val(action.wt);
                if (action.extra) {
                    var items = action.extra.substr(1).split("=");
                    if (items.length == 2) {
                        $("<input name='" + items[0] + "'>").appendTo(form).val(items[1]);
                    }
                }
                form.submit();
                $(form).remove();
            },

            getQuery: function() {
            	return this.element.val();
            },

			getDoc :function(event, doc) {
			    var self = this;
			    var o = self.options;

			    var params = self._getBasicParams();
			    //search with id
                if (doc.id) {
                    params.q = 'cs_uid:"' + doc.id + '"';
                    params.facet = "false";
                    params.fl = o.docFields + ",cs_uid,cs_docsnbr_i";
                    params.hl = "off";
                }
			    self._search(event, params, "getDoc", doc.id, false);
			},

			getHlight :function(event, doc) {
                var csuid = doc.id;
                var langOut = doc.lang || "XX";
                var q = $("#q").val();
                var params = {
                    "csuid": csuid,
                    "query": q,
                    "hlFields": es.hlFields,
                    "addFields": es.docFields,
                    "lang":langOut,
                    "tokenize":true
                    };
                var coreName = es.core;
                var  url = ES_CONTEXT + "/rest/esci" + coreName + "/hlight";

                 $.post(url, params, function(data) {
                    var hlight ={};
                    if (data['hlds']) {
                        $.each( data['hlds'], function( key, value ) {
                            $.each(es.fields, function(keyF,valueF){
                                if(key == keyF) key = valueF.label;
                            });
                            hlight[key] = value;
                        });                     
                    }
                    var flds ={};  
                    $.each( data['flds'], function( key, value ) {
                        $.each(es.fields, function(keyF,valueF){
                            if(key == keyF) key = valueF.label;
                        });
                        flds[key] = value;
                    });    
                    $('#hl-body').html($('#hlghtTmpl').tmpl({hlights:hlight,addFields:flds}));
                    $("#win-hl").dialog({height: 600,width: 900,position: "center",show:{ effect: 'drop', direction: "up" },modal: true,draggable: true});		
                    initHlghtPopup();	
                }, "json");

			},
			
			getSimilar :function(event, doc) {
                var self = this;
                var o = self.options;

                var params = self._getBasicParams();
                //search with id
                if (doc.id) {
                    params.q = 'cs_uid:"' + doc.id + '"';
                    params.facet = "false";
                    params.hl = "on";
                    params["hl.fl"] = o.hlFields;
                    self.id = doc.id;
                }
                $.extend(params, o.mlt);
                self.mode.type = "list";
                $("#modes").modes("select", "list");
                self._search(event, params,  "getSimilar", doc.id);
            },


			_setRelatedSearches :  function (query) {
				/*
			    var self = this;
                var o = self.options;

			    var params = {"wt": "json", "start": 0, "fl": o.qrField, rows: 20};
			    params.q = query.split(" ").join(" || ");
	            $.ajax({
	                url : "../../" + o.qrCore + "/select/",
	                dataType: "json",
	                data: params,

	                success: function( data ) {
	                   self._processRelatedSearch(data, query);
	                }
	            });
	            */
            },

            _processRelatedSearch:  function (data, query) {
                var self = this;
                var rs = [];
                $.each(data.response.docs, function(index, item) {
                	var qr = $.isArray(item.QL_QUERY) ? item.QL_QUERY.join("") : item.QL_QUERY;
                	if (qr != query) {
                    	rs.push({label: qr, value: qr});
                	}
                });
                self.relatedSearches = rs;
            },

            getLatestParams : function() {
                var params;
                var hs = this.historic.length;
                if (hs>0) {
                    params = this.historic[this.historic.length - 1];
                }
                else {
                    params = this._buildParams();
                }
                return params;
            },

      _preparePivotParams : function(params) {
          var pivot = params.mode == "pivot" ? this.mode : es.pivots[params.mode];
          if (!pivot) return null;

          var facets = pivot.fields.split(",");

          function recursiveFct(curIndex, insObj) {
              var item = facets[curIndex];
              var parts = item.split(".");
              var type = parts[0];
              var name = parts[1];
              if (type == "fields") {
                  insObj[name] = {};
                  var facetObj = insObj[name];
                  facetObj["type"] = "terms";
                  facetObj["field"] = name;
                  facetObj["limit"] = es.pivots._params["facet.limit"] * 1;
                  if (curIndex < facets.length - 1) {
                      facetObj["facet"] = {};
                      recursiveFct(curIndex + 1, facetObj["facet"]);
                  }
              } else if (type == "ranges") {
                  insObj[name] = {};
                  var facetObj = insObj[name];
                  var esFacet = es.facets.ranges[name];
                  facetObj["type"] = "range";
                  facetObj["field"] = name;
                  facetObj["start"] = esFacet["facet.range.start"];
                  facetObj["end"] = esFacet["facet.range.end"];
                  facetObj["gap"] = esFacet["facet.range.gap"];
                  facetObj["limit"] = es.pivots._params["facet.limit"] * 1;
                  if (curIndex < facets.length - 1) {
                      facetObj["facet"] = {};
                      recursiveFct(curIndex + 1, facetObj["facet"]);
                  }
              } else {
                  var facetObj = insObj;
                  var esFacet = es.facets.querySets[name];

                  for (var i = 0; i < esFacet.queries.length; i++) {
                      var query = esFacet.queries[i];
                      var nt = "_query_" + query.title;
                      facetObj[nt] = {
                          type: "query",
                          q : query.q
                      }
                      if (curIndex < facets.length - 1) {
                          facetObj[nt]["facet"] = {};
                          recursiveFct(curIndex + 1, facetObj[nt]["facet"]);
                      }
                  }
              }
          }

          var jsonFacet = {};
          recursiveFct(0, jsonFacet);

          return jsonFacet;
      },

			//you  have to prepare params before
			_search :  function (event, params, trigger, id, saveParams) {
			    var self = this;
                var o = self.options;
                if (self.context == "changePage") {
                    params.facet = "false";
                }
                var type = this.mode == null ? "list" : this.mode.type;
                var mode = params.mode || type  || "list";
                if (mode == "trends") {
                	var fq = params.fq;
                	params = self.getTrendsParams(params["trends.gap"], params["trends.nbr"], params["trends.minus"], params["trends.fl"]);
                	params.fq = fq;
                	trigger = "getTrends";
                }

                if(mode == "graph" || mode == "list" || mode == "clusters" || mode == "calendar" || mode == "treeMap" || mode == "trends") {
                	if (mode != "trends") {
	                    if (params.fl.indexOf(es.graph.facet) == -1) {
	                        params.fl += "," + es.graph.facet;
	                    }
	                    delete params["facet.pivot"];
	                    delete params["facet.pivot.mincount"];
                	}
                } else if(es.motions[mode]) {
                   var fq = params.fq;
                	params = self.getMotionsParams(mode);
                	if(fq)
                		params.fq.push(fq);

                } else {
                    $.extend(params, es.pivots["_params"]);
                    if (params.view == "chart") {
                        params["facet.limit"] = 5;
                    }
                }
                if (START_DATE && START_DATE != "${lsd}") {
                    params.lsd = START_DATE;
                }
                if (END_DATE && END_DATE != "${led}") {
                    params.led = END_DATE;
                }
                delete params["undefined"];
                var servlet = (mode == "clusters" || mode == "graph") ? "/clustering/" : "/select/";
                var api = "/rest/collections";


                var jsonFacet = self._preparePivotParams(params);
                if (jsonFacet) {
                    console.log(jsonFacet);
                    var jfString = JSON.stringify(jsonFacet);
                    console.log(jfString);
                    params["facet-pivot"] = params["facet.pivot"];
                    if (es.pivots[params.mode]) {
                        params["pf"] = es.pivots[params.mode].fields;
                    }
                    delete params["facet.pivot"];
                    params["json.facet"] = jfString;
                }


                $.post(ES_CONTEXT + api + o.core + servlet, params, function(data) {
                	var result = null;
                    self.rows = params.rows;
                    result = self._processData(data, id, mode);
                    if (self.options.onProcRes && typeof self.options.onProcRes == "function") {
                        self.options.onProcRes(event, result);
                    }
                    if(!params.mode) {
                        params.mode = "list";
                    }
                    result.params = params;
                    self._checkTrigger(trigger, event, result);
                    if (self.context == "changePage") {
                        params.facet = "true";
                        self.context = undefined;
                    }                    
                    if (saveParams != false) {
                    	self.historic.push(params);
                    }
    				if (self.options.onSearch && typeof self.options.onSearch == "function") {
    					self.options.onSearch(event, result);
    				}
                }, "json");
			},

			//Triggers
			callActions: function(event, result, actions) {
				var self = this;
				self._initRelatedWidgets();
				if (result.pivots) {
					var i = actions.indexOf("results");
					if (i > -1) {
						actions[i] = "pivot";
					}
				}
				var forTrends = result.params.trends;
				if (forTrends || result.pivots) {
					if (self.$results) self.$results.results("hide");
					if (self.$pages) self.$pages.pages("hide");
				}
				if (self.$trends) self.$trends.trends("hide");
				if (self.$pivot) self.$pivot.pivot("hide");
				$(actions).each(function(index, action) {
					if (action == "document" && self.$document) 					self.$document.document('load', result);
					if (action == "resultsHeader" && self.$resultsHeader) 			self.$resultsHeader.resultsHeader('load', result);
					if (action == "results" && self.$results && !forTrends) 		self.$results.results('load', result);
					if (action == "facets" && self.$facets) 						self.$facets.facets('load', result.facets);
					if (action == "trends" && self.$trends && forTrends) 			
					    self.$trends.trends('load', result);
					if (action == "pivot" && self.$pivot) 							self.$pivot.pivot('load', result);
					if (action == "relatedSearches" && self.$relatedSearches) 		self.$relatedSearches.relatedSearches('load', result.relatedSearches);
					if (action == "modes" && self.$modes) 							self.$modes.modes('select', result.params.mode);
					if (action == "filters" && self.$filters) 						self.$filters.filters('refresh', self.filters);
				});
			},

			doSearch: function(event, result) {
				var actions = ["resultsHeader", "facets", "relatedSearches", "modes", "results"];
				this.callActions(event, result, actions);
			},

			doChangeMode: function(event, result) {
				var actions = ["resultsHeader", "facets", "relatedSearches", "modes", "results"];
				this.callActions(event, result, actions);
            },

			doChangePage: function(event, result) {
				this.callActions(event, result, ["resultsHeader", "results"]);
			},

			doChangeRows: function(event, result) {
				this.callActions(event, result, ["results"]);
            },

			doAddFilter: function(event, result) {
				this.callActions(event, result, ["resultsHeader", "results", "facets", "filters"]);
            },

            doRemoveFilter: function(event, result) {
				this.callActions(event, result, ["resultsHeader", "results", "facets", "filters"]);
            },

            doGetDoc: function(event, result) {
				this.callActions(event, result, ["document"]);
//                $(this.$resultsHeader).hide();
            },

            doGetSimilar: function(event, result) {
				this.callActions(event, result, ["results", "facets", "filters"]);
                $(this.$resultsHeader).resultsHeader('load', result).show();
            },

            doGetTrends: function(event, result) {
            	this.callActions(event, result, ["resultsHeader", "facets", "trends", "filters"]);
            },
            //Fin Triggers


			_buildParams : function() {
                var self = this;
                var o = self.options;

                var params = this._getBasicParams();

                params.fq = self._getFilterQuery();
                params.hl = "on";
                params["hl.fl"] = o.hlFields;
                params.sort = self._getSortFields();

                params.mode = "list";
                return params;
            },

            _getSortFields : function() {
            	var sortFlds = "";
                if (this.options.sortFields) {
                	var a = [];
                	var sfs = this.options.sortFields.collapseSpaces().split(",");
                	$(sfs).each(function(index, item) {
                		item = item.trim();
                		if (item) {
                    		var parts = item.split(" ");
                    		var fn = parts[0];
                    		var type = "asc";
                    		if (parts.length == 2) {
                    			type = parts[1];
                    			if (type != "asc" && type != "desc") {
                    				type = "asc";
                    			}
                    		}
                    		a.push(fn + " " + type);
                		}
                	});
                	sortFlds = a.join(",");
                }
                return sortFlds;
            },

			_getFilterQuery : function() {
				var self = this;
			    var filterQuery = "";

                    var fq = [];
                    var filters = [].concat(this.filters);
                    for (id in this.staticFilters) {
                        var filter = this.staticFilters[id];
                        if (filter) {
                            filters.push(filter);
                        }
                    }

                    //process filter => set param fq
                    $.each(filters, function(index, filter) {
                        var field = filter.field;
                        var val = filter.oper && filter.realValues ?  filter.realValues.join('"' + filter.oper + '"') : filter.realValue;
                        var gap = filter.gap;

                        var criteria = filter.criteria;
                        if (!criteria && gap) {
                            if (val.length == 20) {
                                criteria = "[" + val + " TO " + val + gap + "]";
                            } else {
                                criteria = "[" + val + " TO " + (Number(val) + Number(gap)) + "]";
                            }
                        }
                        if (!criteria && val) {
                            criteria = field == "querySets" ? val : "(\"" + val + "\")";
                        }

                        var notString = filter.negated ? " NOT " : " ";
                        if (criteria) {
                        	if (field == "querySets") {
                        		fq.push(notString + "(" + criteria + ")");
                        	} else {
                                fq.push(notString + "(" + field + ':' + criteria + ")");
                        	}
                        }
                    });
                    if (fq.length > 0) {
                    	filterQuery = fq.join(" && ");
                    }
				return $.trim(filterQuery);
			},


			_getBasicParams : function() {
			    var self = this;
                var o = self.options;

			    var params = {
			            "wt": "json",
			            "start": 0,
			            "rows": self.rows,
			            "fl": o.flFields + ",cs_docsnbr_i",
			            "facet": "true",
			            "facet.limit" : es.params["facet.limit"] || 15,
			            "facet.mincount" : es.params["facet.mincount"] || 1,
			            "facet.sort": "count"
			    };
			    if (params.fl.indexOf("cs_uid") == -1) {
			    	params.fl = params.fl + ",cs_uid";
			    }
			    return params;
			},

			_processData : function(data, id, mode) {
			    var self = this;
                var result = {};

                result.pages = {pageCount:Math.ceil(data.response.numFound/self.rows), currentPage:Math.ceil(data.response.start/self.rows)+1};
                var docs = this._processDocs(data, id);
                result.docs = docs.docArray;
                var calcFacets = this._processFacets(data);
                result.facets = calcFacets.facets;
                result.special = calcFacets.special;
//                if (mode == null || mode != "trends") {
                if (mode == null || mode != "trends") {
                    if (data["facets"]) {
                        result.pivots = this._processSubFacets(data);
                    } else {
                        result.pivots = this._processPivots(data);
                    }
                    result.clusters = this._processClusters(data, docs.docHash);
                }

                result.data = data;
                result.header = {
                        count: data.response.numFound,
                        QTime: data.responseHeader.QTime,
                        //transQuery: data.responseHeader.params.q,
                        maxScore: data.response.maxScore
                };
                result.relatedSearches = self.relatedSearches;

                result.historic = this.historic;
                return result;
			},

			_processClusters : function(data, docHash) {
				if (!data.clusters || data.response.docs.length == 0) return null;

                var result = [];
                for (var j = 0; j < data.clusters.length; j++) {
                	var cluster = data.clusters[j];
                	var docs = [];
                	for (var i = 0; i < cluster.docs.length; i++) {
                		var id = cluster.docs[i];
                		var doc = docHash[id];
                		doc.fields["_cluster_"] = cluster.labels.join(", ");
                		docs.push(doc);
                	}
                	result.push({
                		label: cluster.labels.join(", "),
                		docs: docs
                	});
                }
                return result;
			},

			_getFieldLabel: function(fieldName) {
				var label = null;
				if (es.fields) {
					var field = es.fields[fieldName];
					if (field) {
						label = field.label;
					}
				}
				if (!label) {
					var arr = fieldName.split("_");
					for (var i = 0; i < arr.length; i++) {
						arr[i] = arr[i].charAt(0).toUpperCase() + arr[i].substr(1);
					}
					label = arr.join(" ");
				}
				return label;
			},

			_processDocs : function(data, id) {
				var self = this;
			    var o = this.options;
			    var uiDocs = [];
			    var hashDocs = {};

			    if (id && data.moreLikeThis) {
			    	data.response = data.moreLikeThis[id];
			    	es.lastUsedMltId = id;
			    }
//			    var max_record = data.response.numFound;
			    var maxScore = data.response.maxScore;

			    var num = data.response.start * 1 + 1;

			    // prepare results
			    //var f = {};
			    var docs = data.response.docs;
			    for ( var i = 0; i < docs.length; i++) {
			        var doc = docs[i];
			        var docScore = (doc["score"] || "0") / maxScore;

			        var result = {
			        	num: (num + i),
			        	id: doc[es.idField].replace(/:/g, "\\\\:"),
			        	title: doc[es.titleField] || doc[es.idField],
			        	score: docScore * 100,
			        	fields: {},
			        	snippets: {}
			        };
			        if (doc["cs_docsnbr_i"]) {
			        	result.docsNbr = doc["cs_docsnbr_i"];
			        }
                    if (doc["cs_lang"]) {
                        result.lang = doc["cs_lang"];
                    }
			        if (id && es.attField) {
			            result.attField = es.attField;
			            result.attValue = doc[es.attField];
			        }
			        var usedFields = {};
			        var idValue = doc[es.idField];

			        for (field in doc) {
			            if (field == "es") continue;
			            if (field != "id" && field != "cs_uid" && field != es.titleField && field != "score" && field != "cs_docsnbr_i") {
			            	var declField = es.fields ? es.fields[field] || {label: field} : {label: field};
			            	if (declField.hidden) continue;

			                usedFields[field] = "done";
			                var val = doc[field];
			                if (!id && data.highlighting && es.hlFields.indexOf(field) > -1 && data.highlighting[idValue] && data.highlighting[idValue][field]) {
			                    val = data.highlighting[idValue][field];
			                }
			                self.mode = self.mode || {type: "list"};
			                if (!$.isArray(val)) {
			                	val = [val];
			                } else {
			                	val = val.unique();
			                }
			                if (!esfct) {
			                	esfct = {};
			                }
							if (declField.link && self.mode.type != "graph") {
								for (var j = 0; j < val.length; j++) {
			                		if ($.isFunction(declField.link)) {
			                			val[j] = declField.link(result.id, val[j]);
			                		} else if (typeof declField.link == "string" && declField.link.substr(0, 6) == "esfct." && esfct[declField.link.substr(6)]) {
			                			val[j] = esfct[declField.link.substr(6)](result.id, val[j]);
			                		} else {
										val[j] = "<a href='#' _action='search'>" + val[j] + "</a>";
			                		}
								}
							}
		                    val = val.join(", ");
			                if (id && o.procs[field]) {
			                    val = o.procs[field](val);
			                }
			                if (("," + es.hiddenFields + ",").indexOf(field) == -1) {
			                    result.fields[field] = {label: self._getFieldLabel(field), value: val};
			                }
			            }
			        }

			        // process highlighted fields not yet displayed
			        if (data.highlighting && data.highlighting[idValue]) {
			            var hlObj = data.highlighting[idValue];
			            for (field in hlObj) {
			                if (!usedFields[field]) {
			                    var val = hlObj[field];
			                    if ($.isArray(val)) {
			                        val = val.join("...");
			                    }
			                    if (id && es.procs[field]) {
			                        val = es.procs[field](val);
			                    }
			                    result.snippets[field] = val;
			                }
			            }
			        }
			        uiDocs.push(result);
			        hashDocs[idValue] = result;
			    }
			    return {docArray: uiDocs, docHash: hashDocs};
			},

			_processFacets : function(data) {
                var uiFacets = [];
                var special = {};

                if (data.facet_counts) {
                    var facets = data.facet_counts.facet_fields;

                    if (facets) {
                        if (!es.facets.dynTree) {
                            es.facets.dynTree = [];
                        }
                        for (field in facets) {
                            // Test si dynTree
                        	var isDynTree = false;
                            for(var j = 0 ; j < es.facets.dynTree.length ; j++) {
                            	if(es.facets.dynTree[j].fields.split(",").length > 1
                            			&& field == es.facets.dynTree[j].fields.split(",")[0]) {
                            		isDynTree = true;
                            		var label = es.facets.dynTree[j].label;
                            		var vals = facets[es.facets.dynTree[j].fields.split(",")[0]];
                            		var uiVals = [];
                                    for (var i = 0; i < vals.length; i=i+2) {
                                        uiVals.push({label: vals[i], value: vals[i], count:vals[i+1]});
                                    }

                                    //uiFacets.push({field: field, label: label, type: "field", mode: mode, items: uiVals});
                                    this._putUiFacet(uiFacets, special, "dynTree." + es.facets.dynTree[j].fields, {field: es.facets.dynTree[j].fields, label: label, type: "field", mode: "dynTree", items: uiVals});
                                    //break;
                            	}
                            }

                        	if (!es.facets.fields[field] && isDynTree) continue;

                            var label = es.facets.fields[field].title || field;
                            var mode = es.facets.fields[field].mode || "pie";
	                        var vals = facets[field];
                            var uiVals = [];
                            for (var i = 0; i < vals.length; i=i+2) {
                                uiVals.push({label: vals[i], value: vals[i], count:vals[i+1]});
                            }

                            //uiFacets.push({field: field, label: label, type: "field", mode: mode, items: uiVals});
                            this._putUiFacet(uiFacets, special, "fields." + field, {field: field, label: label, type: "field", mode: mode, items: uiVals});
                        }
                    }

                    var type = "ranges";
                    facets = data.facet_counts.facet_ranges;
                    if (facets) {
                        for (field in facets) {
                            var declField = es.facets[type][field];
                            var label = declField ? declField.title || field : field;
                            var mode = declField ? declField.mode || "bar" : "bar";
                            var valTitle = declField ? declField.valTitle : "";
                            var vals = facets[field];

                            var gap = vals["gap"];
                            var counts = vals["counts"] || vals;
                            var uiVals = [];
                            for (var i = 0; i < counts.length; i=i+2) {
                            	if (typeof valTitle == "string" && valTitle.indexOf("function") > -1) {
                            		valTitle = eval("valTitle = " + valTitle);
                            	}
                            	var val = counts[i];
                                var lbl = (typeof valTitle == "function") ? valTitle(val) : val;
                                uiVals.push({label: lbl, value: counts[i], count:counts[i+1]});
                            }
                            this._putUiFacet(uiFacets, special, "ranges." + field, {field: field, label: label, type: type, mode: mode, gap: gap, items: uiVals});
                        }
                    }

                    var type = "querySets";
                    facets = data.facet_counts.facet_queries;
                    if (facets) {
                    	for (name in es.facets.querySets) {
                    		if (name == "_param") continue;
                    		var set = es.facets.querySets[name];
                    		var label = set.title || name;
                    		var mode = set.mode || "pie";
                    		var uiVals = [];
                    		$(set.queries).each(function(index, item) {
                    			var lbl = item.title || item.q;
                    			var count = facets[item.q] || 0;
                    			if (count > 0) {
                    				uiVals.push({label: lbl, value: item.q,  count: count});
                    			}
                    		});
                    		if (uiVals.length > 0) {
                    			//uiFacets.push({field: name, label: label, type: type, mode: mode, items: uiVals});
                                this._putUiFacet(uiFacets, special, "querySets." + name, {field: name, label: label, type: type, mode: mode, items: uiVals});
                    		}
                    	}
                    }
                }
                return {facets: uiFacets, special: special};
            },

            _putUiFacet: function(uiFacets, special, name, item) {
                var p = $.inArray(name, es.facets.used);
                if (p > -1) {
                	uiFacets[p] = item;
                } else {
                    special[name]= item;
                }
            },

            _processSubFacets: function (data) {
                function getBuckets(obj) {
                    var bucketsObj;
                    for (key in obj) {
                        if (typeof obj[key] == "object" && obj[key].buckets) {
                            bucketsObj = obj[key].buckets;
                        }
                    }
                    if (!bucketsObj) {
                        var a = [];
                        for (key in obj) {
                            if (key.startsWith("_query_")) {
                                var nk = key.substr(7);
                                var nval = obj[key];
                                nval.val = nk;
//                                a.push({val: nk, count: nval.count});
                                a.push(nval);
                            }
                        }
                        bucketsObj = a;
                    }
                    return bucketsObj;
                }

                var pivotData = null;
                var fields = this._getPivotFacets();
                if (fields.length == 2) {
                    var mode = this.mode;

                    var title = mode.title;
                    var info = this._getPivotFacetInfo(fields[1], data);

                    var parts = fields[1].split(".");

                    var vert;
                    if (parts[0] == "querySets") {
                        vert = this._getArrays(data["facet_counts"]["facet_queries"]);
                    } else {
                        vert = this._getArrays(data["facet_counts"]["facet_" + info.type][info.name]);
                    }
                    vert.info = info;
                    var len = vert.vals.length;
                    var fldFacet = es.facets[info.type][info.name];

                    var titles = [];
                    var titleHash = {};
                    for (var i = 0; i < len; i++) {
                        var title = this._getTitle(fldFacet, vert.nameArray[i], i);
                        titles[i] = title;
                        titleHash[title] = i;
                    }
                    vert.titles = titles;
                    var currentPivot = $.extend(true, {}, mode);
                    currentPivot.vert = vert;

                    var horz = {info: this._getPivotFacetInfo(fields[0], data)};
                    currentPivot.horz = horz;

                    var pivot = [];
                    var pivotVals = data["facets"];

                    var totals = [];
                    for (var i = 0; i < len; i++) {
                        totals[i] = 0;
                    }

                    fldFacet = es.facets[horz.info.type][horz.info.name];
                    var leftBuckets = getBuckets(data.facets);
                    if (leftBuckets) {
                        for (var i = 0; i < leftBuckets.length; i++) {
                            var mainVal = leftBuckets[i];
                            var name = mainVal.val;
                            var htitle = this._getTitle(fldFacet, name, i);
                            var subPivot = [];
                            var topBuckets = getBuckets(mainVal);
                            if (topBuckets) {
                                topBuckets.forEach(function(item) {
                                    var pos = vert.names[item.val];
                                    if (pos == undefined) {
                                        pos = titleHash[item.val]; 
                                    }
                                    if (pos != undefined) {
                                        subPivot[pos] = item.count;
                                        totals[pos] += item.count;
                                    }
                                });
                                for (var j = 0; j < len; j++) {
                                    if (!subPivot[j]) {
                                        subPivot[j] = "";
                                    }
                                }
                                pivot.push({name: name, title: htitle, count: mainVal.count, values: subPivot});
                            }
                        }
                    }
                    // calculate hidden lines totals
                    var others = [];
                    for (var i = 0; i < vert.vals.length; i++) {
                        others[i] = vert.vals[i] - totals[i];
                    }
                    this._addTotalCell(others);
                    this._addTotalCell(vert.vals);

                    // prepare the column names & titles
                    var cols = [];
                    for (var i = 0; i < len; i++) {
                        cols.push({name: vert.nameArray[i], title: titles[i]});
                    }
                    if (others[others.length - 1] == 0) {
                        others = null;
                    }

                    // prepare the javascript object and apply the template

                    var declField = es.fields[vert.info.name] || {mv : false};
                    if (!declField.mv) {
                        pivotData =  {title: title, cols: cols, pivot: pivot, others: others, totals: vert.vals, tt: totals, cp: currentPivot};
                    } else {
                    	pivotData =  {title: title, cols: cols, pivot: pivot, tt: totals, cp: currentPivot};
                    }
                }
                return pivotData;
            },

            _processPivots: function (data) {
                //get pivot fields
                var pivotData = null;
                var fields = this._getPivotFacets();
                if (fields.length>1) {
                    var mode = this.mode;

                    var title = mode.title;
                    var info = this._getPivotFacetInfo(fields[1], data);

                    var parts = fields[1].split(".");

                    var vert;
                    if (parts[0] == "querySets") {
                        vert = this._getArrays(data["facet_counts"]["facet_queries"]);
                    } else {
                        vert = this._getArrays(data["facet_counts"]["facet_" + info.type][info.name]);
                    }
                    vert.info = info;
                    var len = vert.vals.length;
                    var fldFacet = es.facets[info.type][info.name];

                    var titles = [];
                    for (var i = 0; i < len; i++) {
                        titles[i] = this._getTitle(fldFacet, vert.nameArray[i], i);
                    }
                    vert.titles = titles;
                    var currentPivot = $.extend(true, {}, mode);
                    currentPivot.vert = vert;

                    var horz = {info: this._getPivotFacetInfo(fields[0], data)};
                    currentPivot.horz = horz;

                    var pivot = [];
                    var pivotName = data.responseHeader.params["facet.pivot"];
                    
                    if (!data["facet_counts"]["facet_pivot"]) {
                        alert(es.$t("Unavailable Pivot"));
                        return [];
                    }
                    
                    var pivotVals = data["facet_counts"]["facet_pivot"][pivotName];

                    var totals = [];
                    for (var i = 0; i < len; i++) {
                        totals[i] = 0;
                    }

                    fldFacet = es.facets[horz.info.type][horz.info.name];
                    for (var i = 0; i < pivotVals.length; i++) {
                        var mainVal = pivotVals[i];
                        var name = mainVal.value;
                        var htitle = this._getTitle(fldFacet, name, i);
                        var subPivotVals = mainVal.pivot;
                        var subPivot = [];
                        for (var j = 0; j < subPivotVals.length; j++) {
                            var pos = vert.names[subPivotVals[j].value];

                            subPivot[pos] = subPivotVals[j].count;

                            totals[pos] += subPivotVals[j].count;
                        }
                        //lert(subPivot)
                        for (var j = 0; j < len; j++) {
                            if (!subPivot[j]) {
                                subPivot[j] = "";
                            }
                        }

                        pivot.push({name: name, title: htitle, count: mainVal.count, values: subPivot});
                    }

                    // calculate hidden lines totals
                    var others = [];
                    for (var i = 0; i < vert.vals.length; i++) {
                        others[i] = vert.vals[i] - totals[i];
                    }
                    this._addTotalCell(others);
                    this._addTotalCell(vert.vals);

                    // prepare the column names & titles
                    var cols = [];
                    for (var i = 0; i < len; i++) {
                        cols.push({name: vert.nameArray[i], title: titles[i]});
                    }
                    if (others[others.length - 1] == 0) {
                        others = null;
                    }

                    // prepare the javascript object and apply the template

                    var declField = es.fields[vert.info.name] || {mv : false};
                    if (!declField.mv) {
                        pivotData =  {title: title, cols: cols, pivot: pivot, others: others, totals: vert.vals, tt: totals, cp: currentPivot};
                    } else {
                    	pivotData =  {title: title, cols: cols, pivot: pivot, tt: totals, cp: currentPivot};
                    }
                }
                return pivotData;
            },

            _getTitle: function (fldFacet, name, i) {
                var title;
                if (fldFacet.queries) {
                    title = fldFacet.queries[i].title;
                } else if (fldFacet.valTitle != undefined && typeof fldFacet.valTitle == "string" && fldFacet.valTitle.indexOf("function") > -1) {
                	eval("var __ff = " + fldFacet.valTitle);
                    title = __ff(name);
                } else {
                    title = name;
                }
                return title;
            },

            _getPivotFacetInfo: function (facet, data) {
                var parts = facet.split(".");
                var type = parts[0];
                var name = parts[1];
                var pName =  "f." + name + "." + es.facets[type]["_param"] + ".gap";
                var gap = data.responseHeader.params[pName] || "";
                return {type: type, name: name, title: es.facets[type][name]["title"], gap: gap};
            },

            _getArrays: function(facetArray) {
                var names = {};
                var nameArray = [];
                var vals = [];
                var ctr = -1;
                if (facetArray.counts) {
                    facetArray = facetArray.counts;
                }
                if (!$.isArray(facetArray)) {
                    var obj = facetArray;
                    for (name in obj) {
                        ctr++;
                        names[name] = ctr;
                        nameArray[ctr] = name;
                        vals.push(obj[name] * 1);
                    }
                } else {
                    for (var i = 0; i < facetArray.length; i = i + 2) {
                        ctr++;
                        names[facetArray[i]] = ctr;
                        nameArray[ctr] = facetArray[i];
                    }
                    for (var i = 1; i < facetArray.length; i = i + 2) {
                        vals.push(facetArray[i]);
                    }
                }
                return {names: names, vals: vals, nameArray: nameArray};
            },

            _addTotalCell: function(arr) {
                var total = 0;
                for (var i = 0; i < arr.length; i++) {
                    total += arr[i];
                }
                arr[arr.length] = total;
            },

			destroy: function() {
			   $.Widget.prototype.destroy.apply(this, arguments); // default destroy
			}
		}, es.baseClass));
//		}, $.esci.base.prototype));
}( jQuery ) );
