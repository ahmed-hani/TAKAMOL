/*------------------------------- Error messages --------------------------------*/

/*------ Error messages shared with other module ------*/
DELETE FROM CSMESSAGES WHERE MSGCODE='ParmTypeNumeric';
INSERT INTO CSMESSAGES (LANG,MSGCODE,MSGTEXT) VALUES('FR','ParmTypeNumeric','La valeur du paramètre {0} doit être numérique');
INSERT INTO CSMESSAGES (LANG,MSGCODE,MSGTEXT) VALUES('EN','ParmTypeNumeric','Value of parameter {0} must be numeric');
DELETE FROM CSMESSAGES WHERE MSGCODE='ParmValueInvalid';
INSERT INTO CSMESSAGES (LANG,MSGCODE,MSGTEXT) VALUES('FR','ParmValueInvalid','La valeur est invalide pour le paramètre {0} : {1}');
INSERT INTO CSMESSAGES (LANG,MSGCODE,MSGTEXT) VALUES('EN','ParmValueInvalid','Invalid value for parameter {0} : {1}');

/*------ Error messages for this module ------*/

/*------------------------------- Menus --------------------------------*/

/*------ Menus shared with other module ------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='MenuWebServicesCaption';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES ('ES','MenuWebServicesCaption','WebServices','WebServices');
DELETE FROM CSNEWDICO WHERE KEYWORD='MenuWebServicesTitle';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES ('ES','MenuWebServicesTitle','WebServices','WebServices');

/*------ Menus for this module ------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='MenuConvCaption';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES ('ES','MenuConvCaption','Conversion Server','Serveur de conversion');
DELETE FROM CSNEWDICO WHERE KEYWORD='MenuConvTitle';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES ('ES','MenuConvTitle','Conversion Server','Serveur de conversion');

/*------------------------------- Shared by several templates --------------------------------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='CONV';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONV','Conversion','Conversion');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVReturnedAnError';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVReturnedAnError','WSMaxConv returned an error:','WSMaxConv a retourné une erreur :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVId';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVId','Identifiers','Identifiants');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlActualize';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlActualize','Refresh data','Actualiser');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlToSessionsList';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlToSessionsList','Back to Sessions List','Retour à liste des sessions');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlToJobsList';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlToJobsList','Back to Jobs List','Retour à liste des travaux');

/*------------------------------- For Template : GetIdsList --------------------------------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVNoSessionFound';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVNoSessionFound','Sorry no session found','Désolé, aucune session trouvée');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVListOfSessions';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVListOfSessions','Sessions List','Liste des sessions');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVJobsCount';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVJobsCount','Jobs count','Travaux');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVSessionAddedOK';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVSessionAddedOK','A new conversion session has been created.','Une nouvelle session de conversion a été créée.');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVSessionIdIs';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVSessionIdIs','Its identifier is:','Son identifiant est :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlCreateNewId';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlCreateNewId','Create New Session','Créer une nouvelle session');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCreationDate';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCreationDate','Creation Date','Date de création');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVFinishedCount';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVFinishedCount','Finished','Finis');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVErrorsCount';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVErrorsCount','Errors','En erreur');

/*------------------------------- For Template : GetIdReport --------------------------------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVListOfJobs';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVListOfJobs','List of conversion jobs','Liste des travaux de conversion');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlPostConv';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlPostConv','New conversion job','Nouvelle conversion');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVNoJobFound';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVNoJobFound','No conversion job found for this session','Aucun travail de conversion pour cette session');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVClientData';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVClientData','Memo','Mémo');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVResultsCount';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVResultsCount','Results','Résultats');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVJobQueueDate';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVJobQueueDate','Submitted','Soumis');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVJobStartDate';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVJobStartDate','Started','Démarré');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVJobEndDate';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVJobEndDate','Ended','Terminé');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVResultCode';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVResultCode','Error','Erreur');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVSourceDoc';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVSourceDoc','Source','Source');

/*------------------------------- For Template : GetJobReport --------------------------------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVListOfResults';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVListOfResults','List of Files for Job:','Liste des fichiers pour le travail :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVNoResultFound';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVNoResultFound','This job gave no result file','Ce travail n''a donné aucun fichier résultat');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVResultFile';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVResultFile','Result File','Fichier');

/*------------------------------- For Template : PostConv --------------------------------*/
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVTitlePostConv';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVTitlePostConv','Submit of conversion Job','Soumission d''un travail de conversion');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVCtlSubmitJob';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVCtlSubmitJob','Submit conversion job','Soumettre la conversion');
/* Form's controls */
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVNameOfTheFile';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVNameOfTheFile','Document filename:','Nom du document :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVClientDataDot';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVClientDataDot','Memo:','Mémo :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVFromPageOr0';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVFromPageOr0','From page number (starts from 0):','Page de début (débute à 0) :');
DELETE FROM CSNEWDICO WHERE KEYWORD='CONVToPageOr0';
INSERT INTO CSNEWDICO (APPLIC,KEYWORD,EN,FR) VALUES('ES','CONVToPageOr0','To page number (starts from 0):','Page de fin (débute à 0) :');
