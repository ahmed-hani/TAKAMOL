es = {
    "params": {
        "wt": "json",
        "start": 0,
        "rows": "20",
        "fl": "score,id,DBName,TableName,cs_uid",
        "facet": "true",
        "facet.limit": "15",
        "facet.mincount": "1",
        "q": ""
    },
    "fields": {
        "DBName": {
            "label": "Database",
            "res": true,
            "doc": true
        },
        "TableName": {
            "label": "Table",
            "res": true,
            "doc": true
        },
        "_root_": {
            "label": " "
        },
        "_version_": {
            "label": " "
        },
        "cs_UKValue": {
            "label": " "
        },
        "cs_contents": {
            "label": " "
        },
        "cs_rid": {
            "label": " "
        },
        "cs_timestamp": {
            "label": " "
        },
        "cs_type": {
            "label": " "
        },
        "cs_uid": {
            "label": "Id",
            "res": true,
            "doc": true
        },
        "REFERENCE_NUMBER": {
            "label": "REFERENCE_NUMBER"
        },
        "LABEL": {
            "label": "LABEL"
        },
        "TYPE": {
            "label": "TYPE"
        },
        "TRANSFER_FROM": {
            "label": "TRANSFER_FROM"
        },
        "TRANSFER_FROM_DEPT": {
            "label": "TRANSFER_FROM_DEPT"
        }
    },
    "facets": {
        "used": [
            "ranges.cs_timestamp"
        ],
        "querySets": {
            "_param": "facet.query"
        },
        "fields": {
            "_param": "facet.field"
        },
        "ranges": {
            "_param": "facet.range",
            "cs_timestamp": {
                "title": "Date",
                "mode": "bar",
                "facet.range.start": "2010-10-01T00:00:00Z",
                "facet.range.end": "NOW/DAY+1MONTH",
                "facet.range.gap": "+1MONTH",
                "valTitle": "function(value) {\n\t\t\t\treturn \"Month \" + value.substr(5, 2) + \"/\" + value.substr(0, 4);\n\t\t\t}"
            }
        },
        "dynTree": []
    },
    "core": "/Test-Saghir",
    "hiddenFields": "cs_lang",
    "docFields": "DBName,TableName,cs_uid",
    "hlFields": "",
    "attField": "",
    "idField": "cs_uid",
    "titleField": "Title",
    "graph": {
        "title": "Title",
        "facet": "_cluster_"
    },
    "mlt": {
        "mlt": "true",
        "mlt.count": "10",
        "mlt.fl": "Title",
        "mlt.minwl": "6",
        "mlt.maxqt": "30"
    },
    "clusters": {
        "carrot.title": "Title",
        "carrot.snippet": "Title",
        "carrot.url": "cs_uid"
    },
    "languages": [],
    "pivots": {
        "_params": {
            "facet.limit": "100",
            "facet.pivot.mincount": "0"
        },
        "lang/month": {
            "title": "Language / Month",
            "fields": "fields.cs_lang,ranges.cs_timestamp"
        }
    },
    "staticFilters": [
        {
            "id": "sf0",
            "field": "cs_timestamp",
            "label": "Date",
            "type": "time",
            "criterias": [
                {
                    "label": "Last 3 Months",
                    "criteria": "[NOW-3MONTH TO NOW]"
                },
                {
                    "label": "Last Month",
                    "criteria": "[NOW-1MONTH TO NOW]"
                },
                {
                    "label": "Last Week",
                    "criteria": "[NOW-7DAYS TO NOW]"
                },
                {
                    "label": "Last Day",
                    "criteria": "[NOW-1DAY TO NOW]"
                }
            ]
        }
    ],
    "sort": {
        "defaultFields": "",
        "fieldSelection": false,
        "predefined": [],
        "availSortFields": []
    },
    "actions": [],
    "calendar": {
        "fieldName": "",
        "firstDate": "",
        "lastDate": ""
    },
    "treeMap": {
        "facets": ""
    },
    "exportParams": {
        "rows": "",
        "URIs": ""
    },
    "trends": {
        "dateField": "",
        "gap": "DAY",
        "nbrOfPerdiods": "",
        "minus": "",
        "availFields": "",
        "strongSignalThreshold": ""
    },
    "motions": {}
};