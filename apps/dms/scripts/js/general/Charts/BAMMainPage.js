function ClearFilter() {
    //Ext.getCmp('CmbStructures').clear();
    //Ext.getCmp('CmbCategory').clear();
    //Ext.getCmp('CmbSchedule').clear();
    //Ext.getCmp('DFToDate').clear();
    //Ext.getCmp('DFFromDate').clear();
    //Ext.getCmp('DFToDate').minDate = null;
    //Ext.getCmp('DFFromDate').minDate = null;
    //Ext.getCmp('DFToDate').maxDate = null;
    //Ext.getCmp('DFFromDate').maxDate = null;
    Filter();
}

function Filter() {
    //App.direct.GetCondition({
    //    success: function(result) {

    //        Ext.getCmp('PnlCharts').getLoader().load(              
    //            {
    //                url: 'BAMCharts.aspx?',
    //                params: {
    //                    'WhereCondition': result
    //                }
    //            });
            //App.PnlCharts.loader.params.WhereCondition = result;
            // Ext.getCmp('PnlCharts').loader.paramsFn().WhereCondition = result;
            //Ext.getCmp('PnlCharts').loader.load();
            //var x = App.PnlCharts.loader.params.WhereCondition;
            //Ext.getCmp('PnlCharts').getLoader().params.WhereCondition = result;
            //Ext.getCmp('HdWhereCondition').setValue(result);
            //var x= Ext.getCmp('HdWhereCondition').getValue();
            //Ext.getCmp('PnlCharts').getLoader().reload();
            // Ext.getCmp('PnlCharts').getLoader().load("BAMCharts.aspx?WhereCondition=" + result);;

            // Ext.getCmp('PnlCharts').load("BAMCharts.aspx?Test=" + result); 
            //Request.QueryString will call HttpUtility.UrlDecode, but params here don't work
        }
    });
}