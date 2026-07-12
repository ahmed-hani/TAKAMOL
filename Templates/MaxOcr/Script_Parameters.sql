/*------ WebService URL ------*/
DELETE FROM CSPARAMS WHERE ParamSeq='WSMaxOcrSoapPortAddress';
INSERT INTO CSPARAMS (UserCode,ParamCode,ParamSeq,Description,Content) VALUES('all','PARAM','WSMaxOcrSoapPortAddress','URL du fichier WSDL du service web WSMaxOcr','http://jmf/ocr/WSMaxOcr.WSDL');
