/*------ WebService URL ------*/
DELETE FROM CSPARAMS WHERE ParamSeq='WSMaxConvSoapPortAddress';
INSERT INTO CSPARAMS (UserCode,ParamCode,ParamSeq,Description,Content) VALUES('all','PARAM','WSMaxConvSoapPortAddress','URL du fichier WSDL du service web WSMaxConv','http://jmf/conv/WSMaxConv.WSDL');
