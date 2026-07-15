#!/bin/csh
#
# DPORTAL library
#
setenv DPORTAL /home/develop/aru/java/sources_es/modules/es_3_5 
setenv DPORTAL_CLASSES $DPORTAL/WEB-INF/classes
setenv DPORTAL_LIB $DPORTAL/WEB-INF/lib
#
# Pour specifier ou se trouve le params.xml entre autre
# on se trouve alors dans le repertoire dPortal
# cd ..
#
#
# JRE bin & library
#
# Attention le JDK doit indiquer le chemin vers le JRE et non pas vers le SDK
#
setenv JRE /usr/java/java13
setenv JRE_BIN $JRE/bin
setenv JRE_LIB $JRE/lib
#
#
# JAI library
#
setenv JAI_LIB ${JRE_LIB}/ext

#
# TOMCAT
#
setenv TOMCAT_LIB /user/local/tomcat_eclipse/common/lib 

#
# Setting up Local Class_Path
#
setenv LOCAL_CP

#
# Attention: L'odre d'apparition des classes a son importance
#
setenv LOCAL_CP "${LOCAL_CP}:${JAI_LIB}/jai_codec.jar:${JAI_LIB}/jai_core.jar:${JAI_LIB}/mlibwrapper_jai.jar"
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_CLASSES}"

# Driver JDBC Oracle
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/oracle.jar"

setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/jdom.jar:${TOMCAT_LIB}/servlet.jar:${DPORTAL_LIB}/xerces.jar"
setenv LOCAL_CP "${LOCAL_CP}:${JRE_LIB}/i18n.jar:${JRE_LIB}/jaws.jar:${JRE_LIB}/rt.jar:${JRE_LIB}/sunrsasign.jar:${JRE_LIB}/dt.jar:${JRE_LIB}/tools"

# XMLDBMS
# setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/xmldbms_ecs.zip"

# ESSIS
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/essis.jar"

# Freemarker
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/freemarker2.jar"

# Xalan
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/xalan.jar"

# Nano XML
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/nanoxml.jar"

# db.properties
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL}/conf"

# log4j
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/log4j-1.2.8.jar"

# log4j JDBCAppender
# setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/JDBCLog.jar"

# JDBC Interbase Driver
# setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/interclient.jar:${DPORTAL_LIB}/interclient-core.jar:${DPORTAL_LIB}/interclient-res.jar"

# JDBC HSqlDB
setenv LOCAL_CP "${LOCAL_CP}:${DPORTAL_LIB}/hsqldb.jar"

echo LOCAL_CP=${LOCAL_CP}


