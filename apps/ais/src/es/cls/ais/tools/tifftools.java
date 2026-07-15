package es.cls.ais.tools;

import java.awt.image.RenderedImage;
import java.awt.image.renderable.ParameterBlock;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Vector;

import javax.media.jai.Histogram;
import javax.media.jai.JAI;
import javax.media.jai.PlanarImage;

import com.sun.media.jai.codec.TIFFEncodeParam;

import es.cls.ais.aisJai;
import es.cls.core.clsStaticData;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.MiscTool;
import es.cls.doc.transform.itemSet;

public class tifftools {
    private static String SET_CMD     = "PAGESET=";
    private static String SET_EXCLUDED_CMD     = "PAGESETEXCLUDED=";

    public class TiffPageIterator implements Iterator<PlanarImage> {

        aisJai _jai;
        String _tiffFile;
        int nbPage;
        int curPage;
//        int nextPage;
        itemSet _set;
        boolean excludedPageMode;
        
    	public TiffPageIterator( aisJai jai, String tiffFile, itemSet pageSet, boolean excludedPageMode) {
    		_jai = jai;
    		_tiffFile = tiffFile;
    		nbPage = 0;
    		curPage = 0;
    		_set = pageSet;
    		this.excludedPageMode = excludedPageMode;
    		
            try {
            	if (_set.getCount() > 0) {
    				if ( _jai.loadPicture( tiffFile, _set.getFirst()) != -1) {
    				    nbPage = _jai.getMaxPage();
//    		    		curPage = getNextPage();
    				}
            	}
			} catch (Exception e) {
				es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
			}
		}

		private int getNextPage() {
			int num = curPage + 1;
			while ( ! (_set.contains(num)^excludedPageMode) && (num <= _set.getLast()) ) {
				num ++;
			}
			if (num > _set.getLast()) {
				num = -1;
			}
			return num;
		}

    	public int getPageCount() {
			return _set.getCount();
		}

    	public boolean hasNext() {
    	    int n = getNextPage();
			return ((n > 0) && (n <= nbPage));
		}

		public PlanarImage next() {
		    PlanarImage ret = null;
			
			if (hasNext()) {
				try {
					curPage = getNextPage();
					_jai.loadPicture(_tiffFile,curPage);
				} catch (Exception e) {
					es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
					return null;
				}
	            ret = _jai.getPicture();
			}
			return ret;
		}

		public void remove() {
			throw new UnsupportedOperationException();
		}

	}

    public static int COMPRESSION_GROUP4            = TIFFEncodeParam.COMPRESSION_GROUP4;
    public static int COMPRESSION_PACKBITS          = TIFFEncodeParam.COMPRESSION_PACKBITS;

    private int                 _tiffEncoder;

    
    Vector<String>                      _pictureURI;
    Vector<aisJai>                      _pictureList;
    
    public tifftools() {
        _pictureURI = new Vector<String>();
        _pictureURI.removeAllElements();
        _pictureList = new Vector<aisJai>();
        setDefaultTIFFEncoder(COMPRESSION_GROUP4);
    }
    
