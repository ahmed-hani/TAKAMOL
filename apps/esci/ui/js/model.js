esfct = {};

esfct.addFilePathLink = function (csId, str) {
	var parts = csId.split(";");
	var id = parts.length == 3 ? parts[2] : csId;
	parts = window.location.pathname.split("/");
	var url = "/" + parts[1] + "/GetRecords?Template=apps/esci/ui/htm/stt.xsl&Keys=" + id;
	return "<a href='" + url + "' _path='" + str + "' target='_blank'>Show Video & Text</a>";
};

esfct.addHttpLink = function (csId, str) {
	return "<a href='" + str + "' target='_blank'>" + str + "</a>";
};


es.params = {
	"wt": "json",
	"start": 0,
	"rows": 20,
	"fl": "score,cs_uid,DBName,TableName",
	"facet": "true",
	"facet.limit" : 15,
	"facet.mincount" : 1,
	"q": ""
};

es.fields = {
	"score" : {label: "Score", res: true},
	"cs_uid" : {label: "Id", res: true},
	"Title" : {label: "Title", res: true},
	"DBName" : {label: "Database", res: true},
	"TableName" : {label: "Table", res: true},
	"cs_lang" : {label: "Language", res: true},
	"cs_annots" : {label: "Annotations"},
	"cs_docs" : {label: "Documents"}
};

es.facets = {
	used: ["ranges.cs_timestamp"],
	
	querySets : {
		"_param" : "facet.query"
	},

	
	fields : {
		"_param" : "facet.field",
		"cs_lang" : {
			title : "Language"
		}
	},

	ranges : {
		"_param" : "facet.range",
		"cs_timestamp" : {
			title : "Date",
			"facet.range.start" : "2010-10-01T00:00:00Z",
			"facet.range.end" : "NOW/DAY+1MONTH",
			"facet.range.gap" : "+1MONTH",
			valTitle : function(value) {
				return "Month " + value.substr(5, 2) + "/" + value.substr(0, 4);
			}
		}
	}
};

es.core = "/model";
es.hiddenFields = "cs_lang";
es.docFields = "cs_uid,Title,DBName,TableName,cs_lang,cs_annots,cs_docs";
es.hlFields = ""; 
es.attField = "";
es.idField = "cs_uid";
es.titleField = "Title";
es.graph = {
	title: "Title",
	facet: "_cluster_" //category	
};
es.mlt = {
	"mlt": "true",
	"mlt.count": 10,
	"mlt.fl": "Title",
	"mlt.minwl": 6,
	"mlt.maxqt": 30
};

es.clusters = {
	"carrot.title" : "Title",
	"carrot.snippet" : "Title",
	"carrot.url" : "cs_uid"
};

es.languages = ["en", "fr", "ar"];

es.pivots = {
	"lang/month" : {
		title : "Language / Month",
		fields : "fields.cs_lang,ranges.cs_timestamp"
	},
	"_params" : {
		"facet.limit": 100,
		"facet.pivot.mincount": 0
	}
};

es.staticFilters = [ {
	id : "sfl1",
	field : "cs_timestamp",
	label : "Date",
	type : "time",

	criterias : [ {
		label : "Last 3 Months",
		criteria : "[NOW-3MONTH TO NOW]"
	}, {
		label : "Last Month",
		criteria : "[NOW-1MONTH TO NOW]"
	}, {
		label : "Last Week",
		criteria : "[NOW-7DAYS TO NOW]"
	}, {
		label : "Last Day",
		criteria : "[NOW-1DAY TO NOW]"
	} ]
}];

