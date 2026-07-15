function OnPointClick(e) {
    ShowResults(e.data.Attributes.Query);
}

function ShowResults(condition) {
    //Ext.getCmp('PnlResults').getLoader().load(
    //    {
    //        url: 'GridResults.aspx?',
    //        params: {
    //            'WhereCondition': condition
    //        }
    //    });

    //Ext.getCmp('PnlResults').loader.params.WhereCondition = condition;
    //Ext.getCmp('PnlResults').reload();
}
