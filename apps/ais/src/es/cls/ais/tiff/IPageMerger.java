package es.cls.ais.tiff;

import java.io.OutputStream;

import es.cls.ras.Annotation;

public interface IPageMerger {

    public abstract void addUri(String URI);

    public abstract int merge(OutputStream out) throws Exception;
    
    public abstract void merge(String URI, OutputStream out, Annotation[] annotations) throws Exception;

    public abstract void sendResult(OutputStream out) throws Exception;

    
    public abstract void setAddMergeBookmark(boolean mode);

    public abstract boolean getAddMergeBookmark();

    public abstract void setStamp(String msg);

    public abstract void setCredit(String msg);

    public abstract void setPreventPrint(boolean mode);

    public abstract boolean getPreventPrint();
    
    public abstract void forceExtension(String forcedExtension);
    
    public abstract void mergeStream(byte[] inputStream, OutputStream out, Annotation[] annotations, String fileLabel) throws Exception;



}