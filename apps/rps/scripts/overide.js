function addRecordWithParams(dbName, tableName, context, target) {
    var url = 'ShowPage?UseFM=yes&IsInclude=true&Template=Records/frmInsert&DBName=' + dbName;
    url += '&TableName=' + tableName;
    if (context) {
        context.setParams("ReferentialId", referentials.id);
        url += '&ContextParams=' + escape(context.getAllParamsString());
    }
    $.ajax({
        type : 'POST',
        url: url,
        dataType: "html",
        contentType : "application/x-www-form-urlencoded; charset=ISO-8859-1",
        data: {

        },
        success: function( data ) {
            $(".rulesDetails").html(data);

        }
    });
}

function record_show(record, mode, target) {
    if (record) {
      record.setMode(mode);
      var url = 'ShowPage?UseFM=yes&IsInclude=true&DBName=' + record.getDBName() + '&TableName=' + record.getTableName();
      url += '&Code=' + record.getKey() + '&Template=' + getTemplate(record);
      url += '&IsUKFieldAlpha=' + record.isUkFieldAlpha();
      url += '&DisplayToolbar=true';
      var context = record.getContext();
      if (context) {
        url += '&ContextParams=' + escape(context.getAllParamsString());
      }

      $.ajax({
          type : 'POST',
          url: url,
          dataType: "html",
          contentType : "application/x-www-form-urlencoded; charset=ISO-8859-1",
          data: {

          },
          success: function( data ) {
              var container = $(".rulesDetails");
              if (container.length >0) {
                  container.html(data);
              }
              else {
                  window.open(url, 'recordView');
              }

          }
      });
    }
};


function record_showDocs(record) {
    //do nothing, ther is no container in this RPS context
}



function getOffsetWidth() {
    var offset =0;
    if ($(".referentials").length>0) {
        offset = 280;
    }
    return offset;
}


function confirmOK(record) {
    record.show();
}