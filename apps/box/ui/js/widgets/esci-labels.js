if (!es) {
	var es = {};
}

es.widgetLabels = {
		"Calendar" : "${tr.Calendar}", 
		"Clusters" : "${tr.eca_Clusters}", 
		"Date" : "${tr.Date}",
		"Graph" : "${tr.Data Graph}", 
		"List" : "${tr.List}",
		"Related Searches" : "${tr.Related Searches}" ,
		"Number of Selected Items" : "${tr.Number of Selected Items}",
		"Click To Get Results" : "${tr.Click To Get Results}", 
		"Default Sort" : "${tr.Default Sort}",
		"Empty The Basket" : "${tr.Empty The Basket}",
		"Trends" : "${tr.Trends}",
		"Top Trends" : "${tr.Top Trends}",
		"Weak Signals" : "${tr.Weak Signals}",
		"Strong Signals" : "${tr.Strong Signals}",
		"Chart" : "${tr.eca_Chart}",
	    "Values" : "${tr.Values}",
	    "Moving Average" : "${tr.Moving Average}",
	    "Linear regression" : "${tr.Linear regression}",
	    "Pivot" : "${tr.Pivot}",										//TODO add translation to dico
	    "Dynamic pivot" : "${tr.Dynamic pivot}"							//TODO add translation to dico
};

es.$t = function(kw) {
	var translation = es.widgetLabels[kw] || kw;
	return translation;
};