
$Revision$


Installation:
   Lors de la recopie du CD, supprimer l'attrbiut lecture seul pour tous les fichiers, sinon risque de probleme avec des fichier comme DBConnectionManager.log

Base de donnees
   HSqlDB configure en localhost
Serveur d'application
   Tomcat 3.2.3 & Catalina 4.0.6
URL de EverSuite:
   http://localhost:8080/eversuite/start

Les acces au serveur sont configures en localhost
Les fichiers sont stockes dans ./tomcat---/webapps/eversuite/Docs
Le repertoire fullText est le suivant : ./FTIndex

Comment recreer le CD d'install
   Copier eversuite.war dans tomcat---/webapps/
   Supprimer Tomcat---/webapps/eversuite
   Lancer Tomcat (./start.bat, permet de decompresser eversuite.war, et donc de creer tomcat---/webapps/eversuite/)
       start_tomcat : Lance l'application avec Tomcat 3.2.3
       start_catalina : Lance l'application avec Tomcat 4.0.6
   Stopper tomcat
Verification
   Eventuellement modifer tomcat---/webapps/eversuite/params.xml pour specifier '<startdb>true</startdb>'
   Supprimer les connexions au base de donnees non livree (i.e. Supprimer les enregistrements superflu de CSDATABASES & CSTABLES)
   Et verifer que dans CSDATABASES on pointe bien sur la base HSqlDB en localhost
Nettoyage
   Reindexer la base
   Par securite mettre a jour le repertoire ./lib a partir du lib de CVS
   Supprimer les fichiers situes dans './tomcat---/work/' (pour pouvoir graver des CD au format ISO, sans avoir de problemes avec les fichiers de type '_*.class')
   Supprimer le fichier './DBConnectionManager.log'

Comment nettoyer la DB pour avoir une application vierge
   Supprimer les fichiers joints (par forcement recopier sur le CD) et les fichiers figurant dans le repertoire Docs.
   Supprimer les images de CSIMAGES;







