package es.cls.ais.universalviewer.conversion;

import java.io.File;
import java.util.Map;
import java.util.Vector;

import org.json.JSONObject;

import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.Page;

public interface IFileConverter {

	public void loadFile(File file) throws Exception;

	public boolean isEditable();
	public boolean isShowThumbnails();
	public boolean isReviewable();

	public int getNumberofPages() throws Exception;

	public Page buildimages(File filepath, String pageName, byte[] array, int index, Vector<IAnnotation> vForcedAnnots) 
			throws Exception;
	public Page createPageCache(int index, Vector<IAnnotation> vForcedAnnots)
			throws Exception;

	public Page rotate(int pageIndex, int rotation,
			Vector<IAnnotation> vForcedAnnots) throws Exception;

	public void dispose() throws Exception;
	
	public void save() throws Exception;

	public boolean reorder(int oldIndex, int newIndex);

	public boolean delete(int index);

	public Page insertpage(int index, byte[] arrBytes);

	public Map<String, Object> doOcr(JSONObject jsonObj, int index) throws Exception;

	public Page insertPhisicalPageAtIndex(int index, byte[] object);
	
	public byte[] getImageInBytes(int pageIndex) throws Exception;
}
