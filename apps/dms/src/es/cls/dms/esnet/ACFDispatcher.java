package es.cls.dms.esnet;

import org.jdom.Element;

import esnet.cls.sync.CFAPI;

public abstract class ACFDispatcher extends CFAPI
{
     
     public abstract Element executeTask();
     
     public abstract boolean hasFileToSend();
     
     public abstract void sendFile() throws Exception;
     
     public abstract boolean getisFmProcess();
     
     public abstract boolean getisShowTemplate();
     
}
