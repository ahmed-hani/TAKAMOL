/*
<params>
  <param>
    <DBName>DMS</DBName>
    <TableName>SUB_CONTRACT_NUMBERS_LKP</TableName>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <rs>subconstract</rs>
    <MaxRows>1000</MaxRows>     
    <OrderBy>DKEY</OrderBy>
  </param>

  <param>
    <DBName>DMS</DBName>
    <TableName>SUB_REQUEST_NUMBERS_LKP</TableName>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <generic>yes</generic>
    <rs>subrequest</rs>
    <MaxRows>1000</MaxRows>     
    <OrderBy>DKEY</OrderBy>
  </param>

<param>
    <DBName>DMS</DBName>
    <TableName>CONSTRUCTION_TYPE_LKP</TableName>
    <Mode>query</Mode>
    <FieldList>all</FieldList>
    <generic>yes</generic>
    <rs>constructiontype</rs>
    <MaxRows>1000</MaxRows>     
    <OrderBy>DKEY</OrderBy>
  </param>
  </params>

*/
var contracts_type='';
var request_type='';
var construction_type='';
(function(){

      <if subconstract>
          <list subconstract as val>
                contracts_type = contracts_type +' <option value="${val.DKEY}">${val.SUB_CONTRACT_NUMBER}</option>';
          </list>
      </if>

     <if subrequest>
          <list subrequest as val>
              request_type = request_type +'<option value="${val.DKEY}">${val.SUB_REQUEST_NUMBER}</option>';
          </list>
     </if>

     <if subconstract>
            <list constructiontype as val>
                construction_type = construction_type + '<option value="${val.DKEY}">${val.CONSTRUCTION_TYPE}</option>';
            </list>
     </if>

})()

$(window).load(function(){
  $("#CONTRACT_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
  $("#REQUEST_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
  $("#SELLING_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
  $("#SUB_CONTRACT_SEQ").html(contracts_type);
  $("#SUB_REQUEST_SEQ").html(request_type);
});

$(document).ready(function() {
	  $("#CONTRACT_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
	  $("#REQUEST_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
	  $("#SELLING_NUMBER_CONSTRUCTION_TYPE_SEQ").html(construction_type);
	  $("#SUB_CONTRACT_SEQ").html(contracts_type);
	  $("#SUB_REQUEST_SEQ").html(request_type);
    beforeSaveCallbacks.push(function(){
        var contract_number ='';
        var request_number ='';
          var selling_number ='';
		  
        if($("#SUB_CONTRACT_SEQ").val())
          contract_number = contract_number+ $("#SUB_CONTRACT_SEQ").val();
        if($("#B_CONTRACT_NUMBER").val())
          contract_number = contract_number+ $("#B_CONTRACT_NUMBER").val();
        if($("#C_CONTRACT_NUMBER").val())
          contract_number = contract_number+ completeByZero($("#C_CONTRACT_NUMBER").val(),4);
        if($("#D_CONTRACT_NUMBER").val())
          contract_number = contract_number+ completeByZero($("#D_CONTRACT_NUMBER").val(),2);
        if($("#CONTRACT_NUMBER_CONSTRUCTION_TYPE_SEQ").val())
          contract_number = contract_number+ $("#CONTRACT_NUMBER_CONSTRUCTION_TYPE_SEQ").val();

        if($("#SUB_REQUEST_SEQ").val())
          request_number = request_number+ $("#SUB_REQUEST_SEQ").val();
        if($("#B_REQUEST_NUMBER").val())
          request_number = request_number+ $("#B_REQUEST_NUMBER").val();
        if($("#C_REQUEST_NUMBER").val())
          request_number = request_number+ completeByZero($("#C_REQUEST_NUMBER").val(),4);
        if($("#D_REQUEST_NUMBER").val())
          request_number = request_number+ completeByZero($("#D_REQUEST_NUMBER").val(),2);
        if($("#REQUEST_NUMBER_CONSTRUCTION_TYPE_SEQ").val())
          request_number = request_number+ $("#REQUEST_NUMBER_CONSTRUCTION_TYPE_SEQ").val();

		  
		  		if($("#B_SELLING_NUMBER").val())
          selling_number = selling_number+ $("#B_SELLING_NUMBER").val();
		  
		  if($("#SELLING_NUMBER_CONSTRUCTION_TYPE_SEQ").val())
          selling_number = selling_number+ $("#SELLING_NUMBER_CONSTRUCTION_TYPE_SEQ").val();
		  
        if(contract_number.length > 2)
            $("#CONTRACT_NUMBER").val(contract_number);
        if(request_number.length > 2)
            $("#REQUEST_NUMBER").val(request_number);
			
		if(selling_number.length > 2)
            $("#SELLING_NUMBER").val(selling_number);
    });

    function completeByZero (number , length ){
           if(number.length  == length){
               return number;
           }else{
               var temp='';
               for(var i=0 ; i<=length-number.length-1;i++){
                   temp=temp+"0";
               }
               return ''+temp+number;
           }
    }
});