    private int addPicture(String URI) {
        int retour = -1;
        try {
            aisJai picture = new aisJai();
            if ( picture.loadPicture(URI,1) != -1) {
                int nbPage = picture.getMaxPage();
                _pictureList.add(picture);
                for (int j =2; j <= nbPage;j++) {
                    picture = new aisJai();
                    if ( picture.loadPicture(URI,j) != -1) {
                        _pictureList.add(picture);
                    }
                }
                retour = 0;
            }
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
        return retour;
    }
    
    public void addURi(String URI) {
        _pictureURI.add(URI);
        addPicture(URI);
    }
    
    public void removeURIs() {
        _pictureURI.removeAllElements(); 
        for (int i=0; i < _pictureList.size();i++) {
            aisJai picture = _pictureList.get(i);
            picture.close();
            picture.dispose();
            picture = null;
        }
    }
    
    public Vector<String> ExplodeTiffFiles(String path) {
        
        long start = System.currentTimeMillis();
        
        Vector<String> list = null;
        
        if  (_pictureURI.size()>0) {
            aisJai picture = new aisJai();
            list = new Vector<String>();
            try  {
                    for (int i = 0; i <_pictureURI.size();i++) {
                    if ( picture.loadPicture(_pictureURI.get(i),1) != -1) {
                        int nbPage = picture.getMaxPage();
                        File f = File.createTempFile("document",".tif", new File(path));
                        picture.writePictureToFile(f.getAbsolutePath(),MimeUtil.IMAGE_TIFF);
                        list.add(f.getAbsolutePath());
                        picture.close();
                        for (int j =2; j <= nbPage;j++) {
                            if ( picture.loadPicture(_pictureURI.get(i),j) != -1) {
                                f = File.createTempFile("document",".tif", new File(path));
                                picture.writePictureToFile(f.getAbsolutePath(),MimeUtil.IMAGE_TIFF);
                                 list.add(f.getAbsolutePath());
                                picture.close();
                            }
                        }
                    }
                }
            }
            catch ( Exception e) {
                clsStaticData.tra.info(e.getMessage());
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }
        long end = System.currentTimeMillis();
        clsStaticData.tra.info("ExplodeTiffFiles "+(end - start));
        return list;
    }
   
    
    public Vector<aisJai> ExplodeVector() {
        return _pictureList;
    }
    
    public Vector<aisJai> ExplodeTiffFiles() {
        
        if  (_pictureURI.size()>0) {
                    for (int i = 0; i <_pictureURI.size();i++) {
                        this.addPicture(_pictureURI.get(i));
                    }
            }
        return _pictureList;
    }
    
    public int mergeMultiTiff(String FilePath) {
        long start = System.currentTimeMillis();
        int retour = -1;
        RenderedImage[] src = null;
        if  (_pictureList.size()>0) {
                src = new RenderedImage[_pictureList.size()];
            try {
                  for (int i = 0; i < _pictureList.size(); i++){
                      src[i] = _pictureList.get(i).getPicture();
                   }
                   createMultitiff(src,FilePath);
                   retour = 1;
                }
            catch(Exception e) {
                clsStaticData.tra.info(e.getMessage());
                es.cls.core.clsStaticData.tra.error(e.getMessage(),e);
            }
        }        
        long end = System.currentTimeMillis();
        clsStaticData.tra.info("mergeMultiTiff "+(end - start));
        return retour;
    }
    public void setDefaultTIFFEncoder(int tiffEncoder) {
        _tiffEncoder = tiffEncoder;
    }
    
    public int getDefaultTIFFEncoder() {
        return _tiffEncoder;
    }
    
    private RenderedImage convertBiLevel(RenderedImage src){
        
        RenderedImage rendOp=null;
        if ( src!=null){
            double[][] matrix = { {0.114D, 0.587D, 0.299D, 0.0D} };
                 if (src.getSampleModel().getNumBands() == 3)
                     {
                         ParameterBlock pb = new ParameterBlock();
                         pb.addSource(src);
                         pb.add(matrix);
                         rendOp = JAI.create("bandcombine", pb, null);
                    }
                 else {
                	 rendOp = src;
                 }
                 Histogram histogram = (Histogram)JAI.create("histogram",src).getProperty("histogram");
                 
                          // Get a threshold equal to the median.
                          double[] threshold = histogram.getPTileThreshold(0.5);
                 
                         // Binarize the image.
                         rendOp = JAI.create("binarize", rendOp, new Double(threshold[0]));
                         
        }  
        return rendOp;
    }
    
    private void createMultitiff(RenderedImage[] src, String outName) {
        //ParameterBlock pb = (new ParameterBlock());

        ArrayList<RenderedImage> list = new ArrayList<RenderedImage>(src.length-1 );
        for(int i = 1; i < src.length; i++) {
        // pb = (new ParameterBlock());
            if ( (getDefaultTIFFEncoder()==COMPRESSION_GROUP4 && src[i].getColorModel().getPixelSize() !=1)){
                src[i] = convertBiLevel(src[i]);
            }
            list.add(src[i]);
        }
        TIFFEncodeParam param = new TIFFEncodeParam();
        
        
        //pb = new ParameterBlock();
        if ( (getDefaultTIFFEncoder()==COMPRESSION_GROUP4 && src[0].getColorModel().getPixelSize() !=1)){
            src[0] = convertBiLevel(src[0]);
        }
       // pb.addSource(src[0]);
        //list.remove(0);
        param.setCompression(getDefaultTIFFEncoder());
        param.setExtraImages(list.iterator());
        param.setTileSize(5000,5000);
        //pb.add(outName).add("tiff").add(param);
        clsStaticData.tra.info("store file");
        try {
            FileOutputStream out = new FileOutputStream(outName);
            JAI.create("encode",src[0],out,"tiff",param);
            out.close();
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
    }
    
    
    public void extractPage( String fileIn, String pageSet, OutputStream out) {
    	extractPage( fileIn, new itemSet(pageSet), out, false);
    }
    
    
    public void extractPage( String fileIn, itemSet pageSet, OutputStream out, boolean excludedPageMode) {
        TIFFEncodeParam param = new TIFFEncodeParam();
        aisJai jai = new aisJai();
        RenderedImage src = null;
        Iterator<PlanarImage> it = new TiffPageIterator(jai, fileIn, pageSet, excludedPageMode);

        if (it.hasNext()) {
            src = it.next();
            if ( (getDefaultTIFFEncoder()==COMPRESSION_GROUP4 && src.getColorModel().getPixelSize() !=1)){
                src = convertBiLevel(src);
            }
        }
        
       // pb.addSource(src[0]);
        //list.remove(0);
        param.setCompression(getDefaultTIFFEncoder());
        if (it.hasNext()) {
            param.setExtraImages(it);
        }
        
        param.setTileSize(5000,5000);

        try {
            JAI.create("encode",src,out,"tiff",param);
            out.close();
        }
        catch (Exception e) {
            clsStaticData.tra.info(e.getMessage());
        }
    	
    }

    /**
     * @param fin file to transform
     * @param transform transfomation command
     * @return null if transformation failed
     * @throws Exception 
     */
    public static File transform(File fin, String transform) throws Exception {
        File current = fin;

        File ftmp = null;
        FileOutputStream fout = null;
        try {
            String trsf[] = MiscTool.stringToTabString(transform.toUpperCase(), ",");
            if (trsf != null) {
                for (int i = 0; i < trsf.length; i++) {
                    if (trsf[i].startsWith( SET_CMD) || trsf[i].startsWith( SET_EXCLUDED_CMD)) {
                        trsf[i] = trsf[i].replaceAll(";", ",");
                        itemSet set = null;
                        if (trsf[i].startsWith( SET_EXCLUDED_CMD)) {
                            set = new itemSet(trsf[i].substring(SET_EXCLUDED_CMD.length()));
                        }
                        else {
                            set = new itemSet(trsf[i].substring(SET_CMD.length()));
                        }
                        tifftools ttls = new tifftools();
                        ftmp = File.createTempFile("trsf", ".tif");
                        fout = new FileOutputStream(ftmp);
                        ttls.extractPage(fin.getCanonicalPath(), set, fout, trsf[i].startsWith( SET_EXCLUDED_CMD));
                        if (fin != current) {
                            current.delete();
                        }
                        current = ftmp;
                    }
                }
            }
            if (fin == current) {
                current = null;
            }
        }
        catch (Exception e) {
            if (fout != null) {
                fout.close();
            }
            if (current != null && current != fin) {
                current.delete();
            }
            throw e;
        }

        return current;
    }
    
    
    public static void main(String[] args) throws Exception {
        tifftools tool = new tifftools();
        tool.setDefaultTIFFEncoder(tifftools.COMPRESSION_GROUP4);

        FileOutputStream fout =new FileOutputStream("d:/dev/tests/mtif/extract.tif");
        tool.extractPage("d:/DEV/tests/mtif/multi.tif", "1-3,5,8-9", fout);
        fout.flush();
        fout.close();
        
    }

}
