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
        "Number of lines / page" : "${tr.Number of lines / page}",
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
        "Pivot" : "${tr.Pivot}",
	    "FacetHierDyn" : "${tr.FacetHierDyn}",							//TODO add translation to dico : Dynamic Hierarchical Facets
        "xaxis" : "${tr.xaxis}",                                        //TODO add translation to dico : x Axis
        "yaxis" : "${tr.yaxis}",                                        //TODO add translation to dico : y Axis
        "field Facet" : "${tr.field Facet}",                            //TODO add translation to dico : Facet
        "Linear" : "${tr.Linear}",                                      //TODO add translation to dico : Linear
        "Logarithmic" : "${tr.Logarithmic}",                            //TODO add translation to dico 
        "Scale X" : "${tr.Scale X}",                                    //TODO add translation to dico 
        "Scale Y" : "${tr.Scale Y}",                                    //TODO add translation to dico 
	    "Dynamic pivot" : "${tr.Dynamic pivot}",
        "x Axis Field" : "${tr.x Axis Field}",                          //TODO add translation to dico
        "y Axis Field" : "${tr.y Axis Field}",                          //TODO add translation to dico
        "Main Facet" : "${tr.Main Facet}",                              //TODO add translation to dico
        "Date Field" : "${tr.Date Field}",                              //TODO add translation to dico
        "Nb Of Periods" : "${tr.Nb Of Periods}",                        //TODO add translation to dico
        "Dynamic Tree" : "${tr.Dynamic Tree}",                          //TODO add translation to dico
        "Motion Charts" : "${tr.Motion Charts}",                        //TODO add translation to dico
        "Unavailable Pivot" : "${tr.Unavailable Pivot}"                 //TODO add translation to dico
};

es.$t = function(kw) {
	var translation = es.widgetLabels[kw] || kw;
	return translation;
